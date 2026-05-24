package org.example.session08_baitap02.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.session08_baitap02.model.dto.TicketRequestDTO;
import org.example.session08_baitap02.model.entity.Ticket;
import org.example.session08_baitap02.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final BookingService bookingService;

    @PostMapping("/book")
    public ResponseEntity<Ticket> bookTicket(@Valid @RequestBody TicketRequestDTO requestDTO) {
        Ticket ticket = bookingService.bookTicket(requestDTO.getFlightNumber(), requestDTO.getPassengerName());
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<String> cancelTicket(@PathVariable("ticketId") Long ticketId) {
        bookingService.cancelTicket(ticketId);
        return ResponseEntity.ok("Hủy vé thành công. Số tiền sẽ được hoàn trả theo quy định.");
    }
}