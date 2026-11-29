-- =============================================
-- PROYECTO: LA CASA DE JOJO
-- MICROSERVICIO: MS-PEDIDO
-- MIGRACION V2: INSERCION DE DATOS INICIALES
-- =============================================

INSERT INTO pedido.cliente
    (id_cliente, nombre, telefono, activo)
VALUES
    (1, 'Juan Pérez', '+56900000001', TRUE),
    (2, 'María González', '+56900000002', TRUE),
    (3, 'Pedro Martínez', '+56900000003', TRUE),
    (4, 'Camila Rojas', '+56900000004', TRUE),
    (5, 'Diego Soto', '+56900000005', FALSE);

-- =============================================
-- SINCRONIZACION DE IDENTIFICADORES
-- =============================================

ALTER TABLE pedido.cliente
    ALTER COLUMN id_cliente RESTART WITH 6;