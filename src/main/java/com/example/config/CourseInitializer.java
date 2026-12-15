package com.example.config;

import com.example.entity.Branch;
import com.example.entity.Course;
import com.example.repository.BranchRepository;
import com.example.repository.CourseRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

@Component
@Order(2)
@RequiredArgsConstructor
public class CourseInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final BranchRepository branchRepository;

    @Override
    public void run(String... args) {

        // ECE - Semester 5
        add("ECE", "ECE501", "Digital Signal Processing", 5, 3);
        add("ECE", "ECE502", "VLSI Design", 5, 3);
        add("ECE", "ECE503", "Digital Communication", 5, 3);
        add("ECE", "ECE504", "Microprocessors and Microcontrollers", 5, 3);
        add("ECE", "ECE505", "Electromagnetic Waves", 5, 3);
        add("ECE", "ECE506", "VLSI Design Lab", 5, 2);

        // CSE - Semester 5
        add("CSE", "CSE501", "Operating Systems", 5, 3);
        add("CSE", "CSE502", "Computer Networks", 5, 3);
        add("CSE", "CSE503", "Database Management Systems", 5, 3);
        add("CSE", "CSE504", "Software Engineering", 5, 3);
        add("CSE", "CSE505", "Artificial Intelligence", 5, 3);
        add("CSE", "CSE506", "Full Stack Java Lab", 5, 2);

        // EEE - Semester 5
        add("EEE", "EEE501", "Power Systems", 5, 3);
        add("EEE", "EEE502", "Electrical Machines", 5, 3);
        add("EEE", "EEE503", "Control Systems", 5, 3);
        add("EEE", "EEE504", "Power Electronics", 5, 3);
        add("EEE", "EEE505", "Electrical Measurements", 5, 3);
        add("EEE", "EEE506", "Electrical Machines Lab", 5, 2);

        // AIML - Semester 5
        add("AIML", "AIML501", "Machine Learning", 5, 3);
        add("AIML", "AIML502", "Deep Learning", 5, 3);
        add("AIML", "AIML503", "Computer Vision", 5, 3);
        add("AIML", "AIML504", "Natural Language Processing", 5, 3);
        add("AIML", "AIML505", "Artificial Intelligence", 5, 3);
        add("AIML", "AIML506", "Machine Learning Lab", 5, 2);

        System.out.println("Courses initialized successfully!");
    }

    private void add(String branchCode,
                     String courseCode,
                     String courseName,
                     int semester,
                     int credits) {

        if (!courseRepository.existsByCourseCode(courseCode)) {

            Branch branch = branchRepository
                    .findByBranchCode(branchCode)
                    .orElseThrow();

            Course course = new Course();

            course.setCourseCode(courseCode);
            course.setCourseName(courseName);
            course.setSemester(semester);
            course.setCredits(credits);
            course.setBranch(branch);

            course.setDescription(
                    "Study the fundamentals of " + courseName
            );

            courseRepository.save(course);
        }
    }
}