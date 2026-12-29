package com.fechou.repository;

import com.fechou.model.Cliente;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findByUsuarioIdOrderByNome(Long usuarioId);
    Optional<Cliente> findByIdAndUsuarioId(Long clienteId ,Long usuarioId);
}