package com.campolead.web.sync;

import com.campolead.security.AccessContextService;
import com.campolead.web.sync.dto.SyncChangesResponse;
import com.campolead.web.sync.dto.SyncEventRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncService syncService;
    private final AccessContextService accessContextService;

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void events(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody SyncEventRequest body) {
        syncService.ingestEvent(accessContextService.require(), body, idempotencyKey);
    }

    @GetMapping("/changes")
    public SyncChangesResponse changes(
            @RequestParam(required = false, defaultValue = "1970-01-01T00:00:00.000Z") String since) {
        return syncService.changes(accessContextService.require(), since);
    }
}
