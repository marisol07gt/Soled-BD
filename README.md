SOLED
Proyecto Final — Bases de Datos IV
Alacena Soled es una aplicación web Full-Stack orientada al control inteligente de alacena, inventario de materias primas, alertas de caducidad y gestión de órdenes de resurtido para la cafetería de especialidad “Soled”. Permite monitorear existencias en tiempo real, administrar insumos con ubicación física, levantar órdenes de compra con actualización automática de stock y consultar balances financieros mediante una interfaz responsiva.

Objetivo
Implementar un sistema web con arquitectura MVC en capas, base de datos NoSQL orientada a documentos en MongoDB, operaciones CRUD completas, consultas personalizadas (@Query), referencias, subdocumentos embebidos, indexación y reportes estadísticos mediante Aggregation Pipeline.

Tecnologías
Tecnología
Versión o función
Java
JDK 25
Spring Boot
4.1.3
Spring Data MongoDB
Persistencia, @Query y @Aggregation
MongoDB
8.0 (Contenedor Docker)
Thymeleaf
Motor de plantillas HTML (th:fragment)
Bootstrap
5 (Diseño responsivo y modales)
FontAwesome & SweetAlert2
Iconografía editorial y alertas interactivas
Maven Wrapper
Compilación y empaquetado (./mvnw)


Funcionalidades
Panel de Inicio Inteligente (/): Contadores en tiempo real de insumos totales, alertas de stock bajo (stock <= stockMinimo), alertas de productos próximos a caducar en un margen de 7 días, carrusel fotográfico con accesos directos filtrados y tabla de Atención Prioritaria.
Gestión de Alacena (/productos): Operación CRUD completa (crear, consultar, editar SKU/existencias/caducidades y eliminar con confirmación SweetAlert2) y buscador dinámico individual o combinado por Categoría, Estado de Alerta y Ubicación/Etiqueta.
Compras y Resurtido (/pedidos): Registro de órdenes de compra con múltiples insumos embebidos, cálculo automático de subtotales, incremento inmediato de existencias en la alacena al confirmar la orden y actualización de estado (PENDIENTE, RECIBIDO, CANCELADO).
Resumen Estadístico (/reportes): Reporte financiero consolidado por categoría calculado en tiempo real mediante Aggregation Pipeline de MongoDB.

Arquitectura
El backend está estructurado siguiendo el patrón MVC en Capas:
model: Documentos principales (Producto, Cliente, Pedido) y subdocumentos embebidos (DetallePedido).
dto: Objetos de transferencia de datos (ReporteCategoriaDTO) para los resultados de agregación.
repository: Interfaces que extienden MongoRepository con consultas @Query nativas y @Aggregation.
service: Lógica de negocio, cálculo de alertas de caducidad, filtros combinados y ajuste automático de inventario.
controller: Controladores web (HomeController, ProductoController, PedidoController, ReporteController).
Las vistas en src/main/resources/templates reutilizan componentes comunes (encabezado, barra de navegación y pie de página) mediante fragments/base.html.

Base de datos
Base de datos: cafeteria_soled_db (ejecutada en contenedor Docker mongodb).
Colección
Descripción
Documentos iniciales
productos
Catálogo de insumos de alacena (granos, lácteos, jarabes, repostería, desechables)
18
clientes
Padrón de proveedores y distribuidores de la cafetería
15
pedidos
Órdenes de compra y resurtido con detalle histórico de costos
15
Total


48

Referencias y documentos embebidos
pedidos.clienteId referencia el identificador del proveedor en la colección clientes.
Cada documento en pedidos contiene un arreglo embebido detalles (DetallePedido) con productoId, nombreProducto, cantidad, precioUnitario y subtotal, preservando el costo histórico de adquisición.
Cada documento en productos incorpora el arreglo ingredientes para almacenar etiquetas de ubicación física en anaquel/refrigerador y notas operativas.
Índices personalizados
Colección
Índice
Campos
productos
idx_productos_codigo_unico
codigo / sku (único)
productos
idx_productos_categoria_nombre
categoria, nombre (compuesto)
clientes
idx_clientes_correo_unico
correo (único)
pedidos
idx_pedidos_fecha_estado
fechaPedido, estado (compuesto)


Consultas personalizadas (@Query)
Los repositorios implementan consultas nativas en formato JSON conectadas a los filtros de la interfaz web:
Insumos disponibles por categoría: { 'categoria': ?0, 'disponible': true }
Insumos por ubicación física o etiqueta en arreglo: { 'ingredientes': { $regex: ?0, $options: 'i' } }
Insumos por costo unitario máximo: { 'precio': { $lte: ?0 }, 'disponible': true }
Órdenes de compra por estado y monto mínimo: { 'estado': ?0, 'total': { $gte: ?1 } }

Reportes estadísticos (Aggregation Pipeline)
La vista /reportes ejecuta un Aggregation Pipeline en MongoDB (PedidoRepository) que procesa los subdocumentos embebidos de las órdenes mediante las etapas:
$unwind: Descompone el arreglo detalles de cada orden.
$lookup: Vincula cada artículo con la colección productos para obtener su categoría.
$group: Suma las unidades resurtidas y el total invertido ($sum) agrupados por categoría.
$sort: Ordena los resultados de mayor a menor inversión total.

Instalación y ejecución
Requisitos: Java JDK 25, Docker Desktop en ejecución y Git. Los siguientes comandos están preparados para Windows PowerShell.
1. Clonar el repositorio
```powershell
git clone https://github.com/marisol07gt/proyecto-final-cafeteria-soled.git
cd proyecto-final-cafeteria-soled
```

2. Verificar o iniciar el contenedor de MongoDB
```powershell
docker ps
# Si el contenedor no está iniciado:
docker start mongodb
```

3. Cargar los datos iniciales (cafeteria_soled_db)
Desde la raíz del proyecto, ejecutar el script de inicialización para crear colecciones, índices y los 48 documentos iniciales:
```powershell
Get-Content -Encoding UTF8 database\init-cafeteria-soled.js | docker exec -i mongodb mongosh
```

La consola confirmará la carga exitosa con ALACENA_SOLED_15_REGISTROS_OK.
4. Compilar y ejecutar la aplicación
```powershell
./mvnw clean package
java -jar target/cafeteria-soled-0.0.1-SNAPSHOT.jar
```

Abrir en el navegador: http://localhost:8080

Rutas principales
Ruta
Función
/
Panel principal con indicadores en tiempo real y alertas de alacena
/productos
Catálogo de alacena, buscador combinado y CRUD completo de insumos
/productos/guardar
Alta y edición de insumos (POST)
/productos/eliminar/{id}
Baja de insumos por identificador (GET)
/pedidos
Historial de compras y resurtido con actualización de estados
/pedidos/crear
Registro de nuevas órdenes de compra con incremento automático de stock (POST)
/reportes
Resumen consolidado de unidades e inversión por categoría (Aggregation Pipeline)


Scripts de base de datos
Archivo
Función
database/init-cafeteria-soled.js
Creación de cafeteria_soled_db, colecciones, índices únicos/compuestos y carga inicial de 18 productos, 15 proveedores y 15 órdenes


Alcance y limitaciones
Proyecto académico desarrollado de forma individual para la asignatura Bases de Datos IV. Opera de forma local conectando Spring Boot con MongoDB en Docker. Las órdenes de resurtido incrementan automáticamente las existencias disponibles en la alacena y preservan los costos históricos mediante subdocumentos embebidos.

Repositorio
Alacena Soled en GitHub

ALACENA SOLED — CAFETERÍA DE ESPECIALIDAD
