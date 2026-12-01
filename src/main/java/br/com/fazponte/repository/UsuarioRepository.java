
package br.com.fazponte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.fazponte.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailAcesso(String emailAcesso);

}
