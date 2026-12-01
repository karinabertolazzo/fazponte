
package br.com.fazponte.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import br.com.fazponte.entity.Cartinha;

public interface CartinhaRepository extends JpaRepository<Cartinha, Long> {

    List<Cartinha> findByAtivoTrue();

    List<Cartinha> findByCampanhaIdAndAtivoTrue(Long campanhaId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Cartinha c WHERE c.id = :id")
    Optional<Cartinha> buscarPorIdComBloqueio(@Param("id") Long id);
}
