package com.data.repository;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.data.model.MenuItem;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
	boolean existsByCategoryId(Long categoryId);

    
    List<MenuItem> findByAvailableTrue();

    
    List<MenuItem> findByCategoryId(Long categoryId);

    List<MenuItem> findByRestaurantIdAndAvailableTrue(Long restaurantId);

    List<MenuItem> findByCategoryIdAndAvailableTrue(Long categoryId);

    List<MenuItem> findByNameContainingIgnoreCaseAndAvailableTrue(String keyword);
}
