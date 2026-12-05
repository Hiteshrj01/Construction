package com.example.buildsite.config;

import com.example.buildsite.repo.CategoryRepository;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CategoryModelAdvice {
    private final CategoryRepository categories;
    public CategoryModelAdvice(CategoryRepository categories) { this.categories = categories; }

    @ModelAttribute("categories")
    public Object categories() { return categories.findAllByOrderByNameAsc(); }
}
