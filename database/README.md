# Base de datos – GPP

## 1. Descripción

GPP (Gestión de Prácticas Profesionales) utiliza dos sistemas de persistencia para administrar la información del sistema:

- **MySQL:** almacena la información principal, incluyendo estudiantes, profesores, empresas y prácticas profesionales.
- **MongoDB:** almacena los registros de auditoría de las operaciones realizadas en el sistema.

## 2. Requisitos

- MySQL 8.0 o superior.
- Servidor MySQL en ejecución.
- MongoDB para el almacenamiento de los registros de auditoría.

## 3. Crear la base de datos

Antes de importar la estructura, se debe crear la base de datos:

```sql
CREATE DATABASE gestion_practicas
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

## 4. Importar la estructura de MySQL

Desde la terminal, ubicada en la carpeta raíz del proyecto, ejecutar:

```bash
mysql -u root gestion_practicas < database/gestion_practicas.sql
```

El archivo `gestion_practicas.sql` contiene la definición de las tablas y sus relaciones, sin incluir registros ni datos personales.

## 5. Tablas incluidas

La estructura contempla las siguientes tablas:

- `personas`: información general de las personas registradas.
- `usuarios`: cuentas de acceso y roles del sistema.
- `estudiantes`: información de los estudiantes.
- `profesores`: información de los profesores.
- `empresas`: datos de las empresas asociadas.
- `jefes_directos`: información de los responsables en las empresas.
- `practicas_profesionales`: información y seguimiento de las prácticas.

## 6. Configuración de conexión

Los parámetros de conexión a MySQL y MongoDB deben configurarse localmente en los archivos de configuración de la aplicación, de acuerdo con el entorno de ejecución.

No se deben publicar contraseñas, credenciales ni datos personales en el repositorio.

## 7. Consideraciones

Este directorio contiene el script de estructura de la base de datos MySQL utilizado por GPP.

MongoDB se utiliza para almacenar los registros de auditoría del sistema, cuya estructura se encuentra implementada mediante Spring Data MongoDB.

## 8. MongoDB – Auditoría

MongoDB se utiliza para almacenar información relacionada con las acciones realizadas en el sistema, permitiendo mantener registros de auditoría.

### 8.1. Colección

La colección utilizada para almacenar los registros es:

- `auditoria_practicas`

### 8.2. Estructura de los documentos

La clase `AuditoriaDocumento` representa los documentos almacenados en la colección y contempla los siguientes campos:

| Campo | Descripción |
|---|---|
| `id` | Identificador del documento. |
| `accion` | Acción realizada en el sistema. |
| `entidad` | Tipo de entidad afectada. |
| `entidadId` | Identificador de la entidad afectada. |
| `usuario` | Usuario asociado a la operación. |
| `fechaHora` | Fecha y hora del registro. |
| `detalles` | Información adicional de la operación. |

### 8.3. Repositorio de auditoría

La clase `AuditoriaRepository` extiende `MongoRepository` y permite realizar consultas de los registros de auditoría por entidad y por acción.

La implementación se encuentra en el paquete:

`cl.gpp.practicas.audit`

Las clases correspondientes son:

- `AuditoriaDocumento`: define la estructura de los documentos de auditoría.
- `AuditoriaRepository`: proporciona el acceso y las consultas a los registros almacenados en MongoDB.