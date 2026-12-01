
package br.com.fazponte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.Doacao;

public interface DoacaoRepository extends JpaRepository<Doacao, Long> {

    List<Doacao> findByUsuarioId(Long usuarioId);

    List<Doacao> findByNecessidadeId(Long necessidadeId);

    List<Doacao> findByStatus(String status);
}
