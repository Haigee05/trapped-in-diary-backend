package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.ConversationTurn;

public interface ConversationTurnRepository extends JpaRepository<ConversationTurn, Long> {

	List<ConversationTurn> findBySessionIdOrderByCreatedAtAsc(Long sessionId);

}
