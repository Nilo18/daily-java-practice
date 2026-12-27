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

    public boolean register(String studentId, String courseCode) {
        if (studentId == null || courseCode == null) {
            throw new IllegalArgumentException("Neither student nor the course can not be null");
        }

        Student existingStudent = studentRepository.findById(studentId);
        Course existingCourse = courseRepository.findByCode(courseCode);

        boolean alreadyRegistered = false;

        for (Registration r : acceptedRegistrations) {
            if (r.course().getCode().equals(courseCode) && r.student().getId().equals(studentId)) {
                alreadyRegistered = true;
                break;
            }
        }

        if (alreadyRegistered) {
            return reject(existingStudent, existingCourse, "The student has already been registered for this course");
        }

        if (!existingStudent.getPreviousCourses().containsAll(existingCourse.getPrerequisites())) {
            return reject(existingStudent, existingCourse, "The student has not completed all the required prerequisites");
        }

        if (existingCourse.getRemainingCapacity() <= 0) {
            return reject(existingStudent, existingCourse, "The specified course has reached its maximum capacity");
        }

        int newCredits = existingStudent.getCredits() + existingCourse.getCreditValue();
        if (newCredits > 30) {
            return reject(existingStudent, existingCourse, "Accepting this registration would result in student's maximum credit capacity being exceeded");
        }

        acceptedRegistrations.add(new Registration(existingStudent, existingCourse));

        studentRepository.increaseCredits(existingStudent.getId(), existingCourse.getCreditValue());
        courseRepository.increaseCurrentCapacity(existingCourse.getCode(), 1);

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
