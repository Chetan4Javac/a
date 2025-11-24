package org.example.controller;

import org.example.entity.Family;
import org.example.entity.VisitSession;
import org.example.service.PhotoUploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/photos")
public class PhotoController {
    
    private static final Logger logger = LoggerFactory.getLogger(PhotoController.class);
    
    @Autowired
    private PhotoUploadService photoUploadService;
    
    @PostMapping("/session")
    public ResponseEntity<VisitSession> createSession(@RequestParam("sessionName") String sessionName) {
        logger.info("Creating visit session: {}", sessionName);
        VisitSession session = photoUploadService.createVisitSession(sessionName);
        logger.info("Created visit session with ID: {}", session.getId());
        return ResponseEntity.ok(session);
    }
    
    @PostMapping("/family/{sessionId}")
    public ResponseEntity<Family> addFamily(
            @PathVariable Long sessionId,
            @RequestParam("familyName") String familyName) {
        logger.info("Adding family '{}' to session ID: {}", familyName, sessionId);
        try {
            Family family = photoUploadService.addFamily(sessionId, familyName);
            logger.info("Created family with ID: {}", family.getId());
            return ResponseEntity.ok(family);
        } catch (RuntimeException e) {
            logger.error("Error adding family to session {}: {}", sessionId, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/session-upload")
    public ResponseEntity<String> uploadSessionPhotos(
            @RequestParam("sessionName") String sessionName,
            @RequestParam("photos") MultipartFile[] photos) {
        logger.info("Uploading {} photos to session: {}", photos.length, sessionName);
        try {
            String result = photoUploadService.uploadSessionPhotos(sessionName, photos);
            logger.info("Session photo upload result: {}", result);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            logger.error("IO error uploading photos to session {}: {}", sessionName, e.getMessage());
            return ResponseEntity.badRequest().body("Error uploading photos: " + e.getMessage());
        } catch (RuntimeException e) {
            logger.error("Runtime error uploading photos to session {}: {}", sessionName, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}