package com.example.demo;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/research")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class Controller {

    private final ReaserchService service;

    @PostMapping("/process")
    public Mono<ResponseEntity<String>> processContent(@RequestBody Request request) {

        return service.processContent(request)
                .map(ResponseEntity::ok);

    }
}