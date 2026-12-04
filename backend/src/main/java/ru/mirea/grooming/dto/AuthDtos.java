package ru.mirea.grooming.dto;
import jakarta.validation.constraints.*;
public class AuthDtos { public record LoginRequest(@NotBlank @Email String email,@NotBlank String password){} public record RefreshRequest(@NotBlank String refreshToken){} public record ChangePasswordRequest(@NotBlank String currentPassword,@NotBlank @Size(min=10,max=72) String newPassword){} public record AuthResponse(String accessToken,String refreshToken,String tokenType,UserView user){} public record UserView(String id,String email,String fullName,String role,boolean mustChangePassword){} }
