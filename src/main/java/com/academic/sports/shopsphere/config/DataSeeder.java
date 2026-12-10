package com.academic.sports.shopsphere.config;

import com.academic.sports.shopsphere.domain.*;
import com.academic.sports.shopsphere.repository.CategoryRepository;
import com.academic.sports.shopsphere.repository.ProductRepository;
import com.academic.sports.shopsphere.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Seeds demo data on first run: two logins (admin + customer) and a small sports catalog.
 * Default logins -> admin@shop.com / admin123 (ADMIN), customer@shop.com / customer123 (CUSTOMER).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, CategoryRepository categoryRepository,
                      ProductRepository productRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Product name -> catalog image path (bundled under src/main/resources/static/images, served locally). */
    private static final Map<String, String> IMAGES = new LinkedHashMap<>();
    static {
        IMAGES.put("Running Shoes", "/images/running-shoes.jpg");
        IMAGES.put("Training Sneakers", "/images/training-sneakers.jpg");
        IMAGES.put("Team Jersey", "/images/team-jersey.jpg");
        IMAGES.put("Track Pants", "/images/track-pants.jpg");
        IMAGES.put("Football", "/images/football.jpg");
        IMAGES.put("Yoga Mat", "/images/yoga-mat.jpg");
        IMAGES.put("Water Bottle", "/images/water-bottle.jpg");
        IMAGES.put("Gym Gloves", "/images/gym-gloves.jpg");
        IMAGES.put("Basketball Shoes", "/images/basketball-shoes.jpg");
        IMAGES.put("Sports Cap", "/images/sports-cap.jpg");
        IMAGES.put("Hoodie", "/images/hoodie.jpg");
        IMAGES.put("Basketball", "/images/basketball.jpg");
        IMAGES.put("Dumbbell Set", "/images/dumbbell-set.jpg");
        IMAGES.put("Gym Backpack", "/images/gym-backpack.jpg");
        IMAGES.put("Fitness Smartwatch", "/images/smartwatch.jpg");
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(buildUser("Store Admin", "admin@shop.com", "admin123", Role.ADMIN));
            userRepository.save(buildUser("Sample Customer", "customer@shop.com", "customer123", Role.CUSTOMER));
        }

        if (categoryRepository.count() == 0) {
            Map<String, Category> cats = new LinkedHashMap<>();
            for (String name : new String[]{"Footwear", "Apparel", "Equipment", "Accessories"}) {
                Category c = new Category();
                c.setName(name);
                cats.put(name, categoryRepository.save(c));
            }

            product("Running Shoes", "Lightweight road running shoes", "189.00", 25, cats.get("Footwear"));
            product("Training Sneakers", "All-round gym trainers", "159.00", 30, cats.get("Footwear"));
            product("Team Jersey", "Breathable football jersey", "89.00", 50, cats.get("Apparel"));
            product("Track Pants", "Stretch training track pants", "99.00", 40, cats.get("Apparel"));
            product("Football", "Size 5 match football", "75.00", 60, cats.get("Equipment"));
            product("Yoga Mat", "6mm anti-slip yoga mat", "69.00", 35, cats.get("Equipment"));
            product("Water Bottle", "750ml sports sipper", "55.00", 100, cats.get("Accessories"));
            product("Gym Gloves", "Padded weightlifting gloves", "65.00", 45, cats.get("Accessories"));
            product("Basketball Shoes", "High-top basketball sneakers", "165.00", 28, cats.get("Footwear"));
            product("Sports Cap", "Adjustable cotton sports cap", "55.00", 70, cats.get("Apparel"));
            product("Hoodie", "Fleece pullover hoodie", "120.00", 40, cats.get("Apparel"));
            product("Basketball", "Size 7 indoor/outdoor basketball", "85.00", 55, cats.get("Equipment"));
            product("Dumbbell Set", "5kg pair rubber hex dumbbells", "149.00", 20, cats.get("Equipment"));
            product("Gym Backpack", "25L water-resistant gym backpack", "95.00", 35, cats.get("Accessories"));
            product("Fitness Smartwatch", "Heart-rate and step tracker", "199.00", 25, cats.get("Accessories"));
        }

        // Backfill/repair images for seeded products (covers existing MySQL data and replaces
        // any stale external URLs with the bundled local image).
        for (Product p : productRepository.findAll()) {
            String wanted = IMAGES.get(p.getName());
            if (wanted == null) continue;
            String current = p.getImageUrl();
            boolean stale = current == null || current.isBlank() || current.contains("loremflickr");
            if (stale && !wanted.equals(current)) {
                p.setImageUrl(wanted);
                productRepository.save(p);
            }
        }
    }

    private User buildUser(String name, String email, String rawPassword, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        return u;
    }

    private void product(String name, String desc, String price, int stock, Category category) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setStockQty(stock);
        p.setCategory(category);
        p.setImageUrl(IMAGES.get(name));
        productRepository.save(p);
    }
}
