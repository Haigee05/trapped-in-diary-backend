package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.NPCCharacter;

public interface NPCCharacterRepository extends JpaRepository<NPCCharacter, Long> {

	List<NPCCharacter> findByScenarioId(Long scenarioId);

}
