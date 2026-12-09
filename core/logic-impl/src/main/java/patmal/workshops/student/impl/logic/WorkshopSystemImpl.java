package patmal.workshops.student.impl.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import java.io.File;
import java.util.List;

/**
 * Unknown keys: getInstructor, getStudent, getWorkshop and getTeam return null
 * for an unknown key; getStudentsOfInstructor and getStudentsOfWorkshop return
 * an empty list for an unknown id.
 */
@Component
public class WorkshopSystemImpl implements WorkshopSystem {

    private final InstructorManager instructorManager;
    private final StudentManager studentManager;
    private final WorkshopManager workshopManager;
    private final TeamManager teamManager;
    private final ExportManager exportManager;
    private final ImportManager importManager;

    @Autowired
    WorkshopSystemImpl(InstructorManager instructorManager, StudentManager studentManager,
                       WorkshopManager workshopManager, TeamManager teamManager,
                       ExportManager exportManager, ImportManager importManager) {
        this.instructorManager = instructorManager;
        this.studentManager = studentManager;
        this.workshopManager = workshopManager;
        this.teamManager = teamManager;
        this.exportManager = exportManager;
        this.importManager = importManager;
    }

    @Override
    public Instructor createInstructor(String id, String name, String email) {
        return instructorManager.createInstructor(id, name, email);
    }

    @Override
    public Workshop createWorkshop(String name, String description) {
        return workshopManager.createWorkshop(name, description);
    }

    @Override
    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        workshopManager.associateWorkshopWithInstructor(instructor, workshop);
    }

    @Override
    public Student createStudent(String id, String name, String email) {
        return studentManager.createStudent(id, name, email);
    }

    @Override
    public Team createTeam(String name, Workshop workshop, List<String> memberIds) {
        return teamManager.createTeam(name, workshop, memberIds);
    }

    @Override
    public List<Team> getTeams() {
        return teamManager.getTeams();
    }

    @Override
    public Team getTeam(Integer id) {
        return teamManager.getTeam(id);
    }

    @Override
    public List<Student> getStudents() {
        return studentManager.getStudents();
    }

    @Override
    public Student getStudent(String id) {
        return studentManager.getStudent(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return workshopManager.getWorkshops();
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshopManager.getWorkshop(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return instructorManager.getInstructors();
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructorManager.getInstructor(id);
    }

    @Override
    public List<Student> getFreeStudents() {
        return studentManager.getFreeStudents();
    }

    @Override
    public List<Student> getStudentsOfInstructor(String instructorId) {
        return teamManager.getStudentsOfInstructor(instructorId);
    }

    @Override
    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        return teamManager.getStudentsOfWorkshop(workshopId);
    }

    @Override
    public void exportInstructorsDataToJson(File targetFileName) {
        exportManager.exportInstructorsDataToJson(targetFileName);
    }

    @Override
    public void exportStudentsDataToJson(File targetFileName) {
        exportManager.exportStudentsDataToJson(targetFileName);
    }

    @Override
    public void exportTeamsDataToJson(File targetFileName) {
        exportManager.exportTeamsDataToJson(targetFileName);
    }

    @Override
    public List<Student> importStudentDataFromFile(File source) {
        return importManager.importStudentDataFromFile(source);
    }
}
