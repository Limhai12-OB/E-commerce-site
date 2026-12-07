package app.commerce.notification.internal;

import org.springframework.context.ApplicationContext;

/** Runs the delivery worker once from tests in other packages (scheduling is off in tests). */
public final class OutboxTestAccess {

    private OutboxTestAccess() {
    }

    public static void deliverNow(ApplicationContext context) {
        context.getBean(DeliveryWorker.class).run();
    }
}
