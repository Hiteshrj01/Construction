package com.example.buildsite.model;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.time.LocalDateTime;
@Entity @Getter @Setter
public class ProjectUpdate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String projectName;
 private String location;
 @Column(nullable=false) private String title;
 @Column(length=5000) private String description;
 @Column(length=5000) private String imagePaths;
 private LocalDateTime createdAt;
 @PrePersist public void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
}