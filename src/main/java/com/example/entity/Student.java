package com.example.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String rollNumber;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private Integer semester;

    @Column(nullable = false)
    private String role = "STUDENT";

    @ManyToOne
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    // Optional curriculum preference. It has no effect on roles or authentication.
    @Column(length = 8)
    private String regulation;

    public String getEffectiveRegulation() {
        if (regulation != null && !regulation.equals("AUTO")) return regulation;
        if (rollNumber == null) return "UNKNOWN";
        String roll = rollNumber;
        String prefixes = System.getenv().getOrDefault("EDUSPHERE_R24_PREFIXES", "24EG1,25EG1,25EG504");
        return resolveCurriculum(roll, prefixes, System.getenv().getOrDefault("EDUSPHERE_R24_ROLLS", ""));
    }

    static String resolveCurriculum(String input, String prefixes, String exceptions) {
        String roll = input.trim().toUpperCase(java.util.Locale.ROOT);
        // YY + EG + three-digit code + section letter + two-digit class number.
        if (!roll.matches("[0-9]{2}EG[0-9]{3}[A-Z][0-9]{2}")) return "UNKNOWN";
        boolean matched = java.util.Arrays.stream(prefixes.split(","))
            .map(String::trim).filter(p -> !p.isBlank()).anyMatch(roll::startsWith);
        boolean listed = java.util.Arrays.stream(exceptions.split(","))
            .map(String::trim).anyMatch(roll::equalsIgnoreCase);
        return listed || matched ? "R24" : "UNKNOWN";
    }

}