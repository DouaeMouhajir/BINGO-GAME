package com.ensa.bingo.repository;

import com.ensa.bingo.model.GameHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GameHistoryRepository extends JpaRepository<GameHistory, Long> {
    List<GameHistory> findAllByOrderByEndedAtDesc();
}
