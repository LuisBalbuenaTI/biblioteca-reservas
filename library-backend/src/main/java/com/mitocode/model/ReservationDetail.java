package com.mitocode.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_detail_reservation_book", columnNames = {"id_reservation", "id_book"}))
public class ReservationDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer idDetail;

    @ManyToOne
    @JoinColumn(name = "id_reservation", nullable = false, foreignKey = @ForeignKey(name = "fk_detail_reservation"))
    private Reservation reservation;

    @ManyToOne
    @JoinColumn(name = "id_book", nullable = false, foreignKey = @ForeignKey(name = "fk_detail_book"))
    private Book book;
}
