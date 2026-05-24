package org.example.session08_baitap02.service;


import lombok.RequiredArgsConstructor;
import org.example.session08_baitap02.model.entity.Flight;
import org.example.session08_baitap02.model.entity.Ticket;
import org.example.session08_baitap02.respository.FlightRepository;
import org.example.session08_baitap02.respository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy chuyến bay mã hiệu " + flightNumber));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("Lỗi: Chuyến bay " + flightNumber + " đã hết ghế trống!");
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Ticket ticket = new Ticket();
        ticket.setFlightId(flight.getId());
        ticket.setPassengerName(passengerName);
        ticket.setStatus("BOOKED");

        return ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy vé máy bay có ID: " + ticketId));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Lỗi: Vé này đã được hủy trước đó rồi!");
        }

        ticket.setStatus("CANCELED");
        ticketRepository.save(ticket);

        Flight flight = flightRepository.findById(ticket.getFlightId()).orElse(null);
        if (flight != null) {
            flight.setAvailableSeats(flight.getAvailableSeats() + 1);
            flightRepository.save(flight);
        }
    }
}