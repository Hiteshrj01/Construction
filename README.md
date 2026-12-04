# Constructor Website (Phase 1) - Spring Boot

Pages: Home, About Us, Products (+ sub-products), Contact Us. Admin panel edits everything.

## Run (Java 17+, Maven)
    mvn spring-boot:run
Website: http://localhost:8080      Admin: http://localhost:8080/admin

Default admin: admin / admin123  (change it from Admin > Password right after first login)

## What admin can do
- Site Content: company name, tagline, home banner, About text, mission, vision, phone, email, address, hours
- Products: add / edit / delete, upload image
- Sub-products: add / delete inside each product (with image)
- Messages: see messages sent from the Contact form
- Change password

## Notes
- Data: ./data (H2 file db). Images: ./uploads. Back up both folders.
- Phase 2 (user login): add a USER role in SecurityConfig and a new user portal.
- To use MySQL, add mysql-connector-j and change the datasource lines in application.properties.
