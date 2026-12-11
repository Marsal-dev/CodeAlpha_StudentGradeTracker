package com.codealpha.gradetracker;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalDouble;

/** A student and the scores they have received, keyed by subject. */
public final class Student {

    public static final double MIN_SCORE = 0.0;
    public static final double MAX_SCORE = 100.0;

    private final String id;
    private final String name;
    private final Map<String, Double> grades = new LinkedHashMap<>();

    public Student(String id, String name) {
        this.id = requireText(id, "Student ID");
        this.name = requireText(name, "Student name");
    }

    /** Adds a grade, or replaces the existing grade for that subject. */
    public void setGrade(String subject, double score) {
        String key = requireText(subject, "Subject");
        if (Double.isNaN(score) || score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    "Score must be between " + MIN_SCORE + " and " + MAX_SCORE + ".");
        }
        grades.put(key, score);
    }

    public boolean removeGrade(String subject) {
        return grades.remove(subject) != null;
    }

    public OptionalDouble average() {
        return grades.values().stream().mapToDouble(Double::doubleValue).average();
    }

    public OptionalDouble highest() {
        return grades.values().stream().mapToDouble(Double::doubleValue).max();
    }

    public OptionalDouble lowest() {
        return grades.values().stream().mapToDouble(Double::doubleValue).min();
    }

    public String getId() { return id; }

    public String getName() { return name; }

    public Map<String, Double> getGrades() { return Collections.unmodifiableMap(grades); }

    /** Standard letter grade for a numeric score. */
    public static String letterFor(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.contains(",") || trimmed.contains("\n")) {
            throw new IllegalArgumentException(label + " must not contain commas or line breaks.");
        }
        return trimmed;
    }
}
