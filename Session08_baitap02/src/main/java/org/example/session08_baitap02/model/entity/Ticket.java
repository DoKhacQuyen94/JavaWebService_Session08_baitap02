package org.example.session08_baitap02.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tickets")
@Data
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String passengerName;
    private Long flightId;

    @Column(nullable = false)
    private String status; // BOOKED, CANCELED
}