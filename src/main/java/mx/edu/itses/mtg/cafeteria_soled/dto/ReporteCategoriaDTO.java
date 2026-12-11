package mx.edu.itses.mtg.cafeteria_soled.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteCategoriaDTO {

    private String categoria;
    private Long unidadesVendidas;
    private Double ingresosTotales;
}