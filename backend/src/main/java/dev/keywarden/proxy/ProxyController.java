package dev.keywarden.proxy;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProxyController {

    private final ProxyService proxyService;

    public ProxyController(ProxyService proxyService){
        this.proxyService = proxyService;
    }

    @PostMapping(value = "/proxy")
    public ProxyResponse proxyRequest(@RequestBody ProxyRequest body) {
        return this.proxyService.proxyRequest(body);
    }
}