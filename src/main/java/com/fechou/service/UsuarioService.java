package com.fechou.service;

import com.fechou.model.Usuario;
import com.fechou.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Provisório: na etapa 4, vai devolver quem fez login.
    public Usuario usuarioAtual() {
        return usuarioRepository.findByEmail("teste@fechou.local")
                .orElseThrow(() -> new IllegalStateException("Prestador de teste não cadastrado"));
    }
}