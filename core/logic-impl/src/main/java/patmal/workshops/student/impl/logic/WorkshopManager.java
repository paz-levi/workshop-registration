package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.List;

@Component
class WorkshopManager {

    private static final Logger LOG = LogManager.getLogger(WorkshopManager.class);

    private final WorkshopRepository repository;

    @Autowired
    WorkshopManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    Workshop createWorkshop(String name, String description) {
        int id = repository.nextWorkshopId();
        WorkshopImpl workshop = new WorkshopImpl(id, name, description);
        repository.saveWorkshop(workshop);
        LOG.info("Created workshop {} ({})", id, name);
        return workshop;
    }

    Workshop getWorkshop(Integer id) {
        return repository.findWorkshop(id);
    }

    List<Workshop> getWorkshops() {
        return new ArrayList<>(repository.findAllWorkshops());
    }

    void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        if (instructor == null || workshop == null) {
            throw reject("Instructor and workshop must not be null");
        }
        if (repository.findInstructor(instructor.getId()) != instructor) {
            throw reject("Instructor is not registered");
        }
        if (repository.findWorkshop(workshop.getId()) != workshop) {
            throw reject("Workshop is not registered");
        }
        InstructorImpl instructorImpl = (InstructorImpl) instructor;
        WorkshopImpl workshopImpl = (WorkshopImpl) workshop;
        Instructor current = workshopImpl.getInstructor();
        if (current == instructorImpl) {
            return;
        }
        if (current != null) {
            throw reject("Workshop already has a different instructor");
        }
        workshopImpl.setInstructor(instructorImpl);
        instructorImpl.addWorkshop(workshopImpl);
        LOG.info("Associated workshop {} with instructor {}", workshop.getId(), instructor.getId());
    }

    /** Logs a rejected operation at warn level and returns the exception to throw. */
    private IllegalArgumentException reject(String message) {
        LOG.warn(message);
        return new IllegalArgumentException(message);
    }
}
