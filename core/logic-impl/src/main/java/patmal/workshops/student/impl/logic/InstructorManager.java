package patmal.workshops.student.impl.logic;

import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.model.InstructorImpl;

import java.util.ArrayList;
import java.util.List;

@Component
class InstructorManager {

    private static final Logger LOG = LogManager.getLogger(InstructorManager.class);
    private static final EmailValidator EMAIL_VALIDATOR = EmailValidator.getInstance();

    private final WorkshopRepository repository;

    @Autowired
    InstructorManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    Instructor createInstructor(String id, String name, String email) {
        requireValidEmail(email);
        if (repository.findInstructor(id) != null) {
            throw reject("Instructor already exists: " + id);
        }
        InstructorImpl instructor = new InstructorImpl(id, name, email);
        repository.saveInstructor(instructor);
        LOG.info("Created instructor {} ({})", id, name);
        return instructor;
    }

    Instructor getInstructor(String id) {
        return repository.findInstructor(id);
    }

    List<Instructor> getInstructors() {
        return new ArrayList<>(repository.findAllInstructors());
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
