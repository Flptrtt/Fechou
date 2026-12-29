package com.fechou.service;

import com.fechou.model.Cliente;
import com.fechou.model.Usuario;
import com.fechou.repository.ClienteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioService usuarioService;

    public ClienteService(ClienteRepository clienteRepository, UsuarioService usuarioService) {
        this.clienteRepository = clienteRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<Cliente> listar() {
        Usuario usuario = usuarioService.usuarioAtual();
        return clienteRepository.findByUsuarioIdOrderByNome(usuario.getId());
    }

    @Transactional
    public void cadastrar(String nome, String telefone, String email) {
        Usuario usuario = usuarioService.usuarioAtual();
        String emailOuNulo = email.isBlank() ? null : email.trim();
        clienteRepository.save(new Cliente(usuario, nome.trim(), telefone.trim(), emailOuNulo));
    }
}