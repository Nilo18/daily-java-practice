package org.example.practice.university;

public record Registration(
        Student student,
        Course course
) {
    public Registration {
        student = new Student(student);
        course = new Course(course);
    }

    @Override
    public Student student() {
        return new Student(student);
    }

    @Override
    public Course course() {
        return new Course(course);
    }
}
