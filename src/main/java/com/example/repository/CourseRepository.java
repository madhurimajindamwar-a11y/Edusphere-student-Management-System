package com.example.repository;

import com.example.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository
        extends JpaRepository<Course, Long> {

    List<Course> findByBranchId(Long branchId);

    List<Course> findByBranchIdAndSemester(
            Long branchId,
            Integer semester
    );

    Optional<Course> findByCourseCode(String courseCode);

    boolean existsByCourseCode(String courseCode);

}