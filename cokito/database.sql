-- =====================================================
-- Script de creación de base de datos para Academia COKITO+
-- Adaptado para Oracle Database
-- =====================================================

-- Eliminar tablas si existen (en orden inverso de dependencias)
BEGIN
   FOR cur_rec IN (SELECT object_name, object_type FROM user_objects WHERE object_type IN ('TABLE','SEQUENCE','TRIGGER')) LOOP
      BEGIN
         IF cur_rec.object_type = 'TABLE' THEN
            EXECUTE IMMEDIATE 'DROP TABLE ' || cur_rec.object_name || ' CASCADE CONSTRAINTS';
         ELSIF cur_rec.object_type = 'SEQUENCE' THEN
            EXECUTE IMMEDIATE 'DROP SEQUENCE ' || cur_rec.object_name;
         ELSIF cur_rec.object_type = 'TRIGGER' THEN
            EXECUTE IMMEDIATE 'DROP TRIGGER ' || cur_rec.object_name;
         END IF;
      EXCEPTION
         WHEN OTHERS THEN NULL;
      END;
   END LOOP;
END;
/

-- =====================================================
-- TABLA: ACADEMIA
-- =====================================================
CREATE TABLE academia (
    id NUMBER(19) PRIMARY KEY,
    nombre VARCHAR2(255) NOT NULL,
    direccion VARCHAR2(255) NOT NULL,
    telefono VARCHAR2(255) NOT NULL,
    director VARCHAR2(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- TABLA: USUARIO (Sistema de roles)
-- =====================================================
CREATE TABLE usuario (
    id NUMBER(19) PRIMARY KEY,
    usuario VARCHAR2(255) NOT NULL,
    email VARCHAR2(255) NOT NULL UNIQUE,
    password VARCHAR2(255) NOT NULL,
    rol VARCHAR2(50) NOT NULL CHECK (rol IN ('admin', 'docente', 'estudiante')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- TABLA: CICLO (RF01: 8 ciclos disponibles)
-- =====================================================
CREATE TABLE ciclo (
    id NUMBER(19) PRIMARY KEY,
    nombre_area VARCHAR2(255) NOT NULL,
    descripcion CLOB,
    nivel_complejidad VARCHAR2(50) NOT NULL,
    fecha_inicio DATE,
    fecha_fin DATE,
    estado VARCHAR2(50) DEFAULT 'activo' NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- TABLA: ESTUDIANTE
-- =====================================================
CREATE TABLE estudiante (
    id NUMBER(19) PRIMARY KEY,
    nombre VARCHAR2(255) NOT NULL,
    fecha_nacimiento DATE,
    dni VARCHAR2(20),
    apellido VARCHAR2(255),
    correo VARCHAR2(255),
    estado_matricula VARCHAR2(50) DEFAULT 'inactivo',
    telefono VARCHAR2(20),
    id_contra VARCHAR2(255),
    fecha_registro DATE,
    academia_id NUMBER(19),
    usuario_id NUMBER(19),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_estudiante_academia FOREIGN KEY (academia_id) REFERENCES academia(id),
    CONSTRAINT fk_estudiante_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

-- =====================================================
-- TABLA: TRABAJADOR (Administradores y Docentes)
-- =====================================================
CREATE TABLE trabajador (
    id NUMBER(19) PRIMARY KEY,
    nombre VARCHAR2(255) NOT NULL,
    correo VARCHAR2(255) NOT NULL,
    telefono VARCHAR2(20) NOT NULL,
    estado VARCHAR2(50) NOT NULL,
    usuario_id NUMBER(19) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trabajador_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

-- =====================================================
-- TABLA: CURSO (RF03: Agrupados por áreas académicas)
-- =====================================================
CREATE TABLE curso (
    id NUMBER(19) PRIMARY KEY,
    descripcion CLOB NOT NULL,
    nivel VARCHAR2(50) NOT NULL,
    nombre VARCHAR2(255) NOT NULL,
    costo VARCHAR2(50) NOT NULL,
    duracion VARCHAR2(50) NOT NULL,
    modalidad VARCHAR2(50) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    estado VARCHAR2(50) DEFAULT 'activo' CHECK (estado IN ('activo', 'inactivo', 'completado')),
    ciclo_id NUMBER(19) NOT NULL,
    docente_id NUMBER(19),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_curso_ciclo FOREIGN KEY (ciclo_id) REFERENCES ciclo(id),
    CONSTRAINT fk_curso_docente FOREIGN KEY (docente_id) REFERENCES trabajador(id)
);

-- =====================================================
-- TABLA: MATRICULA
-- =====================================================
CREATE TABLE matricula (
    id NUMBER(19) PRIMARY KEY,
    fecha DATE NOT NULL,
    monto NUMBER(10,2) NOT NULL,
    metodo_pago VARCHAR2(50) NOT NULL,
    estado_pago VARCHAR2(50) NOT NULL,
    nombre_pago VARCHAR2(255) NOT NULL,
    trabajador_id NUMBER(19) NOT NULL,
    ciclo_id NUMBER(19) NOT NULL,
    estudiante_id NUMBER(19) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_matricula_trabajador FOREIGN KEY (trabajador_id) REFERENCES trabajador(id),
    CONSTRAINT fk_matricula_ciclo FOREIGN KEY (ciclo_id) REFERENCES ciclo(id),
    CONSTRAINT fk_matricula_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiante(id)
);

-- =====================================================
-- TABLA: CURSO_ESTUDIANTE (RF04: Acceso solo si está matriculado)
-- =====================================================
CREATE TABLE curso_estudiante (
    id NUMBER(19) PRIMARY KEY,
    estudiante_id NUMBER(19) NOT NULL,
    curso_id NUMBER(19) NOT NULL,
    progreso NUMBER(5,2) DEFAULT 0,
    calificacion_final NUMBER(4,2),
    estado VARCHAR2(50) NOT NULL,
    matricula_id NUMBER(19) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_curso_estudiante_est FOREIGN KEY (estudiante_id) REFERENCES estudiante(id),
    CONSTRAINT fk_curso_estudiante_cur FOREIGN KEY (curso_id) REFERENCES curso(id),
    CONSTRAINT fk_curso_estudiante_mat FOREIGN KEY (matricula_id) REFERENCES matricula(id)
);

-- =====================================================
-- TABLA: MATERIAL (RF05: Administración de contenidos)
-- =====================================================
CREATE TABLE material (
    id NUMBER(19) PRIMARY KEY,
    curso_id NUMBER(19) NOT NULL,
    nombre_material VARCHAR2(255) NOT NULL,
    tipo VARCHAR2(50) DEFAULT 'documento' CHECK (tipo IN ('documento', 'video', 'imagen', 'archivo')),
    descripcion CLOB,
    path_material VARCHAR2(500) NOT NULL,
    orden VARCHAR2(10) NOT NULL,
    es_publico NUMBER(1) DEFAULT 1 CHECK (es_publico IN (0, 1)),
    subido_por NUMBER(19),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_material_curso FOREIGN KEY (curso_id) REFERENCES curso(id) ON DELETE CASCADE,
    CONSTRAINT fk_material_subido_por FOREIGN KEY (subido_por) REFERENCES trabajador(id)
);

-- =====================================================
-- TABLA: EVALUACION (RF05: Administración de evaluaciones)
-- =====================================================
CREATE TABLE evaluacion (
    id NUMBER(19) PRIMARY KEY,
    curso_id NUMBER(19) NOT NULL,
    nombre VARCHAR2(255) NOT NULL,
    descripcion CLOB,
    tipo VARCHAR2(50) NOT NULL CHECK (tipo IN ('examen', 'tarea', 'proyecto', 'quiz')),
    fecha_inicio DATE,
    fecha_fin DATE,
    puntaje_maximo NUMBER(5,2) DEFAULT 20,
    creado_por NUMBER(19) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_evaluacion_curso FOREIGN KEY (curso_id) REFERENCES curso(id) ON DELETE CASCADE,
    CONSTRAINT fk_evaluacion_creado_por FOREIGN KEY (creado_por) REFERENCES trabajador(id)
);

-- =====================================================
-- TABLA: RECURSO (RF05: Recursos adicionales)
-- =====================================================
CREATE TABLE recurso (
    id NUMBER(19) PRIMARY KEY,
    curso_id NUMBER(19) NOT NULL,
    nombre VARCHAR2(255) NOT NULL,
    tipo VARCHAR2(50) NOT NULL,
    url VARCHAR2(500),
    descripcion CLOB,
    subido_por NUMBER(19),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recurso_curso FOREIGN KEY (curso_id) REFERENCES curso(id) ON DELETE CASCADE,
    CONSTRAINT fk_recurso_subido_por FOREIGN KEY (subido_por) REFERENCES trabajador(id)
);

-- =====================================================
-- TABLA: AREA_ACADEMICA (RF03: Agrupar cursos por áreas)
-- =====================================================
CREATE TABLE area_academica (
    id NUMBER(19) PRIMARY KEY,
    nombre VARCHAR2(255) NOT NULL,
    descripcion CLOB,
    ciclo_id NUMBER(19) NOT NULL,
    orden NUMBER(3) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_area_ciclo FOREIGN KEY (ciclo_id) REFERENCES ciclo(id) ON DELETE CASCADE
);

-- Agregar columna area_academica_id a curso
ALTER TABLE curso ADD area_academica_id NUMBER(19);
ALTER TABLE curso ADD CONSTRAINT fk_curso_area FOREIGN KEY (area_academica_id) REFERENCES area_academica(id);

-- =====================================================
-- TABLA: ACCESO_CICLO_ESTUDIANTE (RF02: Control de acceso por rol)
-- =====================================================
CREATE TABLE acceso_ciclo_estudiante (
    id NUMBER(19) PRIMARY KEY,
    estudiante_id NUMBER(19) NOT NULL,
    ciclo_id NUMBER(19) NOT NULL,
    acceso_habilitado NUMBER(1) DEFAULT 1 CHECK (acceso_habilitado IN (0, 1)),
    habilitado_por NUMBER(19) NOT NULL,
    fecha_habilitacion DATE DEFAULT SYSDATE,
    motivo VARCHAR2(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_acceso_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiante(id) ON DELETE CASCADE,
    CONSTRAINT fk_acceso_ciclo FOREIGN KEY (ciclo_id) REFERENCES ciclo(id) ON DELETE CASCADE,
    CONSTRAINT fk_acceso_habilitado_por FOREIGN KEY (habilitado_por) REFERENCES trabajador(id),
    CONSTRAINT uk_acceso_est_ciclo UNIQUE (estudiante_id, ciclo_id)
);

-- =====================================================
-- TABLA: NOTIFICACION (RF06: Notificaciones internas)
-- =====================================================
CREATE TABLE notificacion (
    id NUMBER(19) PRIMARY KEY,
    titulo VARCHAR2(255) NOT NULL,
    mensaje CLOB NOT NULL,
    tipo VARCHAR2(50) NOT NULL CHECK (tipo IN ('novedad', 'examen', 'recurso', 'general')),
    fecha_examen DATE,
    curso_id NUMBER(19),
    ciclo_id NUMBER(19),
    enviado_por NUMBER(19) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_curso FOREIGN KEY (curso_id) REFERENCES curso(id) ON DELETE SET NULL,
    CONSTRAINT fk_notif_ciclo FOREIGN KEY (ciclo_id) REFERENCES ciclo(id) ON DELETE SET NULL,
    CONSTRAINT fk_notif_enviado_por FOREIGN KEY (enviado_por) REFERENCES trabajador(id)
);

-- =====================================================
-- TABLA: NOTIFICACION_ESTUDIANTE (RF06: Envío a estudiantes)
-- =====================================================
CREATE TABLE notificacion_estudiante (
    id NUMBER(19) PRIMARY KEY,
    notificacion_id NUMBER(19) NOT NULL,
    estudiante_id NUMBER(19) NOT NULL,
    leida NUMBER(1) DEFAULT 0 CHECK (leida IN (0, 1)),
    fecha_lectura TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_est_notif FOREIGN KEY (notificacion_id) REFERENCES notificacion(id) ON DELETE CASCADE,
    CONSTRAINT fk_notif_est_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiante(id) ON DELETE CASCADE,
    CONSTRAINT uk_notif_est UNIQUE (notificacion_id, estudiante_id)
);

-- =====================================================
-- TABLA: SESIONES
-- =====================================================
CREATE TABLE sesiones (
    id NUMBER(19) PRIMARY KEY,
    nombre VARCHAR2(255) NOT NULL,
    descripcion CLOB,
    fecha_programada DATE NOT NULL,
    hora_inicio TIMESTAMP,
    hora_fin TIMESTAMP,
    orden NUMBER(3) DEFAULT 1,
    estado VARCHAR2(50) DEFAULT 'pendiente' CHECK (estado IN ('pendiente', 'en_progreso', 'completada')),
    contenido CLOB,
    curso_id NUMBER(19) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sesiones_curso FOREIGN KEY (curso_id) REFERENCES curso(id) ON DELETE CASCADE
);

-- =====================================================
-- TABLA: PROGRESO_SESIONES
-- =====================================================
CREATE TABLE progreso_sesiones (
    id NUMBER(19) PRIMARY KEY,
    estudiante_id NUMBER(19) NOT NULL,
    sesion_id NUMBER(19) NOT NULL,
    completada NUMBER(1) DEFAULT 0 CHECK (completada IN (0, 1)),
    fecha_completada TIMESTAMP,
    notas CLOB,
    calificacion NUMBER(4,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prog_ses_est FOREIGN KEY (estudiante_id) REFERENCES estudiante(id) ON DELETE CASCADE,
    CONSTRAINT fk_prog_ses_ses FOREIGN KEY (sesion_id) REFERENCES sesiones(id) ON DELETE CASCADE,
    CONSTRAINT uk_prog_ses UNIQUE (estudiante_id, sesion_id)
);

-- =====================================================
-- TABLA: VIDEOS
-- =====================================================
CREATE TABLE videos (
    id NUMBER(19) PRIMARY KEY,
    titulo VARCHAR2(255) NOT NULL,
    descripcion CLOB,
    url_youtube VARCHAR2(500) NOT NULL,
    video_id_youtube VARCHAR2(100) NOT NULL,
    duracion VARCHAR2(50),
    orden NUMBER(3) DEFAULT 1,
    estado VARCHAR2(50) DEFAULT 'activo' CHECK (estado IN ('activo', 'inactivo')),
    curso_id NUMBER(19) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_videos_curso FOREIGN KEY (curso_id) REFERENCES curso(id)
);

-- =====================================================
-- SECUENCIAS PARA AUTO_INCREMENT
-- =====================================================
CREATE SEQUENCE seq_academia START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_usuario START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_ciclo START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_estudiante START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_trabajador START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_curso START WITH 86 INCREMENT BY 1;
CREATE SEQUENCE seq_matricula START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_curso_estudiante START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_material START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_evaluacion START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_recurso START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_area_academica START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_acceso_ciclo_estudiante START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_notificacion START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_notificacion_estudiante START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_sesiones START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_progreso_sesiones START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_videos START WITH 1 INCREMENT BY 1;

-- =====================================================
-- TRIGGERS PARA AUTO_INCREMENT
-- =====================================================
CREATE OR REPLACE TRIGGER trg_academia_id
    BEFORE INSERT ON academia
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_academia.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_usuario_id
    BEFORE INSERT ON usuario
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_usuario.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_ciclo_id
    BEFORE INSERT ON ciclo
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_ciclo.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_estudiante_id
    BEFORE INSERT ON estudiante
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_estudiante.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_trabajador_id
    BEFORE INSERT ON trabajador
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_trabajador.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_curso_id
    BEFORE INSERT ON curso
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_curso.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_matricula_id
    BEFORE INSERT ON matricula
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_matricula.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_curso_estudiante_id
    BEFORE INSERT ON curso_estudiante
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_curso_estudiante.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_material_id
    BEFORE INSERT ON material
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_material.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_evaluacion_id
    BEFORE INSERT ON evaluacion
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_evaluacion.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_recurso_id
    BEFORE INSERT ON recurso
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_recurso.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_area_academica_id
    BEFORE INSERT ON area_academica
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_area_academica.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_acceso_ciclo_estudiante_id
    BEFORE INSERT ON acceso_ciclo_estudiante
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_acceso_ciclo_estudiante.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_notificacion_id
    BEFORE INSERT ON notificacion
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_notificacion.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_notificacion_estudiante_id
    BEFORE INSERT ON notificacion_estudiante
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_notificacion_estudiante.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_sesiones_id
    BEFORE INSERT ON sesiones
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_sesiones.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_progreso_sesiones_id
    BEFORE INSERT ON progreso_sesiones
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_progreso_sesiones.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_videos_id
    BEFORE INSERT ON videos
    FOR EACH ROW
BEGIN
    IF :NEW.id IS NULL THEN
        :NEW.id := seq_videos.NEXTVAL;
    END IF;
END;
/

-- =====================================================
-- DATOS INICIALES
-- =====================================================

-- Insertar Academia
INSERT INTO academia (id, nombre, direccion, telefono, director) VALUES
(1, 'COKITO+ Academia', 'Av. Tecnología 123, Lima, Perú', '+51 999 888 777', 'Dr. Carlos Mendoza');

-- Insertar Usuarios
INSERT INTO usuario (id, usuario, email, password, rol) VALUES
(1, 'admin@cokito.com', 'admin@cokito.com', '$2y$12$lbNJI0/Jr/XFy7FUoTY/z.4WXJGoWqhFFaKxo1SwNUu9qS8q6V.h2', 'admin');

-- Insertar Trabajador Administrador
INSERT INTO trabajador (id, nombre, correo, telefono, estado, usuario_id) VALUES
(1, 'Administrador Sistema', 'admin@cokito.com', '999999999', 'activo', 1);

-- Insertar 8 Ciclos (RF01)
INSERT ALL
    INTO ciclo (id, nombre_area, descripcion, nivel_complejidad, fecha_inicio, fecha_fin, estado) VALUES (1, 'CICLO PRIMARIA (Matematica)', 'Matemática básica para estudiantes de primaria', 'Básico', DATE '2025-03-01', DATE '2025-12-31', 'activo')
    INTO ciclo (id, nombre_area, descripcion, nivel_complejidad, fecha_inicio, fecha_fin, estado) VALUES (2, 'CICLO FISICA-QUIMICA (Cero)', 'Preparación básica en Física y Química', 'Básico', DATE '2025-03-01', DATE '2025-12-31', 'activo')
    INTO ciclo (id, nombre_area, descripcion, nivel_complejidad, fecha_inicio, fecha_fin, estado) VALUES (3, 'CICLO MATEMATICA (Cero)', 'Matemática básica preparatoria', 'Básico', DATE '2025-03-01', DATE '2025-12-31', 'activo')
    INTO ciclo (id, nombre_area, descripcion, nivel_complejidad, fecha_inicio, fecha_fin, estado) VALUES (4, 'CICLO SOCIALES (Formativo)', 'Formación en Ciencias Sociales', 'Intermedio', DATE '2025-03-01', DATE '2025-12-31', 'activo')
    INTO ciclo (id, nombre_area, descripcion, nivel_complejidad, fecha_inicio, fecha_fin, estado) VALUES (5, 'CICLO INGENIERIAS (Formativo)', 'Formación preparatoria para Ingenierías', 'Intermedio', DATE '2025-03-01', DATE '2025-12-31', 'activo')
    INTO ciclo (id, nombre_area, descripcion, nivel_complejidad, fecha_inicio, fecha_fin, estado) VALUES (6, 'CICLO BIOMEDICAS (Formativo)', 'Formación en Ciencias Biomédicas', 'Intermedio', DATE '2025-03-01', DATE '2025-12-31', 'activo')
    INTO ciclo (id, nombre_area, descripcion, nivel_complejidad, fecha_inicio, fecha_fin, estado) VALUES (7, 'CICLO RM-RV (Formativo)', 'Formación en Razonamiento Matemático y Verbal', 'Intermedio', DATE '2025-03-01', DATE '2025-12-31', 'activo')
    INTO ciclo (id, nombre_area, descripcion, nivel_complejidad, fecha_inicio, fecha_fin, estado) VALUES (8, 'CICLO CEPREUNA (Fijas)', 'Preparación para el examen de admisión CEPREUNA', 'Avanzado', DATE '2025-03-01', DATE '2025-12-31', 'activo')
SELECT * FROM DUAL;

-- =====================================================
-- INSERTAR CURSOS Y ASIGNAR A CICLOS
-- =====================================================

-- CICLO PRIMARIA (Matematica): Cursos de matemática básica
-- (Aritmética, Álgebra, Geometría I, Geometría II, Trigonometría)
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(1, 'Aritmética', 'Curso de aritmética básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 1);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(2, 'Álgebra', 'Curso de álgebra básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 1);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(3, 'Geometría I', 'Curso de geometría plana', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 1);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(4, 'Geometría II', 'Curso de geometría del espacio', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 1);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(5, 'Trigonometría', 'Curso de trigonometría', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 1);

-- CICLO FISICA-QUIMICA (Cero): Física I, Física II, Química I, Química II, Química III
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(6, 'Física I', 'Curso de física básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 2);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(7, 'Física II', 'Curso de física avanzada', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 2);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(8, 'Química I', 'Curso de química básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 2);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(9, 'Química II', 'Curso de química orgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 2);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(10, 'Química III', 'Curso de química inorgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 2);

-- CICLO MATEMATICA (Cero): Aritmética, Álgebra, Geometría I, Geometría II, Trigonometría
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(11, 'Aritmética', 'Curso de aritmética básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 3);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(12, 'Álgebra', 'Curso de álgebra básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 3);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(13, 'Geometría I', 'Curso de geometría plana', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 3);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(14, 'Geometría II', 'Curso de geometría del espacio', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 3);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(15, 'Trigonometría', 'Curso de trigonometría', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 3);

-- CICLO SOCIALES (Formativo): Los 14 cursos
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(16, 'Aritmética', 'Curso de aritmética básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(17, 'Álgebra', 'Curso de álgebra básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(18, 'Geometría I', 'Curso de geometría plana', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(19, 'Geometría II', 'Curso de geometría del espacio', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(20, 'Trigonometría', 'Curso de trigonometría', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(21, 'Física I', 'Curso de física básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(22, 'Física II', 'Curso de física avanzada', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(23, 'Química I', 'Curso de química básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(24, 'Química II', 'Curso de química orgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(25, 'Química III', 'Curso de química inorgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(26, 'Biología', 'Curso de biología general', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(27, 'Anatomía', 'Curso de anatomía humana', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(28, 'Raz. Matemático', 'Curso de razonamiento matemático', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(29, 'Raz. Verbal', 'Curso de razonamiento verbal', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 4);

-- CICLO INGENIERIAS (Formativo): Los 14 cursos
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(30, 'Aritmética', 'Curso de aritmética básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(31, 'Álgebra', 'Curso de álgebra básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(32, 'Geometría I', 'Curso de geometría plana', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(33, 'Geometría II', 'Curso de geometría del espacio', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(34, 'Trigonometría', 'Curso de trigonometría', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(35, 'Física I', 'Curso de física básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(36, 'Física II', 'Curso de física avanzada', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(37, 'Química I', 'Curso de química básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(38, 'Química II', 'Curso de química orgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(39, 'Química III', 'Curso de química inorgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(40, 'Biología', 'Curso de biología general', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(41, 'Anatomía', 'Curso de anatomía humana', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(42, 'Raz. Matemático', 'Curso de razonamiento matemático', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(43, 'Raz. Verbal', 'Curso de razonamiento verbal', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 5);

-- CICLO BIOMEDICAS (Formativo): Los 14 cursos
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(44, 'Aritmética', 'Curso de aritmética básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(45, 'Álgebra', 'Curso de álgebra básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(46, 'Geometría I', 'Curso de geometría plana', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(47, 'Geometría II', 'Curso de geometría del espacio', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(48, 'Trigonometría', 'Curso de trigonometría', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(49, 'Física I', 'Curso de física básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(50, 'Física II', 'Curso de física avanzada', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(51, 'Química I', 'Curso de química básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(52, 'Química II', 'Curso de química orgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(53, 'Química III', 'Curso de química inorgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(54, 'Biología', 'Curso de biología general', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(55, 'Anatomía', 'Curso de anatomía humana', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(56, 'Raz. Matemático', 'Curso de razonamiento matemático', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(57, 'Raz. Verbal', 'Curso de razonamiento verbal', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 6);

-- CICLO RM-RV (Formativo): Los 14 cursos
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(58, 'Aritmética', 'Curso de aritmética básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(59, 'Álgebra', 'Curso de álgebra básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(60, 'Geometría I', 'Curso de geometría plana', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(61, 'Geometría II', 'Curso de geometría del espacio', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(62, 'Trigonometría', 'Curso de trigonometría', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(63, 'Física I', 'Curso de física básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(64, 'Física II', 'Curso de física avanzada', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(65, 'Química I', 'Curso de química básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(66, 'Química II', 'Curso de química orgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(67, 'Química III', 'Curso de química inorgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(68, 'Biología', 'Curso de biología general', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(69, 'Anatomía', 'Curso de anatomía humana', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(70, 'Raz. Matemático', 'Curso de razonamiento matemático', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(71, 'Raz. Verbal', 'Curso de razonamiento verbal', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 7);

-- CICLO CEPREUNA (Fijas): Los 14 cursos
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(72, 'Aritmética', 'Curso de aritmética básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(73, 'Álgebra', 'Curso de álgebra básica y avanzada', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(74, 'Geometría I', 'Curso de geometría plana', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(75, 'Geometría II', 'Curso de geometría del espacio', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(76, 'Trigonometría', 'Curso de trigonometría', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(77, 'Física I', 'Curso de física básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(78, 'Física II', 'Curso de física avanzada', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(79, 'Química I', 'Curso de química básica', 'Básico', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(80, 'Química II', 'Curso de química orgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(81, 'Química III', 'Curso de química inorgánica', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(82, 'Biología', 'Curso de biología general', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(83, 'Anatomía', 'Curso de anatomía humana', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(84, 'Raz. Matemático', 'Curso de razonamiento matemático', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);
INSERT INTO curso (id, nombre, descripcion, nivel, costo, duracion, modalidad, fecha_inicio, fecha_fin, estado, ciclo_id) VALUES
(85, 'Raz. Verbal', 'Curso de razonamiento verbal', 'Intermedio', '0', '1 semestre', 'Virtual', DATE '2025-03-01', DATE '2025-12-31', 'activo', 8);

COMMIT;

-- =====================================================
-- ÍNDICES ADICIONALES PARA MEJOR RENDIMIENTO
-- =====================================================
CREATE INDEX idx_curso_ciclo ON curso(ciclo_id);
CREATE INDEX idx_curso_area ON curso(area_academica_id);
CREATE INDEX idx_matricula_estudiante ON matricula(estudiante_id);
CREATE INDEX idx_matricula_ciclo ON matricula(ciclo_id);
CREATE INDEX idx_curso_estudiante_est ON curso_estudiante(estudiante_id);
CREATE INDEX idx_curso_estudiante_cur ON curso_estudiante(curso_id);
CREATE INDEX idx_acceso_estudiante ON acceso_ciclo_estudiante(estudiante_id);
CREATE INDEX idx_acceso_ciclo ON acceso_ciclo_estudiante(ciclo_id);
CREATE INDEX idx_notificacion_est ON notificacion_estudiante(estudiante_id);
CREATE INDEX idx_notificacion_leida ON notificacion_estudiante(leida);

COMMIT;
