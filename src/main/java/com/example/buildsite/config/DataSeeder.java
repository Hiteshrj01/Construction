package com.example.buildsite.config;

import com.example.buildsite.model.*;
import com.example.buildsite.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(AdminUserRepository admins, SiteSettingRepository settings,
                           CategoryRepository categories, ProductRepository products,
                           PasswordEncoder encoder) {
        return args -> {
            if (admins.count() == 0) {
                AdminUser admin = new AdminUser();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admins.save(admin);
            }

            if (settings.count() == 0) {
                SiteSetting site = new SiteSetting();
                site.setCompanyName("Giga Construction");
                site.setTagline("Building better spaces. Building lasting trust.");
                site.setHeroTitle("We build spaces that move life forward.");
                site.setHeroImages("https://images.unsplash.com/photo-1504307651254-35680f356dfd?auto=format&fit=crop&w=1800&q=85;https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1800&q=85;https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=1800&q=85");
                site.setHeroText("From construction materials and structural work to interiors, furniture and finishing — dependable solutions for every stage of your project.");
                site.setAboutTitle("One partner for every part of your build.");
                site.setAboutText("Giga Construction brings construction materials, building services and finishing solutions together. Explore our range, view our work and connect with our team for your next project.");
                site.setMission("To deliver dependable construction solutions through quality materials, skilled execution and clear communication.");
                site.setVision("To become a trusted name for complete construction and interior solutions.");
                site.setPhone("+91 00000 00000");
                site.setEmail("info@gigaconstruction.in");
                site.setEnquiryEmail("enquiry@gigaconstruction.in");
                site.setAddress("Add your business address in Website Settings");
                site.setWorkingHours("Monday – Saturday · 9:00 AM – 6:00 PM");
                settings.save(site);
            }

            // Starter catalogue is only created when the corresponding tables are empty.
            // Existing categories, products, customer accounts, projects, enquiries and updates
            // are not deleted or overwritten by this seeder.
            if (categories.count() == 0) {
                categories.saveAll(List.of(
                    category("Construction Materials", "Cement, bricks, steel, sand and other essential building materials.", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=900&q=80"),
                    category("Construction Services", "Residential, commercial and structural construction solutions.", "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?auto=format&fit=crop&w=900&q=80"),
                    category("Interior & Design", "Interior planning, space design and turnkey execution.", "https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?auto=format&fit=crop&w=900&q=80"),
                    category("Painting & Finishing", "Interior, exterior and decorative painting services.", "https://images.unsplash.com/photo-1562259949-e8e7689d7828?auto=format&fit=crop&w=900&q=80"),
                    category("Furniture Solutions", "Custom furniture, wardrobes and modular installations.", "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=900&q=80")
                ));
            }

            if (products.count() == 0) {
                Category materials = findCategory(categories, "Construction Materials");
                Category services = findCategory(categories, "Construction Services");
                Category interiors = findCategory(categories, "Interior & Design");
                Category painting = findCategory(categories, "Painting & Finishing");
                Category furniture = findCategory(categories, "Furniture Solutions");

                saveProduct(products, materials, "Cement & Concrete", "Cement and concrete solutions for foundations, slabs, masonry and structural work.", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=1000&q=80", "OPC & PPC Cement", "Ready Mix Concrete");
                saveProduct(products, materials, "Bricks & Blocks", "Building blocks and masonry materials for strong, consistent construction.", "https://images.unsplash.com/photo-1590496793929-36417d3117de?auto=format&fit=crop&w=1000&q=80", "Red Clay Bricks", "AAC Blocks");
                saveProduct(products, materials, "Steel & Reinforcement", "Reinforcement and structural steel options for construction projects.", "https://images.unsplash.com/photo-1504917595217-d4dc5ebe6122?auto=format&fit=crop&w=1000&q=80", "TMT Bars", "Structural Steel");
                saveProduct(products, services, "Residential Construction", "End-to-end construction for homes, villas and residential buildings.", "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1000&q=80", "House Construction", "Villa Construction");
                saveProduct(products, services, "Commercial Construction", "Construction services for offices, retail and commercial spaces.", "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=1000&q=80", "Office Construction", "Commercial Renovation");
                saveProduct(products, interiors, "Interior Design", "Interior planning and execution for homes, offices and commercial spaces.", "https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?auto=format&fit=crop&w=1000&q=80", "Living Room Design", "Modular Kitchen", "Bedroom Interiors");
                saveProduct(products, painting, "Painting Services", "Surface preparation, premium paint application and decorative finishes.", "https://images.unsplash.com/photo-1562259949-e8e7689d7828?auto=format&fit=crop&w=1000&q=80", "Interior Painting", "Exterior Painting", "Texture Finishes");
                saveProduct(products, furniture, "Custom Furniture", "Furniture solutions planned to suit your space, storage and style.", "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=1000&q=80", "Wardrobes", "Beds & Side Tables", "Modular Storage");
            }
        };
    }

    private static Category category(String name, String description, String image) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setImagePath(image);
        return category;
    }

    private static Category findCategory(CategoryRepository repository, String name) {
        return repository.findAllByOrderByNameAsc().stream()
            .filter(category -> name.equalsIgnoreCase(category.getName()))
            .findFirst().orElse(null);
    }

    private static void saveProduct(ProductRepository repository, Category category,
                                    String name, String description, String image, String... workItems) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setImagePath(image);
        if (category != null) product.setCategoryId(category.getId());
        for (String item : workItems) {
            SubProduct sub = new SubProduct();
            sub.setProduct(product);
            sub.setName(item);
            sub.setDescription(item + " — contact our team for specifications, options and an estimate.");
            product.getSubProducts().add(sub);
        }
        repository.save(product);
    }
}
