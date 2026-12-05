package com.example.buildsite.web;

import com.example.buildsite.model.Category;
import com.example.buildsite.repo.CategoryRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
public class CategoryAdminController {
    private final CategoryRepository categories;
    public CategoryAdminController(CategoryRepository categories) { this.categories = categories; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categoryList", categories.findAllByOrderByNameAsc());
        return "admin/categories";
    }

    @PostMapping
    public String create(@RequestParam String name,
                         @RequestParam(required = false) String description,
                         RedirectAttributes ra) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) {
            ra.addFlashAttribute("error", "Please enter a category name.");
        } else if (categories.findAllByOrderByNameAsc().stream().anyMatch(c -> c.getName().equalsIgnoreCase(clean))) {
            ra.addFlashAttribute("error", "This category already exists.");
        } else {
            Category category = new Category();
            category.setName(clean);
            category.setDescription(description);
            categories.save(category);
            ra.addFlashAttribute("msg", "Category added successfully.");
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @RequestParam String name,
                         @RequestParam(required = false) String description, RedirectAttributes ra) {
        Category category = categories.findById(id).orElseThrow();
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) {
            ra.addFlashAttribute("error", "Category name is required.");
        } else {
            category.setName(clean);
            category.setDescription(description);
            categories.save(category);
            ra.addFlashAttribute("msg", "Category updated. Existing products keep their saved category label.");
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        categories.deleteById(id);
        ra.addFlashAttribute("msg", "Category deleted. Products assigned to it remain available.");
        return "redirect:/admin/categories";
    }
}
