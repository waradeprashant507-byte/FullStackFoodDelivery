package com.data.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.data.dto.MenuItemResponse;
import com.data.dto.RestaurantResponse;
import com.data.model.MenuItem;
import com.data.model.Restaurant;
import com.data.repository.MenuItemRepository;
import com.data.repository.RestaurantRepository;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepo;

    @Autowired
    private MenuItemRepository menuRepo;

    // categoryId and q can be null. q matches restaurant name, cuisine or a dish name.
    public List<RestaurantResponse> list(Long categoryId, String q) {
        Map<Long, List<MenuItem>> byRestaurant = new HashMap<>();
        for (MenuItem m : menuRepo.findByAvailableTrue()) {
            if (m.getRestaurant() != null) {
                byRestaurant.computeIfAbsent(m.getRestaurant().getId(), k -> new ArrayList<>()).add(m);
            }
        }

        String needle = (q == null || q.isBlank()) ? null : q.trim().toLowerCase(Locale.ROOT);
        List<RestaurantResponse> out = new ArrayList<>();

        for (Restaurant r : restaurantRepo.findByActiveTrue()) {
            List<MenuItem> items = byRestaurant.getOrDefault(r.getId(), List.of());
            List<Long> catIds = items.stream().map(i -> i.getCategory().getId()).distinct().toList();

            if (categoryId != null && !catIds.contains(categoryId)) {
                continue;
            }
            if (needle != null) {
                boolean hit = lower(r.getName()).contains(needle) || lower(r.getCuisine()).contains(needle)
                        || items.stream().anyMatch(i -> lower(i.getName()).contains(needle));
                if (!hit) {
                    continue;
                }
            }
            out.add(toResponse(r, catIds, null));
        }
        return out;
    }

    // returns null when the restaurant does not exist or is hidden
    public RestaurantResponse get(Long id) {
        Restaurant r = restaurantRepo.findById(id).filter(Restaurant::isActive).orElse(null);
        if (r == null) {
            return null;
        }
        List<MenuItem> items = menuRepo.findByRestaurantIdAndAvailableTrue(id);
        List<Long> catIds = items.stream().map(i -> i.getCategory().getId()).distinct().toList();
        List<MenuItemResponse> menu = items.stream()
                .map(i -> new MenuItemResponse(i.getId(), i.getName(), i.getDescription(), i.getPrice(),
                        i.getImageUrl(), i.isAvailable(), i.getCategory().getId(), i.getCategory().getName()))
                .toList();
        return toResponse(r, catIds, menu);
    }

    private RestaurantResponse toResponse(Restaurant r, List<Long> catIds, List<MenuItemResponse> menu) {
        return new RestaurantResponse(r.getId(), r.getName(), r.getImageUrl(), r.getCuisine(), r.getRating(),
                r.getEtaMinutes(), r.getAddress(), r.getLatitude(), r.getLongitude(), catIds, menu);
    }

    private String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }
}
