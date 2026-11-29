-- =============================================
-- PROYECTO: LA CASA DE JOJO
-- MICROSERVICIO: MS-PEDIDO
-- MIGRACION V2: INSERCION DE DATOS INICIALES
-- =============================================

INSERT INTO pedido.cliente
    (id_cliente, nombre, telefono, es_perfil_empresa, nombre_empresa, activo)
VALUES
    (1, 'Juan Pérez', '12345678', FALSE, '', TRUE),
    (2, 'María González', '87654321', TRUE, 'Constructora Pacífico', TRUE);

INSERT INTO pedido.pedido
    (id_pedido, id_cliente, tipo_combinacion, porcion_doble_ensalada,
     hora_retiro, observaciones, precio_total, estado)
VALUES
    (1, 1, 'ESTANDAR', FALSE, '13:30', 'Sin sal en la ensalada', 6700, 'RECIBIDO');

INSERT INTO pedido.pedido_detalle
    (id_pedido_detalle, id_pedido, id_plato, nombre_plato,
     categoria_plato, precio_unitario, cantidad)
VALUES
    (1, 1, 1, 'Carne Mechada', 'PROTEINA', 4000, 1),
    (2, 1, 6, 'Arroz Primavera', 'ACOMPAÑAMIENTO', 1500, 1),
    (3, 1, 9, 'Ensalada Chilena', 'ENSALADA', 1200, 1);

-- =============================================
-- SINCRONIZACION DE IDENTIFICADORES
-- =============================================

ALTER TABLE pedido.cliente
    ALTER COLUMN id_cliente RESTART WITH 3;

ALTER TABLE pedido.pedido
    ALTER COLUMN id_pedido RESTART WITH 2;

ALTER TABLE pedido.pedido_detalle
    ALTER COLUMN id_pedido_detalle RESTART WITH 4;