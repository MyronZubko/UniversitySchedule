package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.time.LocalDateTime;

public record AuditDto(
        Long id,
        LocalDateTime timestamp,
        String userName,
        String userAction,
        String entityName,
        String message
) {}
