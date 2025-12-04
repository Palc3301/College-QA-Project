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
@DisplayName("Testes de Integração - Usuários")
class UsuariosTest extends BaseTest {

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve criar um novo usuário com sucesso")
    void deveCriarUsuarioComSucesso() {
        String email = gerarEmailUnico();

        given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("João Silva", email))
        .when()
                .post("/usuarios")
        .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("nome", equalTo("João Silva"))
                .body("email", equalTo(email));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve listar todos os usuários")
    void deveListarTodosUsuarios() {
        given()
                .contentType(getContentType())
        .when()
                .get("/usuarios")
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar usuário por ID")
    void deveBuscarUsuarioPorId() {
        String email = gerarEmailUnico();
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("Maria Santos", email))
                .post("/usuarios");

        Long usuarioId = response.jsonPath().getLong("id");

        given()
                .contentType(getContentType())
        .when()
                .get("/usuarios/{id}", usuarioId)
        .then()
                .statusCode(200)
                .body("id", equalTo(usuarioId.intValue()))
                .body("nome", equalTo("Maria Santos"));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve atualizar um usuário existente")
    void deveAtualizarUsuario() {
        String email = gerarEmailUnico();
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("Pedro Costa", email))
                .post("/usuarios");

        Long usuarioId = response.jsonPath().getLong("id");
        String novoEmail = gerarEmailUnico();

        given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("Pedro Costa Atualizado", novoEmail))
        .when()
                .put("/usuarios/{id}", usuarioId)
        .then()
                .statusCode(200)
                .body("nome", equalTo("Pedro Costa Atualizado"))
                .body("email", equalTo(novoEmail));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve deletar um usuário existente")
    void deveDeletarUsuario() {
        String email = gerarEmailUnico();
        Response response = given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("Usuario Para Deletar", email))
                .post("/usuarios");

        Long usuarioId = response.jsonPath().getLong("id");

        given()
                .contentType(getContentType())
        .when()
                .delete("/usuarios/{id}", usuarioId)
        .then()
                .statusCode(204);

        given()
                .contentType(getContentType())
        .when()
                .get("/usuarios/{id}", usuarioId)
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cenario01: Tentativa de criar usuário com email duplicado")
    void deveLancarErroAoCriarUsuarioComEmailDuplicado() {
        String email = gerarEmailUnico();

        given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("Usuario 1", email))
                .post("/usuarios");

        given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("Usuario 2", email))
        .when()
                .post("/usuarios")
        .then()
                .statusCode(409);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de buscar usuário inexistente")
    void deveLancarErroAoBuscarUsuarioInexistente() {
        given()
                .contentType(getContentType())
        .when()
                .get("/usuarios/{id}", 99999)
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de atualizar usuário inexistente")
    void deveLancarErroAoAtualizarUsuarioInexistente() {
        given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("Qualquer Nome", "qualquer@email.com"))
        .when()
                .put("/usuarios/{id}", 99999)
        .then()
                .statusCode(404);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar usuário com email inválido")
    void deveLancarErroAoCriarUsuarioComEmailInvalido() {
        given()
                .contentType(getContentType())
                .body(criarPayloadUsuario("João", "email-invalido"))
        .when()
                .post("/usuarios")
        .then()
                .statusCode(400);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar usuário com dados vazios")
    void deveLancarErroAoCriarUsuarioComDadosVazios() {
        given()
                .contentType(getContentType())
                .body("{\"nome\": \"\", \"email\": \"\"}")
        .when()
                .post("/usuarios")
        .then()
                .statusCode(400);
    }
}

