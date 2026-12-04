package com.example.buildsite.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Single row (id=1) holding all editable text of Home / About / Contact pages. */
@Entity
@Getter @Setter
public class SiteSetting {
    @Id
    private Long id = 1L;
    private String companyName = "Your Company";
    private String tagline;
    private String heroTitle;
    @Column(length = 4000) private String heroImages = "https://images.unsplash.com/photo-1504307651254-35680f356dfd?auto=format&fit=crop&w=1600&q=80;https://images.unsplash.com/photo-1523217582562-09d0def993a6?auto=format&fit=crop&w=1600&q=80;https://images.unsplash.com/photo-1489515217757-5fd1be406fef?auto=format&fit=crop&w=1600&q=80";
    @Column(length = 4000) private String heroText;
    private String aboutTitle;
    @Column(length = 4000) private String aboutText;
    @Column(length = 4000) private String mission;
    @Column(length = 4000) private String vision;
    private String phone;
    private String email;
    /** International WhatsApp number, digits only, e.g. 919876543210. */
    private String whatsappNumber;
    private String enquiryEmail;
    private String address;
    private String workingHours;
}
