package org.example.practice.university;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationServiceTest {
    private final StudentRepository students = new StudentRepository();
    private final CourseRepository courses = new CourseRepository();
    private final RegistrationService service = new RegistrationService(students, courses);
    private final Student anna = students.findByName("Anna");
    private final Student david = students.findByName("David");
    private final Student luka = students.findByName("Luka");
    private final String intro = "CS101";
    private final String java = "CS201";

    private boolean submit(Student student, String courseCode) {
        return assertDoesNotThrow(() -> service.register(student.getId(), courseCode),
                student.getName() + " requesting " + courseCode
                        + " should receive a registration decision without an exception");
    }

    private boolean matches(Registration request, Student student, String courseCode) {
        return request.student().getId().equals(student.getId())
                && request.course().getCode().equals(courseCode);
    }

    private void assertRejected(Student student, String courseCode, String keyword) {
        String reason = service.getRejectedRegistrations().stream()
                .filter(rejection -> matches(rejection.registration(), student, courseCode))
                .map(RejectedRegistration::reason)
                .findFirst().orElse("no rejection recorded");
        assertTrue(reason.toLowerCase().contains(keyword),
                student.getName() + " / " + courseCode + " expected a rejection mentioning '"
                        + keyword + "' but got '" + reason + "'");
    }

    private void assertUnchangedAfterRejection(Student student, String courseCode, String keyword) {
        int credits = students.getCredits(student.getId());
        int occupied = courses.findByCode(courseCode).getCurrentCapacity();
        int remaining = courses.findByCode(courseCode).getRemainingCapacity();
        String label = student.getName() + " / " + courseCode + " (" + keyword + ")";
        assertFalse(submit(student, courseCode), label + " should be rejected");
        assertAll(label,
                () -> assertRejected(student, courseCode, keyword),
                () -> assertEquals(credits, students.getCredits(student.getId()), "Rejection changed semester credits"),
                () -> assertEquals(occupied, courses.findByCode(courseCode).getCurrentCapacity(), "Rejection changed enrollment"),
                () -> assertEquals(remaining, courses.findByCode(courseCode).getRemainingCapacity(), "Rejection changed available seats"));
    }

    @Test
    void exampleDataMatchesTheCourseCatalogAndStudentHistory() {
        assertAll("Example data",
                () -> assertEquals(Set.of(), luka.getPreviousCourses(), "Luka has no completed courses"),
                () -> assertEquals(Set.of(), courses.findByCode("CS101").getPrerequisites(),
                        "CS101 has no prerequisites"),
                () -> assertEquals(Set.of("CS101"), courses.findByCode("CS201").getPrerequisites()),
                () -> assertEquals(Set.of("CS201"), courses.findByCode("CS301").getPrerequisites(),
                        "Web Programming should require CS201"),
                () -> assertEquals(List.of(1, 2, 3), service.getRemainingCapacities().stream().sorted().toList(),
                        "All seats should be available before registration"));
    }

    @Test
    void unknownIdentifiersDoNotCreateRegistrations() {
        assertThrows(NoSuchElementException.class, () -> service.register("unknown", intro),
                "Unknown student IDs should fail at lookup");
        assertThrows(NoSuchElementException.class, () -> service.register(luka.getId(), "CS999"),
                "Unknown course codes should fail at lookup");
        assertTrue(service.getAcceptedRegistrations().isEmpty(), "Invalid IDs cannot create enrollments");
        assertTrue(service.getRejectedRegistrations().isEmpty(), "Lookup errors are not registration decisions");
    }

    @Test
    void firstRegistrationUsesOneSeatAndAwardsCredits() {
        assertTrue(submit(luka, intro), "CS101 is open to first-year students");
        assertAll("Luka enrolled in CS101",
                () -> assertEquals(6, students.getCredits(luka.getId()), "CS101 awards six credits"),
                () -> assertEquals(1, courses.findByCode(intro).getCurrentCapacity(), "Only Luka is enrolled"),
                () -> assertEquals(2, courses.findByCode(intro).getRemainingCapacity(), "Two of three seats should remain"),
                () -> assertTrue(service.getAcceptedRegistrations().stream().anyMatch(r -> matches(r, luka, intro)),
                        "Accepted report is missing Luka / CS101"));
    }

    @Test
    void duplicateDoesNotUseAnotherSeatOrAwardCreditsTwice() {
        assertTrue(submit(luka, intro), "First CS101 request should succeed");
        assertUnchangedAfterRejection(luka, intro, "already");
        assertEquals(1, service.getAcceptedRegistrations().size(), "Only the original request counts");
    }

    @Test
    void missingPrerequisiteLeavesTheSeatOpen() {
        assertUnchangedAfterRejection(luka, java, "prerequisite");
    }

    @Test
    void currentEnrollmentDoesNotCountAsCompletion() {
        assertTrue(submit(luka, intro), "Luka should enroll in CS101");
        assertUnchangedAfterRejection(luka, java, "prerequisite");
    }

    @Test
    void exactlyThirtyCreditsIsAllowed() {
        students.increaseCredits(anna.getId(), 24);
        assertTrue(submit(anna, java), "24 + 6 is exactly the semester limit");
        assertEquals(30, students.getCredits(anna.getId()), "Anna should finish with 30 credits");
    }

    @Test
    void thirtyOneCreditsIsRejected() {
        students.increaseCredits(anna.getId(), 25);
        assertUnchangedAfterRejection(anna, java, "credit");
    }

    @Test
    void fullCourseRejectsEligibleStudentWithoutChangingCreditsOrSeats() {
        assertTrue(submit(anna, java), "Anna should fill the available CS201 seat");
        assertEquals(0, courses.findByCode(java).getRemainingCapacity(), "CS201 should now be full");
        assertUnchangedAfterRejection(david, java, "capacity");
        assertUnchangedAfterRejection(luka, java, "prerequisite");
    }

    @Test
    void sameStudentCanRegisterForTwoEligibleCourses() {
        assertTrue(submit(anna, intro), "CS101 has no prerequisites");
        assertTrue(submit(anna, java), "Anna completed CS101 before this semester");
        assertEquals(12, students.getCredits(anna.getId()), "Both six-credit courses should count");
        assertEquals(2, service.getAcceptedRegistrations().size(), "Keep both registrations for Anna");
    }

    @Test
    void multipleCoursesAppearInSemesterTotals() {
        String web = "CS301";
        assertTrue(submit(anna, java), "Anna completed CS101");
        assertTrue(submit(luka, intro), "CS101 has no prerequisites");
        assertUnchangedAfterRejection(anna, web, "prerequisite");
        assertAll("Semester report",
                () -> assertEquals(List.of(0, 6, 6), service.getTotalRegisteredCredits().stream().sorted().toList(),
                        "David has zero credits, Anna and Luka have six each"),
                () -> assertEquals(List.of(0, 2, 2), service.getRemainingCapacities().stream().sorted().toList(),
                        "CS201 is full, CS101 and CS301 have two seats each"));
    }

    @Test
    void defensiveCopiesCannotChangeTheSemesterReport() {
        assertTrue(submit(luka, intro), "Luka should enroll in CS101");
        Registration request = service.getAcceptedRegistrations().iterator().next();
        request.student().setCredits(99);
        request.course().setCurrentCapacity(99);
        students.findByName("Luka").setCredits(99);
        courses.findByCode("CS101").setCurrentCapacity(99);

        assertEquals(0, request.student().getCredits(), "Keep the student's pre-registration snapshot");
        assertEquals(0, request.course().getCurrentCapacity(), "Keep the course's pre-registration snapshot");
        assertEquals(6, students.findByName("Luka").getCredits(), "Stored credits must survive edits to copies");
        assertEquals(2, courses.findByCode("CS101").getRemainingCapacity(), "Only one seat should be taken");
    }

    @Test
    void popularityTiesUseCourseCode() {
        assertFalse(submit(luka, java), "Luka has not completed CS101");
        assertTrue(submit(luka, intro), "CS101 has no prerequisites");
        assertEquals("CS101", service.getMostRequestedCourse().getCode(), "CS101 sorts first in a tie");
    }

    @Test
    void repeatedRejectionsCountTowardPopularity() {
        assertFalse(submit(luka, java), "Luka has not completed CS101");
        assertFalse(submit(luka, java), "Luka still lacks CS101");
        assertEquals(2, service.getRejectedRegistrations().size(),
                "The rejection report should keep both identical CS201 attempts");
        assertTrue(submit(luka, intro), "CS101 has no prerequisites");
        assertEquals("CS201", service.getMostRequestedCourse().getCode(),
                "Both rejected CS201 submissions count, even from the same student");
    }

    @Test
    void shouldPreventIndirectCircularPrerequisites() {
        Course course = courses.findByCode("CS101");

        assertThrows(
                IllegalArgumentException.class,
                () -> course.addPrerequisite("CS301")
        );
    }
}
