db.productos.deleteMany({});
db.clientes.deleteMany({});
db.pedidos.deleteMany({});

db.productos.insertMany([
  { sku: "INS-001", nombre: "Harina de Trigo Refinada", categoria: "Panaderia y Reposteria", precio: 42.00, stock: 3, disponible: true, ingredientes: ["Bulto 5kg", "Reposteria", "Secos"] },
  { sku: "INS-002", nombre: "Cafe en Grano Tostado Medio", categoria: "Cafe y Granos", precio: 280.00, stock: 12, disponible: true, ingredientes: ["Bolsa 1kg", "Arabica", "Espresso"] },
  { sku: "INS-003", nombre: "Leche Entera Pasteurizada", categoria: "Lacteos y Bebidas", precio: 26.00, stock: 24, disponible: true, ingredientes: ["Caja 1L", "Refrigerado", "Barra"] },
  { sku: "INS-004", nombre: "Leche Deslactosada", categoria: "Lacteos y Bebidas", precio: 29.00, stock: 15, disponible: true, ingredientes: ["Caja 1L", "Refrigerado", "Sin lactosa"] },
  { sku: "INS-005", nombre: "Jarabe de Vainilla Natural", categoria: "Jarabes y Salsas", precio: 145.00, stock: 6, disponible: true, ingredientes: ["Botella 750ml", "Endulzante", "Barra"] },
  { sku: "INS-006", nombre: "Jarabe de Caramelo Artesanal", categoria: "Jarabes y Salsas", precio: 150.00, stock: 4, disponible: true, ingredientes: ["Botella 750ml", "Topping", "Barra"] },
  { sku: "INS-007", nombre: "Azucar Mascabado", categoria: "Panaderia y Reposteria", precio: 38.00, stock: 8, disponible: true, ingredientes: ["Bolsa 1kg", "Endulzante", "Secos"] },
  { sku: "INS-008", nombre: "Mantequilla Sin Sal", categoria: "Lacteos y Bebidas", precio: 95.00, stock: 5, disponible: true, ingredientes: ["Barra 1kg", "Refrigerado", "Horneado"] },
  { sku: "INS-009", nombre: "Chocolate Semiamargo en Chispas", categoria: "Panaderia y Reposteria", precio: 165.00, stock: 7, disponible: true, ingredientes: ["Bolsa 1kg", "Cacao 60%", "Reposteria"] },
  { sku: "INS-010", nombre: "Vasos Termicos 12 oz", categoria: "Desechables y Empaque", precio: 110.00, stock: 10, disponible: true, ingredientes: ["Paquete 50 pzas", "Carton kraft", "Para llevar"] },
  { sku: "INS-011", nombre: "Tapas Biodegradables 12 oz", categoria: "Desechables y Empaque", precio: 65.00, stock: 9, disponible: true, ingredientes: ["Paquete 50 pzas", "Compostable", "Para llevar"] },
  { sku: "INS-012", nombre: "Te Matcha Ceremonial", categoria: "Cafe y Granos", precio: 320.00, stock: 2, disponible: true, ingredientes: ["Lata 250g", "Organico", "Barra"] }
]);

const c1 = db.clientes.insertOne({ nombre: "Marisol Tovar Gonzalez", correo: "marisol.tovar@soled.mx", telefono: "4151002233", puntosFidelidad: 140, fechaRegistro: new Date() }).insertedId;
const c2 = db.clientes.insertOne({ nombre: "Alejandro Ramirez Soto", correo: "alejandro.barra@soled.mx", telefono: "4151113344", puntosFidelidad: 95, fechaRegistro: new Date() }).insertedId;
const c3 = db.clientes.insertOne({ nombre: "Sofia Hernandez Cruz", correo: "sofia.cocina@soled.mx", telefono: "4151224455", puntosFidelidad: 210, fechaRegistro: new Date() }).insertedId;

db.pedidos.insertMany([
  { clienteId: c1.toString(), nombreCliente: "Marisol Tovar Gonzalez", fechaPedido: new Date(), total: 686.00, estado: "COMPLETADO", detalles: [
    { productoId: "INS-002", nombreProducto: "Cafe en Grano Tostado Medio", cantidad: 2, precioUnitario: 280.00, subtotal: 560.00 },
    { productoId: "INS-001", nombreProducto: "Harina de Trigo Refinada", cantidad: 3, precioUnitario: 42.00, subtotal: 126.00 }
  ]},
  { clienteId: c2.toString(), nombreCliente: "Alejandro Ramirez Soto", fechaPedido: new Date(), total: 301.00, estado: "COMPLETADO", detalles: [
    { productoId: "INS-003", nombreProducto: "Leche Entera Pasteurizada", cantidad: 6, precioUnitario: 26.00, subtotal: 156.00 },
    { productoId: "INS-005", nombreProducto: "Jarabe de Vainilla Natural", cantidad: 1, precioUnitario: 145.00, subtotal: 145.00 }
  ]},
  { clienteId: c3.toString(), nombreCliente: "Sofia Hernandez Cruz", fechaPedido: new Date(), total: 260.00, estado: "PENDIENTE", detalles: [
    { productoId: "INS-008", nombreProducto: "Mantequilla Sin Sal", cantidad: 1, precioUnitario: 95.00, subtotal: 95.00 },
    { productoId: "INS-009", nombreProducto: "Chocolate Semiamargo en Chispas", cantidad: 1, precioUnitario: 165.00, subtotal: 165.00 }
  ]}
]);
print("ALMACEN_LISTO");
