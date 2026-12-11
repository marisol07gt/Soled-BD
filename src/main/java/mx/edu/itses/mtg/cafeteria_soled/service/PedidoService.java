package mx.edu.itses.mtg.cafeteria_soled.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.mtg.cafeteria_soled.dto.ReporteCategoriaDTO;
import mx.edu.itses.mtg.cafeteria_soled.model.Cliente;
import mx.edu.itses.mtg.cafeteria_soled.model.DetallePedido;
import mx.edu.itses.mtg.cafeteria_soled.model.Pedido;
import mx.edu.itses.mtg.cafeteria_soled.model.Producto;
import mx.edu.itses.mtg.cafeteria_soled.repository.ClienteRepository;
import mx.edu.itses.mtg.cafeteria_soled.repository.PedidoRepository;
import mx.edu.itses.mtg.cafeteria_soled.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final MongoTemplate mongoTemplate;

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc();
    }

    public List<Pedido> filtrar(String estado, Double montoMinimo) {
        if (estado != null && !estado.isBlank() && montoMinimo != null && montoMinimo > 0) {
            return pedidoRepository.buscarPorEstadoYMontoMinimo(estado, montoMinimo);
        }
        if (estado != null && !estado.isBlank()) {
            return pedidoRepository.findByEstadoOrderByFechaPedidoDesc(estado);
        }
        if (montoMinimo != null && montoMinimo > 0) {
            return pedidoRepository.buscarPorEstadoYMontoMinimo("COMPLETADO", montoMinimo);
        }
        return listarTodos();
    }

    public Pedido registrarPedido(String proveedorId, List<String> productoIds, List<Integer> cantidades) {
        Cliente proveedor = clienteRepository.findById(proveedorId)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un proveedor valido."));

        if (productoIds == null || productoIds.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un insumo a la orden de compra.");
        }

        List<DetallePedido> detalles = new ArrayList<>();
        double totalOrden = 0.0;

        for (int i = 0; i < productoIds.size(); i++) {
            String prodId = productoIds.get(i);
            Integer cant = (cantidades != null && i < cantidades.size()) ? cantidades.get(i) : 0;

            if (prodId == null || prodId.isBlank() || cant == null || cant <= 0) {
                continue;
            }

            Producto insumo = productoRepository.findById(prodId)
                    .orElseThrow(() -> new IllegalArgumentException("Insumo no encontrado."));

            int nuevoStock = (insumo.getStock() != null ? insumo.getStock() : 0) + cant;
            insumo.setStock(nuevoStock);
            insumo.setDisponible(nuevoStock > 0);
            productoRepository.save(insumo);

            double precio = insumo.getPrecio() != null ? insumo.getPrecio() : 0.0;
            double subtotal = precio * cant;
            totalOrden += subtotal;

            detalles.add(DetallePedido.builder()
                    .productoId(insumo.getSku())
                    .nombreProducto(insumo.getNombre())
                    .cantidad(cant)
                    .precioUnitario(precio)
                    .subtotal(subtotal)
                    .build());
        }

        if (detalles.isEmpty()) {
            throw new IllegalArgumentException("Debes indicar cantidades mayores a 0.");
        }

        Pedido orden = Pedido.builder()
                .clienteId(proveedor.getId())
                .nombreCliente(proveedor.getNombre())
                .fechaPedido(LocalDateTime.now())
                .total(totalOrden)
                .estado("COMPLETADO")
                .detalles(detalles)
                .build();

        return pedidoRepository.save(orden);
    }

    public void actualizarEstado(String id, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada."));
        pedido.setEstado(nuevoEstado);
        pedidoRepository.save(pedido);
    }

    public List<ReporteCategoriaDTO> obtenerReportePorCategoria() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("estado").is("COMPLETADO")),
                Aggregation.unwind("detalles"),
                Aggregation.lookup("productos", "detalles.productoId", "sku", "productoInfo"),
                Aggregation.unwind("productoInfo"),
                Aggregation.group("productoInfo.categoria")
                        .sum("detalles.cantidad").as("unidadesVendidas")
                        .sum("detalles.subtotal").as("ingresosTotales"),
                Aggregation.project("unidadesVendidas", "ingresosTotales")
                        .and("_id").as("categoria"),
                Aggregation.sort(Sort.Direction.DESC, "ingresosTotales")
        );

        AggregationResults<ReporteCategoriaDTO> results =
                mongoTemplate.aggregate(aggregation, "pedidos", ReporteCategoriaDTO.class);
        return results.getMappedResults();
    }
}