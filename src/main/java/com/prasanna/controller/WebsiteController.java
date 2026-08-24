package com.prasanna.controller;

import com.prasanna.model.GeneratedWebsite;
import com.prasanna.service.WebsiteService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/website")
public class WebsiteController {

    private final WebsiteService websiteService;

    public WebsiteController(
            WebsiteService websiteService) {

        this.websiteService =
                websiteService;
    }

    @PostMapping("/generate")
    public ResponseEntity<GeneratedWebsite> generate(
            @RequestBody String prompt) {

        if (prompt == null ||
                prompt.trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .build();
        }

        GeneratedWebsite website =
                websiteService.generateWebsite(
                        prompt
                );

        return ResponseEntity.ok(website);
    }

    @PostMapping("/download")
    public ResponseEntity<byte[]> download(
            @RequestBody GeneratedWebsite website)
            throws Exception {

        byte[] zip =
                websiteService.createZip(
                        website
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=generated-website.zip"
                )
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM
                )
                .body(zip);
    }
}