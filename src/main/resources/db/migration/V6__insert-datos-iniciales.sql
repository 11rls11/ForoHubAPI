INSERT INTO usuarios (login, clave)
VALUES ('admin', '$2a$12$f7LpBNo20LaJa.c1QwR.Le2SnV9B0u6dyRcJg2qlbUE7/YxB1wOM2'),
       ('usuario1', '$2a$12$f7LpBNo20LaJa.c1QwR.Le2SnV9B0u6dyRcJg2qlbUE7/YxB1wOM2');

INSERT INTO cursos (nombre, categoria)
VALUES ('Spring Boot', 'Programación'),
       ('Java Básico', 'Programación'),
       ('MySQL', 'Base de Datos');

INSERT INTO perfiles (nombre)
VALUES ('ADMIN'),
       ('USER');

INSERT INTO usuarios_perfiles (usuario_id, perfil_id)
VALUES (1, 1),
       (2, 2);
