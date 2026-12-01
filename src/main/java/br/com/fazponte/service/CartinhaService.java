
package br.com.fazponte.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.Cartinha;
import br.com.fazponte.repository.CampanhaRepository;
import br.com.fazponte.repository.CartinhaRepository;

@Service
public class CartinhaService {

    private final CartinhaRepository cartinhaRepository;
    private final CampanhaRepository campanhaRepository;

    public CartinhaService(
            CartinhaRepository cartinhaRepository,
            CampanhaRepository campanhaRepository) {
        this.cartinhaRepository = cartinhaRepository;
        this.campanhaRepository = campanhaRepository;
    }

    public List<Cartinha> listarTodas() {
        return cartinhaRepository.findByAtivoTrue();
    }

    public List<Cartinha> listarPorCampanha(Long campanhaId) {
        return cartinhaRepository.findByCampanhaIdAndAtivoTrue(campanhaId);
    }

    public Cartinha buscarPorId(Long id) {
        return cartinhaRepository.findById(id)
                .filter(Cartinha::getAtivo)
                .orElseThrow(() -> new RuntimeException("Cartinha não encontrada."));
    }

    @Transactional
    public Cartinha cadastrar(Cartinha cartinha, Long campanhaId) {

        Campanha campanha = campanhaRepository.findById(campanhaId)
                .filter(Campanha::getAtivo)
                .orElseThrow(() -> new RuntimeException("Campanha não encontrada ou inativa."));

        if (cartinha.getTitulo() == null || cartinha.getTitulo().isBlank()) {
            throw new RuntimeException("O título da cartinha é obrigatório.");
        }

        if (cartinha.getMensagem() == null || cartinha.getMensagem().isBlank()) {
            throw new RuntimeException("A mensagem da cartinha é obrigatória.");
        }

        cartinha.setId(null);
        cartinha.setCampanha(campanha);
        cartinha.setStatus("DISPONIVEL");
        cartinha.setAtivo(true);

        return cartinhaRepository.save(cartinha);
    }

    @Transactional
    public Cartinha atualizar(Long id, Cartinha dados) {

        Cartinha cartinha = buscarPorId(id);

        if (dados.getTitulo() == null || dados.getTitulo().isBlank()) {
            throw new RuntimeException("O título da cartinha é obrigatório.");
        }

        if (dados.getMensagem() == null || dados.getMensagem().isBlank()) {
            throw new RuntimeException("A mensagem da cartinha é obrigatória.");
        }

        cartinha.setTitulo(dados.getTitulo());
        cartinha.setMensagem(dados.getMensagem());
        cartinha.setSugestaoPresente(dados.getSugestaoPresente());

        return cartinhaRepository.save(cartinha);
    }

    @Transactional
    public void excluir(Long id) {
        Cartinha cartinha = buscarPorId(id);
        cartinha.setAtivo(false);
        cartinhaRepository.save(cartinha);
    }
}
