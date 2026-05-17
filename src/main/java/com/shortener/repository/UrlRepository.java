package com.shortener.repository;

import com.shortener.entity.Url;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long> {

    Optional<Url> findByShortCodeAndIsActiveTrue(
            String shortCode
    );

    Optional<Url> findByCustomAlias(
            String customAlias
    );

    Page<Url> findByUserId(
            Long userId,
            Pageable pageable
    );

    Page<Url> findByUserIdOrderByCreatedAtDesc(
            Long userId,
            Pageable pageable
    );

    @Modifying
    @Transactional
    @Query("""
        UPDATE Url u
        SET u.clicksCount = u.clicksCount + 1
        WHERE u.shortCode = :shortCode
    """)
    void incrementClickCount(
            @Param("shortCode") String shortCode
    );

    @Modifying
    @Transactional
    @Query("""
        UPDATE Url u
        SET u.isActive = false
        WHERE u.expiresAt < :now
    """)
    int deactivateExpiredUrls(
            @Param("now") LocalDateTime now
    );
}