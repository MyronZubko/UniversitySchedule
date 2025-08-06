package ua.foxminded.mentoring.universityScheduleAppWeb.aspect;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ua.foxminded.mentoring.universityScheduleAppWeb.logging.AuditLogger;
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogger auditLogger;

    @AfterReturning(pointcut = "@annotation(ua.foxminded.mentoring.universityScheduleAppWeb.annotation.Auditable)",
            returning = "result")
    public void logSuccess(JoinPoint joinPoint, Object result) {
        String method = joinPoint.getSignature().getName();
        String action = extractAction(method);
        String entity = extractEntity(joinPoint);
        String id = extractId(joinPoint.getArgs());

        auditLogger.logSuccess(entity, id, action);
    }

    @AfterThrowing(pointcut = "@annotation(ua.foxminded.mentoring.universityScheduleAppWeb.annotation.Auditable)",
            throwing = "ex")
    public void logFailure(JoinPoint joinPoint, Exception ex) {
        String method = joinPoint.getSignature().getName();
        String action = extractAction(method);
        String entity = extractEntity(joinPoint);
        String id = extractId(joinPoint.getArgs());

        auditLogger.logFailure(entity, id, action, ex);
    }

    private String extractAction(String method) {
        if (method.startsWith("create")) return "create";
        if (method.startsWith("update")) return "update";
        if (method.startsWith("delete")) return "delete";
        return "action";
    }

    private String extractEntity(JoinPoint joinPoint) {
        return joinPoint.getTarget().getClass().getSimpleName().replace("Service", "");
    }

    private String extractId(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Long) return arg.toString();
        }
        return "N/A";
    }
}


