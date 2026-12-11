package mx.edu.itses.mtg.cafeteria_soled.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "productos")
@CompoundIndex(name = "idx_categoria_disponible", def = "{'categoria': 1, 'disponible': 1}")
public class Producto {

    @Id
    private String id;

    @Indexed(unique = true)
    private String sku;

    private String nombre;
    private String categoria;
    private String unidad; // Ej. "Bulto 5kg", "Caja 1L", "Bolsa 1kg", "Paquete 50 pzas"
    private Double precio;
    private Integer stock;
    private Integer stockMinimo;
    private Boolean disponible;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaCaducidad;

    @Builder.Default
    private List<String> ingredientes = new ArrayList<>(); // Etiquetas de ubicacion/almacen

    // Auxiliares para alertas inteligentes en la vista
    public boolean isStockBajo() {
        int actual = (stock != null) ? stock : 0;
        int minimo = (stockMinimo != null) ? stockMinimo : 3;
        return actual <= minimo;
    }

    public boolean isCaducado() {
        return fechaCaducidad != null && fechaCaducidad.isBefore(LocalDate.now());
    }

    public boolean isProximoACaducar() {
        if (fechaCaducidad == null || isCaducado()) return false;
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), fechaCaducidad);
        return dias >= 0 && dias <= 7;
    }

    public long getDiasParaCaducar() {
        if (fechaCaducidad == null) return 999;
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaCaducidad);
    }
}