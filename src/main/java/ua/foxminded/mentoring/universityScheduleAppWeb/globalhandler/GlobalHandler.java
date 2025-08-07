package ua.foxminded.mentoring.universityScheduleAppWeb.globalhandler;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ErrorResponse;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalHandler {

    private final Logger logger = LoggerFactory.getLogger(GlobalHandler.class);

    private final AuditLogService auditLogService;

    public GlobalHandler(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public String handleEntityNotFoundException(EntityNotFoundException ex,
                                                HttpServletRequest request,
                                                Model model){
        logger.warn("Entity not found when {}: {}", request.getRequestURI(),ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                404,
                "Entity not found",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(CourseNotFoundException.class)
    public String handleCourseNotFoundException(CourseNotFoundException ex,
                                              HttpServletRequest request,
                                              Model model) {
        logger.warn("Course not found when {}: {}", request.getRequestURI(),ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                404,
                "Course not found",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(GroupNotFoundException.class)
    public String handleGroupNotFoundException(GroupNotFoundException ex,
                                                HttpServletRequest request,
                                                Model model) {
        logger.warn("Group not found when {}: {}", request.getRequestURI(),ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                404,
                "Group not found",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(StudentNotFoundException.class)
    public String handleStudentNotFoundException(StudentNotFoundException ex,
                                               HttpServletRequest request,
                                               Model model) {
        logger.warn("Student not found when {}: {}", request.getRequestURI(),ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                404,
                "Student not found",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(TeacherNotFoundException.class)
    public String handleTeacherNotFoundException(TeacherNotFoundException ex,
                                                 HttpServletRequest request,
                                                 Model model) {
        logger.warn("Teacher not found when {}: {}", request.getRequestURI(),ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                404,
                "Teacher not found",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(RoomNotFoundException.class)
    public String handleTeacherNotFoundException(RoomNotFoundException ex,
                                              HttpServletRequest request,
                                              Model model) {
        logger.warn("Teacher not found when {}: {}", request.getRequestURI(),ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                404,
                "Teacher not found",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolationException(DataIntegrityViolationException ex,
                                                        HttpServletRequest request,
                                                        Model model){
        logger.error("Data integrity violation while accessing at {}: {}",
                request.getRequestURI(),ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                409,
                "Data integrity error: conflict while saving ",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    public String handleEmptyResultDataAccessException(EmptyResultDataAccessException ex,
                                                       HttpServletRequest request,
                                                       Model model){
        logger.error("Tried to delete or access a non-existing resource at {}: {}",
                request.getRequestURI(),ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                404,
                "Requested resource not found or already deleted.",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }


    @ExceptionHandler(Throwable.class)
    public String handleGenericError(Throwable ex, HttpServletRequest request, Model model) {
        logger.error("Unexpected error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        ErrorResponse error = buildErrorResponse(
                ex,
                500,
                "An unexpected error occurred",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    private ErrorResponse buildErrorResponse(Throwable ex, int status, String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .message(message)
                .exception(ex.getMessage())
                .path(path)
                .build();
    }


}
