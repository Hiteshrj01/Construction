package com.example.buildsite.model;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.util.ArrayList; import java.util.List;
@Entity @Getter @Setter
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String name;
 @Column(length=4000) private String description;
 private String imagePath;
 private Long categoryId;
 @Transient private String categoryName;
 @OneToMany(mappedBy="product",cascade=CascadeType.ALL,orphanRemoval=true) @OrderBy("id")
 private List<SubProduct> subProducts=new ArrayList<>();
}