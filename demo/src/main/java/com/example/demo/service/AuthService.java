package com.example.demo.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.UserProfileResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.RegisterResponse;
import com.example.demo.entity.User;
import com.example.demo.entity.UserRole;
import com.example.demo.exception.ConflictException;
import com.example.demo.exception.UnauthorizedException;
import com.example.demo.repository.UserRepository;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	public RegisterResponse register(RegisterRequest request) {
		if (userRepository.existsByUsername(request.username())) {
			throw new ConflictException("ชื่อผู้ใช้นี้ถูกใช้แล้ว");
		}
		if (userRepository.existsByEmail(request.email())) {
			throw new ConflictException("อีเมลนี้ถูกใช้แล้ว");
		}

		User user = new User();
		user.setUsername(request.username());
		user.setEmail(request.email());
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setRole(UserRole.STUDENT);
		User saved = userRepository.save(user);

		return new RegisterResponse(
				saved.getId(),
				saved.getUsername(),
				saved.getEmail(),
				saved.getRole(),
				saved.getCreatedAt());
	}

	public LoginResponse login(LoginRequest request) {
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.username(), request.password()));
		}
		catch (AuthenticationException exception) {
			throw new UnauthorizedException("ชื่อผู้ใช้หรือรหัสผ่านไม่ถูกต้อง");
		}

		User user = userRepository.findByUsername(request.username())
				.orElseThrow(() -> new UnauthorizedException("ชื่อผู้ใช้หรือรหัสผ่านไม่ถูกต้อง"));
		return new LoginResponse(
				jwtService.generateToken(user),
				"Bearer",
				jwtService.getExpirationSeconds(),
				user.getUsername(),
				user.getRole());
	}

	public UserProfileResponse getProfile(String username) {
		return toProfile(userRepository.findByUsername(username)
				.orElseThrow(() -> new UnauthorizedException("ไม่พบผู้ใช้")));
	}

	public UserProfileResponse updateConsent(String username, boolean consentGiven) {
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new UnauthorizedException("ไม่พบผู้ใช้"));
		user.setConsentGiven(consentGiven);
		return toProfile(userRepository.save(user));
	}

	private UserProfileResponse toProfile(User user) {
		return new UserProfileResponse(
				user.getId(),
				user.getUsername(),
				user.getEmail(),
				user.getRole(),
				user.getCreatedAt(),
				user.isConsentGiven());
	}

}
