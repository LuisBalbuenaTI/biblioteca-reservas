# Client CRUD

| | |
| --- | --- |
| **Status** | Implemented — backend tests pass (H2), API checked against PostgreSQL 17, screens exercised in the browser |
| **Date** | 2026-11-24 (updated 2026-12-29) |
| **Scope** | `library-backend` + `library-frontend` |
| **Reference** | `Patient` vertical (backend and frontend) |

> Part 1 is the specification. Part 2 records what was implemented and verified.

---

# Part 1 — Specification

## Goal

A complete CRUD for `Client`: REST endpoints in the backend and a management screen in the frontend, following the patterns already established in the course project (MediApp).

## Scope

In scope:

* Backend vertical: entity, DTO, repository, service, controller (`ICRUD` + `CRUDImpl` + `IGenericRepo`).
* Frontend screen: list with filter and **server-side pagination** (`/pageable`), sorting, create/edit on child routes and delete confirmation.
* Route `/pages/client` registered in `pages.routes.ts` and a link in the layout sidenav.

Out of scope:

* Reports and bulk operations.
* Security (Spring Security is optional in the evaluation and is not implemented).

## Data Model

| Entity field | Type | Rules | DTO field |
| --- | --- | --- | --- |
| `idClient` | `Integer` | identity, generated | `idClient` |
| `firstName` | `String` | required, max 70 | `firstName` |
| `lastName` | `String` | required, max 70 | `lastName` |
| `dni` | `String` | required, exactly 8, unique | `dni` |
| `address` | `String` | optional, max 150 | `address` |
| `phone` | `String` | required, exactly 9 | `phone` |
| `email` | `String` | required, valid email, max 55 | `email` |

## Contract

```
GET    /v1/clients            -> 200 OK + ClientDTO[]
GET    /v1/clients/{id}       -> 200 OK + ClientDTO
POST   /v1/clients            -> 201 Created + Location header
PUT    /v1/clients/{id}       -> 200 OK + ClientDTO
DELETE /v1/clients/{id}       -> 204 No Content
GET    /v1/clients/pageable   -> 200 OK + Page<ClientDTO>
GET    /v1/clients/hateoas/{id} -> 200 OK + EntityModel<ClientDTO>
```

Validation errors return `400` with the `CustomErrorTemplate` body; a missing id returns `404`; a duplicated unique value or a record that is still referenced returns `409`.

## Expected Files

Backend (`src/main/java/com/mitocode/`):

* `model/Client.java`
* `dto/ClientDTO.java`
* `repo/IClientRepo.java`
* `service/IClientService.java`, `service/impl/ClientServiceImpl.java`
* `controller/ClientController.java`

Frontend (`src/app/`):

* `model/client.ts`, `services/client.service.ts`
* `store/client.store.ts` (paged), `store/client-edit.store.ts`
* `pages/forms/client.form.ts`
* `pages/client/client.component.*`, `pages/client/client-edit/client-edit.component.*`

Reuse `GenericService`, `NotificationService` and the shared `ConfirmDialogComponent`. Do not modify shared abstractions.

## Acceptance Criteria

* [x] The endpoints respond as described in the contract (integration tests in `ReservationFlowTests`).
* [x] Invalid requests are rejected with `400` and a readable message.
* [x] The list screen shows the records with filter, pagination and sorting.
* [x] The create/edit form applies the same validation rules as the DTO and the list refreshes afterwards.
* [x] Delete asks for confirmation first.
* [x] Backend compiles and frontend builds.

---

# Part 2 — Implementation

Implemented 2026-11-24 with Claude Code; reviewed and corrected 2026-12-29 after testing against PostgreSQL.

## Deviations from Part 1

* `ClientForm.patch` turns a missing `address` into `''` because the DTO omits null fields (`@JsonInclude(NON_NULL)`).
* The table omits `address` to stay readable; it can be edited on the form.

## Verification

* Backend: `./mvnw test` (H2 profile) — all integration tests pass.
* Frontend: `npx ng build --configuration development` — bundle generated without errors.
* PostgreSQL 17 (Docker): create, edit, list, delete, `400` and `409` responses checked.
* Browser: create, edit, filter and delete exercised against that backend.
