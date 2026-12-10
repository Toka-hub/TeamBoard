package hu.nye.teamboard.controller;

import hu.nye.teamboard.controller.ApiDtos.HibaValasz;
import hu.nye.teamboard.service.NemTalalhatoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class HibaKezelo {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<HibaValasz> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new HibaValasz(ex.getMessage()));
    }

    @ExceptionHandler(NemTalalhatoException.class)
    public ResponseEntity<HibaValasz> handleNotFound(NemTalalhatoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new HibaValasz(ex.getMessage()));
    }
}
