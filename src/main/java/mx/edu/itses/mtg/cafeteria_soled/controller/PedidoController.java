package mx.edu.itses.mtg.cafeteria_soled.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.mtg.cafeteria_soled.service.ClienteService;
import mx.edu.itses.mtg.cafeteria_soled.service.PedidoService;
import mx.edu.itses.mtg.cafeteria_soled.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;
    private final ClienteService clienteService;
    private final ProductoService productoService;

    @GetMapping
    public String listarPedidos(@RequestParam(required = false) String estado,
                                @RequestParam(required = false) Double montoMinimo,
                                Model model) {
        model.addAttribute("pedidos", pedidoService.filtrar(estado, montoMinimo));
        model.addAttribute("proveedores", clienteService.listarTodos());
        model.addAttribute("insumos", productoService.listarTodos());
        model.addAttribute("insumosUrgentes", productoService.obtenerListaCompras());
        model.addAttribute("estadoSeleccionado", estado);
        model.addAttribute("montoMinimoSeleccionado", montoMinimo);
        return "pedidos";
    }

    @PostMapping("/registrar")
    public String registrarPedido(@RequestParam String clienteId,
                                  @RequestParam("productoIds") List<String> productoIds,
                                  @RequestParam("cantidades") List<Integer> cantidades,
                                  RedirectAttributes flash) {
        try {
            pedidoService.registrarPedido(clienteId, productoIds, cantidades);
            flash.addFlashAttribute("mensajeExito", "Resurtido registrado y existencias sumadas a la alacena.");
        } catch (Exception e) {
            flash.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/pedidos";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable String id,
                                @RequestParam String estado,
                                RedirectAttributes flash) {
        try {
            pedidoService.actualizarEstado(id, estado);
            flash.addFlashAttribute("mensajeExito", "Estado de la orden actualizado a: " + estado);
        } catch (Exception e) {
            flash.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/pedidos";
    }
}