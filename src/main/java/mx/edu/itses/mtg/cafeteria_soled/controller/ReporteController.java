package mx.edu.itses.mtg.cafeteria_soled.controller;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.mtg.cafeteria_soled.dto.ReporteCategoriaDTO;
import mx.edu.itses.mtg.cafeteria_soled.service.PedidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final PedidoService pedidoService;

    @GetMapping
    public String verReportes(Model model) {
        List<ReporteCategoriaDTO> reporteCategorias = pedidoService.obtenerReportePorCategoria();

        double granTotalIngresos = reporteCategorias.stream()
                .mapToDouble(r -> r.getIngresosTotales() != null ? r.getIngresosTotales() : 0.0)
                .sum();

        long totalUnidades = reporteCategorias.stream()
                .mapToLong(r -> r.getUnidadesVendidas() != null ? r.getUnidadesVendidas() : 0L)
                .sum();

        model.addAttribute("reporteCategorias", reporteCategorias);
        model.addAttribute("granTotalIngresos", granTotalIngresos);
        model.addAttribute("totalUnidades", totalUnidades);
        return "reportes";
    }
}