package com.data.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.data.model.Category;
import com.data.model.MenuItem;
import com.data.model.Restaurant;
import com.data.repository.CategoryRepository;
import com.data.repository.MenuItemRepository;
import com.data.repository.RestaurantRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepo;

    @Autowired
    private RestaurantRepository restaurantRepo;

    @Autowired
    private MenuItemRepository menuRepo;

    private static final String IMG = "https://images.unsplash.com/%s?auto=format&fit=crop&w=%d&q=70";

    private static final double LAT = 19.0760;
    private static final double LNG = 72.8777;

    private record Dish(String name, String description, String price, String photo, String category) {
    }

    private static final String PIZZA = "photo-1513104890138-7c749659a591";
    private static final String BURGER = "photo-1568901346375-23c9450c58cd";
    private static final String SUSHI = "photo-1579871494447-9811cf80d66c";
    private static final String HEALTHY = "photo-1512621776951-a57141f2eefd";
    private static final String BIRYANI = "photo-1563379091339-03b21ab4a4f8";
    private static final String MEXICAN = "photo-1565299585323-38d6b0865b47";
    private static final String DESSERT = "photo-1578985545062-69928b1d9587";
    private static final String COFFEE = "photo-1495474472287-4d71bcdd2085";
    private static final String SIDES = "photo-1573080496219-bb080dd4f877";
    private static final String RAMEN = "photo-1569718212165-3a8278d5f624";
    private static final String SHAKE = "photo-1600271886742-f049cd451bba";

    @Override
    public void run(String... args) {
        if (restaurantRepo.count() > 0) {
            return;
        }

        // categories (re-used if they already exist; image added when missing)
        cat("Pizza", PIZZA);
        cat("Burgers", BURGER);
        cat("Sushi", SUSHI);
        cat("Healthy", HEALTHY);
        cat("Biryani", BIRYANI);
        cat("Mexican", MEXICAN);
        cat("Desserts", DESSERT);
        cat("Coffee", COFFEE);

        restaurant("Slice Theory", "Wood-fired pizza", PIZZA, 4.6, 25, "Bandra West, Mumbai", 0.012, 0.008, List.of(
                new Dish("Margherita", "San Marzano tomato, fior di latte, basil", "299", PIZZA, "Pizza"),
                new Dish("Pepperoni", "Spicy pepperoni, mozzarella, chilli oil", "379", PIZZA, "Pizza"),
                new Dish("Garlic bread", "Toasted with herb butter", "149", SIDES, "Pizza"),
                new Dish("Tiramisu", "Espresso-soaked, mascarpone cream", "199", DESSERT, "Desserts")));

        restaurant("Stack House", "Smash burgers", BURGER, 4.4, 20, "Andheri East, Mumbai", -0.010, 0.012, List.of(
                new Dish("Classic smash", "Double patty, cheddar, pickles, house sauce", "249", BURGER, "Burgers"),
                new Dish("Crispy chicken", "Buttermilk fried, slaw, hot honey", "229", BURGER, "Burgers"),
                new Dish("Skin-on fries", "Sea salt, rosemary", "119", SIDES, "Burgers"),
                new Dish("Chocolate shake", "Thick, with real cocoa", "179", SHAKE, "Desserts")));

        restaurant("Sakura Counter", "Japanese", SUSHI, 4.8, 35, "Lower Parel, Mumbai", 0.020, -0.010, List.of(
                new Dish("Salmon nigiri (6)", "Hand-pressed, wasabi on the side", "499", SUSHI, "Sushi"),
                new Dish("Dragon roll (8)", "Eel, avocado, cucumber, tare", "549", SUSHI, "Sushi"),
                new Dish("Tonkotsu ramen", "Pork broth, chashu, soft egg", "459", RAMEN, "Sushi")));

        restaurant("Green Bowl", "Salads and bowls", HEALTHY, 4.3, 20, "Powai, Mumbai", -0.015, -0.010, List.of(
                new Dish("Harvest salad", "Roasted squash, kale, feta, pumpkin seeds", "289", HEALTHY, "Healthy"),
                new Dish("Quinoa power bowl", "Chickpeas, avocado, tahini dressing", "329", HEALTHY, "Healthy"),
                new Dish("Green juice", "Cucumber, apple, spinach, lime", "149", SHAKE, "Healthy")));

        restaurant("Biryani Junction", "Hyderabadi", BIRYANI, 4.7, 40, "Colaba, Mumbai", 0.005, 0.020, List.of(
                new Dish("Chicken dum biryani", "Slow-cooked, saffron rice, boiled egg", "349", BIRYANI, "Biryani"),
                new Dish("Veg biryani", "Seasonal vegetables, mint, fried onions", "279", BIRYANI, "Biryani"),
                new Dish("Cucumber raita", "Cooling yoghurt side", "69", SHAKE, "Biryani")));

        restaurant("Taco Lane", "Street tacos", MEXICAN, 4.5, 25, "Juhu, Mumbai", -0.006, -0.020, List.of(
                new Dish("Al pastor tacos (3)", "Pineapple, onion, coriander", "299", MEXICAN, "Mexican"),
                new Dish("Loaded burrito", "Rice, beans, grilled chicken, salsa", "349", MEXICAN, "Mexican"),
                new Dish("Nachos supreme", "Cheese, jalapeno, guacamole", "249", SIDES, "Mexican")));

        restaurant("Brew & Co", "Coffee and bakes", COFFEE, 4.5, 15, "Worli, Mumbai", 0.008, -0.018, List.of(
                new Dish("Cold brew", "18-hour steep, over ice", "189", COFFEE, "Coffee"),
                new Dish("Cappuccino", "Double shot, silky milk", "159", COFFEE, "Coffee"),
                new Dish("Basque cheesecake", "Burnt top, creamy centre", "229", DESSERT, "Desserts")));
    }

    private Category cat(String name, String photo) {
        Category c = categoryRepo.findByName(name).orElseGet(() -> Category.builder().name(name).build());
        if (c.getImageUrl() == null) {
            c.setImageUrl(String.format(IMG, photo, 200));
        }
        return categoryRepo.save(c);
    }

    private void restaurant(String name, String cuisine, String photo, double rating, int eta, String address,
            double dLat, double dLng, List<Dish> dishes) {
        Restaurant r = restaurantRepo.save(Restaurant.builder()
                .name(name)
                .cuisine(cuisine)
                .imageUrl(String.format(IMG, photo, 600))
                .rating(rating)
                .etaMinutes(eta)
                .address(address)
                .latitude(LAT + dLat)
                .longitude(LNG + dLng)
                .active(true)
                .build());

        for (Dish d : dishes) {
            Category c = categoryRepo.findByName(d.category()).orElseThrow();
            menuRepo.save(MenuItem.builder()
                    .name(d.name())
                    .description(d.description())
                    .price(new BigDecimal(d.price()))
                    .imageUrl(String.format(IMG, d.photo(), 600))
                    .available(true)
                    .category(c)
                    .restaurant(r)
                    .build());
        }
    }
}
