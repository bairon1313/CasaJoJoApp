# La Casa de JoJo

## Descripción del proyecto

Aplicación móvil para la gestión digital de comandas y pedidos de menú diario de La Casa de JoJo SpA.

El sistema busca optimizar la administración del menú, la recepción de pedidos y la coordinación entre clientes, administradores y operadores de caja.

**Asignatura:** Desarrollo de Aplicaciones Móviles (DSY1105) — Duoc UC.

**Estado:** backend implementado e integrado en `main`; integración móvil y entrega final en desarrollo.

## Índice

- [Tecnologías](#tecnologías)
- [Arquitectura y estructura](#arquitectura-y-estructura)
- [Requisitos de ejecución](#requisitos-de-ejecución)
- [Configuración de Supabase](#configuración-de-supabase)
- [Ejecutar los microservicios](#ejecutar-los-microservicios)
- [Enlaces de acceso rápido](#enlaces-de-acceso-rápido)
- [Endpoints](#endpoints)
- [Ejemplos de uso en Swagger](#ejemplos-de-uso-en-swagger)
- [Pruebas y cobertura](#pruebas-y-cobertura)
- [Integración con Android](#integración-con-android)
- [Estado y trabajo pendiente](#estado-y-trabajo-pendiente)

## Tecnologías

### Aplicación móvil

- Kotlin y Jetpack Compose.
- Material Design 3.
- Arquitectura MVVM.
- Retrofit y Room (integración y persistencia local en desarrollo).

### Backend

- Java 17 (versión utilizada en las pruebas: 17.0.12).
- Spring Boot 4.0.10.
- Spring Cloud Gateway WebFlux (Spring Cloud 2025.1.5).
- Spring Data JPA y Hibernate.
- PostgreSQL alojado en Supabase.
- Flyway para migraciones y datos iniciales.
- SpringDoc OpenAPI 3.2.1 y Swagger UI.
- Spring Boot Actuator.
- Maven Wrapper, JUnit, Mockito y JaCoCo (en los servicios con lógica de negocio).

## Arquitectura y estructura

```mermaid
flowchart TD
    A[Android - Retrofit] --> G[ms-gateway :8080]
    S[Swagger UI :8080] --> G
    G --> M[ms-menu :8081]
    G --> P[ms-pedido :8082]
    P -->|Consulta HTTP de menú y disponibilidad| M
    M --> DBM[(Schema menu)]
    P --> DBP[(Schema pedido)]
    subgraph DB[Supabase - PostgreSQL]
        DBM
        DBP
    end
```

| Microservicio | Responsabilidad | Puerto | Persistencia | Endpoints de negocio |
|---|---|---:|---|---:|
| `ms-gateway` | Punto de entrada, enrutamiento HTTP y Swagger centralizado | 8080 | No utiliza base de datos | — |
| `ms-menu` | Categorías, platos, menús diarios y plantillas | 8081 | Schema `menu` | 49 |
| `ms-pedido` | Clientes particulares, pedidos, comandas y estados | 8082 | Schema `pedido` | 22 |

El Gateway conserva las rutas `/api/...` y centraliza el acceso a los 71 endpoints de negocio. `ms-pedido` consulta directamente a `ms-menu` mediante RestClient para validar el menú publicado, la disponibilidad de los platos y sus precios. El Gateway no contiene reglas de negocio ni accede directamente a PostgreSQL.

```text
CasaJoJoApp/
├── android/
│   └── app/
├── backend/
│   ├── ms-menu/
│   │   ├── pom.xml
│   │   └── src/
│   │       ├── main/resources/db/migration/
│   │       └── test/
│   ├── ms-pedido/
│   │   ├── pom.xml
│   │   └── src/
│   │       ├── main/resources/db/migration/
│   │       └── test/
│   └── ms-gateway/
│       ├── pom.xml
│       └── src/
│           ├── main/resources/application.yml
│           └── test/
└── README.md
```

## Requisitos de ejecución

- Git.
- JDK 17 y variable `JAVA_HOME` correctamente configurada.
- Visual Studio Code (backend) o un IDE compatible con Maven.
- Android Studio (aplicación móvil).
- Acceso autorizado al proyecto Supabase y conexión a internet.
- Puertos locales 8080, 8081 y 8082 disponibles.

No es necesario instalar Maven globalmente: cada microservicio incluye `mvnw.cmd` para Windows y `mvnw` para Linux/macOS.

Desde PowerShell:

```powershell
git clone https://github.com/bairon1313/CasaJoJoApp.git
cd CasaJoJoApp
java -version
javac -version
```

Si el repositorio ya está clonado, omitir `git clone` y ubicarse en la raíz del proyecto.

## Configuración de Supabase

Panel oficial: <https://supabase.com/dashboard>.

Los servicios utilizan una base PostgreSQL (`postgres`) con dos schemas independientes. No hay claves foráneas entre schemas; las referencias al menú se verifican mediante la API de `ms-menu`.

| Schema | Tablas de negocio |
|---|---|
| `menu` | `categoria`, `plato`, `menu_diario`, `menu_detalle`, `plantilla_menu`, `plantilla_detalle` |
| `pedido` | `cliente`, `pedido`, `pedido_detalle` |

Cada schema posee su propio historial `flyway_schema_history`. Flyway ejecuta las migraciones pendientes al iniciar los servicios con acceso a PostgreSQL; Hibernate valida las entidades mediante `ddl-auto=validate`.

### Variables de entorno

Obtener los datos de conexión autorizados en Supabase, sección **Connect**. Para el entorno utilizado en el proyecto se emplea **Session pooler** (puerto 5432), compatible con IPv4. La URL JDBC debe incluir `sslmode=require`.

Configurar las siguientes variables de entorno de usuario de Windows desde **Editar las variables de entorno de esta cuenta**, o establecerlas temporalmente en PowerShell.

| Variable | Valor |
|---|---|
| `DB_MENU_URL` | URL JDBC PostgreSQL autorizada |
| `DB_MENU_USERNAME` | Usuario autorizado para `menu` |
| `DB_MENU_PASSWORD` | Contraseña de ese usuario |
| `DB_PEDIDO_URL` | URL JDBC PostgreSQL autorizada |
| `DB_PEDIDO_USERNAME` | Usuario autorizado para `pedido` |
| `DB_PEDIDO_PASSWORD` | Contraseña de ese usuario |
| `MS_MENU_URL` | Opcional; por defecto `http://localhost:8081` |
| `MS_PEDIDO_URL` | Opcional; por defecto `http://localhost:8082` |

Formato de URL de ejemplo (reemplazar el host con el que entrega Supabase):

```text
jdbc:postgresql://<host-del-session-pooler>:5432/postgres?sslmode=require
```

Ejemplo de configuración temporal **en la terminal de ms-menu** (no ejecutar sin reemplazar los valores):

```powershell
$env:DB_MENU_URL = 'jdbc:postgresql://<host>:5432/postgres?sslmode=require'
$env:DB_MENU_USERNAME = '<usuario>'
$env:DB_MENU_PASSWORD = '<contraseña>'
```

En la terminal de `ms-pedido` se configuran de la misma forma las tres variables `DB_PEDIDO_*`. Las variables temporales solo se heredan por los procesos iniciados desde esa terminal. Si se configuran de forma persistente en Windows, abrir nuevas terminales o reiniciar VS Code para que las reconozca.

No guardar credenciales en archivos versionados, capturas, README ni commits. En un despliegue real deben utilizarse permisos mínimos por servicio y un mecanismo seguro de gestión de secretos.

### Migraciones

Cada servicio con base de datos guarda sus scripts SQL en `src/main/resources/db/migration/`. La migración V1 crea las tablas y V2 incorpora datos iniciales ficticios. En una base recién inicializada se esperan 6 categorías, 11 platos y 5 clientes; no se insertan pedidos ni menús diarios automáticamente.

No modificar migraciones ya aplicadas. Si es necesario cambiar la estructura, crear una nueva migración con la siguiente versión disponible.

## Ejecutar los microservicios

Abrir tres terminales PowerShell independientes, cada una inicialmente situada en la raíz `CasaJoJoApp`. Configurar las variables de entorno correspondientes antes de iniciar los servicios.

**Terminal 1 — ms-menu**

```powershell
cd backend\ms-menu
.\mvnw.cmd spring-boot:run
```

**Terminal 2 — ms-pedido**

```powershell
cd backend\ms-pedido
.\mvnw.cmd spring-boot:run
```

**Terminal 3 — ms-gateway**

```powershell
cd backend\ms-gateway
.\mvnw.cmd spring-boot:run
```

Esperar el inicio de cada servicio antes de utilizar sus endpoints. Los servicios `ms-menu` y `ms-pedido` utilizan Tomcat, mientras que el Gateway utiliza Reactor Netty. Se recomienda ejecutar mediante Maven Wrapper para que se carguen correctamente las dependencias.

Para detener cada proceso, utilizar `Ctrl + C`. Si es necesario limpiar compilaciones anteriores, ejecutar `.\mvnw.cmd clean spring-boot:run`.

## Enlaces de acceso rápido

### Swagger / OpenAPI

| Recurso | Enlace |
|---|---|
| **Swagger centralizado (recomendado)** | <http://localhost:8080/swagger-ui.html> |
| Swagger directo ms-menu | <http://localhost:8081/swagger-ui.html> |
| Swagger directo ms-pedido | <http://localhost:8082/swagger-ui.html> |
| OpenAPI ms-menu a través del Gateway | <http://localhost:8080/ms-menu/v3/api-docs> |
| OpenAPI ms-pedido a través del Gateway | <http://localhost:8080/ms-pedido/v3/api-docs> |

En Swagger centralizado, utilizar **Select a definition** para seleccionar `ms-menu` o `ms-pedido`, elegir un endpoint, pulsar **Try it out** y finalmente **Execute**. El servidor y el Request URL deben utilizar el puerto 8080 cuando se realizan consultas a través del Gateway.

### Estado de salud

| Servicio | Actuator |
|---|---|
| Gateway | <http://localhost:8080/actuator/health> |
| Menú | <http://localhost:8081/actuator/health> |
| Pedido | <http://localhost:8082/actuator/health> |

Respuesta esperada cuando el servicio está saludable: `{"status":"UP"}`. El estado del Gateway por sí solo no garantiza que los servicios de destino estén operativos.

### Consultas rápidas

- [Categorías](http://localhost:8080/api/categorias)
- [Platos](http://localhost:8080/api/platos)
- [Menús](http://localhost:8080/api/menus)
- [Clientes](http://localhost:8080/api/clientes)
- [Pedidos](http://localhost:8080/api/pedidos)

## Endpoints

Todas las rutas de negocio indicadas a continuación pueden utilizarse con la URL base `http://localhost:8080`. Los parámetros entre llaves deben sustituirse por identificadores reales; los parámetros después de `?` son parámetros de consulta.

### ms-menu — Categorías (7)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/categorias` | Listar categorías |
| GET | `/api/categorias/activas` | Listar categorías activas |
| GET | `/api/categorias/{idCategoria}` | Buscar por ID |
| POST | `/api/categorias` | Crear categoría |
| PUT | `/api/categorias/{idCategoria}` | Actualizar categoría |
| PATCH | `/api/categorias/{idCategoria}/estado?activo=true` | Cambiar estado |
| DELETE | `/api/categorias/{idCategoria}` | Desactivar categoría |

### ms-menu — Platos (9)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/platos` | Listar platos |
| GET | `/api/platos/disponibles` | Listar disponibles |
| GET | `/api/platos/{idPlato}` | Buscar por ID |
| GET | `/api/platos/categoria/{codigoCategoria}` | Listar por categoría |
| GET | `/api/platos/buscar?nombrePlato=Arroz` | Buscar por nombre |
| POST | `/api/platos` | Crear plato |
| PUT | `/api/platos/{idPlato}` | Actualizar plato |
| PATCH | `/api/platos/{idPlato}/disponibilidad?disponible=true` | Cambiar disponibilidad |
| DELETE | `/api/platos/{idPlato}` | Desactivar plato |

Códigos de categoría iniciales: `PROTEINA`, `FONDO`, `ACOMPAÑAMIENTO`, `ENSALADA`, `POSTRE`, `BEBIDA`.

### ms-menu — Menús diarios (11)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/menus` | Listar menús |
| GET | `/api/menus/{idMenu}` | Buscar por ID |
| GET | `/api/menus/fecha?fechaMenu=AAAA-MM-DD` | Buscar por fecha |
| GET | `/api/menus/publicado?fechaMenu=AAAA-MM-DD` | Buscar menú publicado |
| GET | `/api/menus/rango?fechaInicio=AAAA-MM-DD&fechaFin=AAAA-MM-DD` | Listar por rango |
| POST | `/api/menus` | Crear menú diario |
| POST | `/api/menus/plantilla/{idPlantilla}` | Crear menú desde plantilla |
| PUT | `/api/menus/{idMenu}` | Actualizar menú en borrador |
| PATCH | `/api/menus/{idMenu}/publicar` | Publicar menú |
| PATCH | `/api/menus/{idMenu}/cerrar` | Cerrar menú |
| DELETE | `/api/menus/{idMenu}` | Eliminar menú en borrador |

### ms-menu — Detalles de menú (8)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/menu-detalles` | Listar detalles |
| GET | `/api/menu-detalles/{idMenuDetalle}` | Buscar por ID |
| GET | `/api/menu-detalles/menu/{idMenu}` | Listar platos del menú |
| GET | `/api/menu-detalles/menu/{idMenu}/disponibles` | Listar platos disponibles del menú publicado |
| POST | `/api/menu-detalles` | Incorporar plato al menú |
| PUT | `/api/menu-detalles/{idMenuDetalle}` | Actualizar detalle |
| PATCH | `/api/menu-detalles/{idMenuDetalle}/disponibilidad?disponible=true` | Cambiar disponibilidad |
| DELETE | `/api/menu-detalles/{idMenuDetalle}` | Eliminar asociación |

### ms-menu — Plantillas (8)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/plantillas` | Listar plantillas |
| GET | `/api/plantillas/activas` | Listar activas |
| GET | `/api/plantillas/buscar?nombrePlantilla=Almuerzo` | Buscar por nombre |
| GET | `/api/plantillas/{idPlantilla}` | Buscar por ID |
| POST | `/api/plantillas` | Crear plantilla |
| PUT | `/api/plantillas/{idPlantilla}` | Actualizar plantilla |
| PATCH | `/api/plantillas/{idPlantilla}/estado?activo=true` | Cambiar estado |
| DELETE | `/api/plantillas/{idPlantilla}` | Desactivar plantilla |

### ms-menu — Detalles de plantilla (6)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/plantilla-detalles` | Listar detalles |
| GET | `/api/plantilla-detalles/{idPlantillaDetalle}` | Buscar por ID |
| GET | `/api/plantilla-detalles/plantilla/{idPlantilla}` | Listar platos de plantilla |
| POST | `/api/plantilla-detalles` | Incorporar plato |
| PUT | `/api/plantilla-detalles/{idPlantillaDetalle}` | Actualizar asociación |
| DELETE | `/api/plantilla-detalles/{idPlantillaDetalle}` | Eliminar asociación |

### ms-pedido — Clientes (10)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/clientes` | Listar clientes |
| GET | `/api/clientes/activos` | Listar activos |
| GET | `/api/clientes/{idCliente}` | Buscar por ID |
| GET | `/api/clientes/telefono/{telefono}` | Buscar por teléfono |
| GET | `/api/clientes/buscar?nombre=Juan` | Buscar por nombre |
| POST | `/api/clientes` | Crear cliente |
| POST | `/api/clientes/ingreso` | Identificar o registrar por teléfono |
| PUT | `/api/clientes/{idCliente}` | Actualizar cliente |
| PATCH | `/api/clientes/{idCliente}/estado?activo=true` | Cambiar estado |
| DELETE | `/api/clientes/{idCliente}` | Desactivar cliente |

### ms-pedido — Pedidos (12)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/pedidos` | Listar pedidos |
| GET | `/api/pedidos/{idPedido}` | Consultar detalle del pedido |
| GET | `/api/pedidos/estado/{estado}` | Listar por estado |
| GET | `/api/pedidos/cliente/{idCliente}` | Historial por cliente |
| GET | `/api/pedidos/jornada?fechaMenu=AAAA-MM-DD` | Listar por jornada |
| GET | `/api/pedidos/jornada/estado?fechaMenu=AAAA-MM-DD&estado=RECIBIDO` | Filtrar jornada y estado |
| GET | `/api/pedidos/operativos?fechaMenu=AAAA-MM-DD` | Listar pedidos operativos por jornada (hoy si se omite la fecha) |
| POST | `/api/pedidos` | Crear pedido |
| PUT | `/api/pedidos/{idPedido}` | Actualizar pedido |
| PATCH | `/api/pedidos/{idPedido}/estado?estado=EN_PREPARACION` | Avanzar estado |
| PATCH | `/api/pedidos/{idPedido}/cancelar` | Cancelar pedido |
| DELETE | `/api/pedidos/{idPedido}` | Cancelación lógica |

### Códigos HTTP habituales

| Código | Significado |
|---|---|
| 200 | Consulta o actualización exitosa |
| 201 | Recurso creado |
| 204 | Eliminación o desactivación exitosa sin cuerpo |
| 400 | Validación o regla de negocio incumplida |
| 404 | Recurso inexistente |
| 409 | Conflicto (por ejemplo, un teléfono duplicado) |
| 503 | Servicio externo no disponible (por ejemplo, ms-pedido no logra consultar ms-menu) |

Los esquemas completos de solicitudes y respuestas se encuentran en Swagger UI. El endpoint de ingreso de cliente responde 200; los demás POST de creación normalmente responden 201.

## Ejemplos de uso en Swagger

### Flujo de demostración: publicar un menú y crear un pedido

> Utilizar datos ficticios. Las fechas y los IDs de los siguientes JSON son ejemplos: sustituirlos por los valores reales devueltos por la API y por una jornada válida al momento de la demostración. No ejecutar POST duplicados sobre una jornada que ya tiene menú.

**1. Crear un menú diario** — `ms-menu`, `POST /api/menus`.

```json
{
  "fechaMenu": "2026-11-30"
}
```

Guardar el `idMenu` devuelto. El menú se crea en estado `BORRADOR`.

**2. Incorporar platos** — `POST /api/menu-detalles` (repetir para cada plato).

```json
{
  "idMenu": 3,
  "idPlato": 1,
  "precioMenu": 4000,
  "disponible": true
}
```

Para el ejemplo de pedido, incorporar también el plato 6 (Arroz Primavera, $1.500) y el plato 9 (Ensalada Chilena, $1.200). Comprobar previamente que esos IDs correspondan a los platos de la base actual.

**3. Publicar el menú** — `PATCH /api/menus/{idMenu}/publicar`. No requiere cuerpo. Consultar luego `GET /api/menu-detalles/menu/{idMenu}/disponibles` y guardar los `idMenuDetalle` reales. El menú debe contener al menos un detalle disponible de un plato disponible y categoría activa.

**4. Identificar o registrar al cliente** — `ms-pedido`, `POST /api/clientes/ingreso`.

```json
{
  "nombre": "Juan Pérez",
  "telefono": "+56900000001",
  "activo": true
}
```

Con un cliente activo ya existente, este endpoint devuelve su información. El teléfono es ficticio y el endpoint no constituye autenticación segura.

**5. Crear un pedido** — `POST /api/pedidos`.

```json
{
  "idCliente": 1,
  "idMenu": 3,
  "fechaMenu": "2026-11-30",
  "tipoCombinacion": "ESTANDAR",
  "porcionDobleEnsalada": false,
  "horaRetiro": "13:00",
  "observaciones": "Sin sal en la ensalada",
  "detalles": [
    { "idMenuDetalle": 3, "cantidad": 1 },
    { "idMenuDetalle": 4, "cantidad": 1 },
    { "idMenuDetalle": 5, "cantidad": 1 }
  ]
}
```

Si los tres detalles corresponden a los precios anteriores, el total esperado es $6.700. El backend obtiene los precios desde `ms-menu` y calcula el total; no se envía `precioTotal` en el request. La respuesta incluye el `idPedido`, el estado `RECIBIDO`, los datos del cliente y los detalles con subtotales. Consultar el pedido creado mediante `GET /api/pedidos/{idPedido}`.

**6. Actualizar o cancelar antes de iniciar la preparación.** Utilizar `PUT /api/pedidos/{idPedido}` con el cuerpo completo del pedido y sus cantidades actualizadas. Mantener el mismo cliente, menú y fecha. La actualización y cancelación están permitidas si el pedido está `RECIBIDO` y no se ha alcanzado el límite de las 12:00 de su jornada (hora de Chile).

**7. Avanzar estados** — `PATCH /api/pedidos/{idPedido}/estado`, parámetro `estado`.

```mermaid
stateDiagram-v2
    [*] --> RECIBIDO
    RECIBIDO --> EN_PREPARACION
    EN_PREPARACION --> LISTO
    LISTO --> ENTREGADO
    RECIBIDO --> CANCELADO: Antes del límite de edición
```

No se permite retroceder estados. La cancelación lógica también está disponible mediante `PATCH /api/pedidos/{idPedido}/cancelar` o `DELETE /api/pedidos/{idPedido}` bajo la misma regla.

### Reglas relevantes del backend

- El menú debe estar publicado para la fecha solicitada y sus platos deben estar disponibles.
- La cantidad de cada detalle debe ser positiva; no se permiten IDs de detalle duplicados en un mismo pedido.
- El precio unitario se toma de `precioMenu` del detalle del menú, no del precio general del catálogo.
- Las horas de retiro válidas están entre 09:00 y 15:00, inclusive. No se admiten jornadas pasadas ni horarios de retiro ya transcurridos en la jornada actual.
- Un pedido se identifica como masivo cuando la suma de sus cantidades supera cinco unidades.
- El teléfono del cliente se normaliza al formato chileno `+569XXXXXXXX`.
- Los tipos de combinación aceptados son `ESTANDAR`, `DOBLE_PROTEINA`, `DOBLE_ACOMPANAMIENTO` y `SOLO_ENSALADA`. La validación completa de la correspondencia entre tipo, categorías y porción doble queda pendiente de coordinación con la aplicación móvil.

## Pruebas y cobertura

Desde la raíz del repositorio, abrir una terminal por microservicio o ejecutar los siguientes bloques individualmente. No se requiere iniciar Supabase ni los otros servicios para las pruebas unitarias de negocio y la prueba de contexto del Gateway actualmente implementadas.

**ms-menu**

```powershell
cd backend\ms-menu
.\mvnw.cmd clean test
Start-Process .\target\site\jacoco\index.html
```

**ms-pedido**

```powershell
cd backend\ms-pedido
.\mvnw.cmd clean test
Start-Process .\target\site\jacoco\index.html
```

**ms-gateway**

```powershell
cd backend\ms-gateway
.\mvnw.cmd clean test
```

Cada bloque supone que la terminal comienza en la raíz del repositorio. Detener un servicio en ejecución antes de limpiar su directorio `target`.

### Resultados registrados durante el desarrollo

| Servicio | Pruebas aprobadas | Cobertura de instrucciones global | Cobertura de ramas global | Cobertura de instrucciones en `service` |
|---|---:|---:|---:|---:|
| ms-menu | 151 | 82% | 99% | 100% |
| ms-pedido | 186 | 85% | 98% | 100% |
| ms-gateway | 1 | No medida | No medida | No aplica |
| **Total** | **338** | — | — | — |

Resultados de las ejecuciones reportadas durante el desarrollo, no de una nueva ejecución conjunta. Los servicios con lógica de negocio alcanzaron además el 100% de cobertura de ramas en el paquete `service`. Los reportes JaCoCo se generan en `target/site/jacoco/index.html` para `ms-menu` y `ms-pedido`.

La prueba `contextLoads` del Gateway comprueba la carga del contexto Spring. El enrutamiento y la carga de Swagger se verificaron manualmente; no se implementó una suite automatizada de enrutamiento ni se configuró JaCoCo para este componente de infraestructura.

También se realizaron pruebas manuales de creación y modificación de clientes y pedidos, cambios de estado, cancelación, validación de disponibilidad, comunicación entre servicios y persistencia en Supabase. Los datos temporales usados en esas pruebas se limpiaron tras su comprobación.

**Importante:** la cobertura del backend no reemplaza el requisito académico de al menos 80% de cobertura del código lógico de Android (por ejemplo, ViewModel y Repository). Esa cobertura se debe medir por separado.

## Integración con Android

La aplicación debe consumir los endpoints de negocio a través de Retrofit utilizando el Gateway como URL base. En el emulador estándar de Android Studio, la dirección propuesta para acceder al equipo anfitrión es:

```text
http://10.0.2.2:8080/
```

`localhost` dentro del emulador corresponde al propio dispositivo virtual. En un dispositivo físico, utilizar la IP de red local del equipo que ejecuta el backend y verificar la conectividad y el firewall. El uso de HTTP sin cifrado debe limitarse al entorno de desarrollo y configurarse en Android si corresponde; producción requiere HTTPS.

Flujo de consulta del menú para Retrofit:

1. `GET /api/menus/publicado?fechaMenu=AAAA-MM-DD`.
2. Obtener el `idMenu` de la respuesta.
3. `GET /api/menu-detalles/menu/{idMenu}/disponibles`.
4. Utilizar `idMenuDetalle` al crear pedidos y `precioMenu` para mostrar el precio del plato en la jornada.

No se configuró CORS en el Gateway porque Android nativo y Swagger del mismo origen no lo necesitan. Si se incorpora un frontend web de otro origen, configurar exclusivamente los orígenes autorizados.

## Estado y trabajo pendiente

- [x] Reorganización del repositorio en `android` y `backend`.
- [x] Implementación e integración en `main` de los tres microservicios.
- [x] PostgreSQL en Supabase y migraciones Flyway independientes.
- [x] Comunicación HTTP entre `ms-pedido` y `ms-menu`.
- [x] Enrutamiento del Gateway y Swagger centralizado.
- [x] Pruebas de backend ejecutadas durante el desarrollo.
- [ ] Completar y verificar integración CRUD con Android mediante Retrofit.
- [ ] Verificar persistencia local y flujos de la aplicación móvil.
- [ ] Implementar o verificar consumo de la API externa y su integración visual.
- [ ] Medir y alcanzar la cobertura exigida de la lógica Android.
- [ ] Generar el APK firmado y completar la evidencia académica correspondiente.
- [ ] Completar nombres de integrantes, documentación de la API externa y evidencias de colaboración en Trello y GitHub.

### Alcance actual

El backend se encuentra orientado al desarrollo y demostración académica con datos ficticios. No se ha completado una capa de autenticación y autorización de producción; los roles y el ingreso por teléfono no deben considerarse mecanismos de seguridad suficientes. Los clientes por convenio de empresa quedan fuera del sprint actual. No se debe exponer el Gateway o los endpoints administrativos públicamente sin las medidas de seguridad correspondientes.
