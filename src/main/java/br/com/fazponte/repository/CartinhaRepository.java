package br.com.fazponte.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.fazponte.entity.Cartinha;

public interface CartinhaRepository extends JpaRepository<Cartinha, Long> {

    List<Cartinha> findByAtivoTrue();

    List<Cartinha> findByCampanhaIdAndAtivoTrue(Long campanhaId);

    // Todas as cartinhas das campanhas de uma ONG (painel da ONG).
    List<Cartinha> findByCampanhaOngIdAndAtivoTrueOrderByDataCadastroDesc(Long ongId);

    // Cartinhas apadrinhadas por um usuário (tela "Minhas cartinhas").
    List<Cartinha> findByPadrinhoIdAndAtivoTrueOrderByDataApadrinhamentoDesc(Long padrinhoId);

    long countByPadrinhoIdAndStatusAndAtivoTrue(Long padrinhoId, String status);

    // Bloqueia a linha (FOR UPDATE): dois cliques ao mesmo tempo não
    // apadrinham a mesma cartinha. Precisa rodar dentro de @Transactional.
    @Query(
        value = "SELECT * FROM cartinha WHERE id = :id FOR UPDATE",
        nativeQuery = true
    )
    Optional<Cartinha> buscarPorIdComBloqueio(@Param("id") Long id);
}