package org.example.practice.university;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Main {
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
        Course intro = new Course("CS101", "Introduction", 3, 6, Set.of());
        Course java = new Course("CS201", "Java", 1, 6, Set.of("CS101"));
        Course web = new Course("CS301", "Web Programming", 2, 9, Set.of("CS201"));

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
        check("Anna's credits", 6, anna.getCredits());
        check("David's credits", 0, david.getCredits());
        check("Luka's credits", 6, luka.getCredits());
        check("CS101 seats left", 2, intro.getRemainingCapacity());
        check("CS201 seats left", 0, java.getRemainingCapacity());
        check("CS301 seats left", 2, web.getRemainingCapacity());
        try {
            check("Most requested course including rejections", "CS201", service.getMostRequestedCourse().getCode());
        } catch (RuntimeException error) {
            fail("Could not determine the most requested course - " + error);
        }

        if (!failures.isEmpty()) {
            throw new AssertionError(failures.size() + " university checks failed.\n" + String.join("\n", failures));
        }
    }

    private void submit(Student student, Course course) {
        try {
            service.register(student, course);
        } catch (RuntimeException error) {
            fail(student.getName() + " requesting " + course.getCode() + " threw " + error);
        }
    }

    private boolean matches(Registration request, Student student, Course course) {
        return request.student().getId().equals(student.getId())
                && request.course().getCode().equals(course.getCode());
    }

    private boolean accepted(Student student, Course course) {
        return service.getAcceptedRegistrations().stream().anyMatch(r -> matches(r, student, course));
    }

    private void checkReason(Student student, Course course, String expected) {
        String reason = service.getRejectedRegistrations().stream()
                .filter(rejection -> matches(rejection.registration(), student, course))
                .map(RejectedRegistration::reason)
                .findFirst().orElse("no rejection recorded");
        String label = student.getName() + " / " + course.getCode();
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
