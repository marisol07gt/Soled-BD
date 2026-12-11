package mx.edu.itses.mtg.cafeteria_soled.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoFormDTO {

    private String clienteId;
    private List<String> productoIds = new ArrayList<>();
    private List<Integer> cantidades = new ArrayList<>();
}