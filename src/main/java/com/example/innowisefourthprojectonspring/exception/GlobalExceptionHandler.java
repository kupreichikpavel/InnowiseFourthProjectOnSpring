package com.example.innowisefourthprojectonspring.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFoundException(NotFoundException exception, Model model) {
        log.warn("Not found exception: {}", exception.getMessage());

        model.addAttribute("message", exception.getMessage());
        return "error/404";
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalStateException(IllegalStateException exception, Model model) {
        log.warn("Bad request exception: {}", exception.getMessage());

        model.addAttribute("message", exception.getMessage());
        return "error/400";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleException(Exception exception, Model model) {
        log.error("Internal server error", exception);

        model.addAttribute("message", "Произошла внутренняя ошибка сервера");
        return "error/500";
    }
}