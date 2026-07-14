package com.example.urlshortener.controller;

import com.example.urlshortener.ShortenRequest;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.service.RateLimiter;
import com.example.urlshortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;


@RestController
@RequiredArgsConstructor
public class UrlController {
    private final UrlService urlService;
    private final RateLimiter rateLimiter;

    @PostMapping("/shorten")
    public UrlMapping shorten(@RequestBody ShortenRequest request) {
        return urlService.createShortUrl(request.url());
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode,
                                         HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();

        if (!rateLimiter.isAllowed(ip)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        String longUrl = urlService.getLongUrl(shortCode);
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(longUrl))
                .build();
    }
}
