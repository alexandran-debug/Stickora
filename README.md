# Stickora
## Sistema de gestión de álbumes y cartas coleccionables Pokémon

**Proyecto académico – Desarrollo de Software Web II**

Stickora es una aplicación backend desarrollada con Java y Spring Boot que expone sus funcionalidades mediante una API REST, orientada a la administración de álbumes y colecciones de cartas Pokémon. Su propósito es permitir el registro y organización de álbumes, la administración de sus cartas, el control de cantidades poseídas, la identificación de cartas faltantes y repetidas, y la incorporación de imágenes asociadas a las cartas.

El sistema utiliza una API REST para gestionar las operaciones y dos tecnologías de persistencia: MySQL para almacenar la información principal y MongoDB para registrar información de auditoría.

---

## 1. Información general del proyecto

| Característica | Descripción |
|---|---|
| Nombre | Stickora |
| Tipo de proyecto | Aplicación web con API REST |
| Lenguaje principal | Java 21 |
| Framework | Spring Boot 4.1.2 |
| Gestión de dependencias | Maven |
| Base de datos relacional | MySQL 8.4.3 |
| Base de datos documental | MongoDB |
| Persistencia relacional | Spring Data JPA / Hibernate |
| Persistencia documental | Spring Data MongoDB |
| Puerto de ejecución | 8080 |

### Objetivo general

Desarrollar un sistema que permita administrar álbumes y cartas coleccionables mediante operaciones CRUD, incorporando funcionalidades para controlar las cantidades de cartas, identificar faltantes y repetidas, cargar imágenes y mantener registros de auditoría.

### Objetivos específicos

- Implementar el registro, consulta, modificación y eliminación de álbumes.
- Administrar las cartas asociadas a cada álbum.
- Controlar la cantidad de ejemplares que posee el usuario.
- Identificar cartas faltantes y repetidas entre las cartas registradas.
- Permitir la carga masiva de cartas.
- Incorporar imágenes a las cartas mediante carga de archivos.
- Aplicar validaciones para proteger la integridad de los datos.
- Registrar operaciones de auditoría utilizando MongoDB.
- Comprobar el funcionamiento mediante pruebas automatizadas y verificaciones manuales.

---

## 2. Tecnologías utilizadas

### Java 21

Lenguaje de programación utilizado para desarrollar la lógica de negocio, las entidades, los servicios y los controladores de la aplicación.

### Spring Boot

Framework que permite estructurar y ejecutar la aplicación, simplificando la configuración de componentes y la exposición de servicios REST.

### Spring Data JPA y Hibernate

Se utilizan para gestionar la persistencia de las entidades relacionales y las operaciones sobre la base de datos MySQL.

### MySQL

Base de datos relacional encargada de almacenar la información principal del sistema, incluyendo álbumes y cartas Pokémon.

### Spring Data MongoDB y MongoDB

Se utilizan para almacenar documentos de auditoría de las operaciones registradas por la aplicación.

### Maven

Herramienta de construcción y administración de dependencias del proyecto. Se utiliza mediante Maven Wrapper para facilitar su ejecución.

### JUnit y Mockito

Herramientas utilizadas en las pruebas automatizadas de los servicios y componentes de la aplicación.

---

## 3. Arquitectura y organización del proyecto

Stickora utiliza una arquitectura organizada por responsabilidades, separando la exposición de los endpoints, la lógica de negocio, el acceso a datos y las funcionalidades complementarias.

La estructura principal del proyecto es la siguiente:

```text
Stickora/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── cl/
│   │   │       └── stickora/
│   │   │           ├── album/
│   │   │           ├── auditoria/
│   │   │           ├── carta/
│   │   │           ├── comun/
│   │   │           ├── config/
│   │   │           └── imagen/
│   │   │
│   │   └── resources/
│   │       └── application-example.properties
│   │
│   └── test/
│       └── java/
│           └── cl/
│               └── stickora/
│                   ├── album/
│                   ├── carta/
│                   └── imagen/
│
├── uploads/
│   └── .gitkeep
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

### Responsabilidad de los paquetes

- **album:** contiene los componentes relacionados con la administración de álbumes.
- **carta:** contiene la gestión de cartas Pokémon y la funcionalidad de carga masiva.
- **auditoria:** contiene los componentes responsables del registro de operaciones en MongoDB.
- **comun:** contiene componentes compartidos, como el manejo global de excepciones.
- **config:** contiene configuraciones adicionales de la aplicación.
- **imagen:** contiene la funcionalidad de carga y almacenamiento de imágenes.

La separación permite mantener el código organizado y facilita su mantenimiento y ampliación.

---

## 4. Modelo de datos

El sistema utiliza MySQL para almacenar las entidades principales.

### 4.1 Entidad Album

Representa un álbum de cartas coleccionables.

Sus principales atributos son:

| Campo | Descripción |
|---|---|
| id | Identificador del álbum. |
| nombre | Nombre del álbum. |
| descripcion | Descripción del álbum. |
| editorial | Editorial o responsable de la colección. |
| fechaLanzamiento | Fecha de lanzamiento. |
| imagenUrl | Dirección de la imagen asociada, cuando corresponda. |
| cartas | Colección de cartas relacionadas con el álbum. |

### 4.2 Entidad CartaPokemon

Representa una carta perteneciente a un álbum.

| Campo | Descripción |
|---|---|
| id | Identificador de la carta. |
| numero | Número identificador de la carta dentro del álbum. |
| nombre | Nombre de la carta Pokémon. |
| tipo | Tipo de carta o Pokémon. |
| rareza | Clasificación de rareza. |
| edicion | Edición a la que pertenece. |
| imagenUrl | Dirección de la imagen asociada, cuando corresponda. |
| cantidadPoseida | Cantidad de ejemplares que posee el usuario. |
| album | Álbum al que pertenece la carta. |

### 4.3 Relación entre entidades

La relación entre las entidades es de uno a muchos:

- Un álbum puede contener varias cartas.
- Cada carta pertenece a un álbum.
- La eliminación de un álbum contempla la relación con sus cartas mediante las reglas de persistencia configuradas.

Además, se establece una restricción de unicidad para evitar que un mismo número de carta se repita dentro de un mismo álbum.

### 4.4 Persistencia de datos

La información de álbumes y cartas se almacena en MySQL, utilizando las tablas:

- `albumes`
- `cartas_pokemon`

Hibernate administra la correspondencia entre las entidades Java y las tablas de la base de datos.

---

## 5. Funcionalidades principales

### 5.1 Administración de álbumes

El sistema permite:

- Crear álbumes.
- Consultar todos los álbumes.
- Consultar un álbum por su identificador.
- Modificar los datos de un álbum.
- Eliminar álbumes.

### 5.2 Administración de cartas Pokémon

Cada álbum permite administrar sus cartas mediante operaciones de registro, consulta, modificación y eliminación.

Los datos registrados permiten identificar cada carta y controlar la cantidad de ejemplares que posee el usuario.

### 5.3 Cartas faltantes

La funcionalidad de cartas faltantes permite consultar las cartas que se encuentran registradas en un álbum y cuya cantidad poseída es igual a cero.

De esta manera, el usuario puede identificar cuáles de las cartas ingresadas a la colección todavía no posee.

**Consideración:** el sistema identifica como faltantes las cartas previamente registradas con cantidad cero. No genera automáticamente un catálogo completo de cartas de una colección.

### 5.4 Cartas repetidas

La funcionalidad de cartas repetidas permite consultar las cartas cuya cantidad poseída es superior a uno.

Esto facilita identificar los ejemplares adicionales disponibles para intercambio o para completar otras colecciones.

La cantidad de copias adicionales corresponde a la cantidad poseída menos una.

### 5.5 Carga masiva de cartas

El sistema incorpora un endpoint para registrar varias cartas mediante una sola solicitud.

Esta funcionalidad permite reducir el tiempo necesario para ingresar una colección y facilita la incorporación de múltiples registros.

### 5.6 Carga de imágenes

Stickora permite asociar imágenes a las cartas mediante solicitudes multipart.

El servicio de almacenamiento contempla:

- Validación de archivos vacíos.
- Límite de tamaño de 5 MB.
- Tipos de imagen JPEG, PNG y WEBP.
- Comprobación del formato real del archivo.
- Generación de nombres únicos mediante UUID.
- Protección frente a rutas de archivos no permitidas.
- Acceso a las imágenes almacenadas mediante una dirección HTTP.

Las imágenes se guardan en la carpeta `uploads/` del proyecto y se sirven mediante la configuración de recursos estáticos.

Los archivos cargados por los usuarios se excluyen del repositorio Git para evitar publicar imágenes de prueba o contenido local.

---

## 6. API REST

La aplicación expone endpoints REST para administrar los álbumes, las cartas y sus imágenes.

La dirección base local es:

```text
http://localhost:8080
```

### 6.1 Endpoints de álbumes

| Método HTTP | Endpoint | Descripción |
|---|---|---|
| GET | `/api/albumes` | Obtener todos los álbumes. |
| GET | `/api/albumes/{id}` | Obtener un álbum por identificador. |
| POST | `/api/albumes` | Crear un álbum. |
| PUT | `/api/albumes/{id}` | Modificar un álbum. |
| DELETE | `/api/albumes/{id}` | Eliminar un álbum. |

### 6.2 Endpoints de cartas

| Método HTTP | Endpoint | Descripción |
|---|---|---|
| GET | `/api/albumes/{albumId}/cartas` | Obtener las cartas de un álbum. |
| POST | `/api/albumes/{albumId}/cartas` | Registrar una carta. |
| GET | `/api/albumes/{albumId}/cartas/faltantes` | Consultar cartas faltantes. |
| GET | `/api/albumes/{albumId}/cartas/repetidas` | Consultar cartas repetidas. |
| POST | `/api/albumes/{albumId}/cartas/carga-masiva` | Registrar varias cartas. |
| GET | `/api/cartas/{id}` | Consultar una carta por identificador. |
| PUT | `/api/cartas/{id}` | Modificar una carta. |
| DELETE | `/api/cartas/{id}` | Eliminar una carta. |
| POST | `/api/cartas/{id}/imagen` | Cargar una imagen para una carta. |

### 6.3 Formato de las solicitudes

Las operaciones de creación y modificación reciben información mediante cuerpos JSON, excepto la carga de imágenes, que utiliza `multipart/form-data`.

Ejemplo de creación de un álbum:

**POST** `/api/albumes`

```json
{
  "nombre": "Colección Pokémon",
  "descripcion": "Álbum personal de cartas Pokémon",
  "editorial": "The Pokémon Company",
  "fechaLanzamiento": "2026-12-23"
}
```

Ejemplo de registro de una carta:

**POST** `/api/albumes/1/cartas`

```json
{
  "numero": "001",
  "nombre": "Pikachu",
  "tipo": "Electrico",
  "rareza": "Comun",
  "edicion": "Coleccion inicial",
  "cantidadPoseida": 2
}
```

Los ejemplos muestran la estructura de los datos enviados. Los campos y validaciones definitivos corresponden a los DTO implementados en la aplicación.

### 6.4 Respuestas HTTP

La API utiliza códigos de estado HTTP para comunicar el resultado de las operaciones.

| Código | Significado |
|---|---|
| 200 | Solicitud procesada correctamente. |
| 201 | Recurso creado correctamente. |
| 400 | Solicitud inválida o datos que no cumplen las validaciones. |
| 404 | Recurso no encontrado. |
| 409 | Conflicto de datos, cuando corresponda. |

El manejo global de excepciones permite entregar respuestas controladas frente a errores de validación y recursos inexistentes.

---

## 7. Validaciones y manejo de errores

El proyecto incorpora validaciones tanto en los datos recibidos como en los servicios responsables de procesarlos.

Entre las principales validaciones se encuentran:

- El nombre del álbum es obligatorio.
- Se controlan las longitudes máximas de los campos de texto.
- La fecha de lanzamiento es obligatoria.
- La cantidad poseída no puede ser negativa.
- El número de una carta no puede repetirse dentro del mismo álbum.
- Se comprueba la existencia del álbum antes de registrar una carta.
- Se comprueba la existencia de las cartas al realizar operaciones por identificador.
- Las imágenes deben cumplir los requisitos de formato y tamaño.
- Se controla el acceso a las rutas de almacenamiento.

También se implementó un mecanismo global para gestionar excepciones y evitar que los errores de la aplicación se traduzcan en respuestas sin control.

---

## 8. Auditoría con MongoDB

Además de la persistencia relacional, Stickora incorpora MongoDB para almacenar documentos de auditoría.

Esta implementación utiliza Spring Data MongoDB y mantiene los registros en la base de datos:

```text
stickora_auditoria
```

Colección:

```text
auditoria_stickora
```

Los documentos de auditoría contemplan información como:

- Acción realizada.
- Tipo de entidad afectada.
- Identificador de la entidad.
- Identificador del actor registrado por la aplicación (actualmente, "SISTEMA").
- Detalle de la acción.
- Fecha y hora del registro.

La integración fue comprobada mediante operaciones de la aplicación y la consulta de los documentos almacenados en MongoDB.

Esta separación permite mantener los datos principales en MySQL y utilizar MongoDB para la información documental de auditoría.

---

## 9. Pruebas realizadas

Se implementaron pruebas automatizadas para comprobar la lógica de negocio y el funcionamiento del almacenamiento de imágenes.

### 9.1 Pruebas automatizadas

| Clase de prueba | Cantidad |
|---|---:|
| AlbumServiceTest | 3 |
| CartaPokemonServiceTest | 6 |
| ImagenStorageServiceTest | 5 |
| **Total** | **14** |

Resultado obtenido durante la ejecución de las pruebas:

| Resultado | Cantidad |
|---|---:|
| Pruebas ejecutadas | 14 |
| Fallidas | 0 |
| Errores | 0 |
| Omitidas | 0 |

**Resultado:** BUILD SUCCESS.

### 9.2 Verificaciones manuales

También se realizaron verificaciones de funcionamiento mediante solicitudes HTTP, consultas a las bases de datos y comprobaciones del almacenamiento de archivos.

Entre ellas:

- Creación y consulta de álbumes.
- Registro y consulta de cartas.
- Identificación de cartas faltantes.
- Identificación de cartas repetidas.
- Carga masiva de cartas.
- Rechazo de cantidades negativas.
- Rechazo de números de carta duplicados.
- Respuesta ante álbumes inexistentes.
- Carga de imágenes en formato WEBP.
- Consulta de imágenes mediante HTTP.
- Comprobación de persistencia después de reiniciar la aplicación.
- Verificación de registros de auditoría en MongoDB.

Las pruebas automatizadas y manuales permiten comprobar distintos aspectos de la aplicación, desde las reglas de negocio hasta el almacenamiento de información.

---

## 10. Configuración del entorno

### 10.1 Requisitos previos

Para ejecutar el proyecto se necesita:

- JDK 21.
- MySQL 8.4 o compatible.
- MongoDB.
- Maven Wrapper, incluido en el repositorio.
- Windows PowerShell o una terminal compatible.

### 10.2 Base de datos MySQL

La aplicación utiliza la base de datos:

```text
stickora_db
```

La conexión local de referencia es:

```text
jdbc:mysql://127.0.0.1:3306/stickora_db
```

### 10.3 Base de datos MongoDB

La conexión local de referencia es:

```text
mongodb://127.0.0.1:27017/stickora_auditoria
```

### 10.4 Configuración de la aplicación

El proyecto incluye el archivo:

```text
src/main/resources/application-example.properties
```

Este archivo contiene una configuración de referencia sin credenciales personales.

Para ejecutar el proyecto localmente se debe crear:

```text
src/main/resources/application.properties
```

En ese archivo se configuran los parámetros de conexión de MySQL y MongoDB según el entorno de ejecución.

**Importante:** el archivo de configuración local y las credenciales no deben publicarse en GitHub.

---

## 11. Instalación y ejecución

### 11.1 Obtener el proyecto

Clonar el repositorio:

```powershell
git clone https://github.com/alexandran-debug/Stickora.git
```

Ingresar a la carpeta:

```powershell
cd Stickora
```

### 11.2 Ejecutar las pruebas

En Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

### 11.3 Compilar el proyecto

```powershell
.\mvnw.cmd clean package
```

### 11.4 Iniciar la aplicación

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación se ejecutará localmente en:

```text
http://localhost:8080
```

Para utilizar todos los servicios es necesario que MySQL y MongoDB estén iniciados y que las conexiones estén configuradas correctamente.

---

## 12. Seguridad y buenas prácticas

Durante el desarrollo se consideraron medidas para proteger la información y mantener el proyecto organizado:

- Separación de la configuración local y la configuración de ejemplo.
- Exclusión de credenciales y archivos locales mediante `.gitignore`.
- Exclusión de las imágenes cargadas por usuarios del repositorio.
- Validación del contenido y tamaño de los archivos.
- Generación de nombres únicos para las imágenes.
- Protección frente a rutas de almacenamiento no permitidas.
- Control de datos inválidos antes de procesarlos.
- Uso de identificadores para relacionar las entidades.
- Separación de responsabilidades entre controladores, servicios y repositorios.

Estas medidas contribuyen a la integridad de los datos y al mantenimiento de la aplicación.

---

## 13. Conclusión

El desarrollo de Stickora permitió construir una solución orientada a la administración de álbumes y cartas coleccionables Pokémon, aplicando conceptos de programación orientada a objetos, arquitectura por capas, persistencia de datos y desarrollo de API REST.

La integración de Spring Boot con MySQL permitió gestionar la información principal del sistema, mientras que MongoDB incorporó un mecanismo de almacenamiento documental para la auditoría.

Entre las funcionalidades desarrolladas destacan la administración de álbumes y cartas, el control de cantidades poseídas, la identificación de cartas faltantes y repetidas, la carga masiva y el almacenamiento de imágenes.

La incorporación de validaciones y pruebas automatizadas permitió comprobar el comportamiento de componentes importantes y detectar posibles errores durante el desarrollo.

Finalmente, Stickora constituye una aplicación funcional que puede seguir ampliándose con nuevas características, como catálogos completos de colecciones, interfaces de usuario y herramientas adicionales para facilitar la administración de las cartas.

---

## 14. Repositorio

**GitHub:**

https://github.com/alexandran-debug/Stickora

**Nombre del proyecto:** Stickora

**Descripción:** Sistema de gestión de álbumes y cartas coleccionables Pokémon desarrollado con Java, Spring Boot, MySQL y MongoDB.

---

*Stickora — Organiza tu colección, registra tus cartas y descubre cuáles te faltan.*

---

## 15. Evidencias del proyecto

Las siguientes capturas documentan la configuración, estructura de la base de datos, funcionamiento de los endpoints REST, funcionalidades especiales, validaciones, auditoría y pruebas automatizadas de Stickora.

Todas las imágenes se encuentran dentro de la carpeta `evidencias-entrega/` del repositorio.

### 15.1 Configuración y base de datos

**Estructura general del proyecto**

![Estructura del proyecto](evidencias-entrega/01-configuracion/01-estructura-proyecto.png)

**Configuración de conexión con MySQL**

![Conexión MySQL](evidencias-entrega/01-configuracion/02-conexion-mysql.png)

**Tablas de la base de datos**

![Tablas de Stickora](evidencias-entrega/01-configuracion/03a-tablas-base-datos.png)

**Estructura de la tabla de álbumes**

![Estructura de álbumes](evidencias-entrega/01-configuracion/03b-estructura-albumes.png)

**Estructura de la tabla de cartas Pokémon**

![Estructura de cartas](evidencias-entrega/01-configuracion/03c-estructura-cartas.png)

**Relación entre álbumes y cartas**

![Relación entre álbumes y cartas](evidencias-entrega/01-configuracion/03d-relacion-album-cartas.png)

### 15.2 Gestión de álbumes

La siguiente evidencia muestra las operaciones de consulta y creación de álbumes mediante la API REST.

![Listado y creación de álbumes](evidencias-entrega/02-albumes/04-listar-y-crear-album.png)

### 15.3 Gestión de cartas Pokémon

Esta captura documenta la creación y consulta de cartas asociadas a un álbum.

![Creación y listado de cartas](evidencias-entrega/03-cartas/05-crear-y-listar-cartas.png)

### 15.4 Funcionalidades especiales

**Consulta de cartas faltantes**

![Cartas faltantes](evidencias-entrega/04-funciones-especiales/06-cartas-faltantes.png)

**Consulta de cartas repetidas y copias adicionales**

![Cartas repetidas](evidencias-entrega/04-funciones-especiales/07-cartas-repetidas.png)

**Carga masiva de cartas**

![Carga masiva](evidencias-entrega/04-funciones-especiales/08-carga-masiva.png)

### 15.5 Gestión de imágenes

La evidencia muestra la carga y consulta de una imagen asociada a una carta Pokémon.

![Carga de imagen](evidencias-entrega/05-imagenes/09-carga-imagen.png)

**Visualización de imagen**

![Imagen de Pikachu](evidencias-entrega/05-imagenes/09b-imagen-pikachu.png)

### 15.6 Validaciones

Se documentan las respuestas de la API frente a datos inválidos, incluyendo números de carta duplicados y cantidades negativas.

![Validaciones de la API](evidencias-entrega/06-validaciones/10-validaciones.png)

### 15.7 Auditoría

La siguiente captura muestra los registros de auditoría almacenados en MongoDB para las operaciones realizadas en el sistema.

![Auditoría MongoDB](evidencias-entrega/07-auditoria/11-auditoria-mongodb.png)

### 15.8 Pruebas automatizadas

La evidencia presenta la ejecución de las pruebas automatizadas del proyecto mediante Maven.

![Pruebas automatizadas](evidencias-entrega/08-pruebas/12-pruebas-automatizadas.png)
