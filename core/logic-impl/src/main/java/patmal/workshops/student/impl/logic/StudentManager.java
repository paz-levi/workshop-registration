package patmal.workshops.student.impl.logic;

import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.model.StudentImpl;

import java.util.ArrayList;
import java.util.List;

@Component
class StudentManager {

    private static final Logger LOG = LogManager.getLogger(StudentManager.class);
    private static final EmailValidator EMAIL_VALIDATOR = EmailValidator.getInstance();

    private final WorkshopRepository repository;

    @Autowired
    StudentManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    Student createStudent(String id, String name, String email) {
        requireValidEmail(email);
        if (repository.findStudent(id) != null) {
            throw reject("Student already exists: " + id);
        }
        StudentImpl student = new StudentImpl(id, name, email);
        repository.saveStudent(student);
        LOG.info("Created student {} ({})", id, name);
        return student;
    }

    Student getStudent(String id) {
        return repository.findStudent(id);
    }

    List<Student> getStudents() {
        return new ArrayList<>(repository.findAllStudents());
    }

    List<Student> getFreeStudents() {
        List<Student> result = new ArrayList<>();
        for (StudentImpl student : repository.findAllStudents()) {
            if (student.getTeamName() == null) {
                result.add(student);
            }
        }
        return result;
    }

    /** Rejects null and malformed e-mail addresses. */
    private void requireValidEmail(String email) {
        if (!EMAIL_VALIDATOR.isValid(email)) {
            throw reject("Invalid e-mail address: " + email);
        }
    }

    /** Logs a rejected operation at warn level and returns the exception to throw. */
    private IllegalArgumentException reject(String message) {
        LOG.warn(message);
        return new IllegalArgumentException(message);
    }
}
