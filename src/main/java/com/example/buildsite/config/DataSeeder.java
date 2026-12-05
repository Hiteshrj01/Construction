package com.example.buildsite.config;

import com.example.buildsite.model.*;
import com.example.buildsite.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(AdminUserRepository admins, SiteSettingRepository settings,
                           ProductRepository products, PasswordEncoder enc) {
        return args -> {
            if (admins.count() == 0) {
                AdminUser a = new AdminUser();
                a.setUsername("admin");
                a.setPassword(enc.encode("admin123"));
                admins.save(a);
            }
            if (settings.count() == 0) {
                SiteSetting s = new SiteSetting();
                s.setCompanyName("Giga Construction");
                s.setTagline("Building better spaces. Building lasting trust.");
                s.setHeroTitle("We build spaces that move life forward.");
                s.setHeroImages("https://images.unsplash.com/photo-1504307651254-35680f356dfd?auto=format&fit=crop&w=1600&q=80;https://images.unsplash.com/photo-1523217582562-09d0def993a6?auto=format&fit=crop&w=1600&q=80;https://images.unsplash.com/photo-1489515217757-5fd1be406fef?auto=format&fit=crop&w=1600&q=80");
                s.setHeroText("From construction materials and structural work to interiors, furniture and finishing — dependable solutions for every stage of your project.");
                s.setAboutTitle("One partner for every part of your build.");
                s.setAboutText("Giga Construction brings construction materials, building services and finishing solutions together. Explore our range, view our work and connect with our team for your next project.");
                s.setMission("Our mission goes here.");
                s.setVision("Our vision goes here.");
                s.setPhone("+91 00000 00000");
                s.setEmail("info@example.com");
                s.setAddress("Your address, City, State");
                s.setWorkingHours("Mon - Sat: 9:00 AM - 6:00 PM");
                settings.save(s);
            }
            if (products.count() == 0) {
                Product p = new Product();
                p.setName("Residential Construction");
                p.setDescription("Homes built with quality material and careful planning.");
                SubProduct s1 = new SubProduct(); s1.setProduct(p); s1.setName("Villas"); s1.setDescription("Custom designed independent villas.");
                SubProduct s2 = new SubProduct(); s2.setProduct(p); s2.setName("Apartments"); s2.setDescription("Modern multi-storey apartment buildings.");
                p.getSubProducts().add(s1); p.getSubProducts().add(s2);
                products.save(p);
            }
        };
    }
}
