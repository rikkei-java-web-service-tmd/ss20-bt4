package com.re.elearning_security_streamapi.repository;

import com.re.elearning_security_streamapi.entity.StudentToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    Optional<StudentToken> findByTokenString(String tokenString);
    List<StudentToken> findAllValidTokenByStudentId(Long studentId);
}
