package com.roulette.servicea.service;

import com.roulette.servicea.model.Giocata;
import com.roulette.servicea.repository.GiocataRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class RouletteService {

    private final GiocataRepository repository;
    private final SnsClient snsClient;
    private final RestTemplate restTemplate;
    private final String snsTopicArn;
    private final String serviceBUrl;

    public RouletteService(GiocataRepository repository, SnsClient snsClient,
                           @Value("${app.sns-topic-arn}") String snsTopicArn,
                           @Value("${app.service-b-url}") String serviceBUrl) {
        this.repository = repository;
        this.snsClient = snsClient;
        this.restTemplate = new RestTemplate();
        this.snsTopicArn = snsTopicArn;
        this.serviceBUrl = serviceBUrl;
    }

    public Map<String, Object> piazzaGiocata(String username, List<Integer> numeriSelezionati, BigDecimal importoTotale) {
        int numeroVincente = ThreadLocalRandom.current().nextInt(0, 14);

        BigDecimal importoPerNumero = importoTotale.divide(
                BigDecimal.valueOf(numeriSelezionati.size()), 2, RoundingMode.HALF_UP);

        boolean haVinto = numeriSelezionati.contains(numeroVincente);
        BigDecimal importoVinto = haVinto
                ? importoPerNumero.multiply(BigDecimal.valueOf(13))
                : BigDecimal.ZERO;

        String numeriStr = numeriSelezionati.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        Giocata giocata = new Giocata(username, numeriStr, importoTotale, numeroVincente, importoVinto);
        repository.save(giocata);

        publishToSns(giocata, haVinto);

        return Map.of(
                "numeroVincente", numeroVincente,
                "haVinto", haVinto,
                "importoVinto", importoVinto
        );
    }

    @SuppressWarnings("unchecked")
    public List<Integer> getUltimiNumeri() {
        Map<String, Object> response = restTemplate.getForObject(
                serviceBUrl + "/numeri-estratti", Map.class);
        return (List<Integer>) response.get("numeri");
    }

    private void publishToSns(Giocata giocata, boolean haVinto) {
        String message = String.format(
                "{\"id\":\"%s\",\"username\":\"%s\",\"numeriGiocati\":\"%s\"," +
                "\"importoTotale\":%.2f,\"numeroVincente\":%d,\"importoVinto\":%.2f,\"haVinto\":%b}",
                giocata.getId(), giocata.getUsername(), giocata.getNumeriGiocati(),
                giocata.getImportoTotale(), giocata.getNumeroVincente(),
                giocata.getImportoVinto(), haVinto);

        snsClient.publish(PublishRequest.builder()
                .topicArn(snsTopicArn)
                .message(message)
                .build());
    }
}
