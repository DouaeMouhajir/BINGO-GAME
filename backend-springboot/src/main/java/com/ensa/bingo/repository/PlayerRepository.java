package com.ensa.bingo.repository;

import com.ensa.bingo.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    Optional<Player> findByEmail(String email);
    List<Player> findTop10ByOrderByWinsDesc();
}
