package com.example.buildsite.web;

import com.example.buildsite.config.FileStorage;
import com.example.buildsite.model.*;
import com.example.buildsite.repo.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final SiteSettingRepository settings;
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final SubProductRepository subs;
    private final ContactMessageRepository messages;
    private final AdminUserRepository admins;
    private final PasswordEncoder encoder;
    private final FileStorage storage;

    public AdminController(SiteSettingRepository settings, ProductRepository products, CategoryRepository categories, SubProductRepository subs,
                           ContactMessageRepository messages, AdminUserRepository admins,
                           PasswordEncoder encoder, FileStorage storage) {
        this.settings = settings; this.products = products; this.categories = categories; this.subs = subs;
        this.messages = messages; this.admins = admins; this.encoder = encoder; this.storage = storage;
    }

    @GetMapping("/login")
    public String login() { return "admin/login"; }

    @GetMapping
    public String dashboard(Model m) {
        m.addAttribute("productCount", products.count());
        m.addAttribute("subCount", subs.count());
        m.addAttribute("messageCount", messages.count());
        m.addAttribute("categoryCount", categories.count());
        return "admin/dashboard";
    }

    // ---------- Site content (Home / About / Contact details) ----------
    @GetMapping("/settings")
    public String settingsForm(Model m) {
        m.addAttribute("form", settings.findById(1L).orElseGet(SiteSetting::new));
        return "admin/settings";
    }

    @PostMapping("/settings")
    public String saveSettings(@ModelAttribute("form") SiteSetting form,
                              @RequestParam(value = "heroFiles", required = false) MultipartFile[] heroFiles,
                              RedirectAttributes ra) {
        try {
            String mergedImages = mergeHeroImages(form.getHeroImages(), heroFiles);
            form.setHeroImages(mergedImages);
            form.setId(1L);
            settings.save(form);
            ra.addFlashAttribute("msg", "Site content saved");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/settings";
    }

    private String mergeHeroImages(String existingImages, MultipartFile[] heroFiles) throws Exception {
        StringBuilder images = new StringBuilder();

        if (existingImages != null && !existingImages.isBlank()) {
            String[] existing = existingImages.split("[;\\r\\n]+");
            for (String item : existing) {
                String value = item.trim();
                if (!value.isEmpty()) {
                    if (images.length() > 0) images.append(';');
                    images.append(value);
                }
            }
        }

        if (heroFiles != null) {
            for (MultipartFile file : heroFiles) {
                if (file != null && !file.isEmpty()) {
                    String path = storage.save(file);
                    if (path != null) {
                        if (images.length() > 0 && images.charAt(images.length() - 1) != ';') {
                            images.append(';');
                        }
                        images.append(path);
                    }
                }
            }
        }

        return images.length() > 0 ? images.toString() : "";
    }

    // ---------- Products ----------
    @GetMapping("/products")
    public String productList(Model m) {
        m.addAttribute("products", products.findAll());
        products.findAll().forEach(this::attachCategoryName);
        return "admin/products";
    }

    @PostMapping("/products")
    public String addProduct(@RequestParam String name, @RequestParam String description,
                             @RequestParam(required = false) Long categoryId, @RequestParam(required = false) MultipartFile image, RedirectAttributes ra) {
        try {
            Product p = new Product();
            p.setName(name); p.setDescription(description); p.setCategoryId(categoryId); p.setImagePath(storage.save(image));
            products.save(p);
            ra.addFlashAttribute("msg", "Product added. You can now add sub-products below.");
            return "redirect:/admin/products/" + p.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/products";
        }
    }

    @GetMapping("/products/{id}")
    public String productEdit(@PathVariable Long id, Model m) {
        Product product = products.findById(id).orElseThrow();
        attachCategoryName(product);
        m.addAttribute("product", product);
        return "admin/product-edit";
    }

    @PostMapping("/products/{id}/edit")
    public String updateProduct(@PathVariable Long id, @RequestParam String name, @RequestParam String description,
                                @RequestParam(required = false) Long categoryId, @RequestParam(required = false) MultipartFile image, RedirectAttributes ra) {
        try {
            Product p = products.findById(id).orElseThrow();
            p.setName(name); p.setDescription(description); p.setCategoryId(categoryId);
            String path = storage.save(image);
            if (path != null) p.setImagePath(path);
            products.save(p);
            ra.addFlashAttribute("msg", "Product updated");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products/" + id;
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id) {
        products.deleteById(id);
        return "redirect:/admin/products";
    }

    private void attachCategoryName(Product product) {
        if (product.getCategoryId() != null) product.setCategoryName(categories.findById(product.getCategoryId()).map(Category::getName).orElse(null));
    }

    // ---------- Sub products ----------
    @PostMapping("/products/{id}/subs")
    public String addSub(@PathVariable Long id, @RequestParam String name, @RequestParam String description,
                         @RequestParam(required = false) MultipartFile image, RedirectAttributes ra) {
        try {
            SubProduct s = new SubProduct();
            s.setProduct(products.findById(id).orElseThrow());
            s.setName(name); s.setDescription(description); s.setImagePath(storage.save(image));
            subs.save(s);
            ra.addFlashAttribute("msg", "Sub-product added");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products/" + id;
    }

    @GetMapping("/subs/{id}/edit")
    public String subProductEdit(@PathVariable Long id, Model m) {
        SubProduct subProduct = subs.findById(id).orElseThrow();
        m.addAttribute("subProduct", subProduct);
        m.addAttribute("product", subProduct.getProduct());
        return "admin/subproduct-edit";
    }

    @PostMapping("/subs/{id}/edit")
    public String updateSub(@PathVariable Long id, @RequestParam String name,
                            @RequestParam String description,
                            @RequestParam(required = false) MultipartFile image,
                            RedirectAttributes ra) {
        Long productId = null;
        try {
            SubProduct s = subs.findById(id).orElseThrow();
            productId = s.getProduct().getId();
            s.setName(name);
            s.setDescription(description);
            String path = storage.save(image);
            if (path != null) s.setImagePath(path);
            subs.save(s);
            ra.addFlashAttribute("msg", "Sub-product updated successfully");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return productId == null ? "redirect:/admin/products" : "redirect:/admin/products/" + productId;
    }

    @PostMapping("/subs/{id}/delete")
    public String deleteSub(@PathVariable Long id) {
        Long productId = subs.findById(id).map(s -> s.getProduct().getId()).orElse(null);
        subs.deleteById(id);
        return productId == null ? "redirect:/admin/products" : "redirect:/admin/products/" + productId;
    }

    // ---------- Messages from the Contact form ----------
    @GetMapping("/messages")
    public String messageList(Model m) {
        m.addAttribute("messages", messages.findAllByOrderByCreatedAtDesc());
        return "admin/messages";
    }

    @PostMapping("/messages/{id}/delete")
    public String deleteMessage(@PathVariable Long id) {
        messages.deleteById(id);
        return "redirect:/admin/messages";
    }

    // ---------- Change password ----------
    @GetMapping("/password")
    public String passwordForm() { return "admin/password"; }

    @PostMapping("/password")
    public String changePassword(Principal principal, @RequestParam String current,
                                 @RequestParam String newPassword, RedirectAttributes ra) {
        AdminUser a = admins.findByUsername(principal.getName()).orElseThrow();
        if (!encoder.matches(current, a.getPassword())) {
            ra.addFlashAttribute("error", "Current password is wrong");
        } else if (newPassword.length() < 6) {
            ra.addFlashAttribute("error", "New password must be at least 6 characters");
        } else {
            a.setPassword(encoder.encode(newPassword));
            admins.save(a);
            ra.addFlashAttribute("msg", "Password changed");
        }
        return "redirect:/admin/password";
    }
}
