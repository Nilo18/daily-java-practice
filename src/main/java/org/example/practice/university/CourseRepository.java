package org.example.practice.university;

import java.util.*;

public final class CourseRepository {
    private static CourseRepository instance;
    private final List<Course> allCourses;

    CourseRepository() {
        this.allCourses = List.of(
                new Course("CS101", "Computer (ICT) Literacy", 3, 6, Set.of()),
                new Course("CS201", "Object Oriented Programming 2 (Java)", 1, 6, Set.of("CS101")),
                new Course("CS301", "Web Programming", 2, 9, Set.of("CS201"))
        );
    }

    public static CourseRepository getInstance() {
        if (instance == null) {
            instance = new CourseRepository();
        }

        return instance;
    }

    public boolean isPrerequisite(String code1, String code2) {
        if (code1 == null || code2 == null) {
            throw new IllegalArgumentException("One of the passed codes is null");
        }

        Course course = allCourses.stream()
                .filter(c -> c.getCode().equals(code1))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Course with the given code was not found"));

        for (String code : course.getPrerequisites()) {
            if (code.equals(code2)) {
                return true;
            }

            if (isPrerequisite(code, code2)) {
                return true;
            }
        }

        return false;
    }

    Course findByCode(String code) {
        return new Course(storedCourse(code));
    }

    private Course storedCourse(String code) {
        return allCourses.stream()
                .filter(item -> item.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new java.util.NoSuchElementException("Unknown course " + code));
    }

    void increaseCurrentCapacity(String code, int amount) {
        storedCourse(code).increaseCurrentCapacity(amount);
    }

    public boolean exists(String code) {
        for (Course c : allCourses) {
            if (c.getCode().equals(code)) {
                return true;
            }
        }

        return false;
    }

    public List<Integer> getRemainingCapacities() {
        List<Integer> remaining = new ArrayList<>();

        for (Course c : allCourses) {
            remaining.add(c.getRemainingCapacity());
        }

        return remaining;
    }
}
