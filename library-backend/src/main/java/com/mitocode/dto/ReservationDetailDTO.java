package com.mitocode.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReservationDetailDTO {

    private Integer idDetail;

    // Sin referencia a la reserva: evita ciclos en el JSON y en ModelMapper.
    // book es una referencia: sin @Valid para no exigir todos sus campos
    @NotNull
    private BookDTO book;
}
