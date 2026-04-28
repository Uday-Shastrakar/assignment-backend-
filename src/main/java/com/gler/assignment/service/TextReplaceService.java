package com.gler.assignment.service;

import com.gler.assignment.exception.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TextReplaceService {
    
    private static final Logger logger = LoggerFactory.getLogger(TextReplaceService.class);
    
    public String replaceText(String text) {
        logger.debug("Processing text replacement request for text length: {}", text != null ? text.length() : 0);
        
        if (text == null) {
            logger.error("Text parameter is null");
            throw new BadRequestException("Text parameter is required");
        }
        
        int length = text.length();
        
        if (length < 2) {
            logger.error("Text length {} is less than 2", length);
            throw new BadRequestException("Text length must be at least 2 characters");
        }
        
        if (length == 2) {
            logger.debug("Text length is exactly 2, returning empty response");
            return "";
        }
        
        char[] chars = text.toCharArray();
        chars[0] = '*';
        chars[chars.length - 1] = '$';
        
        String result = new String(chars);
        logger.debug("Text replacement successful: {} -> {}", text, result);
        
        return result;
    }
}
