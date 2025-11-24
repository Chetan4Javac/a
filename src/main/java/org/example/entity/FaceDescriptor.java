package org.example.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "face_descriptors")
public class FaceDescriptor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Lob
    private byte[] descriptor;
    
    private int x, y, width, height; // Face bounding box
    
    @ManyToOne
    @JoinColumn(name = "photo_id")
    private Photo photo;
    
    public FaceDescriptor() {}
    
    public FaceDescriptor(byte[] descriptor, int x, int y, int width, int height, Photo photo) {
        this.descriptor = descriptor;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.photo = photo;
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public byte[] getDescriptor() { return descriptor; }
    public void setDescriptor(byte[] descriptor) { this.descriptor = descriptor; }
    
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }
    
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    
    public Photo getPhoto() { return photo; }
    public void setPhoto(Photo photo) { this.photo = photo; }
}