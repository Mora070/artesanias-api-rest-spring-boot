package com.jdc.artesanias.service;

import com.jdc.artesanias.dto.ClienteDTO;
import java.util.List;

public interface ClienteService {

    List<ClienteDTO> listar();

    ClienteDTO buscarPorId(int idCliente);

    ClienteDTO crear(ClienteDTO dto);

    ClienteDTO actualizar(int idCliente, ClienteDTO dto);

    void eliminar(int idCliente);
}
