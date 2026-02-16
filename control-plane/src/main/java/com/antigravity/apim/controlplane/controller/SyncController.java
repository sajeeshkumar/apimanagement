package com.antigravity.apim.controlplane.controller;

import com.antigravity.apim.controlplane.service.SyncService;
import com.antigravity.apim.shared.dto.SyncConfigDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncService syncService;

    @GetMapping
    public ResponseEntity<SyncConfigDTO> sync() {
        return ResponseEntity.ok(syncService.getSyncConfig());
    }
}
