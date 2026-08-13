package com.trek.repository;

import com.trek.entity.TrendingKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrendingKeywordRepository extends JpaRepository<TrendingKeyword, Long> {
    Optional<TrendingKeyword> findByKeyword(String keyword);
    List<TrendingKeyword> findTop10ByOrderBySearchCountDesc();
}
