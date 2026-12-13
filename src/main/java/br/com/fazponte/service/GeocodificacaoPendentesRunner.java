package br.com.fazponte.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import br.com.fazponte.entity.Ong;
import br.com.fazponte.repository.OngRepository;

// Ao iniciar o sistema, calcula as coordenadas das ONGs que ainda não têm.
@Component
public class GeocodificacaoPendentesRunner implements ApplicationRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(GeocodificacaoPendentesRunner.class);

    private final OngRepository ongRepository;
    private final GeocodificacaoService geocodificacaoService;

    public GeocodificacaoPendentesRunner(
            OngRepository ongRepository,
            GeocodificacaoService geocodificacaoService) {

        this.ongRepository = ongRepository;
        this.geocodificacaoService = geocodificacaoService;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Em segundo plano, para não atrasar a subida do sistema.
        Thread tarefa = new Thread(this::processar, "geocodificar-ongs-pendentes");
        tarefa.setDaemon(true);
        tarefa.start();
    }

    private void processar() {
        List<Ong> pendentes = ongRepository.findAll().stream()
                .filter(ong -> ong.getLatitude() == null || ong.getLongitude() == null)
                .toList();

        if (pendentes.isEmpty()) {
            return;
        }

        logger.info("Calculando coordenadas de {} ONG(s) sem localização.",
                pendentes.size());

        for (Ong ong : pendentes) {
            geocodificacaoService.localizar(
                    ong.getRua(),
                    ong.getNumero(),
                    ong.getBairro(),
                    ong.getCidade(),
                    ong.getEstado(),
                    ong.getCep()
            ).ifPresent(coordenadas -> {
                ong.setLatitude(coordenadas.latitude());
                ong.setLongitude(coordenadas.longitude());
                ongRepository.save(ong);
                logger.info("Coordenadas salvas para a ONG {}.", ong.getId());
            });
        }

        logger.info("Cálculo de coordenadas concluído.");
    }
}