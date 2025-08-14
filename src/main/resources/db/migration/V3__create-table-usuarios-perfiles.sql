CREATE TABLE perfiles
(
    id     BIGINT       NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,

    PRIMARY KEY (id)
);

CREATE TABLE usuarios_perfiles
(
    usuario_id BIGINT NOT NULL,
    perfil_id  BIGINT NOT NULL,

    FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    FOREIGN KEY (perfil_id) REFERENCES perfiles (id)
);
