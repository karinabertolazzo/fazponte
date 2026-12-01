
package br.com.fazponte.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.dto.OngCadastroDTO;
import br.com.fazponte.entity.Ong;
import br.com.fazponte.entity.TipoUsuario;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.repository.OngRepository;
import br.com.fazponte.repository.UsuarioRepository;

@Service
public class OngService {

    private final OngRepository ongRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public OngService(
            OngRepository ongRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.ongRepository = ongRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Ong> listarTodas() {
        return ongRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Ong buscarPorId(Long id) {
        return ongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ONG não encontrada."));
    }

    @Transactional
    public Ong cadastrar(OngCadastroDTO dados) {

        if (!dados.getSenha().equals(dados.getConfirmarSenha())) {
            throw new RuntimeException("As senhas não coincidem.");
        }

        if (ongRepository.existsByEmailInstitucional(
                dados.getEmailInstitucional())) {
            throw new RuntimeException("E-mail institucional já cadastrado.");
        }

        if (dados.getCnpj() != null && !dados.getCnpj().isBlank()
                && ongRepository.existsByCnpj(dados.getCnpj())) {
            throw new RuntimeException("CNPJ já cadastrado.");
        }

        if (usuarioRepository.existsByEmailAcesso(dados.getEmailAcesso())) {
            throw new RuntimeException("E-mail de acesso já cadastrado.");
        }

        Ong ong = new Ong();

        ong.setNome(dados.getNome());
        ong.setDescricao(dados.getDescricao());
        ong.setCnpj(dados.getCnpj());
        ong.setEmailInstitucional(dados.getEmailInstitucional());
        ong.setWhatsapp(dados.getWhatsapp());
        ong.setCep(dados.getCep());
        ong.setEstado(dados.getEstado());
        ong.setCidade(dados.getCidade());
        ong.setBairro(dados.getBairro());
        ong.setRua(dados.getRua());
        ong.setNumero(dados.getNumero());
        ong.setComplemento(dados.getComplemento());
        ong.setLogoUrl(dados.getLogoUrl());

        ong = ongRepository.save(ong);

        Usuario responsavel = new Usuario();

        responsavel.setNomeCompleto(dados.getNomeResponsavel());
        responsavel.setEmailAcesso(dados.getEmailAcesso());
        responsavel.setSenhaHash(passwordEncoder.encode(dados.getSenha()));
        responsavel.setTipoUsuario(TipoUsuario.RESPONSAVEL_ONG);
        responsavel.setOng(ong);

        usuarioRepository.save(responsavel);

        return ong;
    }

    @Transactional
    public Ong salvar(Ong ong) {
        return ongRepository.save(ong);
    }

    @Transactional
    public void excluir(Long id) {
        Ong ong = buscarPorId(id);
        ong.setAtivo(false);
        ongRepository.save(ong);
    }
}
