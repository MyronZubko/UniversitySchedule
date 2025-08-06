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
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.RoomNotFoundException;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalHandler {

    private final Logger logger = LoggerFactory.getLogger(GlobalHandler.class);
    @ExceptionHandler(EntityNotFoundException.class)
    public String handleEntityNotFoundException(EntityNotFoundException ex,
                                                RedirectAttributes redirectAttributes){
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        return "redirect:/courses";
    }

    @ExceptionHandler(RoomNotFoundException.class)
    public String handleRoomNotFoundException(RoomNotFoundException ex,
                                              HttpServletRequest request,
                                              Model model) {
        logger.warn("Room not found when: {}", request.getRequestURI(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                404,
                "Room not found",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolationException(DataIntegrityViolationException ex,
                                                        HttpServletRequest request,
                                                        Model model){
        logger.error("Something get wrong: " + ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                500,
                "Failure to create or update data ",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    public String handleEmptyResultDataAccessException(EmptyResultDataAccessException ex,
                                                       HttpServletRequest request,
                                                       Model model){
        logger.error("Something get wrong: " + ex.getMessage(), ex);
        ErrorResponse error = buildErrorResponse(
                ex,
                500,
                "Empty Result Data Access Exception ",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }


    @ExceptionHandler(Exception.class)
    public String handleAllException(Exception ex, Model model, HttpServletRequest request){
        ErrorResponse error = buildErrorResponse(
                ex,
                500,
                "Internal Server Error",
                request.getRequestURI()
        );
        model.addAttribute("error", error);
        return "error-page";
    }

    private ErrorResponse buildErrorResponse(Exception ex, int status, String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .message(message)
                .exception(ex.getMessage())
                .path(path)
                .build();
    }


}
