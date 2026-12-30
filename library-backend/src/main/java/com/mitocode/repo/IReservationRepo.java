package com.mitocode.repo;

import com.mitocode.dto.IReservationProcDTO;
import com.mitocode.model.Reservation;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface IReservationRepo extends IGenericRepo<Reservation, Integer> {

    // DNI exacto O parte del nombre completo; LOWER solo en la columna: el cliente debe enviar fullname en minusculas
    @Query("FROM Reservation r WHERE r.client.dni = :dni OR LOWER(CONCAT(r.client.firstName, ' ', r.client.lastName)) LIKE %:fullname%")
    List<Reservation> search(@Param("dni") String dni, @Param("fullname") String fullname);

    // Ambos limites inclusivos (BETWEEN)
    @Query("FROM Reservation r WHERE r.reservationDate BETWEEN :date1 AND :date2")
    List<Reservation> searchByDates(@Param("date1") LocalDateTime date1, @Param("date2") LocalDateTime date2);

    // Reporte: cantidad de reservas por dia (SQL nativo valido en PostgreSQL y H2)
    @Query(value = """
            select count(*) as quantity,
                   cast(cast(reservation_date as date) as varchar(10)) as reservationdate
            from reservation
            group by cast(reservation_date as date)
            order by cast(reservation_date as date)
            """, nativeQuery = true)
    List<IReservationProcDTO> countByDate();
}
