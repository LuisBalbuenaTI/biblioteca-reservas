package com.mitocode.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReservationDTO {

    private Integer idReservation;

    // client es una referencia: sin @Valid para no exigir todos sus campos
    @NotNull
    private ClientDTO client;

    // Si no se envia, se usa la fecha y hora actual
    private LocalDateTime reservationDate;

    @NotNull
    @NotEmpty
    @Valid
    private List<ReservationDetailDTO> details;
}
