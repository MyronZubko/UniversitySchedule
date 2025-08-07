package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.AuditLog;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.AuditMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.AuditLogRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.security.AuthenticationFacade;

import java.time.LocalDateTime;

import static org.springframework.util.StringUtils.capitalize;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;
    private final AuthenticationFacade auth;
    private final AuditMapper auditMapper;


    public AuditLogService(AuditLogRepository auditLogRepository, AuthenticationFacade auth,
                           AuditMapper auditMapper) {
        this.auditLogRepository = auditLogRepository;
        this.auth = auth;
        this.auditMapper = auditMapper;
    }

    public void log(String action, String entityName, String message) {
        AuditLog entry = new AuditLog();
        entry.setTimestamp(LocalDateTime.now());
        entry.setUserName(auth.getUserName());
        entry.setUserAction(action);
        entry.setEntityName(entityName);
        entry.setMessage(message);
        auditLogRepository.save(entry);
    }

    public Page<AuditDto> getHistory(Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findAllByOrderByTimestampDesc(pageable);
        return auditMapper.toDtoPage(page);
    }

    public void logSuccess(String entity, String id, String action) {
        log(
                capitalize(action) + " " + entity,
                entity + " ID " + id,
                "Successfully " + getPastTense(action)
        );
    }

    public void logFailure(String entity, String id, String action, Exception ex) {
        log(
                capitalize(action) + " " + entity,
                entity + " ID " + id,
                "Failure " + getPastTense(action)
        );
    }

    public void logStudentCourseAction(Long studentId, Long courseId, String action, boolean success){
        String status = success ? "Successfully" : "Failed to";
        String actionPast = getPastTense(action);

        log(
                capitalize(action) + " Student",
                "Student ID " + studentId + ", Course ID " + courseId,
                status + " " + actionPast + " course");
    }

    public static String getPastTense(String action) {
        return switch (action.toLowerCase()) {
            case "delete" -> "deleted";
            case "update" -> "updated";
            case "create" -> "created";
            case "enroll" -> "enrolled";
            case "remove" -> "removed";
            default -> action + "ed";
        };
    }


}
