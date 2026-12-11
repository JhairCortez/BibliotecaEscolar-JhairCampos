-- =============================================================================
-- Sistema de Gestión de Biblioteca Escolar
-- Autor: Jhair
-- Materia: Programación II — Universidad Católica Boliviana "San Pablo" (Gestión 2026)
-- Motor: MySQL / MariaDB (XAMPP) - InnoDB - UTF8MB4
-- =============================================================================

DROP DATABASE IF EXISTS db_biblioteca_escolar;
CREATE DATABASE db_biblioteca_escolar
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE db_biblioteca_escolar;

-- -----------------------------------------------------------------------------
-- 1. Tabla: libros
-- -----------------------------------------------------------------------------
CREATE TABLE libros (
    id_libro INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    autor VARCHAR(150) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    stock_disponible INT NOT NULL DEFAULT 1,
    CONSTRAINT uq_libros_isbn UNIQUE (isbn),
    CONSTRAINT chk_libros_stock CHECK (stock_disponible >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 2. Tabla: socios (Herencia de tabla única: Estudiante / Docente)
-- -----------------------------------------------------------------------------
CREATE TABLE socios (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    ci VARCHAR(25) NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    estado_activo TINYINT(1) NOT NULL DEFAULT 1,
    tipo_socio ENUM('ESTUDIANTE', 'DOCENTE') NOT NULL,
    rude VARCHAR(30) NULL,
    curso VARCHAR(50) NULL,
    paralelo VARCHAR(15) NULL,
    item VARCHAR(30) NULL,
    especialidad VARCHAR(100) NULL,
    CONSTRAINT uq_socios_ci UNIQUE (ci),
    CONSTRAINT uq_socios_rude UNIQUE (rude),
    CONSTRAINT uq_socios_item UNIQUE (item),
    CONSTRAINT chk_socios_tipo_campos CHECK (
        (tipo_socio = 'ESTUDIANTE' AND rude IS NOT NULL AND item IS NULL)
        OR
        (tipo_socio = 'DOCENTE' AND item IS NOT NULL AND rude IS NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 3. Tabla: prestamos
-- -----------------------------------------------------------------------------
CREATE TABLE prestamos (
    id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
    id_socio INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion_prevista DATE NOT NULL,
    estado ENUM('ACTIVO', 'DEVUELTO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_prestamos_socio FOREIGN KEY (id_socio)
        REFERENCES socios (id_socio)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_prestamos_fechas CHECK (fecha_devolucion_prevista >= fecha_prestamo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 4. Tabla: detalle_prestamo
-- -----------------------------------------------------------------------------
CREATE TABLE detalle_prestamo (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo INT NOT NULL,
    id_libro INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_detalle_prestamo FOREIGN KEY (id_prestamo)
        REFERENCES prestamos (id_prestamo)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_detalle_libro FOREIGN KEY (id_libro)
        REFERENCES libros (id_libro)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT uq_detalle_prestamo_libro UNIQUE (id_prestamo, id_libro),
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 5. Tabla: devoluciones
-- -----------------------------------------------------------------------------
CREATE TABLE devoluciones (
    id_devolucion INT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo INT NOT NULL,
    fecha_entrega_real DATE NOT NULL,
    observaciones VARCHAR(255) NULL,
    CONSTRAINT uq_devoluciones_prestamo UNIQUE (id_prestamo),
    CONSTRAINT fk_devoluciones_prestamo FOREIGN KEY (id_prestamo)
        REFERENCES prestamos (id_prestamo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 6. Tabla: multas
-- -----------------------------------------------------------------------------
CREATE TABLE multas (
    id_multa INT AUTO_INCREMENT PRIMARY KEY,
    id_devolucion INT NOT NULL,
    dias_retraso INT NOT NULL DEFAULT 0,
    tipo_calculo ENUM('ESTANDAR', 'EXONERADA') NOT NULL DEFAULT 'ESTANDAR',
    tarifa_diaria DECIMAL(10,2) NOT NULL DEFAULT 2.50,
    motivo_exoneracion VARCHAR(255) NULL,
    monto_total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    pagada TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT uq_multas_devolucion UNIQUE (id_devolucion),
    CONSTRAINT fk_multas_devolucion FOREIGN KEY (id_devolucion)
        REFERENCES devoluciones (id_devolucion)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_multas_dias CHECK (dias_retraso >= 0),
    CONSTRAINT chk_multas_tarifa CHECK (tarifa_diaria >= 0),
    CONSTRAINT chk_multas_monto CHECK (monto_total >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- DATOS INICIALES REALISTAS
-- =============================================================================

-- 12 Libros con ISBN-13 reales de exactamente 13 dígitos
INSERT INTO libros (isbn, titulo, autor, categoria, stock_disponible) VALUES
('9780134685991', 'Effective Java - 3ra Edición', 'Joshua Bloch', 'Informática', 4),
('9788420412146', 'Cien años de soledad', 'Gabriel García Márquez', 'Literatura', 5),
('9788437604947', 'Don Quijote de la Mancha', 'Miguel de Cervantes', 'Literatura', 3),
('9786073251075', 'Física Universitaria Vol. 1', 'Hugh D. Young', 'Ciencias Exactas', 4),
('9786071512925', 'Álgebra de Baldor - Edición 4', 'Aurelio Baldor', 'Matemáticas', 6),
('9788497592208', 'La casa de los espíritus', 'Isabel Allende', 'Literatura', 3),
('9788478884452', 'El Principito', 'Antoine de Saint-Exupéry', 'Literatura Juvenil', 7),
('9789995412012', 'Raza de Bronce', 'Alcides Arguedas', 'Literatura Boliviana', 4),
('9789990589320', 'Juan de la Rosa', 'Nataniel Aguirre', 'Literatura Boliviana', 5),
('9780596009205', 'Head First Java - 2da Edición', 'Kathy Sierra', 'Informática', 3),
('9788466329088', 'Breve historia del tiempo', 'Stephen Hawking', 'Divulgación Científica', 4),
('9788498387087', 'Biología Celular y Molecular', 'Gerald Karp', 'Biología', 3);

-- 4 Estudiantes y 2 Docentes
INSERT INTO socios (ci, nombre_completo, telefono, estado_activo, tipo_socio, rude, curso, paralelo, item, especialidad) VALUES
('8345120', 'Mateo Sebastián Quispe Mamani', '71234501', 1, 'ESTUDIANTE', '809801232026001', '6to Secundaria', 'A', NULL, NULL),
('9124567', 'Valentina Sofía Peñaranda Rojas', '72345602', 1, 'ESTUDIANTE', '809801232026002', '5to Secundaria', 'B', NULL, NULL),
('7654321', 'Diego Andrés Torrico Núñez', '73456703', 1, 'ESTUDIANTE', '809801232026003', '4to Secundaria', 'A', NULL, NULL),
('8901234', 'Camila Belén Chávez Flores', '74567804', 1, 'ESTUDIANTE', '809801232026004', '6to Secundaria', 'C', NULL, NULL),
('4567890', 'Lic. Roberto Carlos Mendoza Aguilar', '76543210', 1, 'DOCENTE', NULL, NULL, NULL, 'DOC-2026-001', 'Matemáticas y Física'),
('5123456', 'Mgr. Patricia Elena Villarroel Céspedes', '77654321', 1, 'DOCENTE', NULL, NULL, NULL, 'DOC-2026-002', 'Lenguaje y Literatura');

-- 5 Préstamos de ejemplo:
-- 1) Activo vigente (Mateo)
-- 2) Activo vencido (Valentina)
-- 3) Devuelto con multa pendiente (Diego)
-- 4) Devuelto a tiempo sin multa (Lic. Roberto)
-- 5) Devuelto con multa exonerada (Mgr. Patricia)
INSERT INTO prestamos (id_socio, fecha_prestamo, fecha_devolucion_prevista, estado) VALUES
(1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'ACTIVO'),
(2, DATE_SUB(CURDATE(), INTERVAL 12 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'ACTIVO'),
(3, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 13 DAY), 'DEVUELTO'),
(5, DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY), 'DEVUELTO'),
(6, DATE_SUB(CURDATE(), INTERVAL 14 DAY), DATE_SUB(CURDATE(), INTERVAL 7 DAY), 'DEVUELTO');

-- Detalles de préstamos
INSERT INTO detalle_prestamo (id_prestamo, id_libro, cantidad) VALUES
(1, 1, 1),
(1, 5, 1),
(2, 2, 1),
(3, 8, 1),
(3, 7, 1),
(4, 4, 2),
(4, 1, 1),
(5, 2, 1),
(5, 9, 1);

-- Devoluciones registradas para los préstamos 3, 4 y 5
INSERT INTO devoluciones (id_prestamo, fecha_entrega_real, observaciones) VALUES
(3, DATE_SUB(CURDATE(), INTERVAL 8 DAY), 'Ejemplares entregados con 5 días de retraso en buen estado.'),
(4, DATE_SUB(CURDATE(), INTERVAL 9 DAY), 'Devolución puntual, libros verificados sin observaciones.'),
(5, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'Entrega con 3 días de retraso; exonerada por licencia institucional.');

-- Multas registradas:
-- Devolución 1 (Préstamo 3): 5 días de retraso * Bs 2.50 = Bs 12.50 (PENDIENTE)
-- Devolución 3 (Préstamo 5): 3 días de retraso -> EXONERADA Bs 0.00 (PAGADA/EXONERADA)
INSERT INTO multas (id_devolucion, dias_retraso, tipo_calculo, tarifa_diaria, motivo_exoneracion, monto_total, pagada) VALUES
(1, 5, 'ESTANDAR', 2.50, NULL, 12.50, 0),
(3, 3, 'EXONERADA', 0.00, 'Licencia institucional respaldada por Dirección Académica', 0.00, 1);
