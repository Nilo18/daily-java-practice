package org.example.practice.university;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.List;
import java.util.Set;

public final class StudentRepository {
    private static StudentRepository instance;
    private final List<Student> allStudents;

    StudentRepository() {
        this.allStudents = List.of(
                new Student("Anna", Student.AcademicYear.THIRD, 0, Set.of("CS101")),
                new Student("David", Student.AcademicYear.SECOND, 0, Set.of("CS101")),
                new Student("Luka", Student.AcademicYear.FIRST, 0, Set.of())
        );
    }

    public static StudentRepository getInstance() {
        if (instance == null) {
            instance = new StudentRepository();
        }

        return instance;
    }

    Student findByName(String name) {
        return allStudents.stream()
                .filter(item -> item.getName().equals(name))
                .map(Student::new)
                .findFirst()
                .orElseThrow(() -> new java.util.NoSuchElementException("Unknown student " + name));
    }

    Student findById(String id) {
        return allStudents.stream()
                .filter(item -> item.getId().equals(id))
                .map(Student::new)
                .findFirst()
                .orElseThrow(() -> new java.util.NoSuchElementException("Unknown student " + id));
    }

    public boolean exists(String id) {
        for (Student c : allStudents) {
            if (c.getId().equals(id)) {
                return true;
            }
        }

        return false;
    }

    private Student storedStudent(String id) {
        return allStudents.stream()
                .filter(student -> student.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Unknown student " + id));
    }

    int getCredits(String id) {
        return storedStudent(id).getCredits();
    }

    void increaseCredits(String id, int amount) {
        storedStudent(id).increaseCredits(amount);
    }

    public List<Integer> getTotalRegisteredCredits() {
        List<Integer> total = new ArrayList<>();

        for (Student s : allStudents) {
            total.add(s.getCredits());
        }

        return total;
    }
}
