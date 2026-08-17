package com.example.bankcards.exception;

import com.example.bankcards.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(CardNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlerCardNotFound(CardNotFoundException exception) {
        ErrorResponse response = new ErrorResponse("CARD_NOT_FOUND", exception.getMessage());
        log.info(exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientFunds(InsufficientFundsException exception) {
        ErrorResponse response = new ErrorResponse("INSUFFICIENT_FUNDS", exception.getMessage());
        log.info(exception.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(InvalidTransferAmountException.class)
    public ResponseEntity<ErrorResponse> handlerInvalidTransferAmount(InvalidTransferAmountException exception) {
        ErrorResponse response = new ErrorResponse("INVALID_TRANSFER_AMOUNT", exception.getMessage());
        log.info(exception.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(NotOwnerCardException.class)
    public ResponseEntity<ErrorResponse> handlerNotOwnerCard(NotOwnerCardException exception) {
        ErrorResponse response = new ErrorResponse("NOT_OWNER_CARD", exception.getMessage());
        log.info(exception.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlerRoleNotFound(RoleNotFoundException exception) {
        ErrorResponse response = new ErrorResponse("ROLE_NOT_FOUND", exception.getMessage());
        log.info(exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(UsernameAlreadyExistException.class)
    public ResponseEntity<ErrorResponse> handlerUsernameExist(UsernameAlreadyExistException exception) {
        ErrorResponse response = new ErrorResponse("USERNAME_EXIST", exception.getMessage());
        log.info(exception.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
}
