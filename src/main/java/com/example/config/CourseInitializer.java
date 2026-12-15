package com.example.config;

import com.example.entity.Branch;
import com.example.entity.Course;
import com.example.repository.BranchRepository;
import com.example.repository.CourseRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
@RequiredArgsConstructor
public class CourseInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final BranchRepository branchRepository;

    @Override
    @Transactional
    public void run(String... args) {

        System.out.println(
                "Initializing EduSphere Courses..."
        );

        // ==========================================
        // ELECTRONICS AND COMMUNICATION ENGINEERING
        // ANURAG UNIVERSITY - R24
        // ==========================================

        // ECE - SEMESTER 3

        add("ECE", "EMA2110",
                "Electronic Devices and Circuits",
                3, 4);

        add("ECE", "EMA2118",
                "Electromagnetic Theory and Transmission Lines",
                3, 4);

        add("ECE", "EMA2115",
                "Signals and Systems",
                3, 4);

        add("ECE", "EMA2117",
                "Introduction to Probability Theory and Statistics",
                3, 3);

        add("ECE", "EMA2X19",
                "Programming in Java",
                3, 4);

        add("ECE", "EVA2101",
                "Integrated Project I",
                3, 1);

        // ECE - SEMESTER 4

        add("ECE", "EMA2216",
                "Analog Communications",
                4, 4);

        add("ECE", "EMA2X02",
                "Discrete Mathematics",
                4, 3);

        add("ECE", "EMA2220",
                "Electronic Circuit Analysis",
                4, 4);

        add("ECE", "EMA2225",
                "Digital Circuits",
                4, 3);

        add("ECE", "EMA2X18",
                "Programming in Python",
                4, 4);

        add("ECE", "EVA2X25",
                "Dynamics of Group Discussion",
                4, 1);

        add("ECE", "EVA21X1",
                "Environmental Studies",
                4, 0);

        add("ECE", "EVA2201",
                "Integrated Project II",
                4, 1);

        // ECE - SEMESTER 5
        // Temporary application course codes

        add("ECE", "ECE501",
                "Digital Signal Processing",
                5, 4);

        add("ECE", "ECE502",
                "Microprocessors and Microcontrollers and Interfacing",
                5, 5);

        add("ECE", "ECE503",
                "Pulse and Integrated Circuits",
                5, 4);

        add("ECE", "ECE504",
                "Linear Control Systems",
                5, 3);

        add("ECE", "ECE505",
                "Open Elective I",
                5, 3);

        add("ECE", "ECE506",
                "Quantitative Aptitude and Logical Reasoning I",
                5, 1);

        // ECE - SEMESTER 6
        // Temporary application course codes

        add("ECE", "ECE601",
                "VLSI Design",
                6, 4);

        add("ECE", "ECE602",
                "Digital Communications",
                6, 3);

        add("ECE", "ECE603",
                "Embedded Systems and IoT",
                6, 4);

        add("ECE", "ECE604",
                "Project Management",
                6, 2);

        add("ECE", "ECE605",
                "Professional Elective I",
                6, 3);

        add("ECE", "ECE606",
                "Verbal Ability and Critical Reasoning",
                6, 1);

        add("ECE", "ECE607",
                "Quantitative Aptitude and Logical Reasoning II",
                6, 1);

        add("ECE", "ECE608",
                "Mini Project",
                6, 2);

        // ==========================================
        // COMPUTER SCIENCE AND ENGINEERING
        // EXISTING SAMPLE COURSES
        // ==========================================

        // CSE - SEMESTER 5

        add("CSE", "CSE501",
                "Operating Systems",
                5, 3);

        add("CSE", "CSE502",
                "Computer Networks",
                5, 3);

        add("CSE", "CSE503",
                "Database Management Systems",
                5, 3);

        add("CSE", "CSE504",
                "Software Engineering",
                5, 3);

        add("CSE", "CSE505",
                "Artificial Intelligence",
                5, 3);

        add("CSE", "CSE506",
                "Full Stack Java Lab",
                5, 2);

        // ==========================================
        // ELECTRICAL AND ELECTRONICS ENGINEERING
        // EXISTING SAMPLE COURSES
        // ==========================================

        // EEE - SEMESTER 5

        add("EEE", "EEE501",
                "Power Systems",
                5, 3);

        add("EEE", "EEE502",
                "Electrical Machines",
                5, 3);

        add("EEE", "EEE503",
                "Control Systems",
                5, 3);

        add("EEE", "EEE504",
                "Power Electronics",
                5, 3);

        add("EEE", "EEE505",
                "Electrical Measurements",
                5, 3);

        add("EEE", "EEE506",
                "Electrical Machines Lab",
                5, 2);

        // ==========================================
        // ARTIFICIAL INTELLIGENCE AND MACHINE LEARNING
        // EXISTING SAMPLE COURSES
        // ==========================================

        // AIML - SEMESTER 5

        add("AIML", "AIML501",
                "Machine Learning",
                5, 3);

        add("AIML", "AIML502",
                "Deep Learning",
                5, 3);

        add("AIML", "AIML503",
                "Computer Vision",
                5, 3);

        add("AIML", "AIML504",
                "Natural Language Processing",
                5, 3);

        add("AIML", "AIML505",
                "Artificial Intelligence",
                5, 3);

        add("AIML", "AIML506",
                "Machine Learning Lab",
                5, 2);

        System.out.println(
                "======================================"
        );

        System.out.println(
                "EduSphere Courses Initialized Successfully"
        );

        System.out.println(
                "Total Courses: " + courseRepository.count()
        );

        System.out.println(
                "======================================"
        );
    }

    // ==========================================
    // INSERT OR UPDATE COURSE
    // ==========================================

    private void add(String branchCode,
                     String courseCode,
                     String courseName,
                     int semester,
                     int credits) {

        Branch branch = branchRepository
                .findByBranchCode(branchCode)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Branch not found: " + branchCode
                        )
                );

        Course course = courseRepository
                .findByCourseCode(courseCode)
                .orElseGet(Course::new);

        // Prevent accidental cross-branch updates

        if (course.getId() != null &&
                !course.getBranch().getId()
                        .equals(branch.getId())) {

            throw new IllegalStateException(
                    "Course code already assigned to another branch: "
                            + courseCode
            );
        }

        // Assign course details

        course.setCourseCode(courseCode);
        course.setCourseName(courseName);
        course.setSemester(semester);
        course.setCredits(credits);
        course.setBranch(branch);

        course.setDescription(
                getCourseDescription(courseName)
        );

        // Save or update database record

        courseRepository.save(course);
    }

    // ==========================================
    // COURSE DESCRIPTIONS
    // ==========================================

    private String getCourseDescription(String courseName) {

        return switch (courseName) {

            case "Digital Signal Processing" ->
                    "Explore discrete-time signals, Fourier transforms, FFT and digital filter design.";

            case "VLSI Design" ->
                    "Learn CMOS technology, transistor-level design, digital integrated circuits and physical design.";

            case "Digital Communications" ->
                    "Understand digital modulation, signal transmission and error correction techniques.";

            case "Microprocessors and Microcontrollers and Interfacing" ->
                    "Study processor architecture, assembly programming and peripheral interfacing.";

            case "Linear Control Systems" ->
                    "Understand transfer functions, stability analysis and feedback control systems.";

            case "Pulse and Integrated Circuits" ->
                    "Explore waveform generation, pulse circuits and integrated circuit applications.";

            case "Embedded Systems and IoT" ->
                    "Develop embedded applications and understand connected devices, sensors and IoT systems.";

            case "Project Management" ->
                    "Learn project planning, scheduling, budgeting, risk management, CPM and PERT.";

            case "Electronic Devices and Circuits" ->
                    "Study semiconductor devices, diodes, transistors and electronic circuits.";

            case "Signals and Systems" ->
                    "Understand continuous and discrete signals, system properties and mathematical transforms.";

            case "Analog Communications" ->
                    "Learn amplitude modulation, frequency modulation and communication system fundamentals.";

            case "Digital Circuits" ->
                    "Explore Boolean algebra, logic gates, combinational and sequential circuits.";

            case "Discrete Mathematics" ->
                    "Study mathematical logic, relations, graph theory and combinatorics.";

            case "Programming in Java" ->
                    "Learn object-oriented programming, inheritance, interfaces and exception handling.";

            case "Programming in Python" ->
                    "Develop programming skills using Python functions, collections and libraries.";

            case "Operating Systems" ->
                    "Understand process management, memory allocation and CPU scheduling.";

            case "Computer Networks" ->
                    "Explore network architecture, protocols, routing and data communication.";

            case "Database Management Systems" ->
                    "Learn relational databases, SQL, normalization and transaction management.";

            case "Software Engineering" ->
                    "Understand software development methodologies, design and testing.";

            case "Artificial Intelligence" ->
                    "Explore intelligent systems, problem solving and artificial intelligence techniques.";

            case "Machine Learning" ->
                    "Learn supervised and unsupervised learning, regression and classification.";

            case "Deep Learning" ->
                    "Explore neural networks, deep learning architectures and model training.";

            case "Computer Vision" ->
                    "Understand image processing, feature extraction and visual recognition.";

            case "Natural Language Processing" ->
                    "Learn text processing, language modelling and computational linguistics.";

            case "Power Systems" ->
                    "Study electrical power generation, transmission and distribution.";

            case "Power Electronics" ->
                    "Understand power semiconductor devices, converters and inverters.";

            case "Electrical Machines" ->
                    "Explore transformers, motors, generators and their principles of operation.";

            case "Open Elective I" ->
                    "Explore interdisciplinary subjects through the approved open elective options.";

            case "Professional Elective I" ->
                    "Explore specialised subjects related to electronics and communication engineering.";

            case "Mini Project" ->
                    "Apply engineering concepts to develop a practical project.";

            case "Environmental Studies" ->
                    "Understand natural resources, ecosystems, sustainability and pollution control.";

            default ->
                    "Explore the fundamental concepts and practical applications of "
                            + courseName + ".";
        };
    }
}