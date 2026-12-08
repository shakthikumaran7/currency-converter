package com.shakthi.converter.repository;

import com.shakthi.converter.entity.ConversionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversionHistoryRepository extends JpaRepository<ConversionHistory,Long> {

    List<ConversionHistory> findByUserId(Long userId);

}
