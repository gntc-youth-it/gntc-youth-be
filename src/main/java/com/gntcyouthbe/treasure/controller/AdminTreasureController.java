package com.gntcyouthbe.treasure.controller;

import com.gntcyouthbe.treasure.model.request.TreasureBoxRefillRequest;
import com.gntcyouthbe.treasure.model.response.TreasureBoxResponse;
import com.gntcyouthbe.treasure.service.TreasureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 개수와 확률은 행사 직전에 정하고 행사 중에도 고칠 수 있게, 배포 없이 청년부 사이트의 마스터 계정으로 바꾼다
@RestController
@RequestMapping("/admin/treasure")
@RequiredArgsConstructor
public class AdminTreasureController {

    private final TreasureService treasureService;

    @GetMapping
    @PreAuthorize("hasAuthority('MASTER')")
    public ResponseEntity<TreasureBoxResponse> getBox() {
        return ResponseEntity.ok(treasureService.getBox());
    }

    @PutMapping
    @PreAuthorize("hasAuthority('MASTER')")
    public ResponseEntity<TreasureBoxResponse> refill(@Valid @RequestBody TreasureBoxRefillRequest request) {
        return ResponseEntity.ok(treasureService.refill(request));
    }
}
