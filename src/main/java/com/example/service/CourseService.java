package com.example.service;

import com.example.entity.Course;
import com.example.entity.Student;
import com.example.repository.CourseRepository;
import com.example.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public List<Course> getStudentCourses(String email) {

        Student student = studentRepository
                .findByEmail(email)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                    )
                );

        if ("R24".equals(student.getEffectiveRegulation())) {
            return AuR24.courses(student);
        }
        return courseRepository.findByBranchIdAndSemester(
                student.getBranch().getId(),
                student.getSemester()
        );
    }
}