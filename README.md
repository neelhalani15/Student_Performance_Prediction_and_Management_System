# Student Performance Prediction and Management System

A console-based Java application that manages student records and predicts each student's subject marks from their attendance and current marks using **multiple linear regression**. It also grades students, ranks them, flags risk levels, and gives personalised improvement suggestions.

**Built with:** Java (core language only, no external libraries or frameworks).

---

## Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Usage](#usage)
- [Configuration](#configuration)
- [How the Prediction Works](#how-the-prediction-works)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Limitations](#limitations)
- [Contributing](#contributing)
- [License](#license)
- [Contact / Support](#contact--support)

---

## Features

- **Dynamic setup:** choose the number of students and subjects, and name each subject, at start-up.
- **Validated input:** attendance and marks must be between 0 and 100, names must contain only letters and spaces, and invalid input is re-prompted instead of crashing.
- **Regression-based prediction:** predicts marks from attendance and subject marks with a two-variable linear regression trained at start-up.
- **Automatic grading:** assigns grade A, B, C or Fail from the average predicted marks.
- **Ranking and roll numbers:** students are ranked by average predicted marks, and the rank becomes the roll number.
- **Per-subject predictions:** shows predicted marks for each subject plus an improvement suggestion.
- **Search:** find a student by name (case-insensitive).
- **Email ID generator:** creates IDs in the form `name + rollNo @ college.edu`.
- **Detailed report:** attendance, predicted marks, grade, per-subject marks, risk level (LOW / MEDIUM / HIGH) and an overall remark.

### Menu options

| # | Option |
|---|--------|
| 1 | Predict marks of each subject |
| 2 | Display all student details |
| 3 | Sort students by marks |
| 4 | Search student by name |
| 5 | Generate email ID |
| 6 | Display roll numbers |
| 7 | Display detailed student report |
| 8 | Exit |

---

## Prerequisites

- **Java Development Kit (JDK) 14 or higher.** The code uses arrow-style `switch` statements, which need Java 14+. JDK 17 or 21 (LTS) is recommended.
- **Git**, to clone the repository.
- A terminal (Command Prompt, PowerShell, Git Bash, macOS Terminal or Linux shell), or an IDE such as IntelliJ IDEA, Eclipse or VS Code.

Check your Java version:

```bash
java -version
javac -version
```

---

## Installation

1. **Clone the repository**

   ```bash
   git clone https://github.com/YOUR_GITHUB_USERNAME/REPOSITORY_NAME.git
   cd REPOSITORY_NAME
   ```

2. **Compile the program**

   ```bash
   javac Student_Performance_Prediction_And_Management_System.java
   ```

There are no dependencies to install. The project uses only the Java standard library.

---

## Usage

### Run from the command line

```bash
java StudentPerformanceApp
```

> The entry point is the class `StudentPerformanceApp`, which is not necessarily the same as the file name.

Alternatively, run the source file directly without a separate compile step (Java 11+):

```bash
java Student_Performance_Prediction_And_Management_System.java
```

### Run in an IDE

1. Open the project folder in IntelliJ IDEA, Eclipse or VS Code.
2. Open the `.java` file.
3. Run the `main` method in `StudentPerformanceApp`.

### Typical workflow

1. Enter the number of students and the number of subjects.
2. Enter each subject's name.
3. For every student, enter their name, attendance (%) and marks in each subject.
4. Use the menu to view predictions, rankings, reports and email IDs.
5. Choose `8` to exit.

### Example session

```text
Enter number of students: 2
Enter number of subjects: 2
Enter subject 1 name: Math
Enter subject 2 name: Physics

Student 1
Name: Alice
Attendance (%): 80
Marks in Math: 75
Marks in Physics: 90

Student 2
Name: Bob
Attendance (%): 50
Marks in Math: 40
Marks in Physics: 45

===== MENU =====
...
Enter choice: 2
Roll: 1 | Name: Alice | Attendance: 80 | Avg Marks: 84 | Grade: A
Roll: 2 | Name: Bob | Attendance: 50 | Avg Marks: 48 | Grade: C
```

Selecting option `1` for Alice:

```text
Predicted Marks:
Math → 78
- Maintain consistency
Physics → 90
- Maintain consistency
Average Predicted Marks: 84
```

> `Avg Marks` in the student list is the student's **average predicted marks**, not the average of the entered marks.

---

## Configuration

The program needs no environment variables or config files. All settings are constants in the source code:

| Setting | Where | Default |
|---------|-------|---------|
| Training data (attendance, marks, final marks) | `StudentManager.initializeSystem()` | 6 sample data points |
| Grade boundaries | `GradePolicy.calculateGrade()` | A ≥ 75, B ≥ 60, C ≥ 40, else Fail |
| Risk levels | `StudentManager.detailedReport()` | HIGH < 40, MEDIUM < 60, else LOW |
| Attendance warning threshold | `StudentManager.giveSuggestions()` | below 75% |
| Max students / subjects | `StudentManager.initializeSystem()` | 100 each |

To change the behaviour, edit these values and recompile.

---

## How the Prediction Works

The model predicts marks as:

```text
predicted = a + b1 × attendance + b2 × subjectMarks
```

- The coefficients `a`, `b1` and `b2` are learned when the program starts, using **least squares** on the built-in training data. Both predictors are fitted together (true multiple regression), solved with the centered normal equations.
- Predictions are rounded and clamped to the range 0 to 100.
- A student's average predicted marks across all subjects decide their grade, rank, risk level and remark.

---

## Testing

The project has no automated test suite yet. To test manually, run the program with the sample input in [Example session](#example-session) and check that:

- Alice gets an average of **84** and grade **A**, and Bob gets **48** and grade **C**.
- Invalid input is rejected with a message (for example `150` for attendance, `abc` as a menu choice, or `0` subjects).
- Searching for a name that doesn't exist prints `Student not found.`

To add automated tests, a good starting point is JUnit 5 for `RegressionModel` (known inputs give known predictions) and `GradePolicy` (boundary values such as 39, 40, 59, 60, 74 and 75).

---

## Project Structure

```text
REPOSITORY_NAME/
├── Student_Performance_Prediction_And_Management_System.java   # Full source code
├── README.md                                                   # Project documentation
├── .gitignore                                                  # Ignores compiled .class files
└── LICENSE                                                     # License text (add YOUR_LICENSE)
```

All classes currently live in one source file:

| Class | Responsibility |
|-------|----------------|
| `StudentPerformanceApp` | Entry point (`main`) |
| `Subject` | Holds a subject name and the marks scored |
| `Student` | Holds roll number, name, attendance, predicted marks, grade and subjects |
| `RegressionModel` | Trains and runs the multiple linear regression |
| `GradePolicy` | Converts marks into grades |
| `StudentManager` | Input handling, menu, reports, search, sorting and email generation |

A good next step is to split each class into its own file under a `src/` folder.

---

## Limitations

- Data is stored in memory only, so it is lost when the program exits.
- The regression is trained on a small built-in dataset, so predictions are illustrative rather than statistically reliable.
- Roll numbers are assigned by rank, so they can change after re-sorting (and email IDs change with them).
- If two students share a name, search and report return only the first match.

---

## Contributing

Contributions are welcome.

1. **Fork** the repository.
2. **Create a branch** for your change:
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **Make your changes**, following these guidelines:
   - Use standard Java naming conventions (`PascalCase` for classes, `camelCase` for methods and variables).
   - Keep methods short and focused, and avoid duplicating logic.
   - Validate all user input.
   - Comment non-obvious logic.
4. **Test** the program manually (or add tests) before submitting.
5. **Commit** with a clear message:
   ```bash
   git commit -m "Add: short description of the change"
   ```
6. **Push** the branch and open a **Pull Request** describing what changed and why.

For larger changes, please open an issue first to discuss the idea.

### Ideas for contributions

- Save and load student data from a file or database
- Replace the built-in training set with real data loaded from a CSV
- Add unit tests with JUnit
- Split the code into separate files and packages
- Keep roll numbers stable and show rank separately
- Build a GUI or web front end

---

## License

This project is licensed under the **YOUR_LICENSE** license. See the [LICENSE](LICENSE) file for details.

---

## Contact / Support

- **Maintainer:** YOUR_NAME
- **GitHub:** [@YOUR_GITHUB_USERNAME](https://github.com/YOUR_GITHUB_USERNAME)
- **Email:** YOUR_EMAIL@example.com
- **Bugs and feature requests:** open an issue at `https://github.com/YOUR_GITHUB_USERNAME/REPOSITORY_NAME/issues`
