package org.example.practice.university;

import java.util.*;

public class Student {
    private String id;
    private String name;
    private AcademicYear academicYear;
    private int credits;
    private Set<String> previousCourses;
    private final CourseRepository courseRepository = CourseRepository.getInstance();

    public enum AcademicYear {
        FIRST,
        SECOND,
        THIRD,
        FOURTH
    }

    public Student(String name, AcademicYear academicYear, int credits, Set<String> previousCourses) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.academicYear = academicYear;
        this.credits = credits;
        this.previousCourses = new HashSet<>(previousCourses);
    }

    public Student(Student other) {
        this.id = other.id;
        this.name = other.name;
        this.academicYear = other.academicYear;
        this.credits = other.credits;
        this.previousCourses = new HashSet<>(other.previousCourses);
    }

    public boolean addCourse(String courseCode) {
        if (courseCode == null) {
            throw new IllegalArgumentException("The passed course cannot be null");
        }

        if (!courseRepository.exists(courseCode)) {
            throw new NoSuchElementException("The provided course code does not correspond to any registered course");
        }

        return previousCourses.add(courseCode);
    }

    public boolean removeCourse(String code) {
        if (code == null) {
            throw new IllegalArgumentException("The passed course name must not be null");
        }

        if (!courseRepository.exists(code)) {
            throw new NoSuchElementException("The provided course code does not correspond to any registered course");
        }

        return previousCourses.removeIf(c -> c.equals(code));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public AcademicYear getAcademicYear() {
        return academicYear;
    }

    public Set<String> getPreviousCourses() {
        return Set.copyOf(previousCourses);
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCredits() {
        return credits;
    }

    public void increaseCredits(int amount) {
        credits += amount;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public void setAcademicYear(AcademicYear academicYear) {
        this.academicYear = academicYear;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return credits == student.credits && Objects.equals(id, student.id) && Objects.equals(name, student.name) && academicYear == student.academicYear && Objects.equals(previousCourses, student.previousCourses);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, academicYear, credits, previousCourses);
    }

    @Override
    public String toString() {
        return "Student{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", academicYear=" + academicYear +
                ", credits=" + credits +
                ", previousCourses=" + previousCourses +
                '}';
    }
}
