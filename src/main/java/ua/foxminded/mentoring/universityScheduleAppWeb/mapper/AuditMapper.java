package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.AuditLog;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AuditMapper {
    AuditDto toDto(AuditLog auditLog);

    List<AuditDto> toDtoList(List<AuditLog> auditLogs);

    default Page<AuditDto> toDtoPage(Page<AuditLog> page) {
        return page.map(this::toDto);
    }
}
