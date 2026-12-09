package patmal.workshops.student.impl.logic;

import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.List;

/** The only place that stores and finds data. Find methods return null for an unknown key. */
interface WorkshopRepository {

    void saveInstructor(InstructorImpl instructor);
    InstructorImpl findInstructor(String id);
    List<InstructorImpl> findAllInstructors();

    void saveStudent(StudentImpl student);
    StudentImpl findStudent(String id);
    List<StudentImpl> findAllStudents();

    int nextWorkshopId();                      // hands out 1, 2, 3, ...
    void saveWorkshop(WorkshopImpl workshop);
    WorkshopImpl findWorkshop(Integer id);
    List<WorkshopImpl> findAllWorkshops();

    int nextTeamId();                          // hands out 1, 2, 3, ...
    void saveTeam(TeamImpl team);
    TeamImpl findTeam(Integer id);
    List<TeamImpl> findAllTeams();
}
