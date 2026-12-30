# Book CRUD

| | |
| --- | --- |
| **Status** | Implemented — backend tests pass (H2), API checked against PostgreSQL 17, screens exercised in the browser |
| **Date** | 2026-11-24 (updated 2026-12-29) |
| **Scope** | `library-backend` + `library-frontend` |
| **Reference** | `Medic` vertical (backend and frontend): relationship with another entity and `MatDialog` form |

> Part 1 is the specification. Part 2 records what was implemented and verified.

---

# Part 1 — Specification

## Goal

A complete CRUD for `Book`: REST endpoints in the backend and a management screen in the frontend, following the patterns already established in the course project (MediApp).

The DTO exposes only `idCategory` (and `categoryName` for display). A dedicated `bookMapper` (like `medicMapper`) maps it to `book.category.idCategory` and back.

## Scope

In scope:

* Backend vertical: entity, DTO, repository, service, controller (`ICRUD` + `CRUDImpl` + `IGenericRepo`).
* Frontend screen: list with filter, pagination and sorting, and a create/edit form opened in a **`MatDialog`** (no child routes), with a category selector.
* Route `/pages/book` registered in `pages.routes.ts` and a link in the layout sidenav.

Out of scope:

* Reports and bulk operations.
* Security (Spring Security is optional in the evaluation and is not implemented).

## Data Model

| Entity field | Type | Rules | DTO field |
| --- | --- | --- | --- |
| `idBook` | `Integer` | identity, generated | `idBook` |
| `category` | `Category` | required, `@ManyToOne` with `fk_book_category` | `idCategory` (+ read-only `categoryName`) |
| `title` | `String` | required, max 150 | `title` |
| `author` | `String` | required, max 100 | `author` |
| `isbn` | `String` | required, 10 to 20, unique | `isbn` |
| `publicationYear` | `Integer` | required, 1000 to 2100 | `publicationYear` |
| `available` | `Boolean` | required; only available books can be reserved | `available` |

## Contract

```
GET    /v1/books            -> 200 OK + BookDTO[]
GET    /v1/books/{id}       -> 200 OK + BookDTO
POST   /v1/books            -> 201 Created + Location header
PUT    /v1/books/{id}       -> 200 OK + BookDTO
DELETE /v1/books/{id}       -> 204 No Content
GET    /v1/books/pageable   -> 200 OK + Page<BookDTO>
GET    /v1/books/hateoas/{id} -> 200 OK + EntityModel<BookDTO>
```

Validation errors return `400` with the `CustomErrorTemplate` body; a missing id returns `404`; a duplicated unique value or a record that is still referenced returns `409`.

## Expected Files

Backend (`src/main/java/com/mitocode/`):

* `model/Book.java`
* `dto/BookDTO.java`
* `repo/IBookRepo.java`
* `service/IBookService.java`, `service/impl/BookServiceImpl.java`
* `controller/BookController.java` (uses `@Qualifier("bookMapper")`)
* `config/MapperConfig.java` (bean `bookMapper`)

Frontend (`src/app/`):

* `model/book.ts`, `services/book.service.ts`
* `store/book.store.ts`, `store/book-edit.store.ts`
* `pages/forms/book.form.ts`
* `pages/book/book.component.*`, `pages/book/book-edit/book-edit.component.*` (dialog; provides `CategoryStore` for the selector)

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

* None.

## Verification

* Backend: `./mvnw test` (H2 profile) — all integration tests pass.
* Frontend: `npx ng build --configuration development` — bundle generated without errors.
* PostgreSQL 17 (Docker): create, edit, list, delete, `400` and `409` responses checked.
* Browser: create, edit, filter and delete exercised against that backend.
