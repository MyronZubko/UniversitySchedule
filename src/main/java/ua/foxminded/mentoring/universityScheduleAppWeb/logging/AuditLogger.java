package ua.foxminded.mentoring.universityScheduleAppWeb.logging;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService;

import static org.springframework.util.StringUtils.capitalize;
import static ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService.getPastTense;

@Component
@RequiredArgsConstructor
public class AuditLogger {

    private final AuditLogService auditLogService;
    private final Logger logger = LoggerFactory.getLogger(AuditLogger.class);

    public void logSuccess(String entity, String id, String action) {
        logger.info("{} with ID {} successfully {}.", entity, id, action);
        auditLogService.log(
                capitalize(action) + " " + entity,
                entity + " ID " + id,
                "Successfully " + getPastTense(action)
        );
    }

    public void logFailure(String entity, String id, String action, Exception ex) {
        logger.error("Failed to {} {} with ID {}: {}", action, entity, id, ex.getMessage());
        auditLogService.log(
                capitalize(action) + " " + entity,
                entity + " ID " + id,
                "Failure " + getPastTense(action)
        );
    }
}
