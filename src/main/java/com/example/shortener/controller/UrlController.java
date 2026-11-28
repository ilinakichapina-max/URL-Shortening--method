package com.example.shortener.controller;

import com.example.shortener.model.ShortLink;
import com.example.shortener.service.UrlShortenerService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.awt.Desktop;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
public class UrlController {

    private final UrlShortenerService service;

    public UrlController(UrlShortenerService service) {
        this.service = service;
    }

    @GetMapping("/api/user/id")
    public ResponseEntity<String> getUserId(@RequestParam(required = false) String userId) {
        if (userId == null || userId.isEmpty()) {
            userId = UUID.randomUUID().toString();
        }
        return ResponseEntity.ok(userId);
    }

    @PostMapping("/api/links")
    public ResponseEntity<String> createLink(@RequestBody CreateLinkRequest request) {
        try {
            String userId = request.getUserId();
            if (userId == null || userId.isEmpty()) {
                userId = UUID.randomUUID().toString();
            }

            String shortUrl = service.createShortLink(
                    request.getOriginalUrl(),
                    userId,
                    request.getMaxClicks()
            );
            return ResponseEntity.ok("User ID: " + userId + " | Short URL: " + shortUrl);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        try {
            String originalUrl = service.getOriginalUrl(shortCode);
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(URI.create(originalUrl));
            return new ResponseEntity<>(headers, HttpStatus.FOUND);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.GONE).body(e.getMessage());
        }
    }

    @GetMapping("/api/open/{shortCode}")
    public ResponseEntity<String> openInBrowser(@PathVariable String shortCode) {
        try {
            String originalUrl = service.getOriginalUrl(shortCode);
            Desktop.getDesktop().browse(new URI(originalUrl));
            return ResponseEntity.ok("Открыто в браузере: " + originalUrl);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Ошибка: " + e.getMessage());
        }
    }

    @PutMapping("/api/links/{shortCode}")
    public ResponseEntity<String> updateLink(@PathVariable String shortCode, @RequestBody UpdateLinkRequest request) {
        try {
            service.updateLink(shortCode, request.getUserId(), request.getNewOriginalUrl());
            return ResponseEntity.ok("Ссылка успешно обновлена");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @DeleteMapping("/api/links/{shortCode}")
    public ResponseEntity<String> deleteLink(@PathVariable String shortCode, @RequestParam String userId) {
        try {
            service.deleteLink(shortCode, userId);
            return ResponseEntity.ok("Ссылка удалена");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @GetMapping("/api/links")
    public ResponseEntity<List<ShortLink>> getUserLinks(@RequestParam String userId) {
        return ResponseEntity.ok(service.getUserLinks(userId));
    }

    public static class CreateLinkRequest {
        private String originalUrl;
        private Integer maxClicks;
        private String userId;

        public String getOriginalUrl() { return originalUrl; }
        public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }
        public Integer getMaxClicks() { return maxClicks; }
        public void setMaxClicks(Integer maxClicks) { this.maxClicks = maxClicks; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
    }

    public static class UpdateLinkRequest {
        private String userId;
        private String newOriginalUrl;

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public String getNewOriginalUrl() { return newOriginalUrl; }
        public void setNewOriginalUrl(String newOriginalUrl) { this.newOriginalUrl = newOriginalUrl; }
    }
}
