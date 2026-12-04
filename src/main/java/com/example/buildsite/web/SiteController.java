package com.example.buildsite.web;

import com.example.buildsite.model.ContactMessage;
import com.example.buildsite.repo.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SiteController {
    private final ProductRepository products;
    private final ContactMessageRepository messages;

    public SiteController(ProductRepository products, ContactMessageRepository messages) {
        this.products = products; this.messages = messages;
    }

    @GetMapping("/")
    public String home(Model m) {
        m.addAttribute("products", products.findAll());
        return "index";
    }

    @GetMapping("/about")
    public String about() { return "about"; }

    @GetMapping("/products")
    public String products(Model m) {
        m.addAttribute("products", products.findAll());
        return "products";
    }

    @GetMapping("/products/{id}")
    public String product(@PathVariable Long id, Model m) {
        m.addAttribute("product", products.findById(id).orElseThrow());
        return "product-detail";
    }

    @GetMapping("/contact")
    public String contact() { return "contact"; }

    @PostMapping("/contact")
    public String sendMessage(@RequestParam String name, @RequestParam String email,
                              @RequestParam(required = false) String phone,
                              @RequestParam String message, RedirectAttributes ra) {
        ContactMessage c = new ContactMessage();
        c.setName(name); c.setEmail(email); c.setPhone(phone); c.setMessage(message);
        messages.save(c);
        ra.addFlashAttribute("msg", "Thank you! We have received your message and will contact you soon.");
        return "redirect:/contact";
    }
}
