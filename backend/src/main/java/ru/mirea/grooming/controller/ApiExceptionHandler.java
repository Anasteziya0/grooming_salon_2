package ru.mirea.grooming.controller;
import org.springframework.http.*; import org.springframework.security.authentication.BadCredentialsException; import org.springframework.web.bind.annotation.*; import org.springframework.web.bind.MethodArgumentNotValidException; import java.util.*;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(BadCredentialsException.class) ResponseEntity<Map<String,Object>> unauthorized(BadCredentialsException e){return response(HttpStatus.UNAUTHORIZED,e.getMessage());}
 @ExceptionHandler(NoSuchElementException.class) ResponseEntity<Map<String,Object>> missing(NoSuchElementException e){return response(HttpStatus.NOT_FOUND,e.getMessage());}
 @ExceptionHandler(IllegalStateException.class) ResponseEntity<Map<String,Object>> conflict(IllegalStateException e){return response(HttpStatus.CONFLICT,e.getMessage());}
 @ExceptionHandler(org.springframework.dao.OptimisticLockingFailureException.class) ResponseEntity<Map<String,Object>> optimistic(org.springframework.dao.OptimisticLockingFailureException e){return response(HttpStatus.CONFLICT,"Запись была изменена другим пользователем. Обновите данные.");}
 @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class) ResponseEntity<Map<String,Object>> integrity(org.springframework.dao.DataIntegrityViolationException e){return response(HttpStatus.CONFLICT,"Нарушено ограничение целостности данных. Проверьте связанные записи и уникальность значений.");}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<Map<String,Object>> invalid(IllegalArgumentException e){return response(HttpStatus.BAD_REQUEST,e.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException e){String msg=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).findFirst().orElse("Некорректные данные");return response(HttpStatus.BAD_REQUEST,msg);}
 private ResponseEntity<Map<String,Object>> response(HttpStatus status,String message){return ResponseEntity.status(status).body(Map.of("status",status.value(),"error",status.getReasonPhrase(),"message",message,"timestamp",java.time.OffsetDateTime.now().toString()));}
}
