package mx.edu.itses.mtg.cafeteria_soled.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.mtg.cafeteria_soled.model.Cliente;
import mx.edu.itses.mtg.cafeteria_soled.repository.ClienteRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> buscarPorId(String id) {
        return clienteRepository.findById(id);
    }

    public Cliente guardar(Cliente cliente) {
        try {
            if (cliente.getId() == null || cliente.getId().isBlank()) {
                cliente.setId(null);
                cliente.setFechaRegistro(LocalDateTime.now());
                if (cliente.getPuntosAcumulados() == null) {
                    cliente.setPuntosAcumulados(0);
                }
            } else {
                clienteRepository.findById(cliente.getId()).ifPresent(existente -> {
                    if (cliente.getFechaRegistro() == null) {
                        cliente.setFechaRegistro(existente.getFechaRegistro());
                    }
                    if (cliente.getPuntosAcumulados() == null) {
                        cliente.setPuntosAcumulados(existente.getPuntosAcumulados());
                    }
                });
            }
            return clienteRepository.save(cliente);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el correo: " + cliente.getCorreo());
        }
    }

    public void eliminar(String id) {
        clienteRepository.deleteById(id);
    }

    public List<Cliente> buscarPorNombre(String nombre) {
        return clienteRepository.findByNombreContainingIgnoreCase(nombre);
    }
}