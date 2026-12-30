package com.mitocode.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Reporte: cantidad de reservas por fecha
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservationProcDTO {

    private Long quantity;
    private String reservationdate;
}
