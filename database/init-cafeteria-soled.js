use("cafeteria_soled_db");

db.productos.drop();
db.clientes.drop();
db.pedidos.drop();

db.productos.createIndex({ sku: 1 }, { unique: true });
db.productos.createIndex({ categoria: 1, disponible: 1 });
db.clientes.createIndex({ correo: 1 }, { unique: true });
db.pedidos.createIndex({ fechaPedido: -1, estado: 1 });

const hoy = new Date();
const dias = (n) => new Date(hoy.getTime() + n * 24 * 60 * 60 * 1000);

// 1. Coleccion productos (18 insumos de alacena)
db.productos.insertMany([
  { sku: "INS-001", nombre: "Harina de Trigo Refinada", categoria: "Reposteria y Secos", unidad: "Bulto 5 kg", precio: 42.00, stock: 2, stockMinimo: 4, fechaCaducidad: dias(44), ingredientes: ["Anaquel Secos A1", "Panaderia", "Resurtir urgente"], disponible: true },
  { sku: "INS-002", nombre: "Cafe en Grano Tostado Medio", categoria: "Granos y Cafe", unidad: "Bolsa 1 kg", precio: 280.00, stock: 10, stockMinimo: 4, fechaCaducidad: dias(59), ingredientes: ["Anaquel Cafe B1", "Arabica 100%", "Barra Espresso"], disponible: true },
  { sku: "INS-003", nombre: "Leche Entera Pasteurizada", categoria: "Lacteos y Refrigerados", unidad: "Caja 1 L", precio: 26.00, stock: 18, stockMinimo: 10, fechaCaducidad: dias(3), ingredientes: ["Refrigerador 1", "Rotacion rapida", "Barra"], disponible: true },
  { sku: "INS-004", nombre: "Leche Deslactosada", categoria: "Lacteos y Refrigerados", unidad: "Caja 1 L", precio: 29.00, stock: 12, stockMinimo: 6, fechaCaducidad: dias(18), ingredientes: ["Refrigerador 1", "Barra"], disponible: true },
  { sku: "INS-005", nombre: "Queso Crema Untable", categoria: "Lacteos y Refrigerados", unidad: "Barra 1.3 kg", precio: 135.00, stock: 2, stockMinimo: 3, fechaCaducidad: dias(5), ingredientes: ["Refrigerador 2", "Reposteria", "Caduca pronto"], disponible: true },
  { sku: "INS-006", nombre: "Jarabe de Vainilla Natural", categoria: "Jarabes y Endulzantes", unidad: "Botella 750 ml", precio: 165.00, stock: 6, stockMinimo: 2, fechaCaducidad: dias(120), ingredientes: ["Barra Bebidas", "Sin azucar anadida"], disponible: true },
  { sku: "INS-007", nombre: "Azucar Mascabado", categoria: "Jarabes y Endulzantes", unidad: "Bolsa 1 kg", precio: 38.00, stock: 3, stockMinimo: 5, fechaCaducidad: dias(119), ingredientes: ["Anaquel Secos A2", "Endulzante", "Por comprar"], disponible: true },
  { sku: "INS-008", nombre: "Vasos Biodegradables 12 oz", categoria: "Desechables y Empaque", unidad: "Paquete 50 pzas", precio: 95.00, stock: 8, stockMinimo: 3, fechaCaducidad: null, ingredientes: ["Bodega Superior", "Para llevar"], disponible: true },
  { sku: "INS-009", nombre: "Cafe Descafeinado Molido", categoria: "Granos y Cafe", unidad: "Bolsa 500 g", precio: 175.00, stock: 1, stockMinimo: 3, fechaCaducidad: dias(50), ingredientes: ["Anaquel Cafe B2", "Por comprar"], disponible: true },
  { sku: "INS-010", nombre: "Mantequilla Sin Sal", categoria: "Lacteos y Refrigerados", unidad: "Barra 1 kg", precio: 148.00, stock: 5, stockMinimo: 3, fechaCaducidad: dias(25), ingredientes: ["Refrigerador 2", "Panaderia"], disponible: true },
  { sku: "INS-011", nombre: "Leche de Almendra Barista", categoria: "Lacteos y Refrigerados", unidad: "Caja 1 L", precio: 54.00, stock: 9, stockMinimo: 5, fechaCaducidad: dias(40), ingredientes: ["Anaquel Bebidas", "Vegetal"], disponible: true },
  { sku: "INS-012", nombre: "Cacao en Polvo Alcalino", categoria: "Reposteria y Secos", unidad: "Bolsa 1 kg", precio: 190.00, stock: 4, stockMinimo: 2, fechaCaducidad: dias(90), ingredientes: ["Anaquel Secos A1", "Moka y Chocolate"], disponible: true },
  { sku: "INS-013", nombre: "Jarabe de Caramelo Tostado", categoria: "Jarabes y Endulzantes", unidad: "Botella 750 ml", precio: 170.00, stock: 5, stockMinimo: 2, fechaCaducidad: dias(110), ingredientes: ["Barra Bebidas", "Macchiato"], disponible: true },
  { sku: "INS-014", nombre: "Te Matcha Ceremonial", categoria: "Granos y Cafe", unidad: "Lata 250 g", precio: 320.00, stock: 3, stockMinimo: 2, fechaCaducidad: dias(75), ingredientes: ["Anaquel Cafe B1", "Infusiones"], disponible: true },
  { sku: "INS-015", nombre: "Crema para Batir UHT", categoria: "Lacteos y Refrigerados", unidad: "Caja 1 L", precio: 68.00, stock: 7, stockMinimo: 4, fechaCaducidad: dias(14), ingredientes: ["Refrigerador 1", "Frappes"], disponible: true },
  { sku: "INS-016", nombre: "Canela Molida Premium", categoria: "Reposteria y Secos", unidad: "Frasco 500 g", precio: 85.00, stock: 4, stockMinimo: 2, fechaCaducidad: dias(150), ingredientes: ["Anaquel Secos A2", "Especias"], disponible: true },
  { sku: "INS-017", nombre: "Tapas Biodegradables 12 oz", categoria: "Desechables y Empaque", unidad: "Paquete 50 pzas", precio: 62.00, stock: 7, stockMinimo: 4, fechaCaducidad: null, ingredientes: ["Bodega Superior", "Para llevar"], disponible: true },
  { sku: "INS-018", nombre: "Servilletas Ecologicas Kraft", categoria: "Desechables y Empaque", unidad: "Paquete 250 pzas", precio: 45.00, stock: 11, stockMinimo: 5, fechaCaducidad: null, ingredientes: ["Bodega Superior", "Mesas y Barra"], disponible: true }
]);

// 2. Coleccion clientes / proveedores (15 registros)
const proveedoresInsertados = db.clientes.insertMany([
  { nombre: "Distribuidora El Grano de Oro", correo: "pedidos@granodeoro.mx", telefono: "4151012233", puntosFidelidad: 2, fechaRegistro: dias(-60) },
  { nombre: "Lacteos del Bajio SA", correo: "ventas@lacteosbajio.mx", telefono: "4151045566", puntosFidelidad: 1, fechaRegistro: dias(-55) },
  { nombre: "Insumos y Empaques Centro", correo: "contacto@empaquescentro.mx", telefono: "4151098877", puntosFidelidad: 3, fechaRegistro: dias(-50) },
  { nombre: "Tostadores Artesanales Chiapas", correo: "ventas@tostadoreschiapas.mx", telefono: "9611203344", puntosFidelidad: 4, fechaRegistro: dias(-48) },
  { nombre: "Harinas y Molinos de Guanajuato", correo: "pedidos@molinosgto.mx", telefono: "4612201122", puntosFidelidad: 2, fechaRegistro: dias(-45) },
  { nombre: "Jarabes y Esencias Gourmet", correo: "atencion@jarabesgourmet.mx", telefono: "5541209988", puntosFidelidad: 3, fechaRegistro: dias(-42) },
  { nombre: "EcoEmpaques Sustentables MX", correo: "ventas@ecoempaques.mx", telefono: "3314556677", puntosFidelidad: 3, fechaRegistro: dias(-40) },
  { nombre: "Comercializadora Dulce Cana", correo: "pedidos@dulcecana.mx", telefono: "4151123344", puntosFidelidad: 2, fechaRegistro: dias(-35) },
  { nombre: "Refrigerados San Miguel", correo: "entregas@refriesanmiguel.mx", telefono: "4151526677", puntosFidelidad: 1, fechaRegistro: dias(-30) },
  { nombre: "Importadora Te y Matcha", correo: "hola@tematchamx.com", telefono: "5588990011", puntosFidelidad: 4, fechaRegistro: dias(-28) },
  { nombre: "Abastecedora Panadera Regional", correo: "ventas@panaderaregional.mx", telefono: "4423345566", puntosFidelidad: 2, fechaRegistro: dias(-25) },
  { nombre: "Finca Cafetalera Veracruz", correo: "pedidos@fincaveracruz.mx", telefono: "2281122334", puntosFidelidad: 4, fechaRegistro: dias(-20) },
  { nombre: "Distribuidora Vegetal Barista", correo: "contacto@vegetalbarista.mx", telefono: "5533221100", puntosFidelidad: 3, fechaRegistro: dias(-18) },
  { nombre: "Mayorista Abarrotes del Centro", correo: "pedidos@abarrotescentro.mx", telefono: "4151889900", puntosFidelidad: 1, fechaRegistro: dias(-12) },
  { nombre: "Suministros Cafeteros Queretaro", correo: "ventas@suministroscafeqro.mx", telefono: "4429988776", puntosFidelidad: 2, fechaRegistro: dias(-7) }
]);

const pIds = Object.values(proveedoresInsertados.insertedIds);

// 3. Coleccion pedidos / ordenes de resurtido (15 registros)
db.pedidos.insertMany([
  { clienteId: pIds[0].toString(), nombreCliente: "Distribuidora El Grano de Oro", fechaPedido: dias(-14), total: 1400.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-002", nombreProducto: "Cafe en Grano Tostado Medio", cantidad: 5, precioUnitario: 280.00, subtotal: 1400.00 }] },
  { clienteId: pIds[1].toString(), nombreCliente: "Lacteos del Bajio SA", fechaPedido: dias(-13), total: 520.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-003", nombreProducto: "Leche Entera Pasteurizada", cantidad: 20, precioUnitario: 26.00, subtotal: 520.00 }] },
  { clienteId: pIds[2].toString(), nombreCliente: "Insumos y Empaques Centro", fechaPedido: dias(-12), total: 475.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-008", nombreProducto: "Vasos Biodegradables 12 oz", cantidad: 5, precioUnitario: 95.00, subtotal: 475.00 }] },
  { clienteId: pIds[4].toString(), nombreCliente: "Harinas y Molinos de Guanajuato", fechaPedido: dias(-11), total: 210.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-001", nombreProducto: "Harina de Trigo Refinada", cantidad: 5, precioUnitario: 42.00, subtotal: 210.00 }] },
  { clienteId: pIds[5].toString(), nombreCliente: "Jarabes y Esencias Gourmet", fechaPedido: dias(-10), total: 670.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-006", nombreProducto: "Jarabe de Vainilla Natural", cantidad: 2, precioUnitario: 165.00, subtotal: 330.00 }, { productoId: "INS-013", nombreProducto: "Jarabe de Caramelo Tostado", cantidad: 2, precioUnitario: 170.00, subtotal: 340.00 }] },
  { clienteId: pIds[1].toString(), nombreCliente: "Lacteos del Bajio SA", fechaPedido: dias(-9), total: 348.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-004", nombreProducto: "Leche Deslactosada", cantidad: 12, precioUnitario: 29.00, subtotal: 348.00 }] },
  { clienteId: pIds[7].toString(), nombreCliente: "Comercializadora Dulce Cana", fechaPedido: dias(-8), total: 380.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-007", nombreProducto: "Azucar Mascabado", cantidad: 10, precioUnitario: 38.00, subtotal: 380.00 }] },
  { clienteId: pIds[9].toString(), nombreCliente: "Importadora Te y Matcha", fechaPedido: dias(-7), total: 960.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-014", nombreProducto: "Te Matcha Ceremonial", cantidad: 3, precioUnitario: 320.00, subtotal: 960.00 }] },
  { clienteId: pIds[10].toString(), nombreCliente: "Abastecedora Panadera Regional", fechaPedido: dias(-6), total: 570.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-012", nombreProducto: "Cacao en Polvo Alcalino", cantidad: 3, precioUnitario: 190.00, subtotal: 570.00 }] },
  { clienteId: pIds[8].toString(), nombreCliente: "Refrigerados San Miguel", fechaPedido: dias(-5), total: 444.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-010", nombreProducto: "Mantequilla Sin Sal", cantidad: 3, precioUnitario: 148.00, subtotal: 444.00 }] },
  { clienteId: pIds[12].toString(), nombreCliente: "Distribuidora Vegetal Barista", fechaPedido: dias(-4), total: 540.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-011", nombreProducto: "Leche de Almendra Barista", cantidad: 10, precioUnitario: 54.00, subtotal: 540.00 }] },
  { clienteId: pIds[6].toString(), nombreCliente: "EcoEmpaques Sustentables MX", fechaPedido: dias(-3), total: 535.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-017", nombreProducto: "Tapas Biodegradables 12 oz", cantidad: 5, precioUnitario: 62.00, subtotal: 310.00 }, { productoId: "INS-018", nombreProducto: "Servilletas Ecologicas Kraft", cantidad: 5, precioUnitario: 45.00, subtotal: 225.00 }] },
  { clienteId: pIds[1].toString(), nombreCliente: "Lacteos del Bajio SA", fechaPedido: dias(-2), total: 408.00, estado: "COMPLETADO", detalles: [{ productoId: "INS-015", nombreProducto: "Crema para Batir UHT", cantidad: 6, precioUnitario: 68.00, subtotal: 408.00 }] },
  { clienteId: pIds[3].toString(), nombreCliente: "Tostadores Artesanales Chiapas", fechaPedido: dias(-1), total: 525.00, estado: "PENDIENTE", detalles: [{ productoId: "INS-009", nombreProducto: "Cafe Descafeinado Molido", cantidad: 3, precioUnitario: 175.00, subtotal: 525.00 }] },
  { clienteId: pIds[8].toString(), nombreCliente: "Refrigerados San Miguel", fechaPedido: hoy, total: 405.00, estado: "PENDIENTE", detalles: [{ productoId: "INS-005", nombreProducto: "Queso Crema Untable", cantidad: 3, precioUnitario: 135.00, subtotal: 405.00 }] }
]);

print("ALACENA_SOLED_15_REGISTROS_OK");