package com.performance.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.performance.service.PerformanceService;

@RestController
@RequestMapping("/api/performance")
public class PerformanceController {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceController.class);

    private final PerformanceService performanceService;

    public PerformanceController(PerformanceService performanceService) {
        this.performanceService = performanceService;
    }

    /**
     * Endpoint for testing performance with traditional threads (ThreadPoolExecutor)
     * @return Response with execution result
     */
    @GetMapping("/traditional")
    public ResponseEntity<String> traditionalThreads() {
        logger.info("Received request for traditional threads performance test");
        
        try {
            String result = performanceService.processWithTraditionalThreads();
            logger.info("Traditional threads execution completed: {}", result);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error in traditional threads execution: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Endpoint for testing performance with virtual threads (Thread.ofVirtual())
     * @return Response with execution result
     */
    @GetMapping("/virtual")
    public ResponseEntity<String> virtualThreads() {
        logger.info("Received request for virtual threads performance test");
        
        try {
            String result = performanceService.processWithVirtualThreads();
            logger.info("Virtual threads execution completed: {}", result);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error in virtual threads execution: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Error: " + e.getMessage());
        }
    }
}
