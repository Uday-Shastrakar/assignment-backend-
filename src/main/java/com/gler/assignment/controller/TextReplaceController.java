package com.gler.assignment.controller;

import com.gler.assignment.service.TextReplaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Text Replacement API", description = "API for text manipulation operations")
public class TextReplaceController {
    
    private static final Logger logger = LoggerFactory.getLogger(TextReplaceController.class);
    
    private final TextReplaceService textReplaceService;
    
    @Autowired
    public TextReplaceController(TextReplaceService textReplaceService) {
        this.textReplaceService = textReplaceService;
    }
    
    @GetMapping("/replace")
    @Operation(summary = "Replace text characters", description = "Replaces first character with '*' and last character with '$' for text length > 2")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Text processed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid text length (must be at least 2 characters)"),
        @ApiResponse(responseCode = "200", description = "Empty response for text length exactly 2")
    })
    public ResponseEntity<?> replaceText(
            @Parameter(description = "Text to be processed", required = true)
            @RequestParam String text) {
        
        logger.info("Received text replacement request for text: {}", text);
        
        try {
            String result = textReplaceService.replaceText(text);
            
            if (result.isEmpty()) {
                logger.info("Text length is exactly 2, returning empty response");
                return ResponseEntity.ok().build();
            }
            
            logger.info("Text replacement successful: {} -> {}", text, result);
            return ResponseEntity.ok(result);
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid text parameter: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
