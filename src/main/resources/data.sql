INSERT INTO tb_role (id, nome) VALUES (1, 'MEDICO');
INSERT INTO tb_role (id, nome) VALUES (2, 'ENFERMEIRO');
INSERT INTO tb_role (id, nome) VALUES (3, 'PACIENTE');

INSERT INTO tb_usuario (id, nome, senha, ativo) VALUES (1, 'Dr. João Silva',  '$2a$10$iKHoQ3wqQvAfQ3h5OaI3Qu0tLgvxB6KJqmtD14yUepywyqy5dRn7e', true);
INSERT INTO tb_usuario_role (usuario_id, role_id) VALUES (1, 1);

INSERT INTO tb_usuario (id, nome, senha, ativo) VALUES (2, 'Enf. Maria Santos', '$2a$10$HYw4gnUBtposl4Cf/UcrEu0thQeKI0Q3dE81hepkzeJgmcq4sj6XS', true);
INSERT INTO tb_usuario_role (usuario_id, role_id) VALUES (2, 2);

INSERT INTO tb_usuario (id, nome,  senha, ativo) VALUES (3, 'Pac. Carlos Oliveira', '$2a$10$zoI2w9vA6RA3VQRZTC3u8u7ieoHE8G6a7rVa7LjCbhgQrdBquQR6m', true);
INSERT INTO tb_usuario_role (usuario_id, role_id) VALUES (3, 3);

INSERT INTO tb_consulta (data_hora, observacao, paciente_id, medico_id) VALUES ('2026-01-15 10:00:00', 'Consulta de rotina', 3, 1);
INSERT INTO tb_consulta (data_hora, observacao, paciente_id, medico_id) VALUES ('2027-06-15 10:00:00', 'Retorno', 3, 1);