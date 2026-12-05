package com.example.buildsite.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;
@Service
public class SupabaseAuthService {
 private final String url, publishableKey, secretKey;
 private final RestClient http=RestClient.builder().build();
 public SupabaseAuthService(@Value("${app.supabase.url:}") String url,@Value("${app.supabase.publishable-key:}") String publishableKey,@Value("${app.supabase.secret-key:}") String secretKey){
  this.url=url==null?"":url.replaceAll("/+$","");this.publishableKey=publishableKey==null?"":publishableKey.trim();this.secretKey=secretKey==null?"":secretKey.trim();
 }
 public String getProjectUrl(){return url;} public String getPublishableKey(){return publishableKey;}
 public String createOrResetCustomer(String email,String password,String name){
  requireAdminConfig();Map<?,?> existing=findUser(email);Map<String,Object> payload=new java.util.HashMap<>();
  payload.put("password",password);payload.put("email_confirm",true);payload.put("user_metadata",Map.of("full_name",name,"account_type","customer"));
  Map<?,?> result;
  if(existing==null){payload.put("email",email);result=http.post().uri(url+"/auth/v1/admin/users").header("apikey",secretKey).header(HttpHeaders.AUTHORIZATION,"Bearer "+secretKey).contentType(MediaType.APPLICATION_JSON).body(payload).retrieve().body(Map.class);}
  else {result=http.put().uri(url+"/auth/v1/admin/users/"+existing.get("id")).header("apikey",secretKey).header(HttpHeaders.AUTHORIZATION,"Bearer "+secretKey).contentType(MediaType.APPLICATION_JSON).body(payload).retrieve().body(Map.class);}
  Object id=result==null?null:result.get("id");if(id==null)throw new IllegalStateException("Supabase did not return a user ID.");return id.toString();
 }
 private Map<?,?> findUser(String email){
  for(int page=1;page<=20;page++){Map<?,?> response=http.get().uri(url+"/auth/v1/admin/users?page="+page+"&per_page=100").header("apikey",secretKey).header(HttpHeaders.AUTHORIZATION,"Bearer "+secretKey).retrieve().body(Map.class);
   Object raw=response==null?null:response.get("users");if(!(raw instanceof List<?> users)||users.isEmpty())return null;
   for(Object item:users)if(item instanceof Map<?,?> user&&email.equalsIgnoreCase(String.valueOf(user.get("email"))))return user;
   if(users.size()<100)return null;
  }return null;
 }
 public VerifiedUser verifyAccessToken(String token){
  if(url.isBlank()||publishableKey.isBlank())throw new IllegalStateException("Supabase Auth is not configured.");
  if(token==null||token.isBlank()||token.length()>10000)throw new IllegalArgumentException("Please sign in again.");
  Map<?,?> user=http.get().uri(url+"/auth/v1/user").header("apikey",publishableKey).header(HttpHeaders.AUTHORIZATION,"Bearer "+token).retrieve().body(Map.class);
  if(user==null||user.get("id")==null||user.get("email")==null)throw new IllegalArgumentException("Supabase could not verify this login.");
  return new VerifiedUser(user.get("id").toString(),user.get("email").toString());
 }
 private void requireAdminConfig(){if(url.isBlank()||secretKey.isBlank())throw new IllegalStateException("Add SUPABASE_SECRET_KEY to Render environment variables before creating customer accounts.");}
 public record VerifiedUser(String id,String email){}
}