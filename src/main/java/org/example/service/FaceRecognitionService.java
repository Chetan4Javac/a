package org.example.service;

import org.example.entity.Face;
import org.example.entity.FaceDescriptor;
import org.example.entity.Photo;
import org.example.repository.FaceRepository;
import org.example.repository.FaceDescriptorRepository;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class FaceRecognitionService {
    
    @Autowired
    private FaceRepository faceRepository;
    
    @Autowired
    private FaceDescriptorRepository faceDescriptorRepository;
    
    private CascadeClassifier faceDetector;
    
    public FaceRecognitionService() {
        nu.pattern.OpenCV.loadLocally();
        // Load the face detection classifier
        String classifierPath = getClass().getClassLoader().getResource("haarcascade_frontalface_alt.xml").getPath();
        faceDetector = new CascadeClassifier(classifierPath);
    }
    
    public String registerFace(String name, MultipartFile imageFile) throws IOException {
        // Save uploaded image
        String uploadDir = "uploads/";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        String fileName = name + "_" + System.currentTimeMillis() + ".jpg";
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(imageFile.getInputStream(), filePath);
        
        // Detect and encode face
        Mat image = Imgcodecs.imread(filePath.toString());
        MatOfRect faceDetections = new MatOfRect();
        faceDetector.detectMultiScale(image, faceDetections);
        
        if (faceDetections.toArray().length == 0) {
            return "No face detected in the image";
        }
        
        // Simple encoding (in real app, use face recognition library)
        byte[] encoding = generateSimpleEncoding(image, faceDetections.toArray()[0]);
        
        Face face = new Face(name, encoding, filePath.toString());
        faceRepository.save(face);
        
        return "Face registered successfully";
    }
    
    public String recognizeFace(MultipartFile imageFile) throws IOException {
        // Save temp image
        Path tempPath = Files.createTempFile("temp", ".jpg");
        Files.copy(imageFile.getInputStream(), tempPath);
        
        // Detect face
        Mat image = Imgcodecs.imread(tempPath.toString());
        MatOfRect faceDetections = new MatOfRect();
        faceDetector.detectMultiScale(image, faceDetections);
        
        if (faceDetections.toArray().length == 0) {
            return "No face detected";
        }
        
        // Generate encoding for detected face
        byte[] queryEncoding = generateSimpleEncoding(image, faceDetections.toArray()[0]);
        
        // Compare with stored faces
        List<Face> storedFaces = faceRepository.findAll();
        String bestMatch = "Unknown";
        double bestSimilarity = 0.0;
        
        for (Face face : storedFaces) {
            double similarity = calculateSimilarity(queryEncoding, face.getEncoding());
            if (similarity > bestSimilarity && similarity > 0.7) { // threshold
                bestSimilarity = similarity;
                bestMatch = face.getName();
            }
        }
        
        Files.delete(tempPath);
        return bestMatch;
    }
    
    public List<Photo> findMatchingPhotos(MultipartFile imageFile) throws IOException {
        Path tempPath = Files.createTempFile("temp", ".jpg");
        Files.copy(imageFile.getInputStream(), tempPath);
        
        Mat image = Imgcodecs.imread(tempPath.toString());
        MatOfRect faceDetections = new MatOfRect();
        faceDetector.detectMultiScale(image, faceDetections);
        
        List<Photo> matchingPhotos = new ArrayList<>();
        
        if (faceDetections.toArray().length > 0) {
            byte[] queryEncoding = generateSimpleEncoding(image, faceDetections.toArray()[0]);
            
            List<FaceDescriptor> allDescriptors = faceDescriptorRepository.findAll();
            for (FaceDescriptor descriptor : allDescriptors) {
                double similarity = calculateSimilarity(queryEncoding, descriptor.getDescriptor());
                if (similarity > 0.7 && !matchingPhotos.contains(descriptor.getPhoto())) {
                    matchingPhotos.add(descriptor.getPhoto());
                }
            }
        }
        
        Files.delete(tempPath);
        return matchingPhotos;
    }
    
    private byte[] generateSimpleEncoding(Mat image, Rect faceRect) {
        // Extract face region
        Mat face = new Mat(image, faceRect);
        
        // Resize to standard size
        Mat resized = new Mat();
        Imgproc.resize(face, resized, new Size(100, 100));
        
        // Convert to grayscale
        Mat gray = new Mat();
        Imgproc.cvtColor(resized, gray, Imgproc.COLOR_BGR2GRAY);
        
        // Simple histogram as encoding
        byte[] encoding = new byte[(int) gray.total()];
        gray.get(0, 0, encoding);
        
        return encoding;
    }
    
    private double calculateSimilarity(byte[] encoding1, byte[] encoding2) {
        if (encoding1.length != encoding2.length) return 0.0;
        
        double sum = 0.0;
        for (int i = 0; i < encoding1.length; i++) {
            sum += Math.abs(encoding1[i] - encoding2[i]);
        }
        
        return 1.0 - (sum / (encoding1.length * 255.0));
    }
}