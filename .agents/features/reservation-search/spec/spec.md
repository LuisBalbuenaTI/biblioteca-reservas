# Search Reservations

| | |
| --- | --- |
| **Status** | Implemented — backend tests pass (H2), API checked against PostgreSQL 17, screens exercised in the browser |
| **Date** | 2026-11-24 (updated 2026-12-29) |
| **Scope** | `library-backend` + `library-frontend` |
| **Reference** | `search` screen of the course (Query Consult) |

> Part 1 is the specification. Part 2 records what was implemented and verified.

---

# Part 1 — Specification

## Problem

Reservations can be created, but the staff cannot find them. They need to locate the reservations of a client, or those made in a date range, and see which books were reserved.

## Goal

A search screen with two mutually exclusive modes and a read-only detail dialog, backed by two query endpoints.

## Scope

In scope:

* `IReservationRepo` JPQL queries: by client data (DNI exact **or** part of the full name) and by date range (`BETWEEN`).
* Endpoints `POST /v1/reservations/search/others` and `GET /v1/reservations/search/dates`.
* Frontend `search` screen: tabs (*Datos del cliente* / *Fechas*), result table, detail dialog.

Out of scope: pagination of the results, combining both modes, editing from the search screen.

## Decisions

**One screen, one button.** The active tab decides the mode. Search by client data is a `POST` with a body (`FilterReservationDTO` record declared inside `ReservationController`); search by dates is a `GET` with query params (`yyyy-MM-ddTHH:mm:ss`; a date without time returns `400`).

**Case handling.** The query applies `LOWER` to the column only; the client sends `fullname` in lowercase. Empty fields travel as `null`.

**The detail dialog needs no extra request**: the reservation already carries the client and its books.

## Acceptance Criteria

* [x] Searching by DNI `12345678` or by name `ana` returns that client's reservations.
* [x] Searching by a date range returns the reservations whose date falls in it (end of day included).
* [x] A date without time returns `400`.
* [x] *Ver detalle* shows client, date and books.
* [x] Backend tests pass and the frontend builds.

---

# Part 2 — Implementation

Implemented 2026-11-24 with Claude Code; reviewed and corrected 2026-12-29 after testing against PostgreSQL.

## Files

Backend: `repo/IReservationRepo.java`, `service/IReservationService.java`, `service/impl/ReservationServiceImpl.java`, `controller/ReservationController.java`, `exception/ResponseExceptionHandler.java` (`DateTimeParseException` -> `400`).

Frontend: `model/filter-reservation-dto.ts`, `services/reservation.service.ts` (`searchByOthers`, `searchDates`), `store/search.store.ts`, `pages/forms/search.form.ts`, `pages/search/search.component.*`, `pages/search/search-dialog/search-dialog.component.*`.

## Deviations from Part 1

* The date-range end is moved to 23:59:59 of the chosen day so the whole last day is included.

## Verification

* Backend: `reserveBooksSearchAndReport` covers search by DNI, by name, by dates and the invalid date case.
* Browser: search by DNI, by full name and by date range, and the detail dialog.
