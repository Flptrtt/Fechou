package com.fechou.service;

import com.fechou.dto.ClienteForm;
import com.fechou.exception.NaoEncontradoException;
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

    @Transactional(readOnly = true)
    public Cliente buscar(Long id) {
        Usuario usuario = usuarioService.usuarioAtual();
        return clienteRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new NaoEncontradoException("Cliente não encontrado"));
    }

    @Transactional
    public void cadastrar(ClienteForm form) {
        Usuario usuario = usuarioService.usuarioAtual();
        clienteRepository.save(new Cliente(usuario, form.getNome(), form.getTelefone(), form.getEmail()));
    }

    @Transactional
    public void editar(Long id, ClienteForm form) {
        Cliente cliente = buscar(id);
        cliente.atualizar(form.getNome(), form.getTelefone(), form.getEmail());
    }
}