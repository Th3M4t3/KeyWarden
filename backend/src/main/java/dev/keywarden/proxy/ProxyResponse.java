package dev.keywarden.proxy;

public record ProxyResponse(int status, String contentType, String body, long durationMs){
}
