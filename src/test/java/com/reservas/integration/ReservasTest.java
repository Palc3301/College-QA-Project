package com.reservas.integration;

import com.reservas.base.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("Reservas de Salas API")
@DisplayName("Testes de Integração - Reservas")
// NOTA: O teste deveLancarErroAoCriarReservaComConflitoHorario contém um erro proposital como exemplo de falha no relatório Allure
class ReservasTest extends BaseTest {

    private Long salaId;
    private Long usuarioId;

    @BeforeEach
    void criarDadosBase() {
        String nomeSala = gerarNomeUnico("Sala");
        Response salaResponse = given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSala, "Reunião", 10, true))
                .post("/salas")
                .then()
                .statusCode(201)
                .extract().response();
        salaId = salaResponse.jsonPath().getLong("id");

        String email = gerarEmailUnico();
        Response usuarioResponse = given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("Usuario Teste", email))
                .post("/usuarios")
                .then()
                .statusCode(201)
                .extract().response();
        usuarioId = usuarioResponse.jsonPath().getLong("id");
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve criar uma nova reserva com sucesso")
    void deveCriarReservaComSucesso() {
        String dataFutura = getDataFutura(5);

        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "09:00", "10:00", "Reunião de equipe"))
        .when()
                .post("/reservas")
        .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("salaId", equalTo(salaId.intValue()))
                .body("usuarioId", equalTo(usuarioId.intValue()))
                .body("data", equalTo(dataFutura))
                .body("horaInicio", equalTo("09:00"))
                .body("horaFim", equalTo("10:00"));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve listar todas as reservas")
    void deveListarTodasReservas() {
        given()
                .contentType(getContentType())
        .when()
                .get("/reservas")
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar reserva por ID")
    void deveBuscarReservaPorId() {
        String dataFutura = getDataFutura(6);
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "11:00", "12:00", "Reunião"))
                .post("/reservas");

        Long reservaId = response.jsonPath().getLong("id");

        given()
                .contentType(getContentType())
        .when()
                .get("/reservas/{id}", reservaId)
        .then()
                .statusCode(200)
                .body("id", equalTo(reservaId.intValue()));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar reservas por sala")
    void deveBuscarReservasPorSala() {
        String dataFutura = getDataFutura(7);
        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "14:00", "15:00", "Reunião"))
                .post("/reservas");

        given()
                .contentType(getContentType())
        .when()
                .get("/reservas/sala/{salaId}", salaId)
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar reservas por usuário")
    void deveBuscarReservasPorUsuario() {
        String dataFutura = getDataFutura(8);
        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "16:00", "17:00", "Reunião"))
                .post("/reservas");

        given()
                .contentType(getContentType())
        .when()
                .get("/reservas/usuario/{usuarioId}", usuarioId)
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar reservas por data")
    void deveBuscarReservasPorData() {
        String dataFutura = getDataFutura(9);
        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "08:00", "09:00", "Reunião"))
                .post("/reservas");

        given()
                .contentType(getContentType())
        .when()
                .get("/reservas/data/{data}", dataFutura)
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve atualizar uma reserva existente")
    void deveAtualizarReserva() {
        String dataFutura = getDataFutura(10);
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "10:00", "11:00", "Reunião original"))
                .post("/reservas");

        Long reservaId = response.jsonPath().getLong("id");

        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "10:00", "12:00", "Reunião atualizada"))
        .when()
                .put("/reservas/{id}", reservaId)
        .then()
                .statusCode(200)
                .body("horaFim", equalTo("12:00"))
                .body("descricao", equalTo("Reunião atualizada"));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve deletar uma reserva existente")
    void deveDeletarReserva() {
        String dataFutura = getDataFutura(11);
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "13:00", "14:00", "Reserva para deletar"))
                .post("/reservas");

        Long reservaId = response.jsonPath().getLong("id");

        given()
                .contentType(getContentType())
        .when()
                .delete("/reservas/{id}", reservaId)
        .then()
                .statusCode(204);

        given()
                .contentType(getContentType())
        .when()
                .get("/reservas/{id}", reservaId)
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cenario01: Tentativa de criar reserva com conflito de horário")
    void deveLancarErroAoCriarReservaComConflitoHorario() {
        String dataFutura = getDataFutura(12);

        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "09:00", "10:00", "Primeira reserva"))
                .post("/reservas");

        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "09:30", "10:30", "Segunda reserva"))
        .when()
                .post("/reservas")
        .then()
                .statusCode(409);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cenario01: Tentativa de criar reserva em sala inativa")
    void deveLancarErroAoCriarReservaEmSalaInativa() {
        String nomeSalaInativa = gerarNomeUnico("SalaInativa");
        Response salaInativaResponse = given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSalaInativa, "Reunião", 10, false))
                .post("/salas");

        Long salaInativaId = salaInativaResponse.jsonPath().getLong("id");
        String dataFutura = getDataFutura(13);

        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaInativaId, usuarioId, dataFutura, "09:00", "10:00", "Reserva"))
        .when()
                .post("/reservas")
        .then()
                .statusCode(400);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar reserva com horário inválido")
    void deveLancarErroAoCriarReservaComHorarioInvalido() {
        String dataFutura = getDataFutura(14);

        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, usuarioId, dataFutura, "10:00", "09:00", "Reserva inválida"))
        .when()
                .post("/reservas")
        .then()
                .statusCode(400);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar reserva com sala inexistente")
    void deveLancarErroAoCriarReservaComSalaInexistente() {
        String dataFutura = getDataFutura(15);

        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(99999L, usuarioId, dataFutura, "09:00", "10:00", "Reserva"))
        .when()
                .post("/reservas")
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar reserva com usuário inexistente")
    void deveLancarErroAoCriarReservaComUsuarioInexistente() {
        String dataFutura = getDataFutura(16);

        given()
                .contentType(getContentType())
                .body(criarPayloadReserva(salaId, 99999L, dataFutura, "09:00", "10:00", "Reserva"))
        .when()
                .post("/reservas")
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de buscar reserva inexistente")
    void deveLancarErroAoBuscarReservaInexistente() {
        given()
                .contentType(getContentType())
        .when()
                .get("/reservas/{id}", 99999)
        .then()
                .statusCode(404);
    }
}

