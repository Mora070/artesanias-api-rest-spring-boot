package com.jdc.artesanias.service.Implement;

import com.jdc.artesanias.dto.ClienteDTO;
import com.jdc.artesanias.entity.ClienteEntity;
import com.jdc.artesanias.repository.ClienteRepository;
import com.jdc.artesanias.service.ClienteService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClienteServiceImplement implements ClienteService {

    private final ClienteRepository clienteRepository;
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public ClienteServiceImplement(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // ====== Mappers ======
    private ClienteDTO toDTO(ClienteEntity entity) {
        ClienteDTO dto = new ClienteDTO();
        dto.setIdCliente(entity.getIdCliente());
        dto.setNombre(entity.getNombre());
        dto.setDocumento(entity.getDocumento());
        dto.setCorreo(entity.getCorreo());
        dto.setTelefono(entity.getTelefono());
        dto.setDireccion(entity.getDireccion());
        // Boolean (puede venir null). Si es null, lo dejamos null o default a true.
        dto.setActivo(entity.getActivo());
        dto.setCreadoEn(entity.getCreadoEn() != null ? entity.getCreadoEn().format(ISO) : null);
        return dto;
    }

    private ClienteEntity toEntity(ClienteDTO dto) {
        ClienteEntity entity = new ClienteEntity();
        entity.setIdCliente(dto.getIdCliente());
        entity.setNombre(dto.getNombre());
        entity.setDocumento(dto.getDocumento());
        entity.setCorreo(dto.getCorreo());
        entity.setTelefono(dto.getTelefono());
        entity.setDireccion(dto.getDireccion());
        // Si viene null, dejamos el default (true) que trae la entidad
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        // Si viene fecha, no la parseamos (solo la setea el sistema). Si se necesita, se puede parsear.
        return entity;
    }

    // ====== Servicio ======
    @Override
    public List<ClienteDTO> listar() {
        return clienteRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ClienteDTO buscarPorId(int idCliente) {
        ClienteEntity entity = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado"));
        return toDTO(entity);
    }

    @Override
    public ClienteDTO crear(ClienteDTO dto) {
        ClienteEntity entity = toEntity(dto);
        // aseguramos creadoEn si no viene seteado
        if (entity.getCreadoEn() == null) entity.setCreadoEn(LocalDateTime.now());
        ClienteEntity saved = clienteRepository.save(entity);
        return toDTO(saved);
    }

    @Override
    public ClienteDTO actualizar(int idCliente, ClienteDTO dto) {
        ClienteEntity entity = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado"));

        entity.setNombre(dto.getNombre());
        entity.setDocumento(dto.getDocumento());
        entity.setCorreo(dto.getCorreo());
        entity.setTelefono(dto.getTelefono());
        entity.setDireccion(dto.getDireccion());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());

        ClienteEntity updated = clienteRepository.save(entity);
        return toDTO(updated);
    }

    @Override
    public void eliminar(int idCliente) {
        ClienteEntity entity = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado"));
        clienteRepository.delete(entity);
    }
}
