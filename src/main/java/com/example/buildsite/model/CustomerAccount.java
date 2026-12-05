package com.example.buildsite.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Entity @Getter @Setter @Table(name="customer_accounts")
public class CustomerAccount {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 @Column(nullable=false,unique=true) private String email;
 private String phone;
 // Retained for compatibility with existing records; Supabase Auth owns customer credentials.
 @Column(nullable=false) private String password;
 @Column(name="supabase_user_id",unique=true,length=36) private String supabaseUserId;
 private boolean active=true;
}