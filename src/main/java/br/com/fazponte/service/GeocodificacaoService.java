package br.com.fazponte.service;

import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

@Service
public class GeocodificacaoService {

    private static final Logger logger =
            LoggerFactory.getLogger(GeocodificacaoService.class);

    private static final String URL_NOMINATIM =
            "https://nominatim.openstreetmap.org";

    // O Nominatim pede no máximo 1 consulta por segundo.
    private static final long INTERVALO_MINIMO = 1100;

    private final RestClient restClient;

    private long ultimaConsulta;

    public GeocodificacaoService(
            RestClient.Builder builder,
            @Value("${fazponte.geocodificacao.user-agent}") String userAgent) {

        this.restClient = builder
                .baseUrl(URL_NOMINATIM)
                .defaultHeader("User-Agent", userAgent)
                .build();
    }

    // Tenta do endereço mais preciso para o mais amplo.
    // Nunca lança erro: sem resultado, a ONG apenas fica sem coordenadas.
    public synchronized Optional<Coordenadas> localizar(
            String rua,
            String numero,
            String bairro,
            String cidade,
            String estado,
            String cep) {

        try {
            for (String consulta : montarConsultas(rua, numero, bairro, cidade, estado)) {
                Optional<Coordenadas> resultado = buscar(uri -> uri
                        .queryParam("q", "{q}")
                        .build(Map.of("q", consulta)));

                if (resultado.isPresent()) {
                    logger.info("Geocodificação OK com a consulta: {}", consulta);
                    return resultado;
                }

                // Depois das consultas com rua, tenta o CEP.
                if (consulta.equals(ultimaConsultaComRua(rua, numero, bairro, cidade, estado))
                        && cepValido(cep)) {

                    Optional<Coordenadas> porCep = buscar(uri -> uri
                            .queryParam("postalcode", "{cep}")
                            .queryParam("country", "Brazil")
                            .build(Map.of("cep", cep.trim())));

                    if (porCep.isPresent()) {
                        logger.info("Geocodificação OK pelo CEP: {}", cep);
                        return porCep;
                    }
                }
            }

            logger.warn("Endereço não encontrado: {}, {}, {}, {}, {}",
                    rua, numero, bairro, cidade, estado);

            return Optional.empty();

        } catch (RestClientException | NumberFormatException e) {
            logger.error("Falha na consulta ao Nominatim (o cadastro continua sem coordenadas).", e);
            return Optional.empty();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Consulta ao Nominatim interrompida.");
            return Optional.empty();
        }
    }

    private Optional<Coordenadas> buscar(Function<UriBuilder, URI> montarUri)
            throws InterruptedException {

        respeitarIntervalo();

        List<ResultadoNominatim> resultados = restClient
                .get()
                .uri(uriBuilder -> montarUri.apply(
                        uriBuilder
                                .path("/search")
                                .queryParam("format", "jsonv2")
                                .queryParam("limit", 1)
                                .queryParam("countrycodes", "br")))
                .retrieve()
                .body(new ParameterizedTypeReference<List<ResultadoNominatim>>() {});

        if (resultados == null || resultados.isEmpty()) {
            return Optional.empty();
        }

        ResultadoNominatim primeiro = resultados.get(0);

        return Optional.of(new Coordenadas(
                new BigDecimal(primeiro.lat()),
                new BigDecimal(primeiro.lon())));
    }

    // Lista de consultas, da mais precisa para a mais ampla (sem repetir).
    private List<String> montarConsultas(
            String rua,
            String numero,
            String bairro,
            String cidade,
            String estado) {

        String ruaComNumero = juntar(" ", rua, numero);

        Set<String> consultas = new LinkedHashSet<>();

        consultas.add(juntar(", ", ruaComNumero, bairro, cidade, estado, "Brasil"));
        consultas.add(juntar(", ", ruaComNumero, cidade, estado, "Brasil"));
        consultas.add(juntar(", ", rua, cidade, estado, "Brasil"));
        consultas.add(juntar(", ", bairro, cidade, estado, "Brasil"));
        consultas.add(juntar(", ", cidade, estado, "Brasil"));

        consultas.removeIf(String::isBlank);

        return new ArrayList<>(consultas);
    }

    // A última consulta que ainda usa a rua (depois dela entra o CEP).
    private String ultimaConsultaComRua(
            String rua,
            String numero,
            String bairro,
            String cidade,
            String estado) {

        return juntar(", ", rua, cidade, estado, "Brasil");
    }

    private String juntar(String separador, String... partes) {
        List<String> validas = new ArrayList<>();

        for (String parte : partes) {
            if (parte != null && !parte.isBlank()) {
                validas.add(parte.trim());
            }
        }

        return String.join(separador, validas);
    }

    private boolean cepValido(String cep) {
        return cep != null && cep.replaceAll("\\D", "").length() == 8;
    }

    private void respeitarIntervalo() throws InterruptedException {

        long agora = System.currentTimeMillis();
        long tempoDecorrido = agora - ultimaConsulta;

        if (tempoDecorrido < INTERVALO_MINIMO) {
            Thread.sleep(INTERVALO_MINIMO - tempoDecorrido);
        }

        ultimaConsulta = System.currentTimeMillis();
    }

    private record ResultadoNominatim(
            String lat,
            String lon) {
    }

    public record Coordenadas(
            BigDecimal latitude,
            BigDecimal longitude) {
    }
}