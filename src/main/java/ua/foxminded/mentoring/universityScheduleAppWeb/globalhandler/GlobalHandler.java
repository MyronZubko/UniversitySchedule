package ua.foxminded.mentoring.universityScheduleAppWeb.globalhandler;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ErrorResponse;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalHandler {
    @ExceptionHandler(EntityNotFoundException.class)
    public String handleEntityNotFoundException(EntityNotFoundException ex,
                                                RedirectAttributes redirectAttributes){
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        return "redirect:/courses";

    }

    @ExceptionHandler(Exception.class)
    public String handleAllException(Exception ex, Model model, HttpServletRequest request){
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(500)
                .message("Internal Server Error")
                .exception(ex.getMessage())
                .path(request.getRequestURI())
                .build();
        model.addAttribute("error", error);
        return "error-page";
    }


}
