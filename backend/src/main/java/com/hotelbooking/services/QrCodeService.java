package com.hotelbooking.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.hotelbooking.DTO.ResponseSaveQrCode;

@Service
public class QrCodeService {

    private static final Path QR_CODE_DIRECTORY =
            Paths.get("uploads", "qrcodes");

    private static final String QR_CODE_PUBLIC_PATH = "/uploads/qrcodes/";

    public ResponseSaveQrCode generateAndSaveQrCode(String text,
            String fileName, int width, int height) throws Exception {

        byte[] imageBytes = generateQrCodeImage(text, width, height);
        Files.createDirectories(QR_CODE_DIRECTORY);

        Path directory = QR_CODE_DIRECTORY.toAbsolutePath().normalize();
        Path filePath = directory.resolve(fileName).normalize();
        if (!filePath.getParent().equals(directory)) {
            throw new IOException("Nama file QR tidak valid");
        }

        Files.write(filePath, imageBytes, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);

        return ResponseSaveQrCode.builder()
                .publicPath(QR_CODE_PUBLIC_PATH + fileName)
                .imageBytes(imageBytes).build();
    }

    public byte[] generateQrCodeImage(String text, int width, int height)
            throws Exception {

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix =
                qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
        return pngOutputStream.toByteArray();

    }

}
