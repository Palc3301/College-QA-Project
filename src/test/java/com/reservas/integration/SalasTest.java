package com.reservas.integration;

import com.reservas.base.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("Reservas de Salas API")
@DisplayName("Testes de Integração - Salas")
class SalasTest extends BaseTest {

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve criar uma nova sala com sucesso")
    void deveCriarSalaComSucesso() {
        String nomeSala = gerarNomeUnico("Sala");

        given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSala, "Reunião", 10, true))
        .when()
                .post("/salas")
        .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("nome", equalTo(nomeSala))
                .body("tipo", equalTo("Reunião"))
                .body("capacidade", equalTo(10))
                .body("ativa", equalTo(true));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve listar todas as salas")
    void deveListarTodasSalas() {
        given()
                .contentType(getContentType())
        .when()
                .get("/salas")
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar sala por ID")
    void deveBuscarSalaPorId() {
        String nomeSala = gerarNomeUnico("Sala");
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSala, "Reunião", 10, true))
                .post("/salas")
                .then()
                .statusCode(201)
                .extract().response();

        Long salaId = response.jsonPath().getLong("id");

        given()
                .contentType(getContentType())
        .when()
                .get("/salas/{id}", salaId)
        .then()
                .statusCode(200)
                .body("id", equalTo(salaId.intValue()))
                .body("nome", equalTo(nomeSala));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve atualizar uma sala existente")
    void deveAtualizarSala() {
        String nomeSala = gerarNomeUnico("Sala");
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSala, "Reunião", 10, true))
                .post("/salas");

        Long salaId = response.jsonPath().getLong("id");
        String novoNome = gerarNomeUnico("SalaAtualizada");

        given()
                .contentType(getContentType())
                .body(criarPayloadSala(novoNome, "Conferência", 20, true))
        .when()
                .put("/salas/{id}", salaId)
        .then()
                .statusCode(200)
                .body("nome", equalTo(novoNome))
                .body("tipo", equalTo("Conferência"))
                .body("capacidade", equalTo(20));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve deletar uma sala existente")
    void deveDeletarSala() {
        String nomeSala = gerarNomeUnico("SalaParaDeletar");
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSala, "Reunião", 10, true))
                .post("/salas");

        Long salaId = response.jsonPath().getLong("id");

        given()
                .contentType(getContentType())
        .when()
                .delete("/salas/{id}", salaId)
        .then()
                .statusCode(204);

        given()
                .contentType(getContentType())
        .when()
                .get("/salas/{id}", salaId)
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve buscar salas disponíveis")
    void deveBuscarSalasDisponiveis() {
        String nomeSala = gerarNomeUnico("SalaDisponivel");
        given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSala, "Reunião", 10, true))
                .post("/salas");

        String dataFutura = LocalDate.now().plusDays(10).toString();

        given()
                .contentType(getContentType())
                .queryParam("data", dataFutura)
                .queryParam("horaInicio", "09:00")
                .queryParam("horaFim", "10:00")
        .when()
                .get("/salas/disponiveis")
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cenario01: Tentativa de criar sala com nome duplicado")
    void deveLancarErroAoCriarSalaComNomeDuplicado() {
        String nomeSala = gerarNomeUnico("SalaDuplicada");

        given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSala, "Reunião", 10, true))
                .post("/salas");

        given()
                .contentType(getContentType())
                .body(criarPayloadSala(nomeSala, "Conferência", 20, true))
        .when()
                .post("/salas")
        .then()
                .statusCode(409);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de buscar sala inexistente")
    void deveLancarErroAoBuscarSalaInexistente() {
        given()
                .contentType(getContentType())
        .when()
                .get("/salas/{id}", 99999)
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de atualizar sala inexistente")
    void deveLancarErroAoAtualizarSalaInexistente() {
        given()
                .contentType(getContentType())
                .body(criarPayloadSala("Sala Qualquer", "Reunião", 10, true))
        .when()
                .put("/salas/{id}", 99999)
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar sala com dados inválidos")
    void deveLancarErroAoCriarSalaComDadosInvalidos() {
        given()
                .contentType(getContentType())
                .body("{\"nome\": \"\", \"tipo\": \"\", \"capacidade\": 0}")
        .when()
                .post("/salas")
        .then()
                .statusCode(400);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de buscar salas disponíveis com horário inválido")
    void deveLancarErroAoBuscarSalasDisponiveisComHorarioInvalido() {
        String dataFutura = LocalDate.now().plusDays(1).toString();

        given()
                .contentType(getContentType())
                .queryParam("data", dataFutura)
                .queryParam("horaInicio", "10:00")
                .queryParam("horaFim", "09:00")
        .when()
                .get("/salas/disponiveis")
        .then()
                .statusCode(400);
    }
}

