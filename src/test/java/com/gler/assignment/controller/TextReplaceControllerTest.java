package com.gler.assignment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gler.assignment.exception.BadRequestException;
import com.gler.assignment.service.TextReplaceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TextReplaceController.class)
class TextReplaceControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TextReplaceService textReplaceService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void replaceText_WithValidText_ShouldReturnReplacedText() throws Exception {
        
        String inputText = "elephant";
        String expectedOutput = "*lephan$";
        
        when(textReplaceService.replaceText(inputText)).thenReturn(expectedOutput);
        
        
        mockMvc.perform(get("/api/v1/replace")
                .param("text", inputText)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedOutput));
    }
    
    @Test
    void replaceText_WithLengthExactly2_ShouldReturnEmptyResponse() throws Exception {
        
        String inputText = "ab";
        
        when(textReplaceService.replaceText(inputText)).thenReturn("");
        
        
        mockMvc.perform(get("/api/v1/replace")
                .param("text", inputText)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }
    
    @Test
    void replaceText_WithInvalidLength_ShouldReturnBadRequest() throws Exception {
        
        String inputText = "a";
        
        when(textReplaceService.replaceText(inputText))
                .thenThrow(new BadRequestException("Text length must be at least 2 characters"));
        
        
        mockMvc.perform(get("/api/v1/replace")
                .param("text", inputText)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Text length must be at least 2 characters"));
    }
    
    @Test
    void replaceText_WithNullText_ShouldReturnBadRequest() throws Exception {
        
        when(textReplaceService.replaceText(null))
                .thenThrow(new BadRequestException("Text parameter is required"));
        
        
        mockMvc.perform(get("/api/v1/replace")
                .param("text", "")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Text parameter is required"));
    }
    
    @Test
    void replaceText_WithSpecialCharacters_ShouldHandleCorrectly() throws Exception {
        
        String inputText = "abc#20xyz";
        String expectedOutput = "*bc#20xy$";
        
        when(textReplaceService.replaceText(inputText)).thenReturn(expectedOutput);
        
        
        mockMvc.perform(get("/api/v1/replace")
                .param("text", inputText)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedOutput));
    }
}
