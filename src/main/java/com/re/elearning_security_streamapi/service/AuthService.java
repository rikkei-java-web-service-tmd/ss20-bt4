package com.re.elearning_security_streamapi.service;

import com.re.elearning_security_streamapi.dto.AuthRequest;
import com.re.elearning_security_streamapi.dto.AuthResponse;
import com.re.elearning_security_streamapi.dto.RefreshRequest;
import com.re.elearning_security_streamapi.entity.Student;
import com.re.elearning_security_streamapi.entity.StudentToken;
import com.re.elearning_security_streamapi.repository.StudentRepository;
import com.re.elearning_security_streamapi.repository.StudentTokenRepository;
import com.re.elearning_security_streamapi.security.JwtUtil;
import com.re.elearning_security_streamapi.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final StudentRepository studentRepository;
    private final StudentTokenRepository studentTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        UserDetailsImpl userDetails = new UserDetailsImpl(student);
        String accessToken = jwtUtil.generateToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        // Revoke all previous tokens for security (optional, but good practice. The assignment just says "Lưu chuỗi Refresh Token")
        // The assignment does not explicitly ask to revoke on login, so we'll just save it.
        StudentToken studentToken = StudentToken.builder()
                .student(student)
                .tokenString(refreshToken)
                .isExpired(false)
                .isRevoked(false)
                .build();
        studentTokenRepository.save(studentToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public AuthResponse refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();
        
        StudentToken studentToken = studentTokenRepository.findByTokenString(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token not found in database"));
        
        if (studentToken.isRevoked() || studentToken.isExpired()) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }

        String userEmail = jwtUtil.extractUsername(refreshToken);
        Student student = studentRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        UserDetails userDetails = new UserDetailsImpl(student);
        
        if (jwtUtil.isTokenValid(refreshToken, userDetails)) {
            String newAccessToken = jwtUtil.generateToken(userDetails);
            return AuthResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(refreshToken)
                    .build();
        }
        
        throw new RuntimeException("Invalid refresh token");
    }

    public void logout(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }
        String jwt = authHeader.substring(7);
        String userEmail = jwtUtil.extractUsername(jwt);
        Student student = studentRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Yêu cầu: "Dùng Stream API lặp qua toàn bộ các token còn hiệu lực của sinh viên trong DB và cập nhật cờ is_revoked = true"
        // Lấy tất cả token bằng JPA, sau đó dùng Stream API để filter và update
        List<StudentToken> allTokens = studentTokenRepository.findAll();
        
        List<StudentToken> validTokens = allTokens.stream()
                .filter(token -> token.getStudent().getId().equals(student.getId()))
                .filter(token -> !token.isRevoked() && !token.isExpired())
                .peek(token -> token.setRevoked(true))
                .toList();
        
        studentTokenRepository.saveAll(validTokens);
        SecurityContextHolder.clearContext();
    }
}
