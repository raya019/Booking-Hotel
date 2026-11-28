package com.hotelbooking.entity;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "room_types")
public class RoomType extends BaseEntity {

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Integer basePrice;

    @Column(nullable = false)
    private Integer capacity;

    @Column(nullable = false, name = "room_size")
    private Integer roomSize;

    @Column(nullable = false, name = "bed_type")
    private String bedType;

    @Column(nullable = false, name = "primary_facilities")
    private String primaryFacilities;

    private String[] facilities;

    @OneToMany(mappedBy = "roomTypes")
    private List<Room> room;

    @OneToOne(mappedBy = "roomType")
    private RoomTypeImage roomTypeImage;
}
