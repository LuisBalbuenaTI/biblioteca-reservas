# Report: Reservations by Date

| | |
| --- | --- |
| **Status** | Implemented — backend tests pass (H2), API checked against PostgreSQL 17, screens exercised in the browser |
| **Date** | 2026-11-24 (updated 2026-12-29) |
| **Scope** | `library-backend` + `library-frontend` |
| **Reference** | `report` screen of the course (Chart.js) |

> Part 1 is the specification. Part 2 records what was implemented and verified.

---

# Part 1 — Specification

## Goal

A report with the number of reservations per day, shown as a chart that can switch between line, bar, doughnut, radar and pie.

## Scope

In scope:

* Native query `IReservationRepo.countByDate()` (valid in PostgreSQL and H2), exposed through the projection `IReservationProcDTO` and mapped to `ReservationProcDTO { quantity, reservationdate }`.
* Endpoint `GET /v1/reservations/countByDate`.
* Frontend `report` screen with Chart.js.

Out of scope: PDF reports (JasperReports) and filters.

## Acceptance Criteria

* [x] The endpoint returns one row per day with its count, ordered by date.
* [x] The screen draws the chart and the buttons change the chart type.
* [x] Backend tests pass and the frontend builds.

---

# Part 2 — Implementation

Implemented 2026-11-24 with Claude Code; reviewed and corrected 2026-12-29 after testing against PostgreSQL.

Files: `dto/IReservationProcDTO.java`, `dto/ReservationProcDTO.java`, `repo/IReservationRepo.java`, `service/impl/ReservationServiceImpl.java`, `controller/ReservationController.java`; `store/report.store.ts`, `pages/report/report.component.*`.

## Deviations from Part 1

* The course calls a PostgreSQL function (`fn_list()`); here a plain native `GROUP BY` query is used so it also runs on H2 without creating database objects.

## Verification

* Backend: integration test checks the endpoint returns the reservation date.
* Browser: the chart rendered with the data of the reservation created in the wizard.
