
package br.com.fazponte.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import br.com.fazponte.entity.Apadrinhamento;

public interface ApadrinhamentoRepository
        extends JpaRepository<Apadrinhamento, Long> {

    List<Apadrinhamento> findByUsuarioId(Long usuarioId);

    List<Apadrinhamento> findByCartinhaId(Long cartinhaId);

    List<Apadrinhamento> findByStatus(String status);

    Optional<Apadrinhamento> findByCartinhaIdAndStatusIn(
            Long cartinhaId, List<String> status);

    boolean existsByCartinhaIdAndStatusIn(
            Long cartinhaId, List<String> status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Apadrinhamento a WHERE a.id = :id")
    Optional<Apadrinhamento> buscarPorIdComBloqueio(
            @Param("id") Long id);
}
