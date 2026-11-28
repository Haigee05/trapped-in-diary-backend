package com.example.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.entity.Scenario;
import com.example.demo.entity.User;
import com.example.demo.entity.UserRole;
import com.example.demo.repository.ScenarioRepository;
import com.example.demo.repository.UserRepository;

@Component
public class DataSeeder implements ApplicationRunner {

	private final ScenarioRepository scenarioRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String adminUsername;
	private final String adminEmail;
	private final String adminPassword;

	public DataSeeder(ScenarioRepository scenarioRepository,
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.admin.username:admin}") String adminUsername,
			@Value("${app.admin.email:admin@example.com}") String adminEmail,
			@Value("${app.admin.password}") String adminPassword) {
		this.scenarioRepository = scenarioRepository;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.adminUsername = adminUsername;
		this.adminEmail = adminEmail;
		this.adminPassword = adminPassword;
	}

	@Override
	public void run(ApplicationArguments args) {
		seedAdmin();
		seedScenarios();
	}

	private void seedScenarios() {
		seedScenario(1, "The Unsent Letter", "ห้องสมุดเก่า",
				"จดหมายที่ไม่เคยถูกส่งกำลังเปิดเผยความลับของผู้เขียน");
		seedScenario(2, "Whispers in the Hall", "โถงทางเดินชั้นสาม",
				"เสียงกระซิบยามค่ำคืนเชื่อมโยงนักเรียนหลายคนเข้าด้วยกัน");
		seedScenario(3, "The Last Page", "ห้องเก็บเอกสาร",
				"หน้าสุดท้ายในไดอารี่บันทึกเหตุการณ์ที่ยังไม่เกิดขึ้น");
	}

	private void seedScenario(int chapterNumber, String title, String location, String description) {
		if (scenarioRepository.findByChapterNumber(chapterNumber).isPresent()) {
			return;
		}

		Scenario scenario = new Scenario();
		scenario.setChapterNumber(chapterNumber);
		scenario.setTitle(title);
		scenario.setLocation(location);
		scenario.setDescription(description);
		scenario.setSystemPromptBase("Chapter " + chapterNumber + ": " + description);
		scenarioRepository.save(scenario);
	}

	private void seedAdmin() {
		User existingAdmin = userRepository.findByUsername(adminUsername).orElse(null);
		if (existingAdmin != null) {
			if (existingAdmin.getRole() != UserRole.ADMIN || !existingAdmin.getEmail().equals(adminEmail)) {
				throw new IllegalStateException("Configured admin username is already assigned to another account");
			}
			return;
		}
		if (userRepository.existsByEmail(adminEmail)) {
			throw new IllegalStateException("Admin email is already assigned to another user");
		}
		if (adminPassword.isBlank()) {
			throw new IllegalStateException("app.admin.password must not be blank");
		}

		User admin = new User();
		admin.setUsername(adminUsername);
		admin.setEmail(adminEmail);
		admin.setPasswordHash(passwordEncoder.encode(adminPassword));
		admin.setRole(UserRole.ADMIN);
		userRepository.save(admin);
	}

}
