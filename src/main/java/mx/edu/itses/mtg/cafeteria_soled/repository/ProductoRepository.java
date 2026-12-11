package mx.edu.itses.mtg.cafeteria_soled.repository;

import mx.edu.itses.mtg.cafeteria_soled.model.Producto;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends MongoRepository<Producto, String> {

    Optional<Producto> findBySku(String sku);

    boolean existsBySku(String sku);

    @Query("{ 'categoria': ?0, 'disponible': true }")
    List<Producto> buscarDisponiblesPorCategoria(String categoria);

    @Query("{ 'precio': { $lte: ?0 }, 'disponible': true }")
    List<Producto> buscarPorPrecioMaximo(Double precioMax);

    @Query("{ 'ingredientes': { $regex: ?0, $options: 'i' } }")
    List<Producto> buscarPorIngrediente(String etiqueta);

    @Query("{ 'fechaCaducidad': { $lte: ?0 } }")
    List<Producto> buscarPorCaducarHasta(LocalDate fechaLimite);
}