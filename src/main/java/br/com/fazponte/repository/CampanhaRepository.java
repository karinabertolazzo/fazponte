
package br.com.fazponte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.Campanha;
import br.com.fazponte.enums.StatusCampanha;

public interface CampanhaRepository extends JpaRepository<Campanha, Long> {

    // Todas as campanhas ativas, independentemente do status.
    List<Campanha> findByAtivoTrue();

    // Campanhas ativas de uma ONG específica.
    List<Campanha> findByOngIdAndAtivoTrue(Long ongId);

    // Somente campanhas publicadas.
    List<Campanha> findByAtivoTrueAndStatus(
            StatusCampanha status
    );

    // Campanhas publicadas de uma ONG específica.
    List<Campanha> findByOngIdAndAtivoTrueAndStatus(
            Long ongId,
            StatusCampanha status
    );
}
