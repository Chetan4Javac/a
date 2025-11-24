package org.example.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "faces")
public class Face {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @Lob
    private byte[] encoding;
    
    private String imagePath;
    
    public Face() {}
    
    public Face(String name, byte[] encoding, String imagePath) {
        this.name = name;
        this.encoding = encoding;
        this.imagePath = imagePath;
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public byte[] getEncoding() { return encoding; }
    public void setEncoding(byte[] encoding) { this.encoding = encoding; }
    
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}