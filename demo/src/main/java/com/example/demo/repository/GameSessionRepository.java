package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.GameSession;
import com.example.demo.entity.SessionStatus;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

	List<GameSession> findByUserId(Long userId);

	List<GameSession> findByUserIdAndStatus(Long userId, SessionStatus status);

	@EntityGraph(attributePaths = "scenario")
	List<GameSession> findByUser_UsernameOrderByStartedAtDesc(String username);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select gs from GameSession gs where gs.id = :sessionId "
			+ "and gs.user.username = :username")
	Optional<GameSession> findOwnedByIdForUpdate(
			@Param("sessionId") Long sessionId,
			@Param("username") String username);

}
