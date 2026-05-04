package com.b2bautomation.quote.repository;

import com.b2bautomation.quote.entity.QuoteStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuoteStatusHistoryRepository extends JpaRepository<QuoteStatusHistory, Long> {
    List<QuoteStatusHistory> findByQuoteIdOrderByChangedAtAsc(Long quoteId);
}