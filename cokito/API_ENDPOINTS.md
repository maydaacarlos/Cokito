# API Endpoints - COKITO+ Backend

## Descripción
Backend desarrollado en Java Spring Boot con arquitectura MVC para la Academia COKITO+.
Base de datos: Oracle Database

## Endpoints Implementados

### Autenticación
- `POST /auth/login` - Iniciar sesión
- `POST /auth/register` - Registrar nuevo usuario
- `POST /auth/refresh` - Refrescar token JWT

### Ciclos (RF01: Mostrar los 8 ciclos disponibles)

#### Obtener Ciclos Disponibles (Público)
```
GET /api/ciclos/disponibles
```
**Descripción:** Obtiene los 8 ciclos activos disponibles en la plataforma (RF01)

**Respuesta exitosa:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "nombreArea": "CICLO PRIMARIA (Matematica)",
      "descripcion": "Matemática básica para estudiantes de primaria",
      "nivelComplejidad": "Básico",
      "fechaInicio": "2025-03-01",
      "fechaFin": "2025-12-31",
      "estado": "activo"
    },
    ...
  ],
  "total": 8,
  "message": "Ciclos disponibles obtenidos exitosamente"
}
```

#### Obtener Ciclo por ID
```
GET /api/ciclos/{id}
```
**Descripción:** Obtiene un ciclo específico por su ID

#### Obtener Todos los Ciclos
```
GET /api/ciclos
```
**Descripción:** Obtiene todos los ciclos (activos e inactivos)

### Cursos

#### Obtener Cursos por Ciclo (Público)
```
GET /api/cursos/ciclo/{cicloId}
```
**Descripción:** Obtiene todos los cursos activos de un ciclo específico

**Respuesta exitosa:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "nombre": "Aritmética",
      "descripcion": "Curso de aritmética básica y avanzada",
      "nivel": "Básico",
      "costo": "0",
      "duracion": "1 semestre",
      "modalidad": "Virtual",
      "fechaInicio": "2025-03-01",
      "fechaFin": "2025-12-31",
      "estado": "activo",
      "cicloId": 1,
      "cicloNombre": "CICLO PRIMARIA (Matematica)",
      "docenteId": null,
      "docenteNombre": null,
      "areaAcademicaId": null,
      "areaAcademicaNombre": null
    },
    ...
  ],
  "total": 5,
  "message": "Cursos obtenidos exitosamente"
}
```

#### Obtener Curso por ID
```
GET /api/cursos/{id}
```
**Descripción:** Obtiene un curso específico por su ID

#### Obtener Todos los Cursos
```
GET /api/cursos
```
**Descripción:** Obtiene todos los cursos activos

#### Obtener Cursos Agrupados por Área Académica (RF03) (Público)
```
GET /api/cursos/ciclo/{cicloId}/agrupados-por-area
```
**Descripción:** Obtiene los cursos de un ciclo agrupados por áreas académicas. Cada ciclo debe contener cursos agrupados por áreas temáticas (RF03)

**Respuesta exitosa:**
```json
{
  "success": true,
  "data": [
    {
      "areaId": 1,
      "areaNombre": "Matemática",
      "areaDescripcion": "Área de matemáticas",
      "areaOrden": 1,
      "cursos": [
        {
          "id": 1,
          "nombre": "Aritmética",
          "descripcion": "Curso de aritmética básica",
          "nivel": "Básico",
          "costo": "0",
          "duracion": "1 semestre",
          "modalidad": "Virtual",
          "fechaInicio": "2025-03-01",
          "fechaFin": "2025-12-31",
          "estado": "activo",
          "cicloId": 1,
          "cicloNombre": "CICLO PRIMARIA (Matematica)",
          "areaAcademicaId": 1,
          "areaAcademicaNombre": "Matemática"
        }
      ],
      "totalCursos": 1
    }
  ],
  "total": 1,
  "message": "Cursos agrupados por área académica obtenidos exitosamente"
}
```

#### Obtener Cursos por Área Académica
```
GET /api/cursos/area/{areaAcademicaId}
```
**Descripción:** Obtiene todos los cursos de un área académica específica

### Áreas Académicas (RF03: Agrupar cursos por áreas académicas)

#### Obtener Áreas Académicas por Ciclo (Público)
```
GET /api/areas-academicas/ciclo/{cicloId}
```
**Descripción:** Obtiene todas las áreas académicas de un ciclo específico, ordenadas por orden (RF03)

**Respuesta exitosa:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "nombre": "Matemática",
      "descripcion": "Área de matemáticas",
      "orden": 1,
      "cicloId": 1,
      "cicloNombre": "CICLO PRIMARIA (Matematica)",
      "createdAt": "2025-01-01T00:00:00",
      "updatedAt": "2025-01-01T00:00:00"
    }
  ],
  "total": 1,
  "message": "Áreas académicas del ciclo obtenidas exitosamente"
}
```

#### Obtener Todas las Áreas Académicas
```
GET /api/areas-academicas
```
**Descripción:** Obtiene todas las áreas académicas del sistema

#### Obtener Área Académica por ID
```
GET /api/areas-academicas/{id}
```
**Descripción:** Obtiene un área académica específica por su ID

#### Crear Área Académica
```
POST /api/areas-academicas
```
**Descripción:** Crea una nueva área académica

**Body:**
```json
{
  "nombre": "Matemática",
  "descripcion": "Área de matemáticas",
  "cicloId": 1,
  "orden": 1
}
```

#### Actualizar Área Académica
```
PUT /api/areas-academicas/{id}
```
**Descripción:** Actualiza un área académica existente

**Body:**
```json
{
  "nombre": "Matemática Avanzada",
  "descripcion": "Área de matemáticas avanzadas",
  "cicloId": 1,
  "orden": 1
}
```

#### Eliminar Área Académica
```
DELETE /api/areas-academicas/{id}
```
**Descripción:** Elimina un área académica

### Recursos Académicos (RF04: Acceso a contenidos académicos por ciclo)

#### Obtener Todos los Recursos de un Curso (Requiere Autenticación y Matrícula)
```
GET /api/recursos/curso/{cursoId}
```
**Descripción:** Obtiene todos los recursos de un curso (materiales, videos, evaluaciones, sesiones, recursos adicionales). Solo se muestran si el usuario está matriculado (RF04)

**Headers:**
```
Authorization: Bearer {token}
```

**Respuesta exitosa:**
```json
{
  "success": true,
  "data": {
    "cursoId": 1,
    "cursoNombre": "Aritmética",
    "materiales": [
      {
        "id": 1,
        "cursoId": 1,
        "nombreMaterial": "Guía de Aritmética",
        "tipo": "documento",
        "descripcion": "Guía completa de aritmética",
        "pathMaterial": "/materiales/guia-aritmetica.pdf",
        "orden": "1",
        "esPublico": 1,
        "subidoPorId": 1,
        "subidoPorNombre": "Prof. Juan Pérez"
      }
    ],
    "videos": [
      {
        "id": 1,
        "cursoId": 1,
        "titulo": "Introducción a la Aritmética",
        "descripcion": "Video introductorio",
        "urlYoutube": "https://youtube.com/watch?v=...",
        "videoIdYoutube": "abc123",
        "duracion": "15:30",
        "orden": 1,
        "estado": "activo"
      }
    ],
    "evaluaciones": [
      {
        "id": 1,
        "cursoId": 1,
        "nombre": "Examen Parcial 1",
        "descripcion": "Primer examen parcial",
        "tipo": "examen",
        "fechaInicio": "2025-04-01",
        "fechaFin": "2025-04-15",
        "puntajeMaximo": 20.00,
        "creadoPorId": 1,
        "creadoPorNombre": "Prof. Juan Pérez"
      }
    ],
    "sesiones": [
      {
        "id": 1,
        "cursoId": 1,
        "nombre": "Sesión 1: Números Naturales",
        "descripcion": "Primera sesión del curso",
        "fechaProgramada": "2025-03-05",
        "horaInicio": "2025-03-05T09:00:00",
        "horaFin": "2025-03-05T11:00:00",
        "orden": 1,
        "estado": "pendiente",
        "contenido": "Contenido de la sesión..."
      }
    ],
    "recursos": [
      {
        "id": 1,
        "cursoId": 1,
        "nombre": "Calculadora Online",
        "tipo": "herramienta",
        "url": "https://calculadora.com",
        "descripcion": "Calculadora para prácticas",
        "subidoPorId": 1,
        "subidoPorNombre": "Prof. Juan Pérez"
      }
    ],
    "totalMateriales": 1,
    "totalVideos": 1,
    "totalEvaluaciones": 1,
    "totalSesiones": 1,
    "totalRecursos": 1
  },
  "message": "Recursos del curso obtenidos exitosamente"
}
```

**Error si no está matriculado:**
```json
{
  "success": false,
  "message": "No tiene acceso a los recursos de este curso. Debe estar matriculado."
}
```

#### Obtener Materiales de un Curso (Requiere Autenticación y Matrícula)
```
GET /api/recursos/curso/{cursoId}/materiales
```
**Descripción:** Obtiene los materiales de un curso. Solo se muestran si el usuario está matriculado (RF04)

**Headers:**
```
Authorization: Bearer {token}
```

#### Obtener Videos de un Curso (Requiere Autenticación y Matrícula)
```
GET /api/recursos/curso/{cursoId}/videos
```
**Descripción:** Obtiene los videos de un curso. Solo se muestran si el usuario está matriculado (RF04)

**Headers:**
```
Authorization: Bearer {token}
```

#### Obtener Evaluaciones de un Curso (Requiere Autenticación y Matrícula)
```
GET /api/recursos/curso/{cursoId}/evaluaciones
```
**Descripción:** Obtiene las evaluaciones de un curso. Solo se muestran si el usuario está matriculado (RF04)

**Headers:**
```
Authorization: Bearer {token}
```

#### Obtener Sesiones de un Curso (Requiere Autenticación y Matrícula)
```
GET /api/recursos/curso/{cursoId}/sesiones
```
**Descripción:** Obtiene las sesiones de un curso. Solo se muestran si el usuario está matriculado (RF04)

**Headers:**
```
Authorization: Bearer {token}
```

#### Obtener Recursos Adicionales de un Curso (Requiere Autenticación y Matrícula)
```
GET /api/recursos/curso/{cursoId}/recursos-adicionales
```
**Descripción:** Obtiene los recursos adicionales de un curso. Solo se muestran si el usuario está matriculado (RF04)

**Headers:**
```
Authorization: Bearer {token}
```

## Estructura del Proyecto

```
src/main/java/com/example/cokito/
├── config/              # Configuraciones (Security, JPA)
├── controller/          # Controladores REST (MVC)
│   ├── CicloController.java
│   ├── CursoController.java
│   ├── AreaAcademicaController.java
│   ├── RecursoAcademicoController.java
│   └── AuthController.java
├── dto/                 # Data Transfer Objects
│   ├── request/         # DTOs de petición
│   │   └── AreaAcademicaRequest.java
│   └── response/        # DTOs de respuesta
│       ├── CicloResponse.java
│       ├── CursoResponse.java
│       ├── AreaAcademicaResponse.java
│       ├── CursosAgrupadosPorAreaResponse.java
│       ├── MaterialResponse.java
│       ├── VideoResponse.java
│       ├── EvaluacionResponse.java
│       ├── SesionResponse.java
│       ├── RecursoResponse.java
│       └── RecursosCursoResponse.java
├── model/               # Modelos de datos
│   ├── entity/          # Entidades JPA
│   │   ├── Ciclo.java
│   │   ├── Curso.java
│   │   ├── Estudiante.java
│   │   ├── Trabajador.java
│   │   ├── Material.java
│   │   ├── Video.java
│   │   ├── Evaluacion.java
│   │   ├── Sesion.java
│   │   ├── Recurso.java
│   │   ├── CursoEstudiante.java
│   │   └── ...
│   └── audit/           # Auditoría
├── repository/          # Repositorios JPA
│   ├── CicloRepository.java
│   ├── CursoRepository.java
│   ├── AreaAcademicaRepository.java
│   ├── MaterialRepository.java
│   ├── VideoRepository.java
│   ├── EvaluacionRepository.java
│   ├── SesionRepository.java
│   ├── RecursoRepository.java
│   ├── CursoEstudianteRepository.java
│   └── ...
├── service/             # Lógica de negocio
│   ├── CicloService.java
│   ├── CursoService.java
│   ├── AreaAcademicaService.java
│   ├── RecursoAcademicoService.java
│   └── AuthService.java
├── security/            # Seguridad JWT
└── util/                # Utilidades
```

## Configuración

### Base de Datos
- **Tipo:** Oracle Database
- **URL:** jdbc:oracle:thin:@localhost:1521/XEPDB1
- **Usuario:** system
- **Puerto:** 8080

### Seguridad
- Los siguientes endpoints son públicos (no requieren autenticación):
  - `/api/ciclos/disponibles` - Mostrar ciclos disponibles
  - `/api/cursos/ciclo/**` - Ver cursos por ciclo
  - `/api/cursos/ciclo/**/agrupados-por-area` - Cursos agrupados por área (RF03)
  - `/api/areas-academicas/ciclo/**` - Áreas académicas por ciclo (RF03)
- Los siguientes endpoints requieren autenticación JWT y verificación de matrícula (RF04):
  - `/api/recursos/curso/**` - Recursos académicos de un curso (solo si está matriculado)
- Los demás endpoints requieren autenticación JWT
- Roles: ADMIN, DOCENTE, ESTUDIANTE

## Requisitos Funcionales Implementados

### RF01: Mostrar los ciclos disponibles
✅ **Implementado:** Endpoint `GET /api/ciclos/disponibles` que retorna los 8 ciclos activos disponibles en la plataforma.

### RF03: Agrupar cursos por áreas académicas
✅ **Implementado:** 
- Endpoint `GET /api/areas-academicas/ciclo/{cicloId}` para obtener las áreas académicas de un ciclo
- Endpoint `GET /api/cursos/ciclo/{cicloId}/agrupados-por-area` para obtener cursos agrupados por área académica
- CRUD completo de áreas académicas (crear, leer, actualizar, eliminar)
- Cada ciclo puede contener cursos agrupados por áreas temáticas, cumpliendo con el requisito funcional RF03

### RF04: Acceso a contenidos académicos por ciclo
✅ **Implementado:**
- Endpoint `GET /api/recursos/curso/{cursoId}` para obtener todos los recursos de un curso (materiales, videos, evaluaciones, sesiones, recursos adicionales)
- Endpoint `GET /api/recursos/curso/{cursoId}/materiales` para obtener los materiales de un curso
- Endpoint `GET /api/recursos/curso/{cursoId}/videos` para obtener los videos de un curso
- Endpoint `GET /api/recursos/curso/{cursoId}/evaluaciones` para obtener las evaluaciones de un curso
- Endpoint `GET /api/recursos/curso/{cursoId}/sesiones` para obtener las sesiones de un curso
- Endpoint `GET /api/recursos/curso/{cursoId}/recursos-adicionales` para obtener los recursos adicionales de un curso
- **Control de acceso:** Los recursos solo se muestran si el usuario está matriculado en el curso (verifica matrícula en el ciclo o registro en curso_estudiante)
- Cada ciclo contiene cursos con recursos que se muestran solo si el usuario está matriculado, cumpliendo con el requisito funcional RF04

## Próximos Pasos

- Implementar endpoints para gestión de estudiantes
- Implementar endpoints para gestión de matrículas
- Implementar control de acceso por roles (RF02)

