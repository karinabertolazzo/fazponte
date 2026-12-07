
package br.com.fazponte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.AtividadeVoluntaria;

public interface AtividadeVoluntariaRepository
        extends JpaRepository<AtividadeVoluntaria, Long> {

    List<AtividadeVoluntaria> findByAtivoTrue();

    List<AtividadeVoluntaria> findByCampanhaIdAndAtivoTrue(Long campanhaId);

}
