package com.example.config;

import com.example.entity.Branch;
import com.example.repository.BranchRepository;

import org.springframework.core.annotation.Order;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final BranchRepository branchRepository;

    @Override
    public void run(String... args) {

        addBranch("ECM", "Electronics and Computer Engineering");
        addBranch("CSE-DS", "Computer Science and Engineering (Data Science)");
        addBranch("CSE-CS", "Computer Science and Engineering (Cyber Security)");
        addBranch("CSE", "Computer Science and Engineering");
        addBranch("ECE", "Electronics and Communication Engineering");
        addBranch("EEE", "Electrical and Electronics Engineering");
        addBranch("IT", "Information Technology");
        addBranch("MECH", "Mechanical Engineering");
        addBranch("CIVIL", "Civil Engineering");
        addBranch("AIML", "Artificial Intelligence and Machine Learning");
        addBranch("AIDS", "Artificial Intelligence and Data Science");
        addBranch("AI", "Artificial Intelligence");
        addBranch("DS", "Data Science");
        addBranch("CS", "Cyber Security");
        addBranch("IOT", "Internet of Things");
        addBranch("VLSI", "VLSI Design and Technology");
        addBranch("EIE", "Electronics and Instrumentation Engineering");
        addBranch("BT", "Biotechnology");
        addBranch("CHEM", "Chemical Engineering");
        addBranch("AERO", "Aerospace Engineering");
        addBranch("ANE", "Aeronautical Engineering");
        addBranch("AUTO", "Automobile Engineering");
        addBranch("BME", "Biomedical Engineering");
        addBranch("AGRI", "Agricultural Engineering");
        addBranch("RA", "Robotics and Automation");
        addBranch("MT", "Mechatronics Engineering");
        addBranch("MIN", "Mining Engineering");
        addBranch("PET", "Petroleum Engineering");
        addBranch("FT", "Food Technology");
        addBranch("ENV", "Environmental Engineering");
        addBranch("MAR", "Marine Engineering");
        addBranch("MME", "Metallurgical and Materials Engineering");
        addBranch("TEXTILE", "Textile Engineering");

        System.out.println(
            "EduSphere branches initialized successfully!"
        );
    }

    private void addBranch(String code, String name) {

        if (!branchRepository.existsByBranchCode(code)) {

            Branch branch = new Branch();

            branch.setBranchCode(code);
            branch.setBranchName(name);

            branchRepository.save(branch);
        }
    }
}