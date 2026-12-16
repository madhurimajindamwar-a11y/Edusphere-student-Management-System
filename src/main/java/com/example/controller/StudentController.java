package com.example.controller;

import com.example.entity.Student;
import com.example.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentRepository studentRepository;

    @PutMapping("/regulation")
    public void selectRegulation(Authentication authentication, @RequestParam("value") String value) {
        if (!java.util.Set.of("AUTO", "R24", "OTHER").contains(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid curriculum");
        }
        Student student = getProfile(authentication);
        student.setRegulation(value);
        studentRepository.save(student);
    }

    @GetMapping("/profile")
    public Student getProfile(
            Authentication authentication) {

        return studentRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                    )
                );
    }
}