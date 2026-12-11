package mx.edu.itses.mtg.cafeteria_soled.controller;

import mx.edu.itses.mtg.cafeteria_soled.model.Producto;
import mx.edu.itses.mtg.cafeteria_soled.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    private static final List<String> CATEGORIAS = Arrays.asList(
            "Granos y Cafe",
            "Lacteos y Refrigerados",
            "Jarabes y Endulzantes",
            "Reposteria y Secos",
            "Desechables y Empaque"
    );

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String alerta,
            @RequestParam(required = false) String ingrediente,
            Model model) {

        boolean tieneCategoria = categoria != null && !categoria.isBlank();
        boolean tieneAlerta = alerta != null && !alerta.isBlank();
        boolean tieneIngrediente = ingrediente != null && !ingrediente.isBlank();

        List<Producto> lista;

        // Si solo se usa 1 filtro, ejecutamos directamente las consultas personalizadas @Query de MongoDB
        if (tieneCategoria && !tieneAlerta && !tieneIngrediente) {
            lista = productoService.buscarPorCategoria(categoria);
        } else if (!tieneCategoria && !tieneAlerta && tieneIngrediente) {
            lista = productoService.buscarPorIngrediente(ingrediente.trim());
        } else {
            lista = productoService.listarTodos();
        }

        // Aplicamos filtros combinados cuando el usuario cruza Categoria + Alerta + Ubicacion
        if (tieneCategoria) {
            lista = lista.stream()
                    .filter(p -> p.getCategoria() != null && p.getCategoria().equalsIgnoreCase(categoria.trim()))
                    .collect(Collectors.toList());
        }

        if ("bajo".equalsIgnoreCase(alerta)) {
            lista = lista.stream()
                    .filter(Producto::isStockBajo)
                    .collect(Collectors.toList());
        } else if ("caducar".equalsIgnoreCase(alerta)) {
            lista = lista.stream()
                    .filter(p -> p.isProximoACaducar() || p.isCaducado())
                    .collect(Collectors.toList());
        }

        if (tieneIngrediente) {
            String textoBuscado = ingrediente.trim().toLowerCase();
            lista = lista.stream()
                    .filter(p -> (p.getIngredientes() != null && p.getIngredientes().stream()
                            .anyMatch(tag -> tag.toLowerCase().contains(textoBuscado)))
                            || (p.getNombre() != null && p.getNombre().toLowerCase().contains(textoBuscado)))
                    .collect(Collectors.toList());
        }

        model.addAttribute("productos", lista);
        model.addAttribute("categorias", CATEGORIAS);
        model.addAttribute("categoriaSeleccionada", categoria);
        model.addAttribute("alertaSeleccionada", alerta);
        model.addAttribute("ingredienteSeleccionado", ingrediente);
        return "productos";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(required = false) String id,
            @RequestParam String sku,
            @RequestParam String nombre,
            @RequestParam String categoria,
            @RequestParam String unidad,
            @RequestParam Double precio,
            @RequestParam Integer stock,
            @RequestParam Integer stockMinimo,
            @RequestParam(required = false) String fechaCaducidad,
            @RequestParam(required = false) String ingredientesTexto,
            RedirectAttributes flash) {
        try {
            Producto producto = new Producto();
            if (id != null && !id.isBlank()) {
                producto.setId(id);
            }
            producto.setSku(sku.trim());
            producto.setNombre(nombre.trim());
            producto.setCategoria(categoria.trim());
            producto.setUnidad(unidad.trim());
            producto.setPrecio(precio);
            producto.setStock(stock);
            producto.setStockMinimo(stockMinimo != null ? stockMinimo : 3);
            producto.setDisponible(true);

            if (fechaCaducidad != null && !fechaCaducidad.isBlank()) {
                producto.setFechaCaducidad(LocalDate.parse(fechaCaducidad));
            } else {
                producto.setFechaCaducidad(null);
            }

            if (ingredientesTexto != null && !ingredientesTexto.isBlank()) {
                List<String> lista = Arrays.stream(ingredientesTexto.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
                producto.setIngredientes(lista);
            } else {
                producto.setIngredientes(List.of("Alacena General"));
            }

            productoService.guardar(producto);
            flash.addFlashAttribute("mensajeExito", "Insumo guardado correctamente en la alacena.");
        } catch (Exception e) {
            flash.addFlashAttribute("mensajeError", "No se pudo guardar el insumo (verifica que el codigo no este duplicado).");
        }
        return "redirect:/productos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes flash) {
        productoService.eliminar(id);
        flash.addFlashAttribute("mensajeExito", "Insumo eliminado de la alacena.");
        return "redirect:/productos";
    }
}