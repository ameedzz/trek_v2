package com.trek.repository;

import com.trek.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findByUserIdOrderBySearchedAtDesc(Long userId);

    @Query("SELECT s.keyword, COUNT(s) as freq FROM SearchHistory s " +
           "GROUP BY s.keyword ORDER BY freq DESC LIMIT 10")
    List<Object[]> findTopKeywords();

    @Query("SELECT FUNCTION('DATE', s.searchedAt) as day, COUNT(s) as cnt " +
           "FROM SearchHistory s GROUP BY FUNCTION('DATE', s.searchedAt) " +
           "ORDER BY day DESC LIMIT 7")
    List<Object[]> findSearchesByDay();

    long countByUserId(Long userId);
    long count();
}
