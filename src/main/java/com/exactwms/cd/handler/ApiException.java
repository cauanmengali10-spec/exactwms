package com.exactwms.cd.handler;


import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

@Getter
@Log4j2
public class ApiException extends RuntimeException{

    private HttpStatus statusException;
    private ErrorApiResponse bodyException;

    private ApiException(HttpStatus statusException, String message, Exception exception){
        super(message, exception);
        this.statusException = statusException;
        this.bodyException = ErrorApiResponse.builder()
                .messagem(message)
                .detalhes(getDetalhes(exception))
                .build();
    }

    private static String getDetalhes(Exception exception) {
        return Optional.ofNullable(exception)
                .map(ApiException::getMessageCause).orElse(null);

    }

    private static String getMessageCause(Exception exception) {
        return exception.getMessage() != null
                ? exception.getCause().getMessage()
                : exception.getMessage();
    }
    public static ApiException build(HttpStatus statusException, String message){
        return new ApiException(statusException, message, null);
    }

    public static ApiException build(HttpStatus statusException, String message, Exception exception){
        log.error("Exception", exception);
        return new ApiException(statusException, message, exception);
    }

    public ResponseEntity<ErrorApiResponse>errorApiResponseResponseEntity(){
        return ResponseEntity
                .status(statusException)
                .body(bodyException);
    }

}
