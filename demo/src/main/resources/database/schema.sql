-- Esquema de la base de datos (version inicial de prueba)

CREATE TABLE IF NOT EXISTS Establecimientos (
    id_establecimiento INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre             TEXT NOT NULL UNIQUE,
    direccion          TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS Materiales (
    id_material            INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre                 TEXT    NOT NULL UNIQUE,
    unidad                 TEXT    NOT NULL CHECK (unidad IN ('kg', 'pieza')),
    precio_compra_centavos INTEGER NOT NULL CHECK (precio_compra_centavos > 0),
    precio_venta_centavos  INTEGER NOT NULL CHECK (precio_venta_centavos > 0),
    activo                 INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1))
);
