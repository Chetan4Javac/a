package org.example.service;

import org.example.entity.*;
import org.example.repository.*;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class PhotoUploadService {
    
    @Autowired
    private VisitSessionRepository visitSessionRepository;
    
    @Autowired
    private FamilyRepository familyRepository;
    
    @Autowired
    private PhotoRepository photoRepository;
    
    @Autowired
    private FaceDescriptorRepository faceDescriptorRepository;
    
    private CascadeClassifier faceDetector;
    
    public PhotoUploadService() {
        nu.pattern.OpenCV.loadLocally();
        String classifierPath = getClass().getClassLoader().getResource("haarcascade_frontalface_alt.xml").getPath();
        faceDetector = new CascadeClassifier(classifierPath);
    }
    
    public VisitSession createVisitSession(String sessionName) {
        VisitSession session = new VisitSession(sessionName);
        return visitSessionRepository.save(session);
    }
    
    public Family addFamily(Long sessionId, String familyName) {
        VisitSession session = visitSessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));
        
        Family family = new Family(familyName, session);
        return familyRepository.save(family);
    }
    
    public String uploadSessionPhotos(String sessionName, MultipartFile[] photos) throws IOException {
        VisitSession session = new VisitSession(sessionName);
        session = visitSessionRepository.save(session);
        
        Family defaultFamily = new Family("Session Photos", session);
        defaultFamily = familyRepository.save(defaultFamily);
        
        String uploadDir = "uploads/sessions/" + session.getId() + "/";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        int processedPhotos = 0;
        int totalFaces = 0;
        
        for (MultipartFile photoFile : photos) {
            String fileName = System.currentTimeMillis() + "_" + photoFile.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(photoFile.getInputStream(), filePath);
            
            Photo photo = new Photo(fileName, filePath.toString(), defaultFamily);
            photo = photoRepository.save(photo);
            
            List<FaceDescriptor> descriptors = extractFaceDescriptors(filePath.toString(), photo);
            faceDescriptorRepository.saveAll(descriptors);
            
            processedPhotos++;
            totalFaces += descriptors.size();
        }
        
        return String.format("Processed %d photos with %d faces detected for session '%s'", processedPhotos, totalFaces, sessionName);
    }
    
    private List<FaceDescriptor> extractFaceDescriptors(String imagePath, Photo photo) {
        List<FaceDescriptor> descriptors = new ArrayList<>();
        
        Mat image = Imgcodecs.imread(imagePath);
        MatOfRect faceDetections = new MatOfRect();
        faceDetector.detectMultiScale(image, faceDetections);
        
        for (Rect faceRect : faceDetections.toArray()) {
            byte[] descriptor = generateFaceDescriptor(image, faceRect);
            FaceDescriptor faceDescriptor = new FaceDescriptor(
                descriptor, faceRect.x, faceRect.y, faceRect.width, faceRect.height, photo);
            descriptors.add(faceDescriptor);
        }
        
        return descriptors;
    }
    
    private byte[] generateFaceDescriptor(Mat image, Rect faceRect) {
        Mat face = new Mat(image, faceRect);
        Mat resized = new Mat();
        Imgproc.resize(face, resized, new Size(100, 100));
        
        Mat gray = new Mat();
        Imgproc.cvtColor(resized, gray, Imgproc.COLOR_BGR2GRAY);
        
        byte[] descriptor = new byte[(int) gray.total()];
        gray.get(0, 0, descriptor);
        
        return descriptor;
    }
}