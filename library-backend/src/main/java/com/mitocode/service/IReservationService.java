package com.mitocode.service;

import com.mitocode.dto.ReservationProcDTO;
import com.mitocode.model.Reservation;

import java.time.LocalDateTime;
import java.util.List;

public interface IReservationService extends ICRUD<Reservation, Integer> {

    List<Reservation> search(String dni, String fullname);

    List<Reservation> searchByDates(LocalDateTime date1, LocalDateTime date2);

    List<ReservationProcDTO> countByDate();
}
