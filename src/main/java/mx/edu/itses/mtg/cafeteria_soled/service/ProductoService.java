package mx.edu.itses.mtg.cafeteria_soled.service;

import mx.edu.itses.mtg.cafeteria_soled.model.Producto;
import mx.edu.itses.mtg.cafeteria_soled.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> buscarPorId(String id) {
        return productoRepository.findById(id);
    }

    public List<Producto> buscarPorCategoria(String categoria) {
        return productoRepository.buscarDisponiblesPorCategoria(categoria);
    }

    public List<Producto> buscarPorIngrediente(String ingrediente) {
        return productoRepository.buscarPorIngrediente(ingrediente);
    }

    public long contarStockBajo() {
        return productoRepository.findAll().stream()
                .filter(Producto::isStockBajo)
                .count();
    }

    public long contarProximosACaducar() {
        return productoRepository.findAll().stream()
                .filter(p -> p.isProximoACaducar() || p.isCaducado())
                .count();
    }

    public List<Producto> obtenerListaCompras() {
        return productoRepository.findAll().stream()
                .filter(p -> p.isStockBajo() || p.isProximoACaducar() || p.isCaducado())
                .collect(Collectors.toList());
    }

    public void ajustarStock(String productoId, int delta) {
        productoRepository.findById(productoId).ifPresent(p -> {
            int nuevoStock = Math.max(0, (p.getStock() != null ? p.getStock() : 0) + delta);
            p.setStock(nuevoStock);
            productoRepository.save(p);
        });
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    public void eliminar(String id) {
        productoRepository.deleteById(id);
    }
}