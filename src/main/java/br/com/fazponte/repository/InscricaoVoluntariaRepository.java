
package br.com.fazponte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.InscricaoVoluntaria;

public interface InscricaoVoluntariaRepository
        extends JpaRepository<InscricaoVoluntaria, Long> {

    List<InscricaoVoluntaria> findByUsuarioId(Long usuarioId);

    List<InscricaoVoluntaria> findByAtividadeVoluntariaId(Long atividadeId);

    List<InscricaoVoluntaria> findByStatus(String status);

    boolean existsByUsuarioIdAndAtividadeVoluntariaId(
            Long usuarioId, Long atividadeId);
}
