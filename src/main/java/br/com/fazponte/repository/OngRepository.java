
package br.com.fazponte.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.Ong;

public interface OngRepository extends JpaRepository<Ong, Long> {

    List<Ong> findAllByAtivoTrue();

    Optional<Ong> findByIdAndAtivoTrue(Long id);

    boolean existsByEmailInstitucionalIgnoreCase(String emailInstitucional);

    boolean existsByEmailInstitucionalIgnoreCaseAndIdNot(
            String emailInstitucional, Long id);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, Long id);
}
