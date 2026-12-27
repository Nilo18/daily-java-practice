package org.example.practice.university;

import java.util.*;

public class RegistrationService {
    private final Set<Registration> acceptedRegistrations = new HashSet<>();
    private final List<RejectedRegistration> rejectedRegistrations = new ArrayList<>();
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public RegistrationService() {
        this(StudentRepository.getInstance(), CourseRepository.getInstance());
    }

    RegistrationService(StudentRepository students, CourseRepository courses) {
        this.studentRepository = students;
        this.courseRepository = courses;
    }

    public boolean register(Student student, Course course) {
        if (student == null || course == null) {
            throw new IllegalArgumentException("Neither student nor the course can not be null");
        }

        if (!studentRepository.exists(student.getId())) {
            throw new NoSuchElementException("Student with such an id was not found");
        }

        if (!courseRepository.exists(course.getCode())) {
            throw new NoSuchElementException("The given course was not found in available courses");
        }

        boolean alreadyRegistered = false;

        for (Registration r : acceptedRegistrations) {
            if (r.course().getCode().equals(course.getCode()) && r.student().getId().equals(student.getId())) {
                alreadyRegistered = true;
                break;
            }
        }

        if (alreadyRegistered) {
            return reject(student, course, "The student has already been registered for this course");
        }

        if (!student.getPreviousCourses().containsAll(course.getPrerequisites())) {
            return reject(student, course, "The student has not completed all the required prerequisites");
        }

        Course storedCourse = courseRepository.findByCode(course.getCode());
        if (storedCourse.getRemainingCapacity() <= 0 || course.getRemainingCapacity() <= 0) {
            return reject(student, course, "The specified course has reached its maximum capacity");
        }

        // A detached student may have starting credits or predate a previous enrollment.
        int storedCredits = studentRepository.getCredits(student.getId());
        int newCredits = Math.max(storedCredits, student.getCredits()) + course.getCreditValue();
        if (newCredits > 30) {
            return reject(student, course, "Accepting this registration would result in student's maximum credit capacity being exceeded");
        }

        acceptedRegistrations.add(new Registration(student, course));

        studentRepository.increaseCredits(student.getId(), newCredits - storedCredits);
        courseRepository.increaseCurrentCapacity(course.getCode(), 1);

        student.setCredits(newCredits);
        course.setCurrentCapacity(storedCourse.getCurrentCapacity() + 1);

        return true;
    }

    private boolean reject(Student student, Course course, String reason) {
        rejectedRegistrations.add(new RejectedRegistration(new Registration(student, course), reason));
        return false;
    }

    public Set<Registration> getAcceptedRegistrations() {
        Set<Registration> copy = new HashSet<>();

        for (Registration r : acceptedRegistrations) {
            copy.add(new Registration(r.student(), r.course()));
        }

        return copy;
    }

    public List<RejectedRegistration> getRejectedRegistrations() {
        return List.copyOf(rejectedRegistrations);
    }

    public List<Integer> getRemainingCapacities() {
        return courseRepository.getRemainingCapacities();
    }

    public List<Integer> getTotalRegisteredCredits() {
        return studentRepository.getTotalRegisteredCredits();
    }

    public Course getMostRequestedCourse() {
        List<Registration> allRegistrations = new ArrayList<>(acceptedRegistrations);
        for (RejectedRegistration rejection : rejectedRegistrations) {
            allRegistrations.add(rejection.registration());
        }
        Map<Course, Integer> registerCounts = new TreeMap<>(
                Comparator.comparing(Course::getCode)
        );

        for (Registration r : allRegistrations) {
            registerCounts.merge(r.course(), 1, Integer::sum);
        }

        Map.Entry<Course, Integer> maxEntry = Collections.max(
                registerCounts.entrySet(),
                Map.Entry.comparingByValue()
        );

        return maxEntry.getKey();
    }
}
