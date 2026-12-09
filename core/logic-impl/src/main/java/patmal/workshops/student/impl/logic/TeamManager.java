package patmal.workshops.student.impl.logic;

import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
class TeamManager {

    private static final Logger LOG = LogManager.getLogger(TeamManager.class);

    private final WorkshopRepository repository;
    private final int minTeamStudents;
    private final int maxTeamStudents;
    private final int maxStudentsPerInstructor;

    @Autowired
    TeamManager(WorkshopRepository repository,
                @Value("${team.min-students:1}") int minTeamStudents,
                @Value("${team.max-students:3}") int maxTeamStudents,
                @Value("${instructor.max-students:5}") int maxStudentsPerInstructor) {
        this.repository = repository;
        this.minTeamStudents = minTeamStudents;
        this.maxTeamStudents = maxTeamStudents;
        this.maxStudentsPerInstructor = maxStudentsPerInstructor;
    }

    /** Fails the startup when the configured limits make no sense. */
    @PostConstruct
    void validateSettings() {
        if (minTeamStudents < 1) {
            throw new IllegalStateException(
                    "team.min-students must be at least 1 but was " + minTeamStudents);
        }
        if (maxTeamStudents < minTeamStudents) {
            throw new IllegalStateException("team.max-students must be at least team.min-students ("
                    + minTeamStudents + ") but was " + maxTeamStudents);
        }
        if (maxStudentsPerInstructor < 1) {
            throw new IllegalStateException(
                    "instructor.max-students must be at least 1 but was " + maxStudentsPerInstructor);
        }
    }

    Team createTeam(String name, Workshop workshop, List<String> memberIds) {
        if (workshop == null || repository.findWorkshop(workshop.getId()) != workshop) {
            throw reject("Workshop is not registered");
        }
        if (memberIds == null) {
            throw reject("memberIds must not be null");
        }
        Set<String> seen = new HashSet<>();
        List<StudentImpl> members = new ArrayList<>();
        for (String memberId : memberIds) {
            if (!seen.add(memberId)) {
                throw reject("Duplicate student id: " + memberId);
            }
            StudentImpl student = repository.findStudent(memberId);
            if (student == null) {
                throw reject("Unknown student id: " + memberId);
            }
            if (student.getTeamName() != null) {
                throw reject("Student already in a team: " + memberId);
            }
            members.add(student);
        }
        if (members.size() < minTeamStudents || members.size() > maxTeamStudents) {
            throw reject("A team must have " + minTeamStudents + " to " + maxTeamStudents
                    + " students but has " + members.size());
        }
        Instructor instructor = workshop.getInstructor();
        if (instructor == null) {
            throw reject("Workshop has no instructor: " + workshop.getId());
        }
        int alreadyHas = getStudentsOfInstructor(instructor.getId()).size();
        if (alreadyHas + members.size() > maxStudentsPerInstructor) {
            throw reject("Instructor " + instructor.getId() + " has " + alreadyHas
                    + " students and cannot take " + members.size() + " more (the maximum is "
                    + maxStudentsPerInstructor + ")");
        }

        int id = repository.nextTeamId();
        TeamImpl team = new TeamImpl(id, name, workshop);
        for (StudentImpl student : members) {
            team.addStudent(student);
            student.setTeam(team);
        }
        repository.saveTeam(team);
        LOG.info("Created team {} ({}) in workshop {} with {} students", id, name, workshop.getId(), members.size());
        return team;
    }

    Team getTeam(Integer id) {
        return repository.findTeam(id);
    }

    List<Team> getTeams() {
        return new ArrayList<>(repository.findAllTeams());
    }

    List<Student> getStudentsOfInstructor(String instructorId) {
        List<Student> result = new ArrayList<>();
        InstructorImpl instructor = repository.findInstructor(instructorId);
        if (instructor == null) {
            return result;
        }
        for (StudentImpl student : repository.findAllStudents()) {
            if (student.getInstructor() == instructor) {
                result.add(student);
            }
        }
        return result;
    }

    List<Student> getStudentsOfWorkshop(Integer workshopId) {
        List<Student> result = new ArrayList<>();
        WorkshopImpl workshop = repository.findWorkshop(workshopId);
        if (workshop == null) {
            return result;
        }
        for (TeamImpl team : repository.findAllTeams()) {
            if (team.getWorkshop() == workshop) {
                result.addAll(team.getStudents());
            }
        }
        return result;
    }

    /** Logs a rejected operation at warn level and returns the exception to throw. */
    private IllegalArgumentException reject(String message) {
        LOG.warn(message);
        return new IllegalArgumentException(message);
    }
}
