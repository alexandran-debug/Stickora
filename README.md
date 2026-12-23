# GPP – Gestión de Prácticas Profesionales

## Informe técnico del proyecto

**Versión:** 1.0.0-SNAPSHOT  
**Java:** 21  
**Spring Boot:** 4.1.2  
**Tipo:** Aplicación web  
**Asignatura:** Desarrollo de Software Web II

---

## 1. Introducción

GPP (Gestión de Prácticas Profesionales) es una aplicación web orientada a facilitar la administración y el seguimiento de las prácticas profesionales de estudiantes.

El sistema permite gestionar información de estudiantes, profesores, empresas, jefes directos y prácticas profesionales mediante una interfaz web. Además, incorpora distintos perfiles de usuario y controles de acceso para proteger las operaciones según los permisos correspondientes.

El proyecto está organizado por capas, separando la presentación, la lógica de negocio, el acceso a datos y los componentes de seguridad.

## 2. Objetivos

### 2.1 Objetivo general

Desarrollar una aplicación web que facilite la gestión de información y el seguimiento de prácticas profesionales, proporcionando herramientas diferenciadas para estudiantes y profesores.

### 2.2 Objetivos específicos

- Gestionar los registros de estudiantes y profesores.
- Administrar información de empresas y jefes directos.
- Registrar y gestionar prácticas profesionales.
- Permitir a los estudiantes consultar la información de sus prácticas.
- Proporcionar herramientas administrativas para los profesores.
- Aplicar mecanismos de autenticación y autorización.
- Mantener una estructura organizada y preparada para pruebas.

---

## 3. Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java 21 | Lenguaje de programación. |
| Spring Boot 4.1.2 | Framework principal. |
| Spring MVC | Gestión de solicitudes web. |
| Spring Security | Autenticación y autorización. |
| Spring Data JPA | Persistencia relacional. |
| Hibernate | Mapeo objeto-relacional. |
| MySQL | Almacenamiento de información principal. |
| Spring Data MongoDB | Integración documental. |
| MongoDB | Almacenamiento de documentos de auditoría. |
| Thymeleaf | Generación de vistas web. |
| HTML y CSS | Construcción de interfaces. |
| Maven | Dependencias, compilación y pruebas. |

## 4. Arquitectura y organización

La aplicación utiliza una arquitectura por capas que permite separar las responsabilidades y facilitar el mantenimiento.

### 4.1 Controladores

Reciben las solicitudes realizadas desde la interfaz web y coordinan las operaciones correspondientes. Existen controladores para estudiantes, profesores, empresas, jefes directos y prácticas profesionales, además de componentes para el acceso y la administración.

### 4.2 Servicios

Concentran la lógica de negocio y las operaciones necesarias para gestionar la información. Incluyen servicios de estudiantes, profesores, empresas, jefes directos, prácticas profesionales, cuentas y autorización.

### 4.3 Repositorios

Permiten acceder a la información persistida. Se utilizan repositorios para usuarios, estudiantes, profesores, empresas, jefes directos y prácticas profesionales.

### 4.4 Modelos

Representan las entidades y conceptos del sistema, entre ellos Usuario, Persona, Estudiante, Profesor, Empresa, JefeDirecto y PracticaProfesional. También se incluyen los conceptos Rol y EstadoPractica.

### 4.5 Vistas

Las vistas se desarrollaron con Thymeleaf y HTML. Incluyen inicio de sesión, paneles de usuario, listados y formularios administrativos.

---

## 5. Funcionalidades implementadas

### 5.1 Acceso al sistema

La aplicación dispone de una pantalla de inicio de sesión. La autenticación se gestiona mediante Spring Security y un servicio de usuarios.

Las contraseñas se procesan utilizando BCrypt. También se incorporan mecanismos de protección de solicitudes y cierre de sesión.

### 5.2 Gestión administrativa

El perfil de profesor dispone de un panel administrativo desde el cual puede acceder a los siguientes módulos:

- Gestión de estudiantes.
- Gestión de profesores.
- Gestión de empresas.
- Gestión de jefes directos.
- Gestión de prácticas profesionales.

Los módulos cuentan con vistas de listados y formularios para administrar los registros correspondientes.

### 5.3 Funcionalidades del estudiante

El estudiante dispone de un panel y una sección de prácticas profesionales. Desde allí puede consultar la información que le corresponde y realizar las operaciones habilitadas para su perfil.

### 5.4 Gestión de prácticas profesionales

El sistema permite gestionar prácticas profesionales relacionadas con estudiantes, profesores, empresas y jefes directos.

La información contempla fechas, descripción de actividades, estado y relaciones con las entidades correspondientes.

## 6. Seguridad y control de acceso

La seguridad se implementó mediante Spring Security y controles de autorización.

Se contemplan dos roles principales:

- **ESTUDIANTE:** acceso a las funcionalidades habilitadas para estudiantes.
- **PROFESOR:** acceso a las funcionalidades administrativas y de gestión.

La configuración incluye autenticación, codificación de contraseñas mediante BCrypt, protección CSRF y cierre de sesión.

También se incorporan controles para restringir las operaciones según el perfil del usuario y comprobar los permisos relacionados con las prácticas profesionales.

## 7. Persistencia y auditoría

El proyecto utiliza dos sistemas de almacenamiento con responsabilidades diferenciadas.

### 7.1 MySQL

MySQL se utiliza como base de datos relacional para almacenar la información principal del sistema. La persistencia se gestiona mediante Spring Data JPA e Hibernate.

### 7.2 MongoDB

MongoDB se integra mediante Spring Data MongoDB para gestionar documentos de auditoría. El proyecto incorpora una entidad documental, un repositorio y un servicio destinados a esta función.

Esta separación permite diferenciar los datos operacionales de los registros documentales de auditoría.

---

## 8. Interfaz de usuario

La interfaz se organiza mediante paneles diferenciados para estudiantes y profesores.

Se implementó una hoja de estilos compartida para mantener una presentación coherente entre las distintas pantallas. Se incorporaron estilos para formularios, botones, tablas, tarjetas, mensajes y elementos de navegación.

También se consideraron ajustes para mejorar la visualización en pantallas de distintos tamaños.

## 9. Pruebas y validación

Se realizaron pruebas automatizadas mediante las herramientas de pruebas de Spring Boot.

Las principales clases de pruebas son:

- **SeguridadControllerTest:** pruebas relacionadas con seguridad y control de acceso.
- **ServiciosCrudTest:** pruebas relacionadas con las operaciones de los servicios de gestión.

En la ejecución final mediante Maven se obtuvo el siguiente resultado:

| Resultado | Cantidad |
|---|---:|
| Pruebas ejecutadas | 39 |
| Fallidas | 0 |
| Errores | 0 |
| Omitidas | 0 |

**Resultado final