package io.github.luizfernandofonseca.igadvocacia.web.exception;

import io.github.luizfernandofonseca.igadvocacia.exeption.EntityNotFoundException;
import io.github.luizfernandofonseca.igadvocacia.exeption.InvalidPasswordException;
import io.github.luizfernandofonseca.igadvocacia.exeption.NumberProcesseUniqueViolateException;
import io.github.luizfernandofonseca.igadvocacia.exeption.UserUniqueViolationExeption;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
// Prioridade sobre o ProblemDetailsExceptionHandler do Boot (ativado por spring.mvc.problem-details.enabled)
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class ApiExeptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail entityNotFoundException(RuntimeException ex, HttpServletRequest request){
        log.error("Api error - ", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({UserUniqueViolationExeption.class, NumberProcesseUniqueViolateException.class})
    public ProblemDetail userUniqueViolationExeption(RuntimeException ex, HttpServletRequest request){
        log.error("Api error - ", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ProblemDetail invalidPasswordException(RuntimeException ex, HttpServletRequest request){
        log.error("Api error - ", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail methodArgumentNotValidException(MethodArgumentNotValidException ex, HttpServletRequest request, BindingResult result){
        log.error("Api error - ", ex);
        Map<String, String> mapError = result
                .getFieldErrors()
                .stream()
                .collect(
                        Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (a, b) -> b));
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, "Campo(s) invalido(s)!");
        problem.setProperty("errors", mapError);
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail accessDeniedException(AccessDeniedException ex, HttpServletRequest request){
        log.error("Api error - ", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
    }
}
