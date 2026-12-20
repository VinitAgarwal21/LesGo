package com.citycompanion.kafka;

import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/failed-events")
public class FailedEventController {
    private final FailedEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public FailedEventController(FailedEventRepository repository, KafkaTemplate<String, String> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @GetMapping
    public List<FailedEvent> list() { return repository.findAll(); }

    @PostMapping("/{id}/replay")
    public ResponseEntity<Void> replay(@PathVariable UUID id) {
        FailedEvent failed = repository.findById(id).orElseThrow();
        kafkaTemplate.send(failed.getTopic(), failed.getPartitionKey() == null ? "replay" : failed.getPartitionKey(), failed.getPayload());
        return ResponseEntity.accepted().build();
    }
}
