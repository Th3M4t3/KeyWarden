package dev.keywarden.exception;

import java.net.http.HttpTimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception while processing a request", ex);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred. Please try again later.");
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ProblemDetail handleResourceAccessException(Exception ex) {
        if(ex.getCause() instanceof HttpTimeoutException){
            log.warn("Proxy call failed: the target service timed out", ex);
            return ProblemDetail.forStatusAndDetail(
                HttpStatus.GATEWAY_TIMEOUT, "The target service took too long to respond.");
        }

        log.warn("Proxy call failed: could not reach the target service", ex);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_GATEWAY, "The target service could not be reached.");
    }

    @ExceptionHandler(InvalidProxyRequestException.class)
    public ProblemDetail handleInvalidProxyRequestException(InvalidProxyRequestException ex) {
        log.warn("Invalid proxy request: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
    }

}