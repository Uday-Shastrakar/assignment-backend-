package com.gler.assignment.service;

import com.gler.assignment.exception.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TextReplaceServiceTest {
    
    private TextReplaceService textReplaceService;
    
    @BeforeEach
    void setUp() {
        textReplaceService = new TextReplaceService();
    }
    
    @Test
    void replaceText_WithNullText_ShouldThrowBadRequestException() {
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            textReplaceService.replaceText(null);
        });
        
        assertEquals("Text parameter is required", exception.getMessage());
    }
    
    @Test
    void replaceText_WithLengthLessThan2_ShouldThrowBadRequestException() {
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            textReplaceService.replaceText("a");
        });
        
        assertEquals("Text length must be at least 2 characters", exception.getMessage());
    }
    
    @Test
    void replaceText_WithEmptyString_ShouldThrowBadRequestException() {
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            textReplaceService.replaceText("");
        });
        
        assertEquals("Text length must be at least 2 characters", exception.getMessage());
    }
    
    @Test
    void replaceText_WithLengthExactly2_ShouldReturnEmptyString() {
        String result = textReplaceService.replaceText("ab");
        assertEquals("", result);
    }
    
    @Test
    void replaceText_WithLengthGreaterThan2_ShouldReplaceFirstAndLastChar() {
        assertEquals("*b$", textReplaceService.replaceText("abc"));
        
        assertEquals("*lephan$", textReplaceService.replaceText("elephant"));
        
        assertEquals("*234$", textReplaceService.replaceText("12345"));
        
        assertEquals("*bc#20xy$", textReplaceService.replaceText("abc#20xyz"));
        
        assertEquals("*y Test Projec$", textReplaceService.replaceText("My Test Project"));
        
        assertEquals("*estingCodeAssignmentProjec$", textReplaceService.replaceText("TestingCodeAssignmentProject"));
    }
    
    @Test
    void replaceText_WithSpecialCharacters_ShouldHandleCorrectly() {
        assertEquals("*@#$%^&*()$", textReplaceService.replaceText("!@#$%^&*()"));
    }
    
    @Test
    void replaceText_WithUnicodeCharacters_ShouldHandleCorrectly() {
        assertEquals("*éà$", textReplaceService.replaceText("céà"));
    }
    
    @Test
    void replaceText_WithSpaces_ShouldHandleCorrectly() {
        assertEquals("* $", textReplaceService.replaceText("  "));
        assertEquals("* a $", textReplaceService.replaceText("  a  "));
    }
}
