package org.example.session08_baitap02.model.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TicketRequestDTO {
    @NotBlank(message = "Mã số chuyến bay không được để trống")
    private String flightNumber;

    @NotBlank(message = "Tên hành khách không được để trống hoặc null")
    private String passengerName;
}