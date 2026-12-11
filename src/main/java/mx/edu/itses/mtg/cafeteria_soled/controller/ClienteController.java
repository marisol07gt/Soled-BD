package mx.edu.itses.mtg.cafeteria_soled.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.mtg.cafeteria_soled.model.Cliente;
import mx.edu.itses.mtg.cafeteria_soled.service.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    public String listar(@RequestParam(required = false) String nombre, Model model) {
        if (nombre != null && !nombre.isBlank()) {
            model.addAttribute("clientes", clienteService.buscarPorNombre(nombre.trim()));
        } else {
            model.addAttribute("clientes", clienteService.listarTodos());
        }
        model.addAttribute("clienteForm", new Cliente());
        model.addAttribute("nombreBuscado", nombre);
        return "clientes";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Cliente cliente, RedirectAttributes flash) {
        try {
            clienteService.guardar(cliente);
            flash.addFlashAttribute("mensaje", "Cliente frecuente guardado correctamente.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clientes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes flash) {
        clienteService.eliminar(id);
        flash.addFlashAttribute("mensaje", "Cliente eliminado del padrón.");
        return "redirect:/clientes";
    }
}