package br.com.fazponte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fazponte.entity.Campanha;

public interface CampanhaRepository extends JpaRepository<Campanha, Long> {

    List<Campanha> findByAtivoTrue();

    List<Campanha> findByOngIdAndAtivoTrue(Long ongId);

}