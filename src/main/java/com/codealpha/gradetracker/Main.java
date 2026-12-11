package com.codealpha.gradetracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Scanner;

/** Console front-end for the Student Grade Tracker. */
public final class Main {

    private static final Path DATA_FILE = Path.of("grades.csv");

    private final Scanner in = new Scanner(System.in);
    private GradeBook book = new GradeBook();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        loadIfPresent();
        System.out.println("=== Student Grade Tracker ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose an option");
            if (choice == null) break;           // end of input
            try {
                switch (choice.trim()) {
                    case "1" -> addStudent();
                    case "2" -> recordGrade();
                    case "3" -> viewStudent();
                    case "4" -> removeStudent();
                    case "5" -> System.out.println(book.buildReport());
                    case "6" -> save();
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option. Please enter a number from the menu.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        save();
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("""

                1. Add student
                2. Add / update a grade
                3. View student details
                4. Remove student
                5. Summary report
                6. Save now
                0. Save and exit""");
    }

    private void addStudent() {
        String id = prompt("Student ID");
        String name = prompt("Student name");
        book.addStudent(new Student(id, name));
        System.out.println("Student added.");
    }

    private void recordGrade() {
        Student s = requireStudent();
        if (s == null) return;
        String subject = prompt("Subject");
        double score = readScore();
        s.setGrade(subject, score);
        System.out.printf("Recorded %.2f (%s) for %s in %s.%n",
                score, Student.letterFor(score), s.getName(), subject.trim());
    }

    private void viewStudent() {
        Student s = requireStudent();
        if (s == null) return;
        System.out.println(s.getName() + " (" + s.getId() + ")");
        if (s.getGrades().isEmpty()) {
            System.out.println("  No grades yet.");
            return;
        }
        s.getGrades().forEach((sub, score) ->
                System.out.printf("  %-20s %6.2f  %s%n", sub, score, Student.letterFor(score)));
        System.out.printf("  Average %.2f | Highest %.2f | Lowest %.2f%n",
                s.average().getAsDouble(), s.highest().getAsDouble(), s.lowest().getAsDouble());
    }

    private void removeStudent() {
        String id = prompt("Student ID to remove");
        System.out.println(book.removeStudent(id == null ? "" : id.trim())
                ? "Student removed." : "No student with that ID.");
    }

    private Student requireStudent() {
        String id = prompt("Student ID");
        Optional<Student> s = book.find(id);
        if (s.isEmpty()) {
            System.out.println("No student with that ID.");
        }
        return s.orElse(null);
    }

    private double readScore() {
        while (true) {
            String raw = prompt("Score (0-100)");
            try {
                double v = Double.parseDouble(raw.trim());
                if (v >= Student.MIN_SCORE && v <= Student.MAX_SCORE) return v;
            } catch (NumberFormatException | NullPointerException ignored) {
                // fall through to message
            }
            System.out.println("Please enter a number between 0 and 100.");
            if (raw == null) throw new IllegalArgumentException("Input ended.");
        }
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return in.hasNextLine() ? in.nextLine() : null;
    }

    private void loadIfPresent() {
        if (!Files.exists(DATA_FILE)) return;
        try {
            book = GradeBook.load(DATA_FILE);
            System.out.println("Loaded " + book.all().size() + " student(s) from " + DATA_FILE + ".");
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not load saved data (" + e.getMessage() + "). Starting fresh.");
        }
    }

    private void save() {
        try {
            book.save(DATA_FILE);
            System.out.println("Data saved to " + DATA_FILE + ".");
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
