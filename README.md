# ☕ ALACENA SOLED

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

## Consultas personalizadas (`@Query`)

Los repositorios implementan consultas nativas en formato JSON de MongoDB conectadas a la interfaz:

1. **Insumos disponibles por categoría:** `{ 'categoria': ?0, 'disponible': true }`
2. **Búsqueda por ubicación o etiqueta en arreglo:** `{ 'ingredientes': { $regex: ?0, $options: 'i' } }`
3. **Órdenes por estado y monto mínimo:** `{ 'estado': ?0, 'total': { $gte: ?1 } }`

## Reportes estadísticos (`Aggregation Pipeline`)

`PedidoRepository` ejecuta un pipeline nativo de MongoDB (`$unwind` sobre `$detalles`, `$group` por categoría y `$sort` descendente) para calcular el total de unidades resurtidas y la inversión acumulada por categoría.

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
