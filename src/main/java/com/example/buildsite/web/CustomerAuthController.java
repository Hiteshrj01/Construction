package com.example.buildsite.web;
import com.example.buildsite.model.CustomerAccount;
import com.example.buildsite.repo.CustomerAccountRepository;
import com.example.buildsite.service.SupabaseAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController @RequestMapping("/customer/auth")
public class CustomerAuthController {
 private final SupabaseAuthService supabase;private final CustomerAccountRepository customers;
 private final HttpSessionSecurityContextRepository contexts=new HttpSessionSecurityContextRepository();
 public CustomerAuthController(SupabaseAuthService s,CustomerAccountRepository c){supabase=s;customers=c;}
 @PostMapping("/session")
 public ResponseEntity<Map<String,String>> createSession(@RequestBody SessionRequest body,HttpServletRequest request,HttpServletResponse response){
  try{
   SupabaseAuthService.VerifiedUser identity=supabase.verifyAccessToken(body.accessToken());
   CustomerAccount customer=customers.findByEmailIgnoreCase(identity.email()).filter(CustomerAccount::isActive).orElseThrow(()->new IllegalArgumentException("This email is not enabled for the customer portal. Contact Giga Construction."));
   if(customer.getSupabaseUserId()!=null&&!customer.getSupabaseUserId().equals(identity.id()))throw new IllegalArgumentException("This customer profile is linked to a different Supabase login. Contact the administrator.");
   if(customer.getSupabaseUserId()==null){customer.setSupabaseUserId(identity.id());customers.save(customer);}
   request.changeSessionId();
   var authentication=new UsernamePasswordAuthenticationToken(customer.getEmail(),null,List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
   SecurityContext context=SecurityContextHolder.createEmptyContext();context.setAuthentication(authentication);SecurityContextHolder.setContext(context);contexts.saveContext(context,request,response);
   return ResponseEntity.ok(Map.of("redirect","/customer/dashboard"));
  }catch(org.springframework.web.client.RestClientResponseException ex){return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Supabase could not verify your session. Please sign in again."));}
  catch(IllegalArgumentException ex){return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error",ex.getMessage()));}
  catch(Exception ex){return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error","Customer sign-in is temporarily unavailable. Please try again."));}
 }
 public record SessionRequest(String accessToken){}
}