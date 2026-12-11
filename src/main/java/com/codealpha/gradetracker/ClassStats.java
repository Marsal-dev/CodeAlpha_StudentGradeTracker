package com.codealpha.gradetracker;

/** Aggregate statistics across every recorded score in the grade book. */
public record ClassStats(double average, ScoreEntry highest, ScoreEntry lowest, int totalScores) {

    /** A single score together with who earned it and in which subject. */
    public record ScoreEntry(String studentName, String subject, double score) { }
}
