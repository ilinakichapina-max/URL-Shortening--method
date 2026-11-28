package com.example.shortener.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ShortLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    @Column(unique = true, nullable = false, length = 10)
    private String shortCode;

    private Integer maxClicks;
    private Integer currentClicks = 0;
    private LocalDateTime expiresAt;

    // НОВЫЕ ПОЛЯ ДЛЯ ЭТАПА 2
    @Column(nullable = false)
    private String userId; // UUID пользователя

    private boolean isActive = true; // Флаг активности (блокировка)

    // --- ГЕТТЕРЫ И СЕТТЕРЫ ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }

    public String getShortCode() { return shortCode; }
    public void setShortCode(String shortCode) { this.shortCode = shortCode; }

    public Integer getMaxClicks() { return maxClicks; }
    public void setMaxClicks(Integer maxClicks) { this.maxClicks = maxClicks; }

    public Integer getCurrentClicks() { return currentClicks; }
    public void setCurrentClicks(Integer currentClicks) { this.currentClicks = currentClicks; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}