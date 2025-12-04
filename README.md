# Sistema de Reservas de Salas - API REST

API REST para gerenciamento de reservas de salas de reunião.

## Tecnologias

- Java 17 | Spring Boot 3.2.0 | Spring Data JPA | H2 Database | Lombok | Maven

## Execução

```bash
mvn spring-boot:run
```

- **API**: http://localhost:8080
- **Swagger**: http://localhost:8080/swagger-ui.html
- **H2 Console**: http://localhost:8080/h2-console (JDBC: `jdbc:h2:mem:reservasdb`, User: `sa`)

## Endpoints

| Recurso | GET | POST | PUT | DELETE |
|---------|-----|------|-----|--------|
| `/salas` | Listar | Criar | - | - |
| `/salas/{id}` | Buscar | - | Atualizar | Deletar |
| `/salas/disponiveis` | Buscar disponíveis | - | - | - |
| `/usuarios` | Listar | Criar | - | - |
| `/usuarios/{id}` | Buscar | - | Atualizar | Deletar |
| `/reservas` | Listar | Criar | - | - |
| `/reservas/{id}` | Buscar | - | Atualizar | Deletar |

## Testes

```bash
mvn test                    # Executar testes
mvn allure:report           # Gerar relatório
```

---

# Relatório de Testes

## Resumo da Execução

| Tipo | Quantidade | Positivos | Negativos |
|------|------------|-----------|-----------|
| Salas | 10 | 6 | 4 |
| Usuários | 10 | 5 | 5 |
| Reservas | 14 | 8 | 6 |
| **Total** | **34** | **19** | **15** |

---

## Defeitos Encontrados

### DEF-001
| Campo | Valor |
|-------|-------|
| **ID** | DEF-001 |
| **Severidade** | Alta |
| **Caso de Teste** | `ReservasTest.deveBuscarReservaPorId` |
| **Descrição** | NullPointerException ao extrair ID da resposta quando a criação da reserva falha silenciosamente |
| **Passos para Reproduzir** | 1. Executar teste sem validar status 201 na criação<br>2. API retorna erro mas teste continua<br>3. `jsonPath().getLong("id")` retorna null<br>4. Exception ao fazer unboxing |
| **Status** | ✅ Corrigido |

### DEF-002
| Campo | Valor |
|-------|-------|
| **ID** | DEF-002 |
| **Severidade** | Média |
| **Caso de Teste** | `SalasTest.deveAtualizarSala` |
| **Descrição** | Mesmo problema do DEF-001 - falta validação do status na criação antes de extrair ID |
| **Passos para Reproduzir** | 1. Criar sala sem validar resposta<br>2. Extrair ID diretamente<br>3. Se criação falhar, ID será null |
| **Status** | ✅ Corrigido |

### DEF-003
| Campo | Valor |
|-------|-------|
| **ID** | DEF-003 |
| **Severidade** | Baixa |
| **Caso de Teste** | `UsuariosTest.deveBuscarUsuarioPorId` |
| **Descrição** | Padrão inconsistente - alguns testes validam 201, outros não |
| **Passos para Reproduzir** | 1. Comparar padrão de criação entre testes<br>2. Alguns usam `.then().statusCode(201)`<br>3. Outros extraem resposta diretamente |
| **Status** | ✅ Corrigido |

### DEF-004
| Campo | Valor |
|-------|-------|
| **ID** | DEF-004 |
| **Severidade** | Crítica |
| **Caso de Teste** | Configuração do Ambiente |
| **Descrição** | AspectJ Weaver incompatível com Java 17, causando `IllegalAccessException` na inicialização dos testes |
| **Passos para Reproduzir** | 1. Executar `mvn test` com AspectJ configurado<br>2. Java 17 bloqueia acesso reflexivo<br>3. Testes falham na inicialização |
| **Status** | ✅ Corrigido (removido AspectJ) |

### DEF-005
| Campo | Valor |
|-------|-------|
| **ID** | DEF-005 |
| **Severidade** | Alta |
| **Caso de Teste** | Inicialização da Aplicação |
| **Descrição** | `data.sql` usava nomes de tabelas em singular (`sala`) enquanto Hibernate criava em plural (`salas`) |
| **Passos para Reproduzir** | 1. Iniciar aplicação<br>2. Hibernate cria tabela `salas`<br>3. `data.sql` tenta inserir em `sala`<br>4. Erro: "Table SALA not found" |
| **Status** | ✅ Corrigido |

---

## Conclusão

### Avaliação Geral da Qualidade

| Aspecto | Avaliação | Observação |
|---------|-----------|------------|
| **Cobertura de Testes** | ⭐⭐⭐⭐ | 34 casos cobrindo cenários positivos e negativos |
| **Arquitetura** | ⭐⭐⭐⭐⭐ | Padrão DTO/Mapper bem implementado |
| **Validações** | ⭐⭐⭐⭐ | Bean Validation aplicado corretamente |
| **Tratamento de Erros** | ⭐⭐⭐⭐ | Exception Handler centralizado |
| **Documentação API** | ⭐⭐⭐⭐⭐ | Swagger/OpenAPI completo |

### Problemas Encontrados

1. **Configuração de Ambiente**: Incompatibilidade AspectJ com Java 17
2. **Inconsistência nos Testes**: Padrão de validação de resposta não uniforme
3. **Script SQL**: Nomenclatura de tabelas divergente do Hibernate

### Recomendações

1. ✅ Padronizar validação de status em todos os testes de criação
2. ✅ Remover dependências incompatíveis com Java 17
3. ⏳ Adicionar testes de performance/carga
4. ⏳ Implementar autenticação JWT
5. ⏳ Adicionar cache para consultas frequentes

### Próximos Passos

1. **Curto Prazo**: Aumentar cobertura com testes de edge cases
2. **Médio Prazo**: Implementar CI/CD com execução automática de testes
3. **Longo Prazo**: Migrar para banco de dados relacional em produção
