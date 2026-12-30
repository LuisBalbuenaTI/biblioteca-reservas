package com.mitocode;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Prueba de integracion con H2 (perfil h2): recorre el flujo principal contra el servidor real
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
class ReservationFlowTests {

    @Value("${local.server.port}")
    private int port;

    private final HttpClient http = HttpClient.newHttpClient();

    private HttpResponse<String> call(String method, String path, String body) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json");
        b.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void seedDataIsAvailable() throws Exception {
        HttpResponse<String> books = call("GET", "/v1/books", null);
        assertEquals(200, books.statusCode());
        assertTrue(books.body().contains("Clean Code"));
        assertTrue(books.body().contains("\"categoryName\""));
    }

    @Test
    void crudCategory() throws Exception {
        HttpResponse<String> created = call("POST", "/v1/categories", "{\"name\":\"Ciencia\",\"description\":\"Divulgacion\",\"enabled\":true}");
        assertEquals(201, created.statusCode());
        String path = URI.create(created.headers().firstValue("Location").orElseThrow()).getPath();

        assertEquals(200, call("GET", path, null).statusCode());
        HttpResponse<String> updated = call("PUT", path, "{\"name\":\"Ciencias\",\"enabled\":false}");
        assertEquals(200, updated.statusCode());
        assertTrue(updated.body().contains("Ciencias"));
        assertEquals(204, call("DELETE", path, null).statusCode());
        assertEquals(404, call("GET", path, null).statusCode());
    }

    @Test
    void pageableAndHateoas() throws Exception {
        HttpResponse<String> page = call("GET", "/v1/clients/pageable?page=0&size=1", null);
        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("\"totalElements\""));

        HttpResponse<String> hateoas = call("GET", "/v1/clients/hateoas/1", null);
        assertEquals(200, hateoas.statusCode());
        assertTrue(hateoas.body().contains("all-clients"));
    }

    @Test
    void validationErrorsReturn400() throws Exception {
        HttpResponse<String> r = call("POST", "/v1/clients", "{\"firstName\":\"\",\"dni\":\"1\"}");
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("dni"));

        // mensaje desde messages.properties
        HttpResponse<String> c = call("POST", "/v1/categories", "{\"name\":\"ab\"}");
        assertEquals(400, c.statusCode());
        assertTrue(c.body().contains("El nombre debe tener entre 3 y 50 caracteres"));
    }

    @Test
    void reserveBooksSearchAndReport() throws Exception {
        // cliente 1 (Ana) y libros 1 y 3 cargados por DataLoader; solo hace falta el id de cada referencia
        HttpResponse<String> created = call("POST", "/v1/reservations",
                "{\"client\":{\"idClient\":1},\"reservationDate\":\"2026-12-01T00:00:00\",\"details\":[{\"book\":{\"idBook\":1}},{\"book\":{\"idBook\":3}}]}");
        assertEquals(201, created.statusCode());
        String path = URI.create(created.headers().firstValue("Location").orElseThrow()).getPath();

        HttpResponse<String> one = call("GET", path, null);
        assertEquals(200, one.statusCode());
        assertTrue(one.body().contains("Clean Code"));
        assertTrue(one.body().contains("Cien años de soledad"));
        assertTrue(one.body().contains("Ana"));

        HttpResponse<String> byDni = call("POST", "/v1/reservations/search/others", "{\"dni\":\"12345678\",\"fullname\":null}");
        assertEquals(200, byDni.statusCode());
        assertTrue(byDni.body().contains("Clean Code"));

        HttpResponse<String> byName = call("POST", "/v1/reservations/search/others", "{\"dni\":null,\"fullname\":\"ana\"}");
        assertTrue(byName.body().contains("Clean Code"));

        HttpResponse<String> byFullName = call("POST", "/v1/reservations/search/others", "{\"dni\":null,\"fullname\":\"ana torres\"}");
        assertTrue(byFullName.body().contains("Clean Code"));

        HttpResponse<String> byDates = call("GET", "/v1/reservations/search/dates?date1=2026-12-01T00:00:00&date2=2026-12-01T23:59:59", null);
        assertTrue(byDates.body().contains("Clean Code"));
        assertEquals(400, call("GET", "/v1/reservations/search/dates?date1=2026-12-01&date2=2026-12-02", null).statusCode());

        HttpResponse<String> report = call("GET", "/v1/reservations/countByDate", null);
        assertEquals(200, report.statusCode());
        assertTrue(report.body().contains("2026-12-01"));
    }

    @Test
    void reservationRejectsUnknownBookAndDuplicates() throws Exception {
        assertEquals(404, call("POST", "/v1/reservations",
                "{\"client\":{\"idClient\":1},\"details\":[{\"book\":{\"idBook\":9999}}]}").statusCode());
        assertEquals(404, call("POST", "/v1/reservations",
                "{\"client\":{\"idClient\":9999},\"details\":[{\"book\":{\"idBook\":1}}]}").statusCode());
        assertEquals(400, call("POST", "/v1/reservations",
                "{\"client\":{\"idClient\":1},\"details\":[{\"book\":{\"idBook\":1}},{\"book\":{\"idBook\":1}}]}").statusCode());
        assertEquals(400, call("POST", "/v1/reservations",
                "{\"client\":{\"idClient\":1},\"details\":[]}").statusCode());
    }

    @Test
    void updateReservation() throws Exception {
        HttpResponse<String> created = call("POST", "/v1/reservations",
                "{\"client\":{\"idClient\":2},\"details\":[{\"book\":{\"idBook\":2}}]}");
        String path = URI.create(created.headers().firstValue("Location").orElseThrow()).getPath();

        HttpResponse<String> updated = call("PUT", path,
                "{\"client\":{\"idClient\":2},\"details\":[{\"book\":{\"idBook\":4}}]}");
        assertEquals(200, updated.statusCode());

        // El libro anterior se reemplaza, no se acumula
        String saved = call("GET", path, null).body();
        assertTrue(saved.contains("Effective Java"));
        assertFalse(saved.contains("La ciudad y los perros"));

        // Editar con el mismo libro no choca con la restriccion unica
        assertEquals(200, call("PUT", path,
                "{\"client\":{\"idClient\":2},\"details\":[{\"book\":{\"idBook\":4}}]}").statusCode());
    }

    @Test
    void clientErrorsAreNotServerErrors() throws Exception {
        assertEquals(400, call("POST", "/v1/reservations", "{\"client\":{},\"details\":[{\"book\":{\"idBook\":1}}]}").statusCode());
        assertEquals(400, call("POST", "/v1/reservations", "{\"client\":{\"idClient\":1},\"details\":[{\"book\":{}}]}").statusCode());
        assertEquals(404, call("GET", "/v1/unknown", null).statusCode());
        assertEquals(400, call("GET", "/v1/books/abc", null).statusCode());
    }

    @Test
    void unavailableBookCannotBeReserved() throws Exception {
        HttpResponse<String> created = call("POST", "/v1/books",
                "{\"idCategory\":1,\"title\":\"Agotado\",\"author\":\"Autor\",\"isbn\":\"1234567890\",\"publicationYear\":2020,\"available\":false}");
        assertEquals(201, created.statusCode());
        String id = created.headers().firstValue("Location").orElseThrow().replaceAll(".*/", "");

        HttpResponse<String> r = call("POST", "/v1/reservations", "{\"client\":{\"idClient\":1},\"details\":[{\"book\":{\"idBook\":" + id + "}}]}");
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("no disponible"));
    }
}
