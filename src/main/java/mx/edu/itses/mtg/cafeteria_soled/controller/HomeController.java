package mx.edu.itses.mtg.cafeteria_soled.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.mtg.cafeteria_soled.service.ClienteService;
import mx.edu.itses.mtg.cafeteria_soled.service.PedidoService;
import mx.edu.itses.mtg.cafeteria_soled.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductoService productoService;
    private final ClienteService clienteService;
    private final PedidoService pedidoService;

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalInsumos", productoService.listarTodos().size());
        model.addAttribute("totalStockBajo", productoService.contarStockBajo());
        model.addAttribute("totalPorCaducar", productoService.contarProximosACaducar());
        model.addAttribute("totalProveedores", clienteService.listarTodos().size());
        model.addAttribute("listaCompras", productoService.obtenerListaCompras());
        model.addAttribute("ultimosPedidos", pedidoService.listarTodos().stream().limit(5).toList());
        return "index";
    }
}