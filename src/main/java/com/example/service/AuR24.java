package com.example.service;

import com.example.entity.Course;
import com.example.entity.Student;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class AuR24 {
    private AuR24() {}
    private record Slot(long id, String code, String name, Integer credits, List<String> options) {}
    private static final Map<String,List<Slot>> CATALOG = readCatalog();

    private static Map<String,List<Slot>> readCatalog() {
        var result = new LinkedHashMap<String,List<Slot>>();
        try (var in = new BufferedReader(new InputStreamReader(Objects.requireNonNull(
                AuR24.class.getResourceAsStream("/au-r24.tsv")), StandardCharsets.UTF_8))) {
            in.readLine();
            String line;
            long id = 0;
            while ((line = in.readLine()) != null) {
                String[] c = line.split("\\t", -1);
                if (c.length != 6 || c[3].isBlank() || !c[1].matches("[1-8]"))
                    throw new IllegalStateException("Invalid AU catalogue row " + (2-id));
                Integer credits = c[4].isBlank() ? null : Integer.valueOf(c[4]);
                List<String> choices = c[5].isBlank() ? List.of() : List.of(c[5].split(" / "));
                result.computeIfAbsent(c[0]+":"+c[1], k -> new ArrayList<>())
                    .add(new Slot(--id,c[2],c[3],credits,choices));
            }
        } catch (IOException e) { throw new UncheckedIOException(e); }
        return result;
    }

    // Read-only catalogue projections. These IDs never enter the H2 courses table.
    static List<Course> courses(Student student) {
        String branch = switch (student.getBranch().getBranchCode()) {
            case "MECH" -> "ME";
            case "CIVIL" -> "CE";
            case "CSD" -> "CSE-DS";
            case "CSC" -> "CSE-CS";
            default -> student.getBranch().getBranchCode();
        };
        var slots = CATALOG.getOrDefault(branch + ":" + student.getSemester(), List.of());
        return slots.stream().map(slot -> {
            Course c = new Course();
            c.setId(slot.id());
            c.setBranch(student.getBranch());
            c.setSemester(student.getSemester());
            c.setCourseName(slot.name());
            c.setCourseCode(slot.code());
            c.setCredits(slot.credits());
            c.setOptions(slot.options());
            c.setDescription(slot.credits() == null ? "R24 examination timetable" :
                slot.options().isEmpty() ? "AU R24" : "Choose one of " + slot.options().size() + " options");
            return c;
        }).toList();
    }
}
