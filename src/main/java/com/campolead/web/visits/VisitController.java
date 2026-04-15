package com.campolead.web.visits;

import com.campolead.security.AccessContextService;
import com.campolead.web.visits.dto.VisitCreateRequest;
import com.campolead.web.visits.dto.VisitResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/visits")
@RequiredArgsConstructor
public class VisitController {

    private final VisitService visitService;
    private final AccessContextService accessContextService;

    @PostMapping
    public VisitResponse create(@Valid @RequestBody VisitCreateRequest body) {
        return visitService.create(accessContextService.require(), body);
    }

    @GetMapping
    public List<VisitResponse> list(
            @RequestParam UUID producerId, @RequestParam(required = false) Integer limit) {
        return visitService.listByProducer(accessContextService.require(), producerId, limit);
    }

    @GetMapping("/recent")
    public List<VisitResponse> recent(@RequestParam(required = false) Integer limit) {
        return visitService.recent(accessContextService.require(), limit);
    }

    @GetMapping("/{id}")
    public VisitResponse get(@PathVariable UUID id) {
        return visitService.get(accessContextService.require(), id);
    }
}
