# Workshop Registration (EX3 - Spring Evolution)

Multi-module Maven project that implements the Workshop Registration API.
The system is assembled by the Spring container and split into three layers.

## Requirements

- JDK 25
- Apache Maven 3.9+

## Project structure

```
root            (pom, aggregator + parent)
|- core         (pom, aggregator + parent)
|  |- model-impl   implementations of Person, Instructor, Student, Workshop, Team
|  `- logic-impl   Spring config, facade, managers, repository, application.properties
`- app          Main + log4j2.xml, builds the uber jar workshop-cli.jar, runs the tester in `verify`
```

## Architecture

```
WorkshopSystemImpl  (facade)
        |
        v
InstructorManager, StudentManager, WorkshopManager, TeamManager, ExportManager, ImportManager  (managers)
        |
        v
WorkshopRepository  ->  InMemoryWorkshopRepository  (repository)
```

All classes of the three layers are in `logic-impl`, package `patmal.workshops.student.impl.logic`.

| Layer | Responsibility |
|---|---|
| Facade: `WorkshopSystemImpl` | Implements the `WorkshopSystem` API. Every method only delegates to the right manager: no data, no rules, no logging. |
| Managers | Hold the business rules (validation, e-mail checks, team rules, logging of what was done or rejected). They never hold data themselves. |
| Repository: `WorkshopRepository` | The only place that stores and finds data, and that hands out workshop and team ids (1, 2, 3, ...). `InMemoryWorkshopRepository` keeps everything in insertion-ordered maps. |

The managers:

| Manager | Responsibility |
|---|---|
| `InstructorManager` | create / get instructors, e-mail validation |
| `StudentManager` | create / get students, free students, e-mail validation |
| `WorkshopManager` | create / get workshops, associate a workshop with an instructor |
| `TeamManager` | create / get teams, the team rules, students of an instructor / of a workshop |
| `ExportManager` | JSON export of instructors, students and teams |
| `ImportManager` | CSV import of students (every line goes through `StudentManager.createStudent`) |

The facade, the managers and the repository are Spring beans: `@Component` (the repository is
`@Repository`), package-private where possible, and wired by the container through constructor
injection with `@Autowired`. No bean is created with `new`. The model classes (`InstructorImpl`,
`StudentImpl`, `WorkshopImpl`, `TeamImpl`) are plain objects created with `new` by the managers;
they are not beans.

## Spring setup

- `AppConfig` (package `patmal.workshops.student.impl`) is annotated with `@Configuration`,
  `@ComponentScan("patmal.workshops.student.impl")` and
  `@PropertySource("classpath:application.properties")`.
- `WorkshopSystemFactory.create()` is the bridge used by the tester. Every call starts a new
  `AnnotationConfigApplicationContext(AppConfig.class)`, so every call returns a fresh, empty,
  independent system.
- `Main` (app module) creates the context in a try-with-resources block, gets the `WorkshopSystem`
  bean from it and runs the demo, so the context is closed when the application ends.

## Configuration

`core/logic-impl/src/main/resources/application.properties`:

| Property | Default | Meaning |
|---|---|---|
| `team.min-students` | 1 | minimum number of students in a team |
| `team.max-students` | 3 | maximum number of students in a team |
| `instructor.max-students` | 5 | maximum number of students per instructor, across all of the instructor's workshops |

The values are injected into `TeamManager` with `@Value`. They are validated at startup in a
`@PostConstruct` method (`team.min-students >= 1`, `team.max-students >= team.min-students`,
`instructor.max-students >= 1`). With an invalid configuration the system refuses to start and
fails with an `IllegalStateException` that names the property and its value.

Any property can be overridden at runtime with a `-D` system property, for example:

```
java -Dteam.max-students=2 -jar app/target/workshop-cli.jar
```

## Business rules

- Instructor and student ids are unique, and e-mail addresses must be valid.
- A team has 1 to 3 students (`team.min-students` .. `team.max-students`); an empty team is rejected.
- A student can be in only one team, and the same student cannot be listed twice.
- A team can register only to a workshop that already has an instructor.
- An instructor has at most 5 students (`instructor.max-students`), counted across all of that
  instructor's workshops.
- A rejected operation throws `IllegalArgumentException` and is logged as a warning. All checks run
  before anything is changed, so a rejected operation never consumes a workshop or team id and never
  leaves a partial change (no team created, no student assigned).

## One-time setup: install the course jars into the local repository

The API jars and the tester are not on Maven Central, so they must be installed
into the local repository (`~/.m2`) once on every computer, **before** the first build.
The jars are in the `libs` folder. Run these commands from the root of the project.

### Windows (PowerShell)

```powershell
mvn install:install-file "-Dfile=libs\model-2.0.jar" "-DgroupId=patmal.workshops" "-DartifactId=model" "-Dversion=2.0" "-Dpackaging=jar" "-DgeneratePom=true"
mvn install:install-file "-Dfile=libs\logic-2.0.jar" "-DgroupId=patmal.workshops" "-DartifactId=logic" "-Dversion=2.0" "-Dpackaging=jar" "-DgeneratePom=true"
mvn install:install-file "-Dfile=libs\workshop-tester-3.0.jar" "-DgroupId=patmal.workshops" "-DartifactId=workshop-tester" "-Dversion=3.0" "-Dpackaging=jar" "-DgeneratePom=true"
```

### Linux / macOS

```bash
mvn install:install-file -Dfile=libs/model-2.0.jar -DgroupId=patmal.workshops -DartifactId=model -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=libs/logic-2.0.jar -DgroupId=patmal.workshops -DartifactId=logic -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=libs/workshop-tester-3.0.jar -DgroupId=patmal.workshops -DartifactId=workshop-tester -Dversion=3.0 -Dpackaging=jar -DgeneratePom=true
```

## Build

From the root folder:

```
mvn clean install
```

This builds all modules in the right order, creates the uber jar
`app/target/workshop-cli.jar` and then runs the tester (see below).

## Run the application

```
java -jar app/target/workshop-cli.jar students.csv
```

The students are read from a CSV file (header: `id,name,email`). If no argument is given,
`students.csv` in the current folder is used. A demo `students.csv` is in the root folder.

The application creates demo data, writes `instructors.json`, `students.json` and `teams.json`
to the current folder and logs what it did. If the CSV file is missing or invalid, it logs the
reason and exits with code 1.

## Tester

### Automatic run in the build

The workshop tester 3.0 runs automatically in the `verify` phase of the app module
(`exec-maven-plugin`, goal `exec`). It runs in a separate JVM, because it calls `System.exit`,
with the app classes, all dependencies and the tester jar on the classpath, and with `app/target`
as working directory. If the tester reports a failure, it exits with a non-zero code and
**the build fails**.

The tester is a `test`-scope dependency of the app module, so it is **not** inside the uber jar
`workshop-cli.jar`.

To build without running the tester:

```
mvn clean install -Dexec.skip=true
```

`-DskipTests` does not skip it, because it is not a Surefire test.

### Manual run

Windows:

```
java -cp "libs\workshop-tester-3.0.jar;app\target\workshop-cli.jar" patmal.workshops.main.Main
```

Linux / macOS:

```
java -cp "libs/workshop-tester-3.0.jar:app/target/workshop-cli.jar" patmal.workshops.main.Main
```

Expected last line: `RESULT: ALL OK`

## Libraries used

| Purpose | Library | Where |
|---|---|---|
| Dependency injection | Spring Framework (`spring-context`, versions from `spring-framework-bom`) | logic-impl |
| `@PostConstruct` | Jakarta Annotations API | logic-impl |
| Logging | Log4j 2 (`log4j-api` in logic-impl, `log4j-core` at runtime in app) | logic-impl, app |
| E-mail validation | Apache Commons Validator | logic-impl |
| JSON export | Jackson Databind | logic-impl |
| CSV import (bonus) | Apache Commons CSV | logic-impl |
| Tester in the build | Workshop tester 3.0 (`test` scope), `exec-maven-plugin` | app |

All versions are properties in the root `pom.xml`.
