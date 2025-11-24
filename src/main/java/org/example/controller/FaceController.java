package org.example.controller;

import org.example.entity.Photo;
import org.example.service.FaceRecognitionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/face")
public class FaceController {
    
    private static final Logger logger = LoggerFactory.getLogger(FaceController.class);
    
    @Autowired
    private FaceRecognitionService faceRecognitionService;
    
    @PostMapping("/register")
    public ResponseEntity<String> registerFace(
            @RequestParam("name") String name,
            @RequestParam("image") MultipartFile image) {
        logger.info("Registering face for name: {}, image size: {} bytes", name, image.getSize());
        try {
            String result = faceRecognitionService.registerFace(name, image);
            logger.info("Face registration result: {}", result);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            logger.error("Error registering face for {}: {}", name, e.getMessage());
            return ResponseEntity.badRequest().body("Error processing image: " + e.getMessage());
        }
    }
    
    @PostMapping("/recognize")
    public ResponseEntity<String> recognizeFace(@RequestParam("image") MultipartFile image) {
        logger.info("Recognizing face from image, size: {} bytes", image.getSize());
        try {
            String result = faceRecognitionService.recognizeFace(image);
            logger.info("Face recognition result: {}", result);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            logger.error("Error recognizing face: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Error processing image: " + e.getMessage());
        }
    }
    
    @PostMapping("/find-photos")
    public ResponseEntity<List<Photo>> findMatchingPhotos(@RequestParam("image") MultipartFile image) {
        logger.info("Finding matching photos for image, size: {} bytes", image.getSize());
        try {
            List<Photo> matchingPhotos = faceRecognitionService.findMatchingPhotos(image);
            logger.info("Found {} matching photos", matchingPhotos.size());
            return ResponseEntity.ok(matchingPhotos);
        } catch (IOException e) {
            logger.error("Error finding matching photos: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
}