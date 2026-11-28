package com.example.shortener.repository;

import com.example.shortener.model.ShortLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShortLinkRepository extends JpaRepository<ShortLink, Long> {
    Optional<ShortLink> findByShortCode(String shortCode);
    List<ShortLink> findByUserId(String userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ShortLink s WHERE s.expiresAt < :now")
    void deleteExpiredLinks(LocalDateTime now);
}