package com.example.controller;

import com.example.entity.Course;
import com.example.service.CourseService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public List<Course> getMyCourses(
            Authentication authentication) {

        String email = authentication.getName();

        return courseService.getStudentCourses(email);
    }
}