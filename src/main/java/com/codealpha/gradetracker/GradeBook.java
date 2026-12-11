package com.codealpha.gradetracker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Manages students and produces statistics, reports and CSV persistence. */
public final class GradeBook {

    private final Map<String, Student> students = new LinkedHashMap<>();

    public void addStudent(Student student) {
        if (students.putIfAbsent(student.getId(), student) != null) {
            throw new IllegalArgumentException("A student with ID '" + student.getId() + "' already exists.");
        }
    }

    public boolean removeStudent(String id) {
        return students.remove(id) != null;
    }

    public Optional<Student> find(String id) {
        return Optional.ofNullable(students.get(id == null ? null : id.trim()));
    }

    public Collection<Student> all() {
        return Collections.unmodifiableCollection(students.values());
    }

    public boolean isEmpty() {
        return students.isEmpty();
    }

    /** Statistics over every individual score; empty if no scores exist yet. */
    public Optional<ClassStats> stats() {
        double sum = 0;
        int count = 0;
        ClassStats.ScoreEntry high = null;
        ClassStats.ScoreEntry low = null;

        for (Student s : students.values()) {
            for (Map.Entry<String, Double> g : s.getGrades().entrySet()) {
                double score = g.getValue();
                sum += score;
                count++;
                if (high == null || score > high.score()) {
                    high = new ClassStats.ScoreEntry(s.getName(), g.getKey(), score);
                }
                if (low == null || score < low.score()) {
                    low = new ClassStats.ScoreEntry(s.getName(), g.getKey(), score);
                }
            }
        }
        return count == 0 ? Optional.empty() : Optional.of(new ClassStats(sum / count, high, low, count));
    }

    /** Builds the formatted summary report of all students. */
    public String buildReport() {
        if (students.isEmpty()) {
            return "No students recorded yet.";
        }
        StringBuilder sb = new StringBuilder();
        String line = "-".repeat(74);
        sb.append(line).append('\n');
        sb.append(String.format("%-8s %-20s %7s %9s %9s %9s %6s%n",
                "ID", "Name", "Scores", "Average", "Highest", "Lowest", "Grade"));
        sb.append(line).append('\n');

        List<Student> ranked = new ArrayList<>(students.values());
        ranked.sort(Comparator.comparingDouble((Student s) -> s.average().orElse(-1)).reversed());

        for (Student s : ranked) {
            if (s.getGrades().isEmpty()) {
                sb.append(String.format("%-8s %-20s %7d %9s %9s %9s %6s%n",
                        s.getId(), truncate(s.getName(), 20), 0, "-", "-", "-", "-"));
            } else {
                double avg = s.average().getAsDouble();
                sb.append(String.format("%-8s %-20s %7d %9.2f %9.2f %9.2f %6s%n",
                        s.getId(), truncate(s.getName(), 20), s.getGrades().size(), avg,
                        s.highest().getAsDouble(), s.lowest().getAsDouble(), Student.letterFor(avg)));
            }
        }
        sb.append(line).append('\n');

        stats().ifPresentOrElse(st -> {
            sb.append(String.format("Students: %d | Scores recorded: %d | Class average: %.2f%n",
                    students.size(), st.totalScores(), st.average()));
            sb.append(String.format("Highest score: %.2f (%s, %s)%n",
                    st.highest().score(), st.highest().studentName(), st.highest().subject()));
            sb.append(String.format("Lowest score:  %.2f (%s, %s)%n",
                    st.lowest().score(), st.lowest().studentName(), st.lowest().subject()));
        }, () -> sb.append("No scores recorded yet.\n"));
        return sb.toString();
    }

    /** Saves to CSV: id,name,subject,score (subject/score blank for students without grades). */
    public void save(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Student s : students.values()) {
            if (s.getGrades().isEmpty()) {
                lines.add(s.getId() + "," + s.getName() + ",,");
            }
            s.getGrades().forEach((subject, score) ->
                    lines.add(s.getId() + "," + s.getName() + "," + subject + "," + score));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    public static GradeBook load(Path file) throws IOException {
        GradeBook book = new GradeBook();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            String[] p = line.split(",", -1);
            if (p.length != 4) {
                throw new IOException("Corrupt data line: " + line);
            }
            Student s = book.find(p[0]).orElseGet(() -> {
                Student created = new Student(p[0], p[1]);
                book.addStudent(created);
                return created;
            });
            if (!p[2].isBlank()) {
                s.setGrade(p[2], Double.parseDouble(p[3]));
            }
        }
        return book;
    }

    private static String truncate(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "...";
    }
}
