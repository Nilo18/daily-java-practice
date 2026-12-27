package org.example.practice.university;

import java.util.*;

public class Course {
    private String code;
    private String name;
    private final int maximumCapacity;
    private int currentCapacity;
    private int creditValue;
    private Set<String> prerequisites;

    public Course(String code, String name, int maximumCapacity, int creditValue, Set<String> prerequisites) {
        this.code = code;
        this.name = name;
        this.maximumCapacity = maximumCapacity;
        this.creditValue = creditValue;
        this.prerequisites = new HashSet<>(prerequisites);
    }

    public Course(Course course) {
        this.code = course.code;
        this.name = course.name;
        this.maximumCapacity = course.maximumCapacity;
        this.currentCapacity = course.currentCapacity;
        this.creditValue = course.creditValue;
        this.prerequisites = new HashSet<>(course.prerequisites);
    }

    public boolean addPrerequisite(String courseCode) {
        if (courseCode == null) {
            throw new IllegalArgumentException("The passed course cannot be null");
        }

        CourseRepository courseRepository = CourseRepository.getInstance();

        if (!courseRepository.exists(courseCode)) {
            throw new NoSuchElementException("The provided course code does not correspond to any registered course");
        }

        if (code.equals(courseCode)) {
            throw new IllegalArgumentException("The course cannot have itself as the prerequisite");
        }

        if (courseRepository.isPrerequisite(courseCode, code)) {
            throw new IllegalArgumentException("The specified course already has the current course as its prerequisite");
        }

        return prerequisites.add(courseCode);
    }

    public boolean removePrerequisite(String code) {
        if (code == null) {
            throw new IllegalArgumentException("The passed course name must not be null");
        }

        CourseRepository courseRepository = CourseRepository.getInstance();

        if (!courseRepository.exists(code)) {
            throw new NoSuchElementException("The provided course code does not correspond to any registered course");
        }

        return prerequisites.removeIf(c -> c.equals(code));
    }

    private List<Course> copyCourseList(List<Course> source) {
        List<Course> copy = new ArrayList<>();

        for (Course course : source) {
            copy.add(new Course(course));
        }

        return copy;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getMaximumCapacity() {
        return maximumCapacity;
    }

    public int getCreditValue() {
        return creditValue;
    }

    public Set<String> getPrerequisites() {
        return Set.copyOf(prerequisites);
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCreditValue(int creditValue) {
        this.creditValue = creditValue;
    }

    public void increaseCurrentCapacity(int amount) {
        currentCapacity += amount;
    }

    public int getCurrentCapacity() {
        return currentCapacity;
    }

    public void setCurrentCapacity(int currentCapacity) {
        this.currentCapacity = currentCapacity;
    }

    public int getRemainingCapacity() {
        return maximumCapacity - currentCapacity;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return maximumCapacity == course.maximumCapacity && currentCapacity == course.currentCapacity && creditValue == course.creditValue && Objects.equals(code, course.code) && Objects.equals(name, course.name) && Objects.equals(prerequisites, course.prerequisites);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, name, maximumCapacity, currentCapacity, creditValue, prerequisites);
    }

    @Override
    public String toString() {
        return "Course{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", maximumCapacity=" + maximumCapacity +
                ", currentCapacity=" + currentCapacity +
                ", creditValue=" + creditValue +
                ", prerequisites=" + prerequisites +
                '}';
    }
}
