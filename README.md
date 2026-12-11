# ☕ SOLED

## Proyecto Final — Bases de Datos IV

**Alacena Soled** es una aplicación web Full-Stack orientada al control inteligente de alacena, inventario de materias primas, alertas de caducidad y gestión de órdenes de resurtido para la cafetería de especialidad **“Soled”**.

## Objetivo

Implementar un sistema web con arquitectura MVC en capas, base de datos NoSQL orientada a documentos en MongoDB, operaciones CRUD completas, consultas personalizadas (`@Query`), referencias, subdocumentos embebidos, indexación y reportes estadísticos mediante Aggregation Pipeline.

## Tecnologías

| Tecnología | Versión o función |
|---|---|
| Java | JDK 25 |
| Spring Boot | 4.1.3 |
| Spring Data MongoDB | Persistencia, `@Query` y `@Aggregation` |
| MongoDB | 8.0 (Contenedor Docker) |
| Thymeleaf | Motor de plantillas HTML (`th:fragment`) |
| Bootstrap | 5 (Diseño responsivo y modales) |
| FontAwesome & SweetAlert2 | Iconografía editorial y alertas interactivas |
| Maven Wrapper | Compilación y empaquetado (`./mvnw`) |

## Funcionalidades

- **Panel de Inicio (`/`):** Indicadores en tiempo real de insumos totales, alertas de stock bajo (`stock <= stockMinimo`), alertas de vencimiento próximo (7 días), carrusel con accesos directos filtrados y tabla de Atención Prioritaria.
- **Gestión de Alacena (`/productos`):** Operaciones CRUD completas (crear, consultar, editar existencias/caducidades y eliminar con confirmación SweetAlert2) y buscador dinámico individual o combinado por categoría, estado de alerta y ubicación/etiqueta.
- **Compras y Resurtido (`/pedidos`):** Registro de órdenes de compra con múltiples insumos embebidos, cálculo automático de subtotales, incremento inmediato de existencias en la alacena al confirmar la orden y actualización de estado (`PENDIENTE`, `RECIBIDO`, `CANCELADO`).
- **Resumen Estadístico (`/reportes`):** Reporte financiero consolidado por categoría calculado en tiempo real mediante Aggregation Pipeline.

## Arquitectura

El backend está organizado siguiendo el patrón **MVC en Capas**:
- `model`: Documentos principales (`Producto`, `Cliente`, `Pedido`) y subdocumento embebido (`DetallePedido`).
- `dto`: Objetos de transferencia de datos para reportes (`ReporteCategoriaDTO`).
- `repository`: Interfaces `MongoRepository` con consultas nativas `@Query` y `@Aggregation`.
- `service`: Lógica de negocio, validación de alertas y control automático de existencias.
- `controller`: Controladores web que conectan los servicios con las vistas Thymeleaf.

Las vistas utilizan plantillas reutilizables (`fragments/base.html`) y recursos estáticos CSS/JS.

## Base de datos

Base de datos: `cafeteria_soled_db`.

| Colección | Descripción | Documentos iniciales |
|---|---|---:|
| `productos` | Catálogo de insumos, existencias, mínimos y fechas de caducidad | 18 |
| `clientes` | Directorio de proveedores y contactos de abastecimiento | 15 |
| `pedidos` | Órdenes de compra y resurtido con detalle histórico | 15 |
| **Total** | | **48** |

### Estructura de las Colecciones (Esquema de Documentos)

#### Colección `productos`
| Campo | Tipo de dato | Descripción |
|---|---|---|
| `_id` | `ObjectId` | Identificador único generado por MongoDB |
| `codigo` | `String` | Clave interna única del insumo (`INS-001` a `INS-018`) |
| `nombre` | `String` | Nombre comercial del insumo |
| `categoria` | `String` | Categoría (`Granos y Cafe`, `Lacteos y Refrigerados`, `Jarabes y Endulzantes`, `Reposteria y Secos`, `Desechables y Empaque`) |
| `presentacion` | `String` | Unidad o empaque de compra (`Bolsa 1 kg`, `Caja 1 L`, etc.) |
| `precio` | `Double` | Costo unitario de compra |
| `stock` | `Integer` | Existencia física actual en alacena |
| `stockMinimo` | `Integer` | Punto de reorden para disparar alerta de compra |
| `fechaCaducidad` | `LocalDate` | Fecha de vencimiento para control de mermas |
| `disponible` | `Boolean` | Estado activo del insumo en catálogo |
| `ingredientes` | `Array<String>` | Etiquetas de ubicación física en anaquel y notas operativas |

#### Colección `clientes` (Proveedores)
| Campo | Tipo de dato | Descripción |
|---|---|---|
| `_id` | `ObjectId` | Identificador único del proveedor |
| `nombre` | `String` | Razón social o nombre del proveedor |
| `correo` | `String` | Correo electrónico único de contacto |
| `telefono` | `String` | Teléfono comercial |
| `puntosAcumulados` | `Integer` | Historial de entregas o puntaje comercial |
| `fechaRegistro` | `LocalDate` | Fecha de alta en el directorio |

#### Colección `pedidos` y Subdocumento Embebido `DetallePedido`
| Campo | Tipo de dato | Descripción |
|---|---|---|
| `_id` | `ObjectId` | Identificador único de la orden de compra |
| `clienteId` | `String` | Referencia al `_id` del proveedor en `clientes` |
| `fecha` | `LocalDateTime` | Fecha y hora de emisión de la orden |
| `estado` | `String` | Estado actual (`PENDIENTE`, `RECIBIDO`, `CANCELADO`) |
| `total` | `Double` | Monto total de la orden de resurtido |
| `detalles` | `Array<DetallePedido>` | Arreglo de subdocumentos embebidos (`productoId`, `nombreProducto`, `cantidad`, `precioUnitario`, `subtotal`) |

### Referencias y documentos embebidos

- `pedidos.clienteId` referencia el identificador del proveedor en `clientes`.
- `pedidos.detalles` contiene un arreglo de subdocumentos embebidos (`DetallePedido`: `productoId`, `nombreProducto`, `cantidad`, `precioUnitario`, `subtotal`) para preservar los costos históricos de cada compra.
- `productos.ingredientes` almacena un arreglo de etiquetas para ubicación física en anaquel y notas operativas.

### Índices personalizados

| Colección | Índice | Campos |
|---|---|---|
| `productos` | `sku` | `codigo` (único) |
| `productos` | `categoria_1_disponible_1` | `categoria`, `disponible` |
| `clientes` | `correo_1` | `correo` (único) |

## Consultas personalizadas (`@Query`) en Spring Data

Los repositorios implementan consultas nativas en formato JSON de MongoDB conectadas a la interfaz:

1. **Insumos disponibles por categoría:** `{ 'categoria': ?0, 'disponible': true }`
2. **Búsqueda por ubicación o etiqueta en arreglo:** `{ 'ingredientes': { $regex: ?0, $options: 'i' } }`
3. **Órdenes por estado y monto mínimo:** `{ 'estado': ?0, 'total': { $gte: ?1 } }`

## Reportes estadísticos (`Aggregation Pipeline`)

`PedidoRepository` ejecuta un pipeline nativo de MongoDB (`$unwind` sobre `$detalles`, `$group` por categoría y `$sort` descendente) para calcular el total de unidades resurtidas y la inversión acumulada por categoría.

## Consultas de Verificación en MongoDB (`mongosh`)

Para inspeccionar directamente los datos creados, los índices y los resultados en el contenedor Docker (`docker exec -it mongodb mongosh`):

```javascript
// 1. Seleccionar la base de datos y verificar conteo por colección
use cafeteria_soled_db
db.productos.countDocuments() // 18 registros
db.clientes.countDocuments()  // 15 registros
db.pedidos.countDocuments()   // 15 registros

// 2. Verificar índices únicos y compuestos creados
db.productos.getIndexes()
db.clientes.getIndexes()

// 3. Consultar insumos disponibles de una categoría específica
db.productos.find({ categoria: "Lacteos y Refrigerados", disponible: true }).pretty()

// 4. Buscar insumos por ubicación física dentro del arreglo de etiquetas
db.productos.find({ ingredientes: { $regex: "Refrigerador", $options: "i" } }).pretty()

// 5. Consultar insumos con stock bajo (existencia menor o igual al stock mínimo)
db.productos.find({ $expr: { $lte: ["$stock", "$stockMinimo"] } }).pretty()

// 6. Consultar órdenes de compra recibidas con subdocumentos embebidos y monto >= $500
db.pedidos.find({ estado: "RECIBIDO", total: { $gte: 500 } }).pretty()

// 7. Ejecutar el Aggregation Pipeline de inversión por insumo/categoría
db.pedidos.aggregate([
  { $unwind: "$detalles" },
  { $group: {
      _id: "$detalles.nombreProducto",
      totalUnidades: { $sum: "$detalles.cantidad" },
      inversionTotal: { $sum: "$detalles.subtotal" }
  }},
  { $sort: { inversionTotal: -1 } }
])
```

## Instalación y ejecución

**Requisitos:** Java JDK 25, Docker Desktop en ejecución y Git.

### 1. Clonar el repositorio

```powershell
git clone [https://github.com/marisol07gt/Soled-BD.git](https://github.com/marisol07gt/Soled-BD.git)
cd Soled-BD
```

### 2. Iniciar contenedor de MongoDB y cargar datos iniciales

```powershell
docker start mongodb
Get-Content -Encoding UTF8 database\*init*.js | docker exec -i mongodb mongosh
```

### 3. Compilar y ejecutar la aplicación

```powershell
./mvnw clean package
java -jar target/cafeteria-soled-0.0.1-SNAPSHOT.jar
```

Abrir en el navegador: [http://localhost:8080](http://localhost:8080)

## Rutas principales

| Ruta | Función |
|---|---|
| `/` | Panel principal, alertas en tiempo real y atención prioritaria |
| `/productos` | Catálogo de alacena, filtros combinados y CRUD de insumos |
| `/pedidos` | Órdenes de compra, resurtido automático y control de estados |
| `/reportes` | Reporte estadístico por categoría (Aggregation Pipeline) |

## Alcance y limitaciones

Proyecto académico desarrollado de forma individual para la asignatura **Bases de Datos IV** (Instituto Tecnológico Sanmiguelense de Estudios Superiores). Las órdenes de compra incrementan existencias en la alacena y preservan precios históricos mediante documentos embebidos en entorno local con MongoDB en Docker.

## Repositorio

[Alacena Soled en GitHub](https://github.com/marisol07gt/Soled-BD)

---

**ALACENA SOLED — CONTROL INTELIGENTE DE ALACENA E INSUMOS.**
