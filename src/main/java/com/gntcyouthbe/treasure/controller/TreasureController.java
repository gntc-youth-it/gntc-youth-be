package com.gntcyouthbe.treasure.controller;

import com.gntcyouthbe.treasure.model.response.TreasureDrawResponse;
import com.gntcyouthbe.treasure.model.response.TreasureStatusResponse;
import com.gntcyouthbe.treasure.service.TreasureService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// QR 보물찾기 사이트는 로그인을 쓰지 않으므로 둘 다 누구나 부른다
@RestController
@RequestMapping("/treasure")
@RequiredArgsConstructor
public class TreasureController {

    private final TreasureService treasureService;

    @GetMapping
    public ResponseEntity<TreasureStatusResponse> getStatus() {
        return ResponseEntity.ok(treasureService.getStatus());
    }

    // 보물이 다 나갔어도 200이다. 결과는 result로 구분한다
    @PostMapping("/draw")
    public ResponseEntity<TreasureDrawResponse> draw() {
        return ResponseEntity.ok(treasureService.draw());
    }
}
