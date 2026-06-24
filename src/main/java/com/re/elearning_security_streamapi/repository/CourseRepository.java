package com.re.elearning_security_streamapi.repository;

import com.re.elearning_security_streamapi.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
