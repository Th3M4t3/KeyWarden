package dev.keywarden.exception;

public class InvalidProxyRequestException extends RuntimeException {
    public InvalidProxyRequestException (String msg){
        super(msg);
    }
    
}
