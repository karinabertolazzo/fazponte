
package br.com.fazponte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.ProgramacaoCampanha;

public interface ProgramacaoCampanhaRepository
        extends JpaRepository<ProgramacaoCampanha, Long> {

    List<ProgramacaoCampanha> findByCampanhaIdAndAtivoTrueOrderByDataEventoAsc(
            Long campanhaId
    );

    boolean existsByCampanhaIdAndDataEventoAndAtivoTrue(
            Long campanhaId,
            java.time.LocalDate dataEvento
    );
}
