package com.mitocode.service.impl;

import com.mitocode.dto.ReservationProcDTO;
import com.mitocode.exception.ModelNotFoundException;
import com.mitocode.model.Book;
import com.mitocode.model.Reservation;
import com.mitocode.model.ReservationDetail;
import com.mitocode.repo.IBookRepo;
import com.mitocode.repo.IClientRepo;
import com.mitocode.repo.IGenericRepo;
import com.mitocode.repo.IReservationRepo;
import com.mitocode.service.IReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl extends CRUDImpl<Reservation, Integer> implements IReservationService {

    private final IReservationRepo repo;
    private final IClientRepo clientRepo;
    private final IBookRepo bookRepo;

    @Override
    protected IGenericRepo<Reservation, Integer> getRepo() {
        return repo;
    }

    // reservation + reservation_detail en una sola unidad de trabajo.
    // rollbackFor: por defecto Spring solo hace rollback con excepciones no verificadas (RuntimeException)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Reservation save(Reservation reservation) throws Exception {
        prepare(reservation);
        // Solo al registrar: una reserva ya hecha se puede editar aunque el libro deje de estar disponible
        for (ReservationDetail detail : reservation.getDetails()) {
            if (!detail.getBook().getAvailable()) {
                throw new IllegalArgumentException("Libro no disponible: " + detail.getBook().getTitle());
            }
        }
        // INSERT reservation + reservation_detail (cascada); cualquier falla revierte todo
        return repo.save(reservation);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Reservation update(Integer id, Reservation reservation) throws Exception {
        prepare(reservation);

        // Se modifica la reserva existente: se conservan los detalles que siguen, se quitan los que ya no estan
        // (orphanRemoval) y se agregan los nuevos. Asi no se duplica un libro en la misma reserva
        Reservation current = this.findById(id);
        current.setClient(reservation.getClient());
        current.setReservationDate(reservation.getReservationDate());

        Set<Integer> newIds = bookIds(reservation);
        current.getDetails().removeIf(d -> !newIds.contains(d.getBook().getIdBook()));

        Set<Integer> currentIds = bookIds(current);
        reservation.getDetails().stream()
                .filter(d -> !currentIds.contains(d.getBook().getIdBook()))
                .forEach(d -> {
                    d.setReservation(current);
                    current.getDetails().add(d);
                });

        return repo.save(current);
    }

    // Consultas de busqueda: delegan directo al repositorio
    @Override
    public List<Reservation> search(String dni, String fullname) {
        return repo.search(dni, fullname);
    }

    @Override
    public List<Reservation> searchByDates(LocalDateTime date1, LocalDateTime date2) {
        return repo.searchByDates(date1, date2);
    }

    @Override
    public List<ReservationProcDTO> countByDate() {
        return repo.countByDate().stream()
                .map(el -> new ReservationProcDTO(el.getQuantity(), el.getReservationdate()))
                .toList();
    }

    private Set<Integer> bookIds(Reservation reservation) {
        return reservation.getDetails().stream().map(d -> d.getBook().getIdBook()).collect(Collectors.toSet());
    }

    // Valida cliente y libros, evita libros repetidos y enlaza cada detalle con su reserva
    private void prepare(Reservation reservation) {
        Integer idClient = reservation.getClient().getIdClient();
        if (idClient == null) {
            throw new IllegalArgumentException("Falta el id del cliente");
        }
        reservation.setClient(clientRepo.findById(idClient)
                .orElseThrow(() -> new ModelNotFoundException("Cliente no encontrado: " + idClient)));

        if (reservation.getReservationDate() == null) {
            reservation.setReservationDate(LocalDateTime.now());
        }

        Set<Integer> seen = new HashSet<>();
        for (ReservationDetail detail : reservation.getDetails()) {
            Integer idBook = detail.getBook().getIdBook();
            if (idBook == null) {
                throw new IllegalArgumentException("Falta el id del libro");
            }
            if (!seen.add(idBook)) {
                throw new IllegalArgumentException("Libro repetido en la reserva: " + idBook);
            }
            Book book = bookRepo.findById(idBook)
                    .orElseThrow(() -> new ModelNotFoundException("Libro no encontrado: " + idBook));
            detail.setBook(book);
            // Referencia inversa: sin esto id_reservation de reservation_detail quedaria en null
            detail.setReservation(reservation);
        }
    }
}
