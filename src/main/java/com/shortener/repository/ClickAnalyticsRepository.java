package com.shortener.repository;

import com.shortener.entity.ClickAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ClickAnalyticsRepository extends JpaRepository<ClickAnalytics, Long> {
    long countByUrlId(Long urlId);

    @Query("SELECT COUNT(DISTINCT c.ipAddress) FROM ClickAnalytics c WHERE c.url.id = :urlId")
    long countUniqueVisitors(@Param("urlId") Long urlId);

    @Query("SELECT c.browserName, COUNT(c) FROM ClickAnalytics c WHERE c.url.id = :urlId GROUP BY c.browserName")
    List<Object[]> countByBrowser(@Param("urlId") Long urlId);

    @Query("SELECT c.deviceType, COUNT(c) FROM ClickAnalytics c WHERE c.url.id = :urlId GROUP BY c.deviceType")
    List<Object[]> countByDevice(@Param("urlId") Long urlId);

    @Query("SELECT c.countryCode, COUNT(c) FROM ClickAnalytics c WHERE c.url.id = :urlId GROUP BY c.countryCode")
    List<Object[]> countByCountry(@Param("urlId") Long urlId);
}
