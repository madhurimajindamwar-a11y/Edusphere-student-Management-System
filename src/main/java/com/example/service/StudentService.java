package com.example.service;

import com.example.dto.*;
import com.example.entity.*;
import com.example.repository.*;
import com.example.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Student Registration
    public String register(RegisterRequest request) {

        String email = request.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        String rollNumber = request.getRollNumber()
                .trim().toUpperCase(Locale.ROOT);

        if (studentRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        if (studentRepository.existsByRollNumber(rollNumber)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Roll number already registered"
            );
        }

        Branch branch = branchRepository
                .findByBranchCode(
                    request.getBranchCode()
                           .trim().toUpperCase(Locale.ROOT)
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Branch not found"
                    )
                );

        Student student = new Student();

        student.setName(request.getName().trim());
        student.setEmail(email);
        student.setRollNumber(rollNumber);

        student.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        student.setSemester(request.getSemester());
        student.setBranch(branch);
        student.setRegulation(request.getRegulation());
        student.setRole("STUDENT");

        studentRepository.save(student);

        return "Student registered successfully";
    }

    // Student Login
    public AuthResponse login(LoginRequest request) {

        Student student = studentRepository
                .findByEmail(
                    request.getEmail()
                           .trim().toLowerCase(Locale.ROOT)
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                    )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                student.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(
                student.getEmail()
        );

        return new AuthResponse(
                token,
                student.getName(),
                student.getEmail(),
                student.getRollNumber(),
                student.getBranch().getBranchName(),
                student.getSemester(),
                student.getRole()
        );
    }
}