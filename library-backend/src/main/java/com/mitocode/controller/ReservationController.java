package com.mitocode.controller;

import com.mitocode.dto.ReservationDTO;
import com.mitocode.dto.ReservationProcDTO;
import com.mitocode.model.Reservation;
import com.mitocode.service.IReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService service;
    // @Qualifier se copia al constructor de Lombok gracias a lombok.config (lombok.copyableAnnotations)
    @Qualifier("reservationMapper")
    private final ModelMapper reservationMapper;

    // Filtro de busqueda por datos del cliente; solo se usa en este endpoint, por eso no vive en dto
    public record FilterReservationDTO(String dni, String fullname) {}

    @GetMapping
    public ResponseEntity<List<ReservationDTO>> findAll() throws Exception {
        List<ReservationDTO> list = service.findAll().stream().map(this::convertToDto).toList();

        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDTO> findById(@PathVariable Integer id) throws Exception {
        Reservation reservation = service.findById(id);

        return ResponseEntity.ok(this.convertToDto(reservation));
    }

    // POST transaccional: reservation + reservation_detail en una sola unidad de trabajo
    @PostMapping
    public ResponseEntity<Void> save(@Valid @RequestBody ReservationDTO dto) throws Exception {
        Reservation obj = service.save(this.convertToEntity(dto));

        //localhost:8080/v1/reservations/1
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(obj.getIdReservation()).toUri();

        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationDTO> update(@PathVariable Integer id, @Valid @RequestBody ReservationDTO dto) throws Exception {
        Reservation obj = service.update(id, this.convertToEntity(dto));

        return ResponseEntity.ok(this.convertToDto(obj));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // POST con cuerpo: dni exacto O fullname parcial (el cliente lo envia en minusculas). Sin @Valid
    @PostMapping("/search/others")
    public ResponseEntity<List<ReservationDTO>> searchByOthers(@RequestBody FilterReservationDTO filterDTO) {
        List<ReservationDTO> list = service.search(filterDTO.dni(), filterDTO.fullname()).stream().map(this::convertToDto).toList();

        return ResponseEntity.ok(list);
    }

    // GET con query params en formato yyyy-MM-ddTHH:mm:ss; una fecha sin hora no se puede parsear
    @GetMapping("/search/dates")
    public ResponseEntity<List<ReservationDTO>> searchByDates(@RequestParam("date1") String date1, @RequestParam("date2") String date2) {
        List<ReservationDTO> list = service.searchByDates(LocalDateTime.parse(date1), LocalDateTime.parse(date2)).stream().map(this::convertToDto).toList();

        return ResponseEntity.ok(list);
    }

    // Reporte para el grafico: cantidad de reservas por fecha
    @GetMapping("/countByDate")
    public ResponseEntity<List<ReservationProcDTO>> countByDate() {
        return ResponseEntity.ok(service.countByDate());
    }

    private Reservation convertToEntity(ReservationDTO dto) {
        return reservationMapper.map(dto, Reservation.class);
    }

    private ReservationDTO convertToDto(Reservation reservation) {
        return reservationMapper.map(reservation, ReservationDTO.class);
    }
}
