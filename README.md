# Student Grade Tracker

CodeAlpha Java Programming Internship - **Task 1**.

A console application for entering and managing student grades, with per-student and class-wide statistics and a formatted summary report.

## Features
- Add and remove students (unique IDs enforced)
- Record or update a grade per subject (validated to 0-100)
- Per-student average, highest, lowest and letter grade
- Class average, highest and lowest score (with who earned it and in which subject)
- Summary report ranked by average
- Automatic CSV persistence (`grades.csv`): loaded on start, saved on exit

## Design
| Class | Responsibility |
|---|---|
| `Student` | Entity; owns its grades and validates input |
| `GradeBook` | Collection of students; statistics, report, CSV load/save |
| `ClassStats` | Immutable result of class-wide statistics |
| `Main` | Console UI only, with no business logic |

## Build, test and run
Requires **JDK 17+**. No external libraries.

```bash
mkdir -p out && javac -d out $(find src -name "*.java")
java -ea -cp out com.codealpha.gradetracker.GradeBookTests   # tests
java -cp out com.codealpha.gradetracker.Main                 # run
```
(Windows PowerShell: `mkdir out; javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName`)

## Sample report
```
ID       Name                  Scores   Average   Highest    Lowest  Grade
S1       Alice                      2     83.75     95.00     72.50      B
S2       Bob                        1     60.00     60.00     60.00      D
Students: 2 | Scores recorded: 3 | Class average: 75.83
Highest score: 95.00 (Alice, Math)
Lowest score:  60.00 (Bob, Math)
```
