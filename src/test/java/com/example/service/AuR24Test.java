package com.example.service;

import com.example.entity.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AuR24Test {
    static Student student(String code, int semester) {
        Student s = new Student();
        Branch b = new Branch();
        b.setBranchCode(code);
        s.setBranch(b);
        s.setSemester(semester);
        return s;
    }

    @Test void coverageAndCredits() {
        int complete = 0, partial = 0, empty = 0;
        Set<Long> ids = new HashSet<>();
        for (String b : List.of("AI","AIML","ECE","ECM","CSE-DS","CSE","CSE-CS","IT","EEE","CIVIL","MECH")) {
            for (int t=1;t<=8;t++) {
                var rows = AuR24.courses(student(b,t));
                if (rows.isEmpty()) { empty++; continue; }
                for (Course c : rows) {
                    assertTrue(ids.add(c.getId()));
                    assertFalse(c.getCourseName().isBlank());
                    assertEquals(t,c.getSemester());
                }
                if (rows.get(0).getCredits()==null) {
                    assertTrue(rows.stream().allMatch(c -> c.getCredits()==null));
                    partial++;
                } else {
                    assertEquals(20, rows.stream().mapToInt(Course::getCredits).sum());
                    complete++;
                }
            }
        }
        assertEquals(34,complete);
        assertEquals(29,partial);
        assertEquals(25,empty);
    }

    @Test void electivesAreSingleSlots() {
        var rows = AuR24.courses(student("ECE",6));
        assertEquals(8,rows.size());
        assertEquals(3,rows.get(4).getOptions().size());
        assertEquals(3,rows.get(4).getCredits());
        assertTrue(rows.get(4).getOptions().get(0).contains("FPGA"));
    }

    @Test void explicitPreferenceTakesPriority() {
        var s = student("AIML",1);
        s.setRollNumber("25EG500A01");
        s.setRegulation("OTHER");
        assertEquals("OTHER", s.getEffectiveRegulation());
        s.setRegulation("R24");
        assertEquals("R24", s.getEffectiveRegulation());
    }
}
