# Reservation Wizard

| | |
| --- | --- |
| **Status** | Implemented — backend tests pass (H2), API checked against PostgreSQL 17, screens exercised in the browser |
| **Date** | 2026-11-24 (updated 2026-12-29) |
| **Scope** | `library-backend` + `library-frontend` |
| **Reference** | `consult-wizard` (Register Consult W.) and the `Consult` / `ConsultDetail` vertical |

> Part 1 is the specification. Part 2 records what was implemented and verified.

---

# Part 1 — Specification

## Problem

The library needs to register a reservation of one or more books for a client. A reservation is a header (client and date) plus a detail with the reserved books, the same shape as a consult with its detail.

## Goal

A `MatStepper` wizard that builds the reservation in two steps and sends it in a single transactional request.

## Scope

In scope:

* Entities `Reservation` (N─1 `Client`) and `ReservationDetail` (N─1 `Reservation`, N─1 `Book`, unique per reservation and book), with cascade from `Reservation` to its details.
* Endpoint `POST /v1/reservations` (+ the rest of the CRUD) with nested DTOs: `ReservationDTO { client, reservationDate, details[ { book } ] }`.
* `reservationMapper` (`ModelMapper`, `STRICT`) as `consultMapper` does for `Consult`.
* Frontend route `/pages/reservation-wizard`.

Out of scope: loans, returns, fines, payments and stock control.

## Decisions

**One request, one transaction.** `ReservationServiceImpl.save` is `@Transactional(rollbackFor = Exception.class)`: it validates the client and every book, rejects repeated books, links each detail to its reservation (`detail.setReservation(...)`) and saves with cascade. Any failure leaves no rows.

**References travel as objects**, like `patient` and `medic` in `ConsultDTO`: only the ids are used by the backend (`client.idClient`, `book.idBook`); the entities are reloaded from the database. No `@Valid` on the references.

**Date.** If `reservationDate` is missing the backend uses `LocalDateTime.now()`. The wizard sends the chosen day formatted as `yyyy-MM-dd'T'HH:mm:ss` (no time zone).

**Editing replaces the books.** `update` works on the stored reservation: it keeps the details that continue, removes the missing ones (`orphanRemoval`) and adds the new ones.

**Availability.** Only books with `available = true` can be reserved; the wizard hides the others and the backend answers `400`.

## List screen

`/pages/reservation` (start page) lists every reservation with date, client and books, opens its detail and deletes it after confirmation.

## Wizard steps

1. **Datos**: client (select), reservation date (datepicker, not in the past), books (autocomplete + *Agregar libro* + list; a book cannot be added twice). *Siguiente* is enabled with client, date and at least one book.
2. **Revisión**: summary and *Guardar*. After saving the wizard resets.

## Acceptance Criteria

* [x] A reservation with two books creates one `reservation` row and two `reservation_detail` rows.
* [x] An unknown client or book returns `404` and saves nothing.
* [x] The same book twice returns `400`; an empty `details` list returns `400`.
* [x] A missing client or book id, or an unavailable book, returns `400`.
* [x] Editing a reservation replaces its books.
* [x] The list screen shows date, client and books of every reservation.
* [x] The wizard cannot advance without client, date and at least one book.
* [x] Backend tests pass and the frontend builds.

---

# Part 2 — Implementation

Implemented 2026-11-24 with Claude Code; reviewed and corrected 2026-12-29 after testing against PostgreSQL.

## Files

Backend: `model/Reservation.java`, `model/ReservationDetail.java`, `dto/ReservationDTO.java`, `dto/ReservationDetailDTO.java`, `repo/IReservationRepo.java`, `service/IReservationService.java`, `service/impl/ReservationServiceImpl.java`, `controller/ReservationController.java`, `config/MapperConfig.java` (`reservationMapper`).

Frontend: `model/reservation.ts`, `model/reservation-detail.ts`, `services/reservation.service.ts`, `store/reservation-wizard.store.ts`, `pages/forms/reservation-wizard.form.ts`, `pages/reservation-wizard/reservation-wizard.component.*`, `store/reservation.store.ts`, `pages/reservation/reservation.component.*`.

## Deviations from Part 1

* The consult wizard has a third step to pick the consult number; reservations do not have that field, so the wizard has two steps.

## Verification

* Backend: integration tests `reserveBooksSearchAndReport`, `reservationRejectsUnknownBookAndDuplicates`, `updateReservation`, `unavailableBookCannotBeReserved` and `clientErrorsAreNotServerErrors` pass.
* Browser: client, date and book selected, reviewed and saved; the reservation appeared in the database and in the search screen.
