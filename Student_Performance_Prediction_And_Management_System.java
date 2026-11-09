import java.util.*;

class StudentPerformanceApp {
    public static void main(String[] args) {
        new StudentManager().startSystem();
    }
}

class Subject {
    String name;
    int marks;

    Subject(String name, int marks) {
        this.name = name;
        this.marks = marks;
    }
}

class Student {
    int rollNo;
    String name;
    int attendance;
    int predictedMarks;
    String grade;
    ArrayList<Subject> subjects;

    Student(String name, int attendance, int predictedMarks) {
        this.name = name;
        this.attendance = attendance;
        this.predictedMarks = predictedMarks;
        subjects = new ArrayList<>();
    }

    void display() {
        System.out.println("Roll: " + rollNo +
                " | Name: " + name +
                " | Attendance: " + attendance +
                " | Avg Marks: " + predictedMarks +
                " | Grade: " + grade);
    }
}


class RegressionModel {
    double a, b1, b2;

    void train(int[] attendance, int[] subjectMarks, int[] finalMarks) {
        int n = attendance.length;

        double mean1 = mean(attendance);
        double mean2 = mean(subjectMarks);
        double meanY = mean(finalMarks);

        double s11 = 0, s22 = 0, s12 = 0, s1y = 0, s2y = 0;

        for (int i = 0; i < n; i++) {
            double d1 = attendance[i] - mean1;
            double d2 = subjectMarks[i] - mean2;
            double dy = finalMarks[i] - meanY;

            s11 += d1 * d1;
            s22 += d2 * d2;
            s12 += d1 * d2;
            s1y += d1 * dy;
            s2y += d2 * dy;
        }

        double det = s11 * s22 - s12 * s12;
        if (Math.abs(det) < 1e-9) {
            throw new IllegalStateException("Training data is degenerate: predictors are linearly dependent.");
        }

        b1 = (s22 * s1y - s12 * s2y) / det;
        b2 = (s11 * s2y - s12 * s1y) / det;
        a  = meanY - b1 * mean1 - b2 * mean2;
    }

    private double mean(int[] v) {
        double sum = 0;
        for (int x : v) sum += x;
        return sum / v.length;
    }

    int predict(int attendance, int subjectMarks) {
        double res = a + b1 * attendance + b2 * subjectMarks;

        if (res < 0) res = 0;
        if (res > 100) res = 100;
        return (int)Math.round(res);
    }
}

class GradePolicy {

    String calculateGrade(int marks) {
        if (marks >= 75) return "A";
        else if (marks >= 60) return "B";
        else if (marks >= 40) return "C";
        else return "Fail";
    }
}

class StudentManager {

    RegressionModel model = new RegressionModel();
    GradePolicy grader = new GradePolicy();
    ArrayList<Student> students = new ArrayList<>();
    Scanner sc = new Scanner(System.in);

    int studentCount;
    int subjectCount;
    String[] subjects;

    void initializeSystem() {
        int[] trainAttendance = {0, 20, 40, 60, 80, 90};
        int[] trainMarks = {0, 25, 50, 65, 75, 85};
        int[] trainFinal = {5, 30, 50, 68, 78, 88};

        model.train(trainAttendance, trainMarks, trainFinal);

        studentCount = readValidInt("Enter number of students: ", 1, 100);
        subjectCount = readValidInt("Enter number of subjects: ", 1, 100);

        subjects = new String[subjectCount];
        for (int i = 0; i < subjectCount; i++) {
            System.out.print("Enter subject " + (i + 1) + " name: ");
            subjects[i] = sc.nextLine();
        }

        inputStudents();
        assignRollNumbers();
    }

    String readValidName() {
        while (true) {
            System.out.print("Name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Name cannot be empty.");
                continue;
            }
            boolean valid = true;
            for (char ch : name.toCharArray()) {
                if (!Character.isLetter(ch) && ch != ' ') {
                    valid = false;
                    break;
                }
            }
            if (valid) return name;
            System.out.println("Name must contain only alphabets.");
        }
    }
    int readValidInt(String msg, int min, int max) {
        while (true) {
            System.out.print(msg);
            String line = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException e) {
                System.out.println(e);
            }
            System.out.println("Enter a value between " + min + " and " + max + ".");
        }
    }

    int readMenuChoice() {
        System.out.print("Enter choice: ");
        String line = sc.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    void inputStudents() {
        students.clear();

        for (int i = 1; i <= studentCount; i++) {
            System.out.println("\nStudent " + i);

            String name = readValidName();
            int attendance = readValidInt("Attendance (%): ", 0, 100);

            int totalPredicted = 0;
            ArrayList<Subject> subjectList = new ArrayList<>();

            for (String subName : subjects) {
                int marks = readValidInt("Marks in " + subName + ": ", 0, 100);
                subjectList.add(new Subject(subName, marks));
                totalPredicted += model.predict(attendance, marks);
            }

            int avgPredicted = (int) Math.round((double) totalPredicted / subjectCount);
            Student s = new Student(name, attendance, avgPredicted);
            s.subjects = subjectList;
            s.grade = grader.calculateGrade(avgPredicted);
            students.add(s);
        }
    }

    void assignRollNumbers() {
        students.sort((a, b) -> b.predictedMarks - a.predictedMarks);
        int roll = 1;
        for (Student s : students) s.rollNo = roll++;
    }

    void giveSuggestions(int attendance, int marks) {
        if (attendance < 75)
            System.out.println("- Improve attendance to at least 75%");
        if (marks < 40)
            System.out.println("- Focus on basics and revision");
        else if (marks < 60)
            System.out.println("- Practice more questions");
        else
            System.out.println("- Maintain consistency");
    }

    void predictEachSubject() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        boolean found = false;
        for (Student s : students) {
            if (s.name.equalsIgnoreCase(name)) {
                found = true;
                System.out.println("\nPredicted Marks:");
                int totalPredicted = 0;
                for (Subject sub : s.subjects) {
                    int predicted = model.predict(s.attendance, sub.marks);
                    System.out.println(sub.name + " → " + predicted);
                    giveSuggestions(s.attendance, predicted);
                    totalPredicted += predicted;
                }
                int avgPredicted = (int) Math.round((double) totalPredicted / s.subjects.size());
                System.out.println("Average Predicted Marks: " + avgPredicted);
                System.out.println("----------------------------");
                break;
            }
        }
        if (!found) System.out.println("Student not found.");
    }

    void displayAllStudents() {
        for (Student s : students)
            s.display();
    }

    void sortByMarks() {
        assignRollNumbers();
        System.out.println("Students sorted by marks.");
    }

    void searchByName() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        boolean found = false;
        for (Student s : students) {
            if (s.name.equalsIgnoreCase(name)) {
                found = true;
                s.display();
                break;
            }
        }
        if (!found) System.out.println("Student not found.");
    }

    void generateEmailIds() {
        System.out.print("Enter college name: ");
        String college = sc.nextLine().toLowerCase().replace(" ", "");
        String domain = college + ".edu";

        for (Student s : students) {
            String email = s.name.toLowerCase().replace(" ", "") + s.rollNo + "@" + domain;
            System.out.println(s.name + " → " + email);
        }
    }

    void displayRollNumbers() {
        for (Student s : students)
            System.out.println("Roll " + s.rollNo + " → " + s.name);
    }

    void detailedReport() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        boolean found = false;
        for (Student s : students) {
            if (s.name.equalsIgnoreCase(name)) {
                found = true;
                System.out.println("\n===== DETAILED REPORT =====");
                System.out.println("Name: " + s.name);
                System.out.println("Attendance: " + s.attendance);
                System.out.println("Average Predicted Marks: " + s.predictedMarks);
                System.out.println("Grade: " + s.grade);
                System.out.println("Subjects:");
                for (Subject sub : s.subjects) {
                    System.out.println(" → " + sub.name + ": " + sub.marks);
                    giveSuggestions(s.attendance, sub.marks);
                }

                String risk = s.predictedMarks < 40 ? "HIGH" :
                        s.predictedMarks < 60 ? "MEDIUM" : "LOW";
                System.out.println("Risk Level: " + risk);

                if (s.predictedMarks >= 75)
                    System.out.println("Overall Remark: Excellent performer");
                else if (s.predictedMarks >= 60)
                    System.out.println("Overall Remark: Good performer");
                else if (s.predictedMarks >= 40)
                    System.out.println("Overall Remark: Average performer – improvement required");
                else
                    System.out.println("Overall Remark: Needs serious improvement");

                System.out.println("============================");
                break;
            }
        }
        if (!found) System.out.println("Student not found.");
    }

    void startSystem() {
        initializeSystem();

        int choice;
        do {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Predict marks of each subject");
            System.out.println("2. Display all student details");
            System.out.println("3. Sort students by marks");
            System.out.println("4. Search student by name");
            System.out.println("5. Generate email ID");
            System.out.println("6. Display roll numbers");
            System.out.println("7. Display detailed student report");
            System.out.println("8. Exit");

            choice = readMenuChoice();

            switch (choice) {
                case 1 -> predictEachSubject();
                case 2 -> displayAllStudents();
                case 3 -> sortByMarks();
                case 4 -> searchByName();
                case 5 -> generateEmailIds();
                case 6 -> displayRollNumbers();
                case 7 -> detailedReport();
                case 8 -> System.out.println("Thank you for using the system.");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 8);
    }
}