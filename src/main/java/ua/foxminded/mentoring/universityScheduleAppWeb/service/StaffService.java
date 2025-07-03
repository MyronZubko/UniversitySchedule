package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
@Service
public class StaffService {

    private final AuditLogService auditLogService;

    public StaffService(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    public Page<AuditDto> getHistory(Pageable pageable) {
        return auditLogService.getHistory(pageable);
    }
}
