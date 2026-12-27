package org.example.practice.university;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Main {
    private final CourseRepository courses = CourseRepository.getInstance();
    private final RegistrationService service = new RegistrationService();
    private final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        new Main().runExample();
    }

    private void runExample() {
        StudentRepository students = StudentRepository.getInstance();
        Student anna = students.findByName("Anna");
        Student david = students.findByName("David");
        Student luka = students.findByName("Luka");
        String intro = "CS101";
        String java = "CS201";
        String web = "CS301";

        submit(anna, java);
        check("Anna should be accepted while CS201 has a free seat", true, accepted(anna, java));
        submit(david, java);
        submit(luka, java);
        submit(anna, web);
        submit(luka, intro);

        check("Luka should get CS101", true, accepted(luka, intro));
        checkReason(david, java, "capacity");
        checkReason(luka, java, "prerequisite");
        checkReason(anna, web, "prerequisite");
        check("Accepted requests", 2, service.getAcceptedRegistrations().size());
        check("Rejected requests", 3, service.getRejectedRegistrations().size());
        check("Anna's credits", 6, students.getCredits(anna.getId()));
        check("David's credits", 0, students.getCredits(david.getId()));
        check("Luka's credits", 6, students.getCredits(luka.getId()));
        check("CS101 seats left", 2, courses.findByCode(intro).getRemainingCapacity());
        check("CS201 seats left", 0, courses.findByCode(java).getRemainingCapacity());
        check("CS301 seats left", 2, courses.findByCode(web).getRemainingCapacity());
        try {
            check("Most requested course including rejections", "CS201", service.getMostRequestedCourse().getCode());
        } catch (RuntimeException error) {
            fail("Could not determine the most requested course - " + error);
        }

        if (!failures.isEmpty()) {
            throw new AssertionError(failures.size() + " university checks failed.\n" + String.join("\n", failures));
        }

        System.out.println("All university registration checks passed successfully!");
    }

    private void submit(Student student, String courseCode) {
        try {
            service.register(student.getId(), courseCode);
        } catch (RuntimeException error) {
            fail(student.getName() + " requesting " + courseCode + " threw " + error);
        }
    }

    private boolean matches(Registration request, Student student, String courseCode) {
        return request.student().getId().equals(student.getId())
                && request.course().getCode().equals(courseCode);
    }

    private boolean accepted(Student student, String courseCode) {
        return service.getAcceptedRegistrations().stream().anyMatch(r -> matches(r, student, courseCode));
    }

    private void checkReason(Student student, String courseCode, String expected) {
        String reason = service.getRejectedRegistrations().stream()
                .filter(rejection -> matches(rejection.registration(), student, courseCode))
                .map(RejectedRegistration::reason)
                .findFirst().orElse("no rejection recorded");
        String label = student.getName() + " / " + courseCode;
        if (!reason.toLowerCase().contains(expected)) {
            fail(label + " expected rejection for " + expected + ", got " + reason);
        }
    }

    private void check(String label, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            fail(label + " expected " + expected + ", got " + actual);
        }
    }

    private void fail(String message) {
        failures.add(message);
    }
}
