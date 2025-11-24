package org.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "families")
public class Family {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String familyName;
    
    @ManyToOne
    @JoinColumn(name = "visit_session_id")
    private VisitSession visitSession;
    
    @OneToMany(mappedBy = "family", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Photo> photos;
    
    public Family() {}
    
    public Family(String familyName, VisitSession visitSession) {
        this.familyName = familyName;
        this.visitSession = visitSession;
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }
    
    public VisitSession getVisitSession() { return visitSession; }
    public void setVisitSession(VisitSession visitSession) { this.visitSession = visitSession; }
    
    public List<Photo> getPhotos() { return photos; }
    public void setPhotos(List<Photo> photos) { this.photos = photos; }
}