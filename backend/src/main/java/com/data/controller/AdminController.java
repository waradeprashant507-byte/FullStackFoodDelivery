package com.data.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.data.dto.LocationRequest;
import com.data.dto.OrderResponse;
import com.data.dto.OrderStatusRequest;
import com.data.dto.UserResponse;
import com.data.model.Category;
import com.data.model.MenuItem;
import com.data.model.OrderStatus;
import com.data.model.User;
import com.data.service.CategoryService;
import com.data.service.MenuService;
import com.data.service.OrderService;
import com.data.service.UserService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private MenuService menuService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

   
    @PostMapping("/categories")
    public ResponseEntity<?> add_category(@RequestBody Category category) {
        boolean b = categoryService.add_category(category);
        if (b) {
            return new ResponseEntity<>("Category added successfully", HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Category name is empty or already exists", HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<?> update_category_by_id(@RequestBody Category category, @PathVariable int id) {
        boolean b = categoryService.update_category(id, category);
        if (b) {
            return new ResponseEntity<>("Category updated successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Category not found, or the name is empty / already used", HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> delete_category_by_id(@PathVariable int id) {
        boolean b = categoryService.delete_category_by_id(id);
        if (b) {
            return new ResponseEntity<>("Category deleted successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Category not found, or it still has menu items", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/menu")
    public ResponseEntity<?> get_all_menu() {
        List<MenuItem> list = menuService.get_all_menu_item();
        if (list != null) {
            return new ResponseEntity<>(list, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(List.of(), HttpStatus.OK);
        }
    }

    @PostMapping("/menu")
    public ResponseEntity<?> add_menu_item(@RequestBody MenuItem item) {
        boolean b = menuService.add_menu_item(item);
        if (b) {
            return new ResponseEntity<>("Menu item added successfully", HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Invalid data: name, price (> 0) and a valid category are required",
                    HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/menu/{id}")
    public ResponseEntity<?> update_menu_item_by_id(@RequestBody MenuItem item, @PathVariable int id) {
        boolean b = menuService.update_menu_item(id, item);
        if (b) {
            return new ResponseEntity<>("Menu item updated successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Menu item not found, or the data is invalid", HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/menu/{id}")
    public ResponseEntity<?> delete_menu_item_by_id(@PathVariable int id) {
        boolean b = menuService.delete_menu_item_by_id(id);
        if (b) {
            return new ResponseEntity<>("Menu item removed successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Menu item not found", HttpStatus.NOT_FOUND);
        }
    }

    @PatchMapping("/menu/{id}/availability")
    public ResponseEntity<?> set_availability(@PathVariable int id, @RequestParam boolean available) {
        boolean b = menuService.set_menu_item_availability(id, available);
        if (b) {
            return new ResponseEntity<>("Availability updated", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Menu item not found", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/orders")
    public ResponseEntity<?> get_all_orders(@RequestParam(required = false) OrderStatus status) {
        List<OrderResponse> list = orderService.get_all_orders(status);
        if (list != null) {
            return new ResponseEntity<>(list, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(List.of(), HttpStatus.OK);
        }
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<?> get_order_by_id(@PathVariable int id) {
        OrderResponse order = orderService.get_order_by_id(id);
        if (order != null) {
            return new ResponseEntity<>(order, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Order not found", HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<?> update_order_status(@Valid @RequestBody OrderStatusRequest request,
            @PathVariable int id) {
        OrderResponse order = orderService.update_order_status(id, request.getStatus());
        if (order != null) {
            return new ResponseEntity<>(order, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Order not found", HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/orders/{id}/location")
    public ResponseEntity<?> update_driver_location(@Valid @RequestBody LocationRequest request,
            @PathVariable int id) {
        OrderResponse order = orderService.update_driver_location(id, request.latitude(), request.longitude());
        if (order != null) {
            return new ResponseEntity<>(order, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Order not found", HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping("/users")
    public ResponseEntity<?> get_user() {
        List<User> list = userService.get_all_user();
        if (list == null) {
            return new ResponseEntity<>(List.of(), HttpStatus.OK);
        }
        // never send the password hash to the browser
        List<UserResponse> out = list.stream()
                .map(u -> new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole()))
                .toList();
        return new ResponseEntity<>(out, HttpStatus.OK);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> delete_user_by_id(@PathVariable int id) {
        boolean b = userService.delete_user_by_id(id);
        if (b) {
            return new ResponseEntity<>("User deleted successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("User not found, or the user has orders and cannot be deleted",
                    HttpStatus.NOT_FOUND);
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
