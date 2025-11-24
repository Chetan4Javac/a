package org.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "photos")
public class Photo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String fileName;
    private String filePath;
    
    @ManyToOne
    @JoinColumn(name = "family_id")
    private Family family;
    
    @OneToMany(mappedBy = "photo", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<FaceDescriptor> faceDescriptors;
    
    public Photo() {}
    
    public Photo(String fileName, String filePath, Family family) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.family = family;
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public Family getFamily() { return family; }
    public void setFamily(Family family) { this.family = family; }
    
    public List<FaceDescriptor> getFaceDescriptors() { return faceDescriptors; }
    public void setFaceDescriptors(List<FaceDescriptor> faceDescriptors) { this.faceDescriptors = faceDescriptors; }
}