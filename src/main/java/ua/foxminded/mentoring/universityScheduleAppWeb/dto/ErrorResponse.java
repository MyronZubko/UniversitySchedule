package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
@Builder
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String exception;
    private String message;
    private String path;


    public ErrorResponse(LocalDateTime timestamp,
                         int status, String exception,
                         String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.exception = exception;
        this.message = message;
        this.path = path;
    }
}
