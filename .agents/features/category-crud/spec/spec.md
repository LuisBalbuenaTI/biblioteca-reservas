# Category CRUD

| | |
| --- | --- |
| **Status** | Implemented — backend tests pass (H2), API checked against PostgreSQL 17, screens exercised in the browser |
| **Date** | 2026-11-24 (updated 2026-12-29) |
| **Scope** | `library-backend` + `library-frontend` |
| **Reference** | `Specialty` vertical (backend and frontend) |

> Part 1 is the specification. Part 2 records what was implemented and verified.

---

# Part 1 — Specification

## Goal

A complete CRUD for `Category`: REST endpoints in the backend and a management screen in the frontend, following the patterns already established in the course project (MediApp).

## Scope

In scope:

* Backend vertical: entity, DTO, repository, service, controller (`ICRUD` + `CRUDImpl` + `IGenericRepo`).
* Frontend screen: list with filter, client-side pagination and sorting, create/edit on child routes (`new`, `edit/:id`) and delete confirmation.
* Route `/pages/category` registered in `pages.routes.ts` and a link in the layout sidenav.

Out of scope:

* Reports and bulk operations.
* Security (Spring Security is optional in the evaluation and is not implemented).

## Data Model

| Entity field | Type | Rules | DTO field |
| --- | --- | --- | --- |
| `idCategory` | `Integer` | identity, generated | `idCategory` |
| `name` | `String` | required, 3 to 50 (message `{name.size}` from `messages*.properties`), unique | `name` |
| `description` | `String` | optional, max 150 | `description` |
| `enabled` | `Boolean` | required | `enabled` |

## Contract

```
GET    /v1/categories            -> 200 OK + CategoryDTO[]
GET    /v1/categories/{id}       -> 200 OK + CategoryDTO
POST   /v1/categories            -> 201 Created + Location header
PUT    /v1/categories/{id}       -> 200 OK + CategoryDTO
DELETE /v1/categories/{id}       -> 204 No Content
GET    /v1/categories/pageable   -> 200 OK + Page<CategoryDTO>
GET    /v1/categories/hateoas/{id} -> 200 OK + EntityModel<CategoryDTO>
```

Validation errors return `400` with the `CustomErrorTemplate` body; a missing id returns `404`; a duplicated unique value or a record that is still referenced returns `409`.

## Expected Files

Backend (`src/main/java/com/mitocode/`):

* `model/Category.java`
* `dto/CategoryDTO.java`
* `repo/ICategoryRepo.java`
* `service/ICategoryService.java`, `service/impl/CategoryServiceImpl.java`
* `controller/CategoryController.java`
* `resources/messages.properties`, `messages_en.properties`, `messages_fr.properties`

Frontend (`src/app/`):

* `model/category.ts`, `services/category.service.ts`
* `store/category.store.ts`, `store/category-edit.store.ts`
* `pages/forms/category.form.ts`
* `pages/category/category.component.*`, `pages/category/category-edit/category-edit.component.*`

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

* The DTO field names match the entity, so `defaultMapper` is enough; no dedicated `ModelMapper` bean.
* Like the course `Specialty`, the list is not paginated on the server (`MatPaginator` works on the loaded data); the `/pageable` endpoint exists for consistency.

## Verification

* Backend: `./mvnw test` (H2 profile) — all integration tests pass.
* Frontend: `npx ng build --configuration development` — bundle generated without errors.
* PostgreSQL 17 (Docker): create, edit, list, delete, `400` and `409` responses checked.
* Browser: create, edit, filter and delete exercised against that backend.
