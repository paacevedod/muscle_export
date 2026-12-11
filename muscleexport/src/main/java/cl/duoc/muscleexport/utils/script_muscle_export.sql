CREATE DATABASE muscle_export;

USE muscle_export;

CREATE TABLE muscle_export.cliente(
    codigo_cliente VARCHAR(20) PRIMARY KEY,
    nombre_empresa VARCHAR(100) NOT NULL,
    pais VARCHAR(50) NOT NULL
);

CREATE TABLE muscle_export.maquina(
    codigo VARCHAR(6) PRIMARY KEY,
    modelo VARCHAR(100) NOT NULL,
    precio_base INT NOT NULL,
    fecha_envio DATE NOT NULL,
    estado VARCHAR(20) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    codigo_cliente VARCHAR(20) NOT NULL,
    velocidad_maxima INT NULL,
    tipo_pantalla VARCHAR(20) NULL,
    peso_carga_max INT NULL,
    zona_muscular VARCHAR(20) NULL,
    FOREIGN KEY (codigo_cliente) REFERENCES cliente(codigo_cliente)
);

INSERT INTO muscle_export.cliente VALUES('CLI01', 'GymFit Peru', 'Perú');
INSERT INTO muscle_export.cliente VALUES('CLI02', 'PowerClub Argentina', 'Argentina');
INSERT INTO muscle_export.cliente VALUES('CLI03', 'IronGym Colombia', 'Colombia');

INSERT INTO muscle_export.maquina VALUES('CAR101', 'Trotadora Pro', 2500, '2026-12-20', 'Pendiente', 'CARDIO', 'CLI01', 22, 'Táctil', NULL, NULL);
INSERT INTO muscle_export.maquina VALUES('FUE205', 'Prensa Piernas', 3200, '2026-12-28', 'En Aduana', 'FUERZA', 'CLI01', NULL, NULL, 250, 'Inferior');
