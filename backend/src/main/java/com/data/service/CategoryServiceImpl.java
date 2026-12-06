package com.data.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.data.model.Category;
import com.data.repository.CategoryRepository;
import com.data.repository.MenuItemRepository;

@Service
public class CategoryServiceImpl implements CategoryService {

	@Autowired
	private CategoryRepository repo;

	@Autowired
	private MenuItemRepository menuItemRepo;

	@Override
	public boolean add_category(Category category) {
		if (category == null || category.getName() == null || category.getName().isBlank()) {
			return false;
		}

		String name = category.getName().trim();

		
		if (repo.existsByName(name)) {
			return false;
		}

		category.setId(null);
		category.setName(name);
		Category c = repo.save(category);
		if (c != null) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public List<Category> get_all_category() {
		List<Category> list = repo.findAll();
		if (list != null && !list.isEmpty()) {
			return list;
		} else {
			return null;
		}
	}

	@Override
	public Category get_category_by_id(int category_id) {
		Optional<Category> id = repo.findById((long) category_id);
		if (!id.isEmpty()) {
			Category c = id.get();
			return c;
		} else {
			return null;
		}
	}

	@Override
	public boolean update_category(int category_id, Category category) {
		if (category == null || category.getName() == null || category.getName().isBlank()) {
			return false;
		}

		Optional<Category> id = repo.findById((long) category_id);
		if (!id.isEmpty()) {
			Category c = id.get();
			String name = category.getName().trim();

	
			Optional<Category> same = repo.findByName(name);
			if (!same.isEmpty() && !same.get().getId().equals(c.getId())) {
				return false;
			}

			c.setName(name);
			repo.save(c);
			return true;
		} else {
			return false;
		}
	}

	@Override
	public boolean delete_category_by_id(int category_id) {
		Optional<Category> id = repo.findById((long) category_id);
		if (!id.isEmpty()) {
			
			if (menuItemRepo.existsByCategoryId((long) category_id)) {
				return false;
			}
			repo.delete(id.get());
			return true;
		} else {
			return false;
		}
	}
}
