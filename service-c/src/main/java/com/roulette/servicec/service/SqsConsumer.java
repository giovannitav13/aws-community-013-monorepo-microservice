package com.roulette.servicec.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.roulette.servicec.model.StatisticaUtente;
import com.roulette.servicec.repository.StatisticaUtenteRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class SqsConsumer {

    private static final Logger log = LoggerFactory.getLogger(SqsConsumer.class);
    private final SqsClient sqsClient;
    private final StatisticaUtenteRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String sqsBetaUrl;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean running = true;

    public SqsConsumer(SqsClient sqsClient, StatisticaUtenteRepository repository,
                       @Value("${app.sqs-beta-url}") String sqsBetaUrl) {
        this.sqsClient = sqsClient;
        this.repository = repository;
        this.sqsBetaUrl = sqsBetaUrl;
    }

    @PostConstruct
    public void start() {
        executor.submit(this::poll);
        log.info("SQS consumer started, polling {}", sqsBetaUrl);
    }

    @PreDestroy
    public void stop() {
        running = false;
        executor.shutdownNow();
    }

    private void poll() {
        while (running) {
            try {
                List<Message> messages = sqsClient.receiveMessage(ReceiveMessageRequest.builder()
                        .queueUrl(sqsBetaUrl)
                        .maxNumberOfMessages(10)
                        .waitTimeSeconds(20)
                        .build()).messages();

                for (Message msg : messages) {
                    processMessage(msg);
                    sqsClient.deleteMessage(DeleteMessageRequest.builder()
                            .queueUrl(sqsBetaUrl)
                            .receiptHandle(msg.receiptHandle())
                            .build());
                }
            } catch (Exception e) {
                if (running) {
                    log.error("Error polling SQS", e);
                }
            }
        }
    }

    private void processMessage(Message msg) {
        try {
            JsonNode body = objectMapper.readTree(msg.body());
            // SNS wraps the message in a "Message" field
            JsonNode payload = body.has("Message")
                    ? objectMapper.readTree(body.get("Message").asText())
                    : body;

            String username = payload.get("username").asText();
            BigDecimal importoTotale = payload.get("importoTotale").decimalValue();
            BigDecimal importoVinto = payload.get("importoVinto").decimalValue();

            StatisticaUtente stat = new StatisticaUtente(username, importoTotale, importoVinto);
            repository.save(stat);
            log.info("Saved stats for user={}, giocato={}, vinto={}", username, importoTotale, importoVinto);
        } catch (Exception e) {
            log.error("Error processing message: {}", msg.body(), e);
        }
    }
}
