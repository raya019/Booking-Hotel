package com.hotelbooking.services;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.hotelbooking.DTO.RequestBooking;
import com.hotelbooking.DTO.RequestGetAllHistory;
import com.hotelbooking.DTO.RequestBookingId;
import com.hotelbooking.DTO.ResponseBookingDetail;
import com.hotelbooking.DTO.ResponseBookingSummary;
import com.hotelbooking.DTO.ResponseCancelBooking;
import com.hotelbooking.common.PaymentGateway;
import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.BookingRoom;
import com.hotelbooking.entity.Payment;
import com.hotelbooking.entity.Room;
import com.hotelbooking.entity.User;
import com.hotelbooking.entity.enums.StatusBooking;
import com.hotelbooking.entity.enums.StatusPayments;
import com.hotelbooking.helper.Validation;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.repository.BookingRoomRepository;
import com.hotelbooking.repository.PaymentRepository;
import com.hotelbooking.repository.RoomRepository;
import com.midtrans.httpclient.error.MidtransError;
import com.midtrans.service.MidtransSnapApi;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

        private final PaymentRepository paymentRepository;
        private final BookingRepository bookingRepository;
        private final BookingRoomRepository bookingRoomRepository;
        private final RoomRepository roomRepository;
        private final Validation validation;
        private final PaymentGateway paymentGateway;

        @Transactional
        public String booking(RequestBooking dto, User user) {
                validation.validate(dto);

                Room room = roomRepository.findAvailableRooms(dto.getId(),
                                dto.getCheckIn(), dto.getCheckOut())
                                .stream()
                                .findFirst()
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Room not available for the selected dates"));

                long nights = ChronoUnit.DAYS.between(
                                dto.getCheckIn().toLocalDate(),
                                dto.getCheckOut().toLocalDate());
                if (nights < 1) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Booking must be for at least one night");
                }

                int subTotal = Math.toIntExact(
                                (long) room.getRoomTypes().getBasePrice()
                                                * nights);
                int tax = (int) Math.round(subTotal * 0.10);
                int total = subTotal + tax;

                Booking booking = new Booking();
                booking.setGuestName(dto.getGuestName());
                booking.setGuestEmail(dto.getGuestEmail());
                booking.setGuestPhone(dto.getGuestPhone());
                booking.setGuestIdNumber(dto.getGuestIdNumber());
                booking.setRoomTypeName(room.getRoomTypes().getName());
                booking.setCheckInPlan(dto.getCheckIn());
                booking.setCheckOutPlan(dto.getCheckOut());
                booking.setStatus(StatusBooking.PENDING);
                booking.setTotalAmount(total);
                booking.setTaxAmount(tax);
                booking.setSubTotal(subTotal);
                booking.setUser(user);

                BookingRoom bookingRoom = new BookingRoom();
                bookingRoom.setBooking(booking);
                bookingRoom.setRoom(room);
                bookingRoom.setPricePerNight(
                                room.getRoomTypes().getBasePrice());

                String orderId = "BOOKING_" + UUID.randomUUID();
                Payment payment = new Payment();
                payment.setAmount(total);
                payment.setStatus(StatusPayments.PENDING);
                payment.setOrderId(orderId);
                payment.setBooking(booking);

                String snapToken;
                try {
                        MidtransSnapApi snapApi = paymentGateway.payment();
                        snapToken = snapApi.createTransactionToken(
                                        createParamMidtrans(user, room, orderId,
                                                        total, booking));
                }
                catch (MidtransError e) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST, e.getMessage());
                }
                payment.setSnapToken(snapToken);
                payment.setSnapTokenExpired(
                                LocalDateTime.now().plusMinutes(30));

                bookingRepository.save(booking);
                bookingRoomRepository.save(bookingRoom);
                paymentRepository.save(payment);

                return snapToken;
        }

        @Transactional(readOnly = true)
        public Page<ResponseBookingSummary> getAllBookingHistory(User user,
                        RequestGetAllHistory dto) {
                validation.validate(dto);

                Pageable pageable = PageRequest.of(dto.getPage() - 1,
                                dto.getLimit(),
                                Sort.by(Sort.Direction.DESC, "createdAt"));

                Page<Booking> page = dto.getStatus() == null
                                ? bookingRepository.findAllByUser(user,
                                                pageable)
                                : bookingRepository.findAllByUserAndStatus(user,
                                                dto.getStatus(), pageable);

                return page.map(this::toBookingSummary);
        }

        @Transactional(readOnly = true)
        public ResponseBookingDetail getDetailBooking(RequestBookingId dto,
                        User user) {
                validation.validate(dto);
                return toBookingDetail(
                                findOwnedBooking(dto.getIdBooking(), user));
        }

        @Transactional
        public ResponseCancelBooking cancelBooking(RequestBookingId dto,
                        User user) {
                validation.validate(dto);

                Booking booking = findOwnedBooking(dto.getIdBooking(), user);
                if (booking.getStatus() != StatusBooking.PENDING) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                        "Only pending bookings can be cancelled");
                }

                paymentRepository.findByBooking_Id(dto.getIdBooking())
                                .filter(payment -> payment
                                                .getStatus() == StatusPayments.PENDING)
                                .ifPresent(payment -> {
                                        paymentGateway.cancelTransaction(
                                                        payment.getOrderId());
                                        payment.setStatus(
                                                        StatusPayments.FAILED);
                                        paymentRepository.save(payment);
                                });

                booking.setStatus(StatusBooking.CANCELLED);
                bookingRepository.save(booking);

                return ResponseCancelBooking.builder().id(booking.getId())
                                .status(booking.getStatus().getAlias()).build();

        }

        private Booking findOwnedBooking(String bookingId, User user) {
                return bookingRepository.findByIdAndUser(bookingId, user)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Booking not found"));
        }

        private ResponseBookingSummary toBookingSummary(Booking booking) {
                return ResponseBookingSummary.builder().id(booking.getId())
                                .roomTypeName(booking.getRoomTypeName())
                                .checkInPlan(booking.getCheckInPlan())
                                .checkOutPlan(booking.getCheckOutPlan())
                                .status(booking.getStatus().getAlias())
                                .totalAmount(booking.getTotalAmount())
                                .createdAt(booking.getCreatedAt()).build();
        }

        private ResponseBookingDetail toBookingDetail(Booking booking) {
                return ResponseBookingDetail.builder().id(booking.getId())
                                .guestName(booking.getGuestName())
                                .guestEmail(booking.getGuestEmail())
                                .guestPhone(booking.getGuestPhone())
                                .guestIdNumber(booking.getGuestIdNumber())
                                .roomTypeName(booking.getRoomTypeName())
                                .checkInPlan(booking.getCheckInPlan())
                                .checkOutPlan(booking.getCheckOutPlan())
                                .status(booking.getStatus().getAlias())
                                .subTotal(booking.getSubTotal())
                                .taxAmount(booking.getTaxAmount())
                                .totalAmount(booking.getTotalAmount())
                                .createdAt(booking.getCreatedAt()).build();
        }

        private Map<String, Object> createParamMidtrans(User user, Room room,
                        String orderId, Integer total, Booking booking) {
                Map<String, Object> params = new HashMap<>();
                params.put("transaction_details",
                                createBookingTransactionDetail(orderId, total));
                params.put("item_details", List
                                .of(createBookingItemDetail(room, booking)));
                params.put("customer_details",
                                createBookingCustomerDetail(user));
                params.put("expiry", createBookingExpiry());
                return params;
        }

        private Map<String, Object> createBookingTransactionDetail(
                        String orderId, Integer total) {
                Map<String, Object> transactionDetail = new HashMap<>();
                transactionDetail.put("order_id", orderId);
                transactionDetail.put("gross_amount", total);
                return transactionDetail;
        }

        private Map<String, Object> createBookingExpiry() {
                Map<String, Object> expiry = new HashMap<>();
                expiry.put("unit", "minute");
                expiry.put("duration", 30);
                return expiry;
        }

        private Map<String, Object> createBookingCustomerDetail(User user) {
                Map<String, Object> customerDetail = new HashMap<>();
                customerDetail.put("id", user.getId());
                customerDetail.put("first_name", user.getName());
                customerDetail.put("email", user.getEmail());
                return customerDetail;
        }

        private Map<String, Object> createBookingItemDetail(Room room,
                        Booking booking) {
                Map<String, Object> itemDetail = new HashMap<>();
                itemDetail.put("id", room.getId());
                itemDetail.put("name", room.getRoomTypes().getName());
                itemDetail.put("price", booking.getTotalAmount());
                itemDetail.put("quantity", 1);
                return itemDetail;
        }
}
