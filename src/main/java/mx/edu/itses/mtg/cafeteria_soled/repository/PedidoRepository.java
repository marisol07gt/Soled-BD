package mx.edu.itses.mtg.cafeteria_soled.repository;

import mx.edu.itses.mtg.cafeteria_soled.model.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends MongoRepository<Pedido, String> {

    List<Pedido> findAllByOrderByFechaPedidoDesc();

    List<Pedido> findByEstadoOrderByFechaPedidoDesc(String estado);

    @Query("{ 'estado': ?0, 'total': { $gte: ?1 } }")
    List<Pedido> buscarPorEstadoYMontoMinimo(String estado, Double montoMinimo);
}