package com.example.buildsite.web;
import com.example.buildsite.model.*; import com.example.buildsite.repo.*;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class SiteController {
 private final ProductRepository products; private final CategoryRepository categories; private final ContactMessageRepository messages; private final ProjectUpdateRepository updates;
 public SiteController(ProductRepository products,CategoryRepository categories,ContactMessageRepository messages,ProjectUpdateRepository updates){this.products=products;this.categories=categories;this.messages=messages;this.updates=updates;}
 @GetMapping("/") public String home(@RequestParam(required=false) Long category,Model m){
  java.util.List<Product> list=category==null?products.findAll():products.findAll().stream().filter(p->category.equals(p.getCategoryId())).toList();
  list.forEach(p->{if(p.getCategoryId()!=null)p.setCategoryName(categories.findById(p.getCategoryId()).map(Category::getName).orElse(null));});
  m.addAttribute("products",list);m.addAttribute("categories",categories.findAllByOrderByNameAsc());m.addAttribute("selectedCategory",category);
  if(category!=null)m.addAttribute("selectedCategoryName",categories.findById(category).map(Category::getName).orElse(null));
  m.addAttribute("liveUpdates",updates.findAllByOrderByCreatedAtDesc());return "index";
 }
 @GetMapping("/about") public String about(){return "about";}
 @GetMapping("/products") public String products(@RequestParam(required=false) Long category){return category==null?"redirect:/#products":"redirect:/?category="+category+"#products";}
 @GetMapping("/products/{id}") public String product(@PathVariable Long id,Model m){Product p=products.findById(id).orElseThrow();if(p.getCategoryId()!=null)p.setCategoryName(categories.findById(p.getCategoryId()).map(Category::getName).orElse(null));m.addAttribute("product",p);return "product-detail";}
 @GetMapping("/updates") public String updates(Model m){m.addAttribute("updates",updates.findAllByOrderByCreatedAtDesc());return "updates";}
 @GetMapping("/contact") public String contact(){return "contact";}
 @PostMapping("/contact") public String sendMessage(@RequestParam String name,@RequestParam String email,@RequestParam(required=false) String phone,@RequestParam String message,RedirectAttributes ra){ContactMessage c=new ContactMessage();c.setName(name);c.setEmail(email);c.setPhone(phone);c.setMessage(message);messages.save(c);ra.addFlashAttribute("msg","Thank you! We have received your message and will contact you soon.");return "redirect:/contact";}
}