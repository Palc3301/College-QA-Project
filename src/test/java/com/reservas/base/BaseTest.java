package com.reservas.base;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Locale;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class BaseTest {

    @LocalServerPort
    protected int port;

    protected static final Faker faker = new Faker(new Locale("pt-BR"));

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected String gerarEmailUnico() {
        return faker.internet().emailAddress();
    }

    protected String gerarNomeUnico(String prefixo) {
        return prefixo + " " + faker.name().lastName();
    }

    protected String gerarNomePessoa() {
        return faker.name().fullName();
    }

    protected String gerarNomeSala() {
        return "Sala " + faker.company().buzzword();
    }

    protected String criarPayloadSala(String nome, String tipo, int capacidade, boolean ativa) {
        return String.format("""
                {
                    "nome": "%s",
                    "tipo": "%s",
                    "capacidade": %d,
                    "ativa": %b
                }
                """, nome, tipo, capacidade, ativa);
    }

    protected String criarPayloadUsuario(String nome, String email) {
        return String.format("""
                {
                    "nome": "%s",
                    "email": "%s"
                }
                """, nome, email);
    }

    protected String criarPayloadReserva(Long salaId, Long usuarioId, String data, String horaInicio, String horaFim, String descricao) {
        return String.format("""
                {
                    "salaId": %d,
                    "usuarioId": %d,
                    "data": "%s",
                    "horaInicio": "%s",
                    "horaFim": "%s",
                    "descricao": "%s"
                }
                """, salaId, usuarioId, data, horaInicio, horaFim, descricao);
    }

    protected String getDataFutura(int dias) {
        return LocalDate.now().plusDays(dias).toString();
    }

    protected ContentType getContentType() {
        return ContentType.JSON;
    }
}

