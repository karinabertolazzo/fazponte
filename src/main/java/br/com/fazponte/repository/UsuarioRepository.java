
package br.com.fazponte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.fazponte.entity.Usuario;
import java.util.Optional;


public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailAcesso(String emailAcesso);
    Optional<Usuario> findByEmailAcesso(String emailAcesso);

}
