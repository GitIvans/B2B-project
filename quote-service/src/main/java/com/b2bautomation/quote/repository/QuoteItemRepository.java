package com.b2bautomation.quote.repository;

import com.b2bautomation.quote.entity.QuoteItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteItemRepository extends JpaRepository<QuoteItem, Long> {
}