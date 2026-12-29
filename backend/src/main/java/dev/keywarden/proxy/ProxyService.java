package dev.keywarden.proxy;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import dev.keywarden.exception.InvalidProxyRequestException;


@Service
public class ProxyService{
    private final RestClient restClient;
    public ProxyService(){
        var factory = new JdkClientHttpRequestFactory(
        HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
            factory.setReadTimeout(Duration.ofSeconds(30));
            this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public ProxyResponse proxyRequest(ProxyRequest body){
        if(!"GET".equals(body.method())){
            throw new InvalidProxyRequestException("Incorrect method");
        }
        URI uri = parseTargetUrl(body.url());

        long start = System.nanoTime();
        ResponseEntity<String> response = restClient.get()
                                                    .uri(uri)
                                                    .retrieve()
                                                    .onStatus(HttpStatusCode::isError, (req, res) -> {})
                                                    .toEntity(String.class);
        long end = System.nanoTime();

        ProxyResponse resp = new ProxyResponse(response.getStatusCode().value(),
                                                response.getHeaders().getContentType() == null ? null : response.getHeaders().getContentType().toString(),
                                                response.getBody(),
                                                Duration.ofNanos(end - start).toMillis());
        
        return resp;
    }

    private URI parseTargetUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new InvalidProxyRequestException("The URL is required.");
        }
        try {
            URI uri = new URI(url);
            if ("https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && uri.getUserInfo() == null) {
                    return uri;
                }
            throw new InvalidProxyRequestException("Invalid URL format");
        } catch (URISyntaxException ex) {
            throw new InvalidProxyRequestException("The URL is not valid.");
        }
    }
}