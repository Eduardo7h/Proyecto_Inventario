-- Esquema de la base de datos

CREATE TABLE IF NOT EXISTS "Establecimiento" (
	"id_establecimiento"	INTEGER,
	"nombre"	TEXT NOT NULL UNIQUE,
	"direccion"	TEXT NOT NULL,
	PRIMARY KEY("id_establecimiento" AUTOINCREMENT)
);

CREATE TABLE IF NOT EXISTS "Administradores" (
	"id_administrador"	INTEGER CHECK("id_administrador" = 1),
	"usuario"	TEXT NOT NULL,
	"contrasena_hash"	TEXT NOT NULL,
        "intento_fallidos"   INTEGER NOT NULL DEFAULT 0 CHECK ('intentos_fallidos' >= 0),  
	"bloqueado_hasta"  TEXT,
	PRIMARY KEY("id_administrador")
);
CREATE TABLE IF NOT EXISTS "Materiales" (
	"id_material"	INTEGER,
	"nombre"	TEXT NOT NULL,
	"precio_compra"	INTEGER NOT NULL,
	"precio_venta"	INTEGER NOT NULL,
	"activo"	TEXT DEFAULT 'SI' CHECK("activo" IN ('SI', 'NO')),
	PRIMARY KEY("id_material" AUTOINCREMENT)
);

CREATE TABLE IF NOT EXISTS "Periodo_Semanal" (
	"id_periodo"	INTEGER,
	"fecha_inicio"	TEXT NOT NULL,
	"fecha_fin"	TEXT,
	"estado"	TEXT NOT NULL DEFAULT 'ABIERTO' CHECK("estado" IN ('ABIERTO', 'CERRADO')),
	"total_ventas" INTEGER,
	"total_compras" INTEGER,
	"material_mas_vendido" INTEGER,
	"fecha_cierre"	TEXT,
	"id_establecimiento"	INTEGER NOT NULL,
	PRIMARY KEY("id_periodo" AUTOINCREMENT),
	FOREIGN KEY("id_establecimiento") REFERENCES "Establecimiento"("id_establecimiento"),
	FOREIGN KEY ("material_mas_vendido") REFERENCES "Materiales"("id_material")
);

CREATE TABLE IF NOT EXISTS "Operaciones" (
	"id_operacion"	INTEGER,
	"numero_operacion"	INTEGER NOT NULL,
	"tipo"	TEXT NOT NULL DEFAULT 'COMPRA' CHECK("tipo" IN ('COMPRA', 'VENTA')),
	"fecha" TEXT NOT NULL,
	"nombre_cliente"	TEXT NOT NULL,
	"nombre_empleado"	TEXT NOT NULL,
	"total"	INTEGER NOT NULL,
	"estado_pago"	TEXT NOT NULL DEFAULT 'PENDIENTE' CHECK("estado_pago" IN ('PAGADO', 'PENDIENTE')),
	"fecha_pago"	TEXT,
	"responsable_pago"	TEXT,
	"id_periodo_pago"	INTEGER,
	"id_establecimiento"	INTEGER,
	"id_periodo"	INTEGER,
	UNIQUE ("id_establecimiento", "numero_operacion"),
	PRIMARY KEY("id_operacion" AUTOINCREMENT),
	FOREIGN KEY("id_establecimiento") REFERENCES "Establecimiento"("id_establecimiento"),
	FOREIGN KEY("id_periodo") REFERENCES "Periodo_Semanal"("id_periodo"),
    FOREIGN KEY("id_periodo_pago") REFERENCES "Periodo_Semanal"("id_periodo")
);

CREATE TABLE IF NOT EXISTS "Movimientos_Inventario" (
	"id_movimiento"	INTEGER,
	"cantidad"	INTEGER NOT NULL,
	"tipo_movimiento"	TEXT NOT NULL DEFAULT 'AGREGAR' CHECK("tipo_movimiento" IN ('AGREGAR', 'DESCONTAR')),
	"motivo"	TEXT,
	"fecha_movimiento"	TEXT,
	"nombre_empleado" TEXT,
	"id_administrador"	INTEGER,
	"id_establecimiento"	INTEGER,
	"id_material"	INTEGER,
	"id_operacion"	INTEGER,
	PRIMARY KEY("id_movimiento" AUTOINCREMENT),
	FOREIGN KEY("id_administrador") REFERENCES "Administradores"("id_administrador"),
	FOREIGN KEY("id_establecimiento") REFERENCES "Establecimiento"("id_establecimiento"),
	FOREIGN KEY("id_material") REFERENCES "Materiales"("id_material"),
	FOREIGN KEY("id_operacion") REFERENCES "Operaciones"("id_operacion")
);

CREATE TABLE IF NOT EXISTS "Detalle_Cierre_Semanal" (
	"existencia_inicial" INTEGER NOT NULL,
	"cantidad_comprada" INTEGER NOT NULL,
	"cantidad_vendida" INTEGER NOT NULL,
	"existencia_final" INTEGER NOT NULL,
	"id_periodo" INTEGER,
	"id_material" INTEGER,
	PRIMARY KEY("id_periodo", "id_material")
);

CREATE TABLE IF NOT EXISTS "Inventario" (
	"cantidad"	INTEGER NOT NULL,
	"unidad"	TEXT NOT NULL DEFAULT 'Kg' CHECK("unidad" IN ('Kg', 'Pz')),
	"id_establecimiento"	INTEGER,
	"id_material"	INTEGER,
	PRIMARY KEY("id_establecimiento","id_material")
);

CREATE TABLE IF NOT EXISTS "Detalle_Operacion" (
	"id_operacion"	INTEGER,
	"id_material"	INTEGER,
	"cantidad"	INTEGER NOT NULL,
	"subtotal"	INTEGER NOT NULL,
	"precio_unitario"	INTEGER NOT NULL,
	"unidad"	TEXT NOT NULL DEFAULT 'Kg' CHECK("unidad" IN ('Kg', 'Pz')),
	FOREIGN KEY("id_material") REFERENCES "Materiales"("id_material"),
	FOREIGN KEY("id_operacion") REFERENCES "Operaciones"("id_operacion")
);


