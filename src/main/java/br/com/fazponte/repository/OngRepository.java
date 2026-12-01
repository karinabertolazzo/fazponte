
package br.com.fazponte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.Ong;

public interface OngRepository extends JpaRepository<Ong, Long> {

    boolean existsByEmailInstitucional(String emailInstitucional);

    boolean existsByCnpj(String cnpj);

}
