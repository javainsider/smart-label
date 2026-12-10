// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.preview;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import net.javainsider.smartlabel.core.validation.LabelValidationException;

/** CORS for the Studio dev server, and readable JSON errors. */
@Configuration
@RestControllerAdvice
public class WebConfig implements WebMvcConfigurer {

    @Value("${smartlabel.studio-origin:http://localhost:5173}")
    private String studioOrigin;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins(studioOrigin).allowedMethods("GET", "POST");
    }

    @ExceptionHandler(LabelValidationException.class)
    public ResponseEntity<Map<String, Object>> invalid(LabelValidationException e) {
        return ResponseEntity.badRequest().body(Map.of("problems", e.problems()));
    }

    @ExceptionHandler({IllegalArgumentException.class, UnsupportedOperationException.class})
    public ResponseEntity<Map<String, Object>> unsupported(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(Map.of("error", e.getMessage()));
    }
}
