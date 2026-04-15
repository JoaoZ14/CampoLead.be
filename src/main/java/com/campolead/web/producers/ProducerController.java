package com.campolead.web.producers;

import com.campolead.common.PageResponse;
import com.campolead.security.AccessContext;
import com.campolead.security.AccessContextService;
import com.campolead.web.producers.dto.ProducerRequest;
import com.campolead.web.producers.dto.ProducerResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/producers")
@RequiredArgsConstructor
public class ProducerController {

    private final ProducerService producerService;
    private final AccessContextService accessContextService;

    @PostMapping
    public ProducerResponse create(@Valid @RequestBody ProducerRequest body) {
        return producerService.create(accessContextService.require(), body);
    }

    @GetMapping
    public PageResponse<ProducerResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false, defaultValue = "") String name,
            @RequestParam(required = false, defaultValue = "") String city) {
        return producerService.list(accessContextService.require(), page, size, name, city);
    }

    @GetMapping("/{id}")
    public ProducerResponse get(@PathVariable UUID id) {
        return producerService
                .get(accessContextService.require(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produtor não encontrado"));
    }

    @PutMapping("/{id}")
    public ProducerResponse put(@PathVariable UUID id, @Valid @RequestBody ProducerRequest body) {
        return producerService.replace(accessContextService.require(), id, body);
    }
}
