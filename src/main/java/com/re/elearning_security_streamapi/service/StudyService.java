package com.re.elearning_security_streamapi.service;

import com.re.elearning_security_streamapi.client.CertificateClient;
import com.re.elearning_security_streamapi.dto.ProgressResponse;
import com.re.elearning_security_streamapi.entity.Course;
import com.re.elearning_security_streamapi.entity.Enrollment;
import com.re.elearning_security_streamapi.entity.Student;
import com.re.elearning_security_streamapi.exception.CourseNotCompletedException;
import com.re.elearning_security_streamapi.repository.CourseRepository;
import com.re.elearning_security_streamapi.repository.EnrollmentRepository;
import com.re.elearning_security_streamapi.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudyService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final CertificateClient certificateClient;

    public ProgressResponse getMyProgress(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());

        // Yêu cầu: Sử dụng Stream API:
        // Lọc ra những khóa học đã hoàn thành 100%
        // Chuyển đổi danh sách thực thể thành danh sách tên khóa học
        List<String> graduatedCourses = enrollments.stream()
                .filter(e -> e.getLessonsCompleted().equals(e.getCourse().getTotalLessons()))
                .map(e -> e.getCourse().getTitle())
                .toList();

        // Tính tổng số bài học (lessons) sinh viên đã hoàn thành trên tất cả các khóa
        int totalLessonsCompleted = enrollments.stream()
                .mapToInt(Enrollment::getLessonsCompleted)
                .sum();

        return ProgressResponse.builder()
                .totalLessonsCompleted(totalLessonsCompleted)
                .graduatedCourses(graduatedCourses)
                .build();
    }

    public Map<String, Object> claimCertificate(String email, Long courseId) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());
        
        Enrollment enrollment = enrollments.stream()
                .filter(e -> e.getCourse().getId().equals(courseId))
                .findFirst()
                .orElseThrow(() -> new CourseNotCompletedException("Student is not enrolled in this course"));

        if (!enrollment.getLessonsCompleted().equals(course.getTotalLessons())) {
            throw new CourseNotCompletedException("Course not completed to 100%");
        }

        // Gọi OpenFeign để lấy chứng chỉ
        Map<String, String> request = new HashMap<>();
        request.put("student_name", student.getFullName());
        request.put("course_title", course.getTitle());

        return certificateClient.claimCertificate(request);
    }
}
