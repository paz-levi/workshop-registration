package patmal.workshops.student.impl;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.api.logic.WorkshopSystem;

public final class WorkshopSystemFactory {

    private WorkshopSystemFactory() {
    }

    /**
     * Each call starts a new Spring context, so it returns a fresh, empty system.
     * The workshop tester finds the system through this method.
     */
    public static WorkshopSystem create() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        return context.getBean(WorkshopSystem.class);
    }
}
