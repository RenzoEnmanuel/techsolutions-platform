# TechSolutions Platform

Plataforma web para pymes peruanas que integra **ventas, inventario y reportes financieros**. Es el proyecto de evaluación final del curso de Patrones de Diseño de Software: aplica **7 patrones de diseño** (2 estructurales y 5 de comportamiento) y documenta además la asignación de responsabilidad GRASP **Creador** dentro del módulo de pedidos.

| **Integrantes** | Jogeiber Eduardo Cardona Useche, Daniel Eduardo Pernia Zambrano, Oscar Luis Osorio Dextre, Leydi Giudelia Vargas Torres, Renzo Enmanuel Coaguila Palacios, Nolberto Perez Sullcapuma |
| **Prototipo en Figma** | https://www.figma.com/design/DeAvt1eDZMVl6sfmug354O/Prototipo?node-id=0-1&m=dev&t=Wd76zMzhteySsYoP-1 |
| **Informe de pruebas de usabilidad** | COMPLETAR: enlace o ruta al documento |
| **Tecnologías** | Java 17, Spring Boot 3.4, Maven, React 18, Vite |

---

## 1. Problema y solución

TechSolutions S.A. desarrolla soluciones tecnológicas para pymes. Las pymes peruanas enfrentan siete problemas comunes en su gestión diaria. Cada uno se resolvió con un patrón de diseño:

| Problema del cliente | Solución en la plataforma | Patrón | Responsable |
|---|---|---|---|
| Cada cliente usa pasarelas de pago distintas (PayPal, Yape, Plin) y son técnicamente incompatibles | Un adaptador por pasarela, todos detrás de una interfaz común | **Adapter** | Daniel |
| Los reportes financieros son sensibles y no hay control de accesos | Un proxy valida la sesión y el rol antes de generar el reporte | **Proxy** | Nolberto |
| Se pierden ventas por no reponer a tiempo | Alertas automáticas cuando el stock cae bajo el mínimo de cada producto o se agota | **Observer** | Jogeiber |
| No hay registro ordenado de las acciones sobre pedidos ni forma de revertir errores | Las acciones son comandos con historial, cada pedido crea sus propias líneas y puede volver a un estado anterior | **Command**, **Memento** y GRASP **Creador** | Oscar |
| Las políticas de precios son rígidas | Estrategias de precio intercambiables desde la configuración | **Strategy** | Renzo |
| Los catálogos grandes son lentos y poco amigables | Recorrido con iterador, paginación y filtros de búsqueda | **Iterator** | Leydi |

---

## 2. Requisitos funcionales y dónde se cumplen

| RF | Requisito | Dónde se implementa | Dónde verlo en la aplicación |
|---|---|---|---|
| RF1 | Integrar PayPal, Yape y Plin con un adaptador común | `PaymentGateway`, `PayPalAdapter`, `YapeAdapter`, `PlinAdapter` | **Pagos** |
| RF2 | El administrador habilita o deshabilita pasarelas | `PaymentService.setEnabled` | **Configuración** (rol Administrador) |
| RF3 | Un proxy valida credenciales y roles para los reportes | `ReportServiceProxy` | **Reportes** |
| RF4 | Solo Gerente o Contador acceden a reportes completos | `ReportServiceProxy.ALLOWED_ROLES` | **Reportes** entrando con distintos usuarios |
| RF5 | Notificar a Gerente y Compras cuando el stock baja del mínimo o se agota | `InventoryService`, `LowStockNotificationObserver`, `Product.isOutOfStock` | **Inventario** → Mis notificaciones |
| RF6 | Stock mínimo configurable por producto | `Product.minStock`, `InventoryService.updateMinStock` | **Inventario** → columna Mínimo |
| RF7 | Acciones de pedido como comandos con historial | `OrderCommand` y sus 4 implementaciones, `OrderHistory`, `Order.addItem` (Creador) | **Pedidos** → Historial |
| RF8 | Revertir un pedido restaurando un memento | `Order.Memento`, `Order.save/restore`, `OrderHistory.undoLast` | **Pedidos** → Deshacer última acción |
| RF9 | Estrategias de precio: estándar, descuento y dinámico | `PricingStrategy` y sus 3 implementaciones | **Catálogo** y **Configuración** |
| RF10 | El administrador elige la estrategia de precios | `PricingController` (solo Administrador), `PricingService.select` | **Configuración** |
| RF11 | Recorrer el catálogo con iterador, paginación y filtros | `ProductCatalog`, `FilteredProductIterator`, `CatalogService` | **Catálogo** |
| RF12 | Mostrar productos sin exponer la estructura interna | `ProductCatalog` solo entrega iteradores, y estos no permiten borrar | **Catálogo** |

---

## 3. Patrones de diseño aplicados

### 3.1 Adapter (estructural) — pasarelas de pago
**Problema:** PayPal, Yape y Plin tienen interfaces incompatibles entre sí.

| PayPal | Yape | Plin |
|---|---|---|
| `createOrder(moneda, monto, correo)` | `sendPayment(celular, céntimos, nota)` | `transferir(celular, monto)` |
| Monto como texto (`"10.50"`) | Monto entero en céntimos | Monto `BigDecimal` |
| Responde `status` | Responde `approved` | Responde un código numérico |

**Implementación** (paquete `payment`):
- **Target:** `PaymentGateway`, con un único método `pay`.
- **Adaptees:** `PayPalClient`, `YapeClient`, `PlinClient` (en `payment/external`), simulaciones de librerías de terceros.
- **Adapters:** `PayPalAdapter`, `YapeAdapter`, `PlinAdapter`. Traducen la solicitud y la respuesta.
- **Cliente:** `PaymentService`, que paga sin saber qué pasarela hay detrás.

Agregar una nueva pasarela solo requiere crear un adaptador con `@Component`.

### 3.2 Proxy (estructural) — control de acceso a reportes
**Problema:** los reportes financieros no deben ser accesibles para cualquiera.

**Implementación** (paquete `report`), un *proxy de protección*:
- **Subject:** `ReportService`.
- **RealSubject:** `RealReportService`, que calcula el reporte y no valida nada. No es un bean de Spring: solo existe dentro del proxy.
- **Proxy:** `ReportServiceProxy`. Valida la sesión (401), valida el rol (403), registra cada intento en el log y solo entonces delega.
- **Ensamblaje:** `ReportConfig` entrega únicamente el proxy al resto del sistema.

### 3.3 Observer (comportamiento) — alertas de stock
**Problema:** se pierden ventas por no reponer productos a tiempo.

**Implementación** (paquete `inventory`):
- **Subject:** `InventoryService`, con `attach`, `detach` y notificación a sus observadores (`notifyIfWorse`).
- **Observer:** `StockObserver`.
- **Observadores concretos:** `LowStockNotificationObserver` (crea notificaciones para los usuarios con rol Gerente y Compras) y `LogStockObserver` (escribe la alerta en el log del servidor).

**Estados de stock** (definidos en `Product`):

| Estado | Condición | Etiqueta en pantalla |
|---|---|---|
| Disponible | `stock >= minStock` y `stock > 0` | Disponible |
| Stock bajo | `stock < minStock` (`isLowStock`) | Stock bajo |
| Sin stock | `stock == 0` (`isOutOfStock`) | Sin stock |

Se avisa cuando un producto **pasa** a stock bajo o **pasa** a sin stock, para no repetir alertas. Si un producto ya estaba en stock bajo y llega a 0, se envía una segunda alerta distinta ("Sin stock: ... se agotó"). Si un observador falla, los demás igual reciben el aviso.

### 3.4 Command (comportamiento) — acciones de pedido
**Problema:** no hay un registro ordenado de lo que se hace con los pedidos.

**Implementación** (paquete `order`):
- **Command:** `OrderCommand` (`execute`, `description`, `revertSideEffects`).
- **Comandos concretos:** `CreateOrderCommand`, `ApplyDiscountCommand`, `ProcessOrderCommand`, `CancelOrderCommand`.
- **Invoker:** `OrderHistory`, que ejecuta los comandos y los registra.

`ProcessOrderCommand` revisa el stock (si el producto está agotado responde "Sin stock para ..."), cobra con la pasarela elegida (Adapter) y descuenta el inventario (lo que puede disparar el Observer).

#### 3.4.1 GRASP Creador — líneas de pedido (parte de Command)
**Propósito:** asignar la creación de un objeto a la clase que tiene una relación cercana con él, por ejemplo, porque lo contiene.

**Aplicación** (paquete `order`, dentro de la creación del pedido que hace `CreateOrderCommand`):
- **Creador:** `Order`, porque mantiene la colección de líneas que componen el pedido.
- **Objeto creado:** `OrderItem`.
- **Responsabilidad:** `Order.addItem(...)` construye la línea y la agrega a su colección. Además valida que la cantidad sea mayor a cero y que el pedido siga editable.
- **Coordinación:** `CreateOrderCommand` busca cada producto y calcula su precio mediante `PricingService`; luego llama a `order.addItem(...)` y guarda el pedido en `OrderRepository`.

Así, el comando coordina el caso de uso y el pedido crea los elementos que contiene. El constructor existente que recibe una lista de `OrderItem` se conserva para compatibilidad con los usos actuales.

### 3.5 Memento (comportamiento) — revertir pedidos
**Problema:** los usuarios necesitan "deshacer" cambios críticos sin errores.

**Implementación** (paquete `order`):
- **Originator:** `Order`, con `save()` y `restore()`.
- **Memento:** `Order.Memento`, una clase interna con campos privados: solo `Order` puede leer su contenido.
- **Caretaker:** `OrderHistory`, que guarda un memento **antes** de cada comando.

Al deshacer: (1) el comando revierte sus efectos externos (por ejemplo, devuelve el stock) y (2) se restaura el memento del pedido. Se deshace en orden inverso.

### 3.6 Strategy (comportamiento) — políticas de precios
**Problema:** las pymes necesitan precios flexibles.

**Implementación** (paquete `pricing`):
- **Strategy:** `PricingStrategy`.
- **Estrategias:** `StandardPricing` (precio base), `PercentageDiscountPricing` (descuento configurable en `application.properties`, 10 % por defecto) y `DynamicPricing` (+10 % con stock bajo, -5 % con exceso de stock, +5 % en noviembre y diciembre).
- **Context:** `PricingService`, que guarda la estrategia activa y permite cambiarla en caliente.

### 3.7 Iterator (comportamiento) — catálogo de productos
**Problema:** los catálogos grandes son lentos y poco amigables.

**Implementación** (paquete `catalog`):
- **Aggregate:** `ProductCatalog` (implementa `Iterable<Product>`). Guarda sus productos en privado y solo entrega iteradores.
- **Iterator concreto:** `FilteredProductIterator`, que salta los productos que no cumplen el filtro (`ProductFilter`) y no permite eliminar elementos.
- **Cliente:** `CatalogService`, que arma cada página consumiendo el iterador.

---

## 4. Arquitectura

**Backend:** API REST con Spring Boot. **Frontend:** aplicación de una sola página en React. **Persistencia:** en memoria (ver las limitaciones en la sección 10).

```
techsolutions-platform/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/pe/techsolutions/platform/
│       │   ├── auth/           Login, sesiones, BCrypt y control de roles
│       │   ├── catalog/        Iterator: productos, filtros y paginación
│       │   ├── common/         Excepciones y manejo central de errores
│       │   ├── inventory/      Observer: stock y alertas
│       │   ├── notification/   Notificaciones por usuario
│       │   ├── order/          Command, Memento y GRASP Creador: pedidos y líneas
│       │   ├── payment/        Adapter: pasarelas (y payment/external)
│       │   ├── pricing/        Strategy: políticas de precio
│       │   ├── report/         Proxy: reportes financieros protegidos
│       │   └── user/           Usuarios y roles
│       └── test/               Pruebas unitarias y de integración
└── frontend/
    └── src/
        ├── api/                Cliente HTTP (agrega el token a cada petición)
        ├── auth/               Contexto de sesión
        └── pages/              Pantallas: Login, Catálogo, Pedidos, Inventario,
                                Pagos, Reportes y Configuración
```

---

## 5. Instalación y ejecución

### Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 17 o superior |
| Maven | 3.9 o superior |
| Node.js | 18 o superior |
| Git | cualquiera |

## 5. Instalación y ejecución

**Requisitos:** Java 17 o superior, Maven 3.9 o superior, Node.js 18 o superior y VS Code.

### Paso 1: abrir el proyecto
1. Descargar el ZIP desde GitHub (**Code > Download ZIP**) y extraerlo.
2. En VS Code: **File > Open Folder** y elegir la carpeta que contiene `backend` y `frontend`.

### Paso 2: encender el backend
Clic derecho en `backend` > **Open in Integrated Terminal**:
```bash
mvn spring-boot:run
```
Esperar el mensaje `Started TechSolutionsApplication`.

*Alternativa:* abrir `TechSolutionsApplication.java` y pulsar **Run**
(requiere *Extension Pack for Java*).

### Paso 3: encender el frontend
Clic derecho en `frontend` > **Open in Integrated Terminal**:
```bash
npm install
npm run dev
```
Esperar el mensaje `Local: http://localhost:5173/`.

### Paso 4: ingresar
Abrir http://localhost:5173 e ingresar con `admin` / `admin123`.

**Importante:** mantener las dos terminales abiertas. Para apagar, usar **Ctrl + C**.

### Paso 2 opcional 

```bash
# 1. Clonar el repositorio
git clone COMPLETAR_URL_DEL_REPOSITORIO
cd techsolutions-platform

# 2. Backend (terminal 1)
cd backend
mvn spring-boot:run

# 3. Frontend (terminal 2)
cd frontend
npm install
npm run dev
```

Abre **http://localhost:5173** en el navegador.

> **Puerto:** el backend escucha en el **8081** (`server.port` en `backend/src/main/resources/application.properties`). El frontend redirige las llamadas `/api` a ese puerto mediante `frontend/vite.config.js`. Si cambias el puerto del backend, cambia también el del proxy.

Para comprobar que el backend responde: http://localhost:8081/api/health

---

## 6. Usuarios de demostración

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Gerente | `gerente` | `gerente123` |
| Contador | `contador` | `contador123` |
| Compras | `compras` | `compras123` |
| Vendedor | `vendedor` | `vendedor123` |

La pantalla de login incluye estos usuarios: al pulsar uno, rellena los campos.

| Rol | Qué puede hacer |
|---|---|
| Administrador | Configurar estrategia de precios y pasarelas, operar pedidos |
| Gerente | Ver reportes, operar pedidos, recibir alertas de stock |
| Contador | Ver reportes, ver pedidos |
| Compras | Recibir alertas de stock, ver pedidos |
| Vendedor | Operar pedidos |

---

## 7. Pruebas

```bash
cd backend
mvn test
```

Resultado esperado: **154 pruebas, 0 fallos**. Hay dos tipos:
- **Unitarias:** prueban cada patrón de forma aislada (por ejemplo, que el proxy nunca llame al objeto real cuando deniega el acceso, o que el observador avise "Sin stock" cuando un producto se agota).
- **De integración** (`MockMvc`): arrancan la aplicación y prueban los endpoints reales, incluyendo permisos por rol.

Para ejecutar una sola clase de pruebas:

```bash
mvn test "-Dtest=OrderServiceTest"
```

El frontend no tiene pruebas automáticas; se validó con pruebas de usabilidad (ver la sección 11).

---

## 8. API REST

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/health` | Público | Estado de la API |
| POST | `/api/auth/login` | Público | Iniciar sesión |
| GET | `/api/auth/me` | Con sesión | Usuario de la sesión |
| POST | `/api/auth/logout` | Con sesión | Cerrar sesión |
| GET | `/api/products?search=&category=&page=&size=` | Público | Catálogo paginado con filtros (Iterator) |
| GET | `/api/products/categories` | Público | Categorías disponibles |
| GET | `/api/pricing` | Público | Estrategia de precios activa y disponibles |
| PUT | `/api/pricing` | Administrador | Cambiar la estrategia de precios |
| GET | `/api/inventory` | Público | Inventario completo |
| PUT | `/api/inventory/{id}/stock` | Público | Cambiar el stock de un producto |
| PUT | `/api/inventory/{id}/min-stock` | Público | Cambiar el stock mínimo de un producto |
| GET | `/api/notifications` | Con sesión | Notificaciones del usuario de la sesión |
| GET | `/api/payments/gateways` | Público | Pasarelas y su estado |
| PUT | `/api/payments/gateways/{code}` | Administrador | Habilitar o deshabilitar una pasarela |
| POST | `/api/payments` | Público | Procesar un pago (Adapter) |
| GET | `/api/reports/financial` | Gerente o Contador | Reporte financiero (Proxy) |
| GET | `/api/orders` | Con sesión | Listar pedidos |
| GET | `/api/orders/{id}` | Con sesión | Detalle de un pedido |
| POST | `/api/orders` | Admin, Gerente, Vendedor | Crear pedido |
| POST | `/api/orders/{id}/discount` | Admin, Gerente, Vendedor | Aplicar descuento |
| POST | `/api/orders/{id}/process` | Admin, Gerente, Vendedor | Procesar y pagar |
| POST | `/api/orders/{id}/cancel` | Admin, Gerente, Vendedor | Cancelar |
| POST | `/api/orders/{id}/undo` | Admin, Gerente, Vendedor | Deshacer la última acción |

Los endpoints con acceso restringido esperan el encabezado `Authorization: Bearer <token>`. Los errores se devuelven como `{"error": "mensaje"}` con el código HTTP correspondiente (400, 401, 403, 404 o 409).

---

## 9. Guía rápida para recorrer la aplicación

1. **Iterator:** en **Catálogo**, busca "usb", filtra por categoría y cambia de página.
2. **Strategy:** entra como `admin`, ve a **Configuración**, elige "Descuento del 10%" y mira el **Catálogo**: los precios cambian y el original aparece tachado.
3. **Command, Creador y Memento:** entra como `vendedor`, crea un pedido en **Pedidos** (las líneas las crea el propio pedido), aplícale un descuento y pulsa **Deshacer última acción**. Revisa el historial.
4. **Adapter:** procesa el pedido pagando con Yape (celular `987654321`). Luego prueba con PayPal (correo `cliente@correo.com`) y con Plin. Las tres pasarelas se usan igual.
5. **Observer:** entra como `gerente`, ve a **Inventario** y baja el stock de un producto por debajo de su mínimo: llega la alerta "Stock bajo". Luego ponlo en 0: la etiqueta cambia a "Sin stock" y llega la alerta "Sin stock". También puedes procesar un pedido de 35 "Mouse inalámbrico" con PayPal: el stock cae bajo el mínimo.
6. **Proxy:** entra como `gerente` o `contador` y abre **Reportes**: se ve el reporte. Entra como `vendedor` o `admin`: aparece "Acceso denegado". En la terminal del backend queda registrado cada intento.

---

## 10. Decisiones de diseño y limitaciones

- **Sin base de datos:** los datos viven en memoria y vuelven al estado inicial al reiniciar el backend. Se eligió así para concentrar el proyecto en los patrones de diseño.
- **Pasarelas simuladas:** `PayPalClient`, `YapeClient` y `PlinClient` no se conectan a los servicios reales. Sus límites (Yape S/ 500, Plin S/ 1000) y sus reglas son inventados para poder probar. En un sistema real solo cambiaría el interior de esas clases.
- **Reembolsos simulados:** al deshacer un pedido procesado se devuelve el stock, pero el reembolso del pago no se solicita a ninguna pasarela.
- **Sesiones en memoria:** se pierden al reiniciar el backend y no caducan.
- **Contraseñas de demostración en el código:** se guardan cifradas con BCrypt al arrancar, pero provienen de constantes. En un sistema real vendrían de una base de datos.
- **Alcance del control de acceso:** están protegidos los reportes, la configuración, los pedidos y las notificaciones. Los endpoints de catálogo, inventario y pagos siguen abiertos, porque los requisitos no piden restringirlos.
- **Interpretación de RF4:** solo el Gerente y el Contador acceden al reporte; el resto de roles recibe "acceso denegado".
- **Producto agotado:** un producto con stock 0 se muestra como "Sin stock" en Catálogo, Inventario y Pedidos, y no se puede agregar al carrito de un pedido nuevo.

---

## 11. Diseño y pruebas de usabilidad

- **Wireframes y prototipo interactivo (Figma):** COMPLETAR enlace.
- **Informe de pruebas de usabilidad:** COMPLETAR enlace o ruta.

**Mejoras realizadas tras las pruebas de usuario:** COMPLETAR. Lista de problemas detectados y cambios hechos, por ejemplo:

| Problema detectado | Solución aplicada |
|---|---|
| Un producto con stock 0 aparecía como "Stock bajo" | Se agregó el estado "Sin stock" en pantallas, notificaciones y pedidos |
| COMPLETAR | COMPLETAR |

---

## 12. Mejoras futuras

- Persistencia en base de datos (por ejemplo, PostgreSQL con Spring Data JPA).
- Autenticación con JWT con caducidad, y control de acceso en todos los endpoints.
- Integración real con las APIs de las pasarelas, incluyendo reembolsos.
- Venta de pedidos en el reporte financiero (ingresos por período).
- Pruebas automáticas del frontend.