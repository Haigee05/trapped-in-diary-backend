package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.GameSession;
import com.example.demo.entity.SessionStatus;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

	List<GameSession> findByUserId(Long userId);

	List<GameSession> findByUserIdAndStatus(Long userId, SessionStatus status);

}
