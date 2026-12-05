
package br.com.fazponte.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.AtividadeVoluntaria;

public interface AtividadeVoluntariaRepository
        extends JpaRepository<AtividadeVoluntaria, Long> {

    List<AtividadeVoluntaria> findByAtivoTrue();

    List<AtividadeVoluntaria> findByCampanhaIdAndAtivoTrue(Long campanhaId);

    boolean existsByCampanhaIdAndTituloIgnoreCaseAndDataAtividadeAndHorarioInicioAndHorarioFimAndAtivoTrue(
            Long campanhaId,
            String titulo,
            LocalDate dataAtividade,
            LocalTime horarioInicio,
            LocalTime horarioFim
    );

    boolean existsByCampanhaIdAndTituloIgnoreCaseAndDataAtividadeAndHorarioInicioAndHorarioFimAndAtivoTrueAndIdNot(
            Long campanhaId,
            String titulo,
            LocalDate dataAtividade,
            LocalTime horarioInicio,
            LocalTime horarioFim,
            Long id
    );
}
