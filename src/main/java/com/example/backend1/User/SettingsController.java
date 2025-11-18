package com.example.backend1.User;

import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Mock settings ง่าย ๆ ให้ frontend ใช้งานได้
 * GET  /api/settings
 * PUT  /api/settings
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SettingsController {

    @GetMapping("/settings")
    public Map<String, Object> getSettings() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("theme", "LIGHT");
        m.put("notificationsEnabled", false);
        m.put("negativeThreshold", 20);
        m.put("sources", List.of("twitter", "pantip"));
        return m;
    }

    @PutMapping("/settings")
    public Map<String, Object> updateSettings(@RequestBody Map<String, Object> body) {
        // ตอนนี้ยังไม่เซฟลง DB – ส่งค่าที่รับมากลับไปเฉย ๆ
        return body;
    }
}
