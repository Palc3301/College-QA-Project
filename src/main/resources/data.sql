INSERT INTO salas (nome, tipo, capacidade, ativa) VALUES ('Sala Alpha', 'Reunião', 10, true);
INSERT INTO salas (nome, tipo, capacidade, ativa) VALUES ('Sala Beta', 'Treinamento', 20, true);
INSERT INTO salas (nome, tipo, capacidade, ativa) VALUES ('Sala Gamma', 'Conferência', 50, true);
INSERT INTO salas (nome, tipo, capacidade, ativa) VALUES ('Sala Delta', 'Entrevista', 4, true);
INSERT INTO salas (nome, tipo, capacidade, ativa) VALUES ('Sala Inativa', 'Reunião', 8, false);

INSERT INTO usuarios (nome, email) VALUES ('João Silva', 'joao.silva@email.com');
INSERT INTO usuarios (nome, email) VALUES ('Maria Santos', 'maria.santos@email.com');
INSERT INTO usuarios (nome, email) VALUES ('Pedro Costa', 'pedro.costa@email.com');
INSERT INTO usuarios (nome, email) VALUES ('Ana Oliveira', 'ana.oliveira@email.com');

INSERT INTO reservas (sala_id, usuario_id, data, hora_inicio, hora_fim, descricao) VALUES (1, 1, CURRENT_DATE + INTERVAL '1' DAY, '09:00:00', '10:00:00', 'Reunião de equipe');
INSERT INTO reservas (sala_id, usuario_id, data, hora_inicio, hora_fim, descricao) VALUES (2, 2, CURRENT_DATE + INTERVAL '1' DAY, '10:30:00', '12:00:00', 'Treinamento de vendas');
INSERT INTO reservas (sala_id, usuario_id, data, hora_inicio, hora_fim, descricao) VALUES (3, 3, CURRENT_DATE + INTERVAL '2' DAY, '14:00:00', '16:00:00', 'Conferência anual');
INSERT INTO reservas (sala_id, usuario_id, data, hora_inicio, hora_fim, descricao) VALUES (1, 4, CURRENT_DATE + INTERVAL '2' DAY, '10:00:00', '11:00:00', 'Entrevista de RH');
INSERT INTO reservas (sala_id, usuario_id, data, hora_inicio, hora_fim, descricao) VALUES (4, 1, CURRENT_DATE + INTERVAL '3' DAY, '08:00:00', '09:00:00', 'Reunião rápida');

