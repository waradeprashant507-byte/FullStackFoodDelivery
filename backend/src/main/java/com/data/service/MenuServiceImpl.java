package com.data.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.data.model.Category;
import com.data.model.MenuItem;
import com.data.repository.CategoryRepository;
import com.data.repository.MenuItemRepository;
import com.data.repository.OrderItemRepository;

@Service
public class MenuServiceImpl implements MenuService {

	@Autowired
	private MenuItemRepository repo;

	@Autowired
	private CategoryRepository categoryRepo;

	@Autowired
	private OrderItemRepository orderItemRepo;

	@Override
	public boolean add_menu_item(MenuItem item) {
		if (!is_valid(item)) {
			return false;
		}

		// the category must exist in the database
		Optional<Category> cat = categoryRepo.findById(item.getCategory().getId());
		if (cat.isEmpty()) {
			return false;
		}

		item.setId(null);
		item.setName(item.getName().trim());
		item.setCategory(cat.get());
		MenuItem m = repo.save(item);
		if (m != null) {
			return true;
		} else {
			return false;
		}
	}

	// admin: all items, including unavailable ones
	@Override
	public List<MenuItem> get_all_menu_item() {
		List<MenuItem> list = repo.findAll();
		if (list != null && !list.isEmpty()) {
			return list;
		} else {
			return null;
		}
	}

	// customer: only available items, category_id and keyword can be null
	@Override
	public List<MenuItem> get_available_menu_item(Integer category_id, String keyword) {
		Long cat_id = (category_id == null) ? null : category_id.longValue();
		List<MenuItem> list;

		if (keyword != null && !keyword.isBlank()) {
			list = repo.findByNameContainingIgnoreCaseAndAvailableTrue(keyword.trim());
			if (cat_id != null) {
				list = list.stream()
						.filter(i -> i.getCategory().getId().equals(cat_id))
						.toList();
			}
		} else if (cat_id != null) {
			list = repo.findByCategoryIdAndAvailableTrue(cat_id);
		} else {
			list = repo.findByAvailableTrue();
		}

		if (list != null && !list.isEmpty()) {
			return list;
		} else {
			return null;
		}
	}

	@Override
	public MenuItem get_menu_item_by_id(int item_id) {
		Optional<MenuItem> id = repo.findById((long) item_id);
		if (!id.isEmpty()) {
			MenuItem m = id.get();
			return m;
		} else {
			return null;
		}
	}

	@Override
	public boolean update_menu_item(int item_id, MenuItem item) {
		if (!is_valid(item)) {
			return false;
		}

		Optional<MenuItem> id = repo.findById((long) item_id);
		Optional<Category> cat = categoryRepo.findById(item.getCategory().getId());

		if (!id.isEmpty() && !cat.isEmpty()) {
			MenuItem m = id.get();
			m.setName(item.getName().trim());
			m.setDescription(item.getDescription());
			m.setPrice(item.getPrice());
			m.setImageUrl(item.getImageUrl());
			m.setAvailable(item.isAvailable());
			m.setCategory(cat.get());
			repo.save(m);
			return true;
		} else {
			return false;
		}
	}

	// if the item is part of old orders, it is hidden instead of deleted
	// so that the old orders keep working
	@Override
	public boolean delete_menu_item_by_id(int item_id) {
		Optional<MenuItem> id = repo.findById((long) item_id);
		if (!id.isEmpty()) {
			MenuItem m = id.get();
			if (orderItemRepo.existsByMenuItemId(m.getId())) {
				m.setAvailable(false);
				repo.save(m);
			} else {
				repo.delete(m);
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public boolean set_menu_item_availability(int item_id, boolean available) {
		Optional<MenuItem> id = repo.findById((long) item_id);
		if (!id.isEmpty()) {
			MenuItem m = id.get();
			m.setAvailable(available);
			repo.save(m);
			return true;
		} else {
			return false;
		}
	}

	
	private boolean is_valid(MenuItem item) {
		return item != null
				&& item.getName() != null && !item.getName().isBlank()
				&& item.getPrice() != null && item.getPrice().compareTo(BigDecimal.ZERO) > 0
				&& item.getCategory() != null && item.getCategory().getId() != null;
	}
}
