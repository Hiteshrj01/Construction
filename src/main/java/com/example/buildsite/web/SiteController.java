package com.example.buildsite.web;
import com.example.buildsite.model.ContactMessage; import com.example.buildsite.model.Product; import com.example.buildsite.repo.*;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
@Controller
public class SiteController {
 private final ProductRepository products; private final CategoryRepository categories; private final ContactMessageRepository messages;
 public SiteController(ProductRepository products,CategoryRepository categories,ContactMessageRepository messages){this.products=products;this.categories=categories;this.messages=messages;}
 @GetMapping("/") public String home(Model m){m.addAttribute("products",products.findAll());return "index";}
 @GetMapping("/about") public String about(){return "about";}
 @GetMapping("/products") public String products(@RequestParam(required=false) Long category,Model m){
  List<Product> list=category==null?products.findAll():products.findAll().stream().filter(p->category.equals(p.getCategoryId())).toList();
  list.forEach(this::attachCategoryName);m.addAttribute("products",list);m.addAttribute("selectedCategory",category);
  if(category!=null)m.addAttribute("selectedCategoryName",categories.findById(category).map(c->c.getName()).orElse("Category"));
  return "products";
 }
 @GetMapping("/products/{id}") public String product(@PathVariable Long id,Model m){Product p=products.findById(id).orElseThrow();attachCategoryName(p);m.addAttribute("product",p);return "product-detail";}
 private void attachCategoryName(Product p){if(p.getCategoryId()!=null)p.setCategoryName(categories.findById(p.getCategoryId()).map(c->c.getName()).orElse(null));}
 @GetMapping("/contact") public String contact(){return "contact";}
 @PostMapping("/contact") public String sendMessage(@RequestParam String name,@RequestParam String email,@RequestParam(required=false) String phone,@RequestParam String message,RedirectAttributes ra){ContactMessage c=new ContactMessage();c.setName(name);c.setEmail(email);c.setPhone(phone);c.setMessage(message);messages.save(c);ra.addFlashAttribute("msg","Thank you! We have received your message and will contact you soon.");return "redirect:/contact";}
}