package com.example.shortener.service;

import com.example.shortener.model.ShortLink;
import com.example.shortener.repository.ShortLinkRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class UrlShortenerService {

    private final ShortLinkRepository repository;
    private final Random random = new Random();
    private static final String BASE_URL = "http://localhost:8080/";
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public UrlShortenerService(ShortLinkRepository repository) {
        this.repository = repository;
    }

    // 1. Создание ссылки. TTL (время жизни) задается программно - 24 часа.
    public String createShortLink(String originalUrl, String userId, Integer maxClicks) {
        String shortCode = generateUniqueCode();

        ShortLink link = new ShortLink();
        link.setOriginalUrl(originalUrl);
        link.setShortCode(shortCode);
        link.setUserId(userId);
        link.setMaxClicks(maxClicks);

        // Время жизни задается программно - ровно 24 часа
        link.setExpiresAt(LocalDateTime.now().plusDays(1));

        repository.save(link);
        return BASE_URL + shortCode;
    }

    // 2. Переход по ссылке (с проверкой лимитов и активности)
    public String getOriginalUrl(String shortCode) {
        Optional<ShortLink> optionalLink = repository.findByShortCode(shortCode);

        if (optionalLink.isEmpty()) {
            throw new RuntimeException("Ссылка не найдена");
        }

        ShortLink link = optionalLink.get();

        if (!link.isActive()) {
            throw new RuntimeException("Ссылка заблокирована");
        }

        if (link.getExpiresAt() != null && link.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Срок действия ссылки истек");
        }

        if (link.getMaxClicks() != null && link.getCurrentClicks() >= link.getMaxClicks()) {
            // Если лимит исчерпан - блокируем
            link.setActive(false);
            repository.save(link);
            throw new RuntimeException("Лимит переходов исчерпан");
        }

        link.setCurrentClicks(link.getCurrentClicks() + 1);
        repository.save(link);
        return link.getOriginalUrl();
    }

    // 3. Редактирование ссылки (только владелец)
    public void updateLink(String shortCode, String userId, String newOriginalUrl) {
        ShortLink link = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("Ссылка не найдена"));
        if (!link.getUserId().equals(userId)) {
            throw new RuntimeException("У вас нет прав на редактирование этой ссылки");
        }
        link.setOriginalUrl(newOriginalUrl);
        repository.save(link);
    }

    // 4. Удаление ссылки (только владелец)
    public void deleteLink(String shortCode, String userId) {
        ShortLink link = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("Ссылка не найдена"));
        if (!link.getUserId().equals(userId)) {
            throw new RuntimeException("У вас нет прав на удаление этой ссылки");
        }
        repository.delete(link);
    }

    // 5. Получить все ссылки пользователя
    public List<ShortLink> getUserLinks(String userId) {
        return repository.findByUserId(userId);
    }

    // 6. Автоудаление просроченных ссылок (раз в час)
    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredLinks() {
        repository.deleteExpiredLinks(LocalDateTime.now());
    }

    // 7. Генерация кода
    private String generateUniqueCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
            }
            code = sb.toString();
        } while (repository.findByShortCode(code).isPresent());
        return code;
    }
}