package com.cts.controller;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.cts.api.ApiResponse;
import com.cts.dto.CitizenResponseDto;
import com.cts.dto.ForgotPasswordRequest;
import com.cts.dto.ForgotUsernameRequest;
import com.cts.dto.LoginRequest;
import com.cts.dto.LoginResponse;
import com.cts.dto.RegisterRequest;
import com.cts.dto.ResetPasswordRequest;
import com.cts.dto.UserResponseDTO;
import com.cts.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
	    authService.register(request);
	    return ResponseEntity.ok(Map.of("message", "User registered successfully"));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/admin/register")
	public ResponseEntity<?> adminRegisterUser(@RequestBody RegisterRequest request) {
		authService.adminRegisterUser(request);
		return ResponseEntity.ok(Map.of("message","User registered successfully"));
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
		LoginResponse response = authService.login(request);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/forgot-username")
	public ResponseEntity<?> forgotUsername(@RequestBody ForgotUsernameRequest request) {
		String username = authService.forgotUsername(request);
		return ResponseEntity.ok(Map.of("message","Your username is: " + username));
	}

	@PostMapping("/forgot-password")
	public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
		authService.generateResetToken(request.getUsername());
		return ResponseEntity.ok(Map.of("message","Password reset token generated. Check console."));
	}

	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
		authService.resetPassword(request);
		return ResponseEntity.ok(Map.of("message","Password reset successful"));
	}

	@GetMapping("/citizens/{id}")
	public ResponseEntity<ApiResponse<CitizenResponseDto>> getCitizenById(@PathVariable Long id) {
		CitizenResponseDto citizen = authService.getCitizenById(id);
		return ResponseEntity.ok(ApiResponse.<CitizenResponseDto>builder()
				.status("SUCCESS")
				.message("Citizen retrieved")
				.data(citizen)
				.build());
	}

	@PreAuthorize("hasRole('SUPERVISOR') or hasRole('ADMIN')")
	@GetMapping("/users/workers/active")
	public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllActiveWorkers() {
		List<UserResponseDTO> workers = authService.getAllActiveWorkers();
		return ResponseEntity.ok(ApiResponse.<List<UserResponseDTO>>builder()
				.status("SUCCESS")
				.message("Active workers retrieved")
				.data(workers)
				.build());
	}
	
	@PreAuthorize("hasRole('SUPERVISOR') or hasRole('ADMIN')")
	@GetMapping("/users/workers/{id}")
	public ResponseEntity<ApiResponse<UserResponseDTO>> getWorkerById(@PathVariable Long id) {
		UserResponseDTO worker = authService.getWorkerById(id);
		return ResponseEntity.ok(ApiResponse.<UserResponseDTO>builder()
				.status("SUCCESS")
				.message("Worker retrieved")
				.data(worker)
				.build());
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/users")
	public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers() {
		List<UserResponseDTO> users = authService.getAllUsers();
		return ResponseEntity.ok(ApiResponse.<List<UserResponseDTO>>builder()
				.status("SUCCESS")
				.message("Users retrieved")
				.data(users)
				.build());
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/users/{id}/status")
	public ResponseEntity<ApiResponse<UserResponseDTO>> changeStatusUser(@PathVariable Long id,@RequestParam String status) {
		UserResponseDTO user = authService.changeStatusUser(id,status);
		return ResponseEntity.ok(ApiResponse.<UserResponseDTO>builder()
				.status("SUCCESS")
				.message("User status updated")
				.data(user)
				.build());
	}
}