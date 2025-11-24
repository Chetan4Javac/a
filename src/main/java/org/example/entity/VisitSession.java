package org.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "visit_sessions")
public class VisitSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String sessionName;
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "visitSession", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Family> families;
    
    public VisitSession() {
        this.createdAt = LocalDateTime.now();
    }
    
    public VisitSession(String sessionName) {
        this.sessionName = sessionName;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getSessionName() { return sessionName; }
    public void setSessionName(String sessionName) { this.sessionName = sessionName; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public List<Family> getFamilies() { return families; }
    public void setFamilies(List<Family> families) { this.families = families; }
}