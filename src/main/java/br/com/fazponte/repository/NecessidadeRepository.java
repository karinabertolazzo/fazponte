
package br.com.fazponte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.Necessidade;

public interface NecessidadeRepository extends JpaRepository<Necessidade, Long> {

    List<Necessidade> findByAtivoTrue();

    List<Necessidade> findByCampanhaIdAndAtivoTrue(Long campanhaId);

}
