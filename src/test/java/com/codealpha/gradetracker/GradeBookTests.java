package com.codealpha.gradetracker;

import java.nio.file.Files;
import java.nio.file.Path;

/** Dependency-free tests. Run with: java -ea -cp out com.codealpha.gradetracker.GradeBookTests */
public final class GradeBookTests {

    public static void main(String[] args) throws Exception {
        statsAreCorrect();
        invalidScoresRejected();
        duplicateIdRejected();
        roundTripPersistence();
        System.out.println("All GradeBook tests passed.");
    }

    private static void statsAreCorrect() {
        GradeBook b = new GradeBook();
        Student a = new Student("1", "Alice");
        Student c = new Student("2", "Bob");
        a.setGrade("Math", 90);
        a.setGrade("Art", 70);
        c.setGrade("Math", 50);
        b.addStudent(a);
        b.addStudent(c);
        ClassStats s = b.stats().orElseThrow();
        check(Math.abs(s.average() - 70.0) < 1e-9, "class average");
        check(s.highest().studentName().equals("Alice") && s.highest().score() == 90, "highest");
        check(s.lowest().studentName().equals("Bob") && s.lowest().score() == 50, "lowest");
        check(a.average().getAsDouble() == 80.0, "student average");
        check(new GradeBook().stats().isEmpty(), "empty stats");
    }

    private static void invalidScoresRejected() {
        Student s = new Student("1", "A");
        for (double bad : new double[] {-1, 100.1, Double.NaN}) {
            try { s.setGrade("Math", bad); throw new AssertionError("accepted " + bad); }
            catch (IllegalArgumentException expected) { /* ok */ }
        }
    }

    private static void duplicateIdRejected() {
        GradeBook b = new GradeBook();
        b.addStudent(new Student("1", "A"));
        try { b.addStudent(new Student("1", "B")); throw new AssertionError("duplicate accepted"); }
        catch (IllegalArgumentException expected) { /* ok */ }
    }

    private static void roundTripPersistence() throws Exception {
        GradeBook b = new GradeBook();
        Student s = new Student("7", "Zed");
        s.setGrade("Physics", 88.5);
        b.addStudent(s);
        b.addStudent(new Student("8", "NoGrades"));
        Path tmp = Files.createTempFile("grades", ".csv");
        b.save(tmp);
        GradeBook loaded = GradeBook.load(tmp);
        check(loaded.all().size() == 2, "student count");
        check(loaded.find("7").orElseThrow().getGrades().get("Physics") == 88.5, "grade restored");
        Files.delete(tmp);
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new AssertionError("FAILED: " + what);
    }
}
