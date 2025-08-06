package ua.foxminded.mentoring.universityScheduleAppWeb.aspect;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ua.foxminded.mentoring.universityScheduleAppWeb.logging.AuditLogger;
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogger auditLogger;

    @Around("execution(* ua.foxminded.mentoring.universityScheduleAppWeb.service..*.create*(..)) || " +
            "execution(* ua.foxminded.mentoring.universityScheduleAppWeb.service..*.update*(..)) || " +
            "execution(* ua.foxminded.mentoring.universityScheduleAppWeb.service..*.delete*(..))")
    public Object logAction(ProceedingJoinPoint joinPoint) throws  Throwable{
        String method = joinPoint.getSignature().getName();
        String action = extractAction(method);
        String entity = extractEntity(joinPoint);
        String id = extractId(joinPoint);

        try {
            Object result = joinPoint.proceed();
            auditLogger.logSuccess(entity, id, action);
            return result;
        } catch (Exception ex) {
            auditLogger.logFailure(entity, id, action, ex);
            throw ex;
        }
    }

    private String extractAction(String method) {
        if (method.startsWith("create")) return "create";
        if (method.startsWith("update")) return "update";
        if (method.startsWith("delete")) return "delete";
        return "action";
    }

    private String extractEntity(ProceedingJoinPoint joinPoint) {
        return joinPoint.getTarget().getClass().getSimpleName().replace("Service", "");
    }

    private String extractId(ProceedingJoinPoint joinPoint) {
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof Long) return arg.toString();
        }
        return "N/A";
    }



}
