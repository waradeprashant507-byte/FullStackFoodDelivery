package com.data.service;

import java.util.List;

import com.data.model.Category;

public interface CategoryService {

	boolean add_category(Category category);

	List<Category> get_all_category();

	Category get_category_by_id(int category_id);

	boolean update_category(int category_id, Category category);

	boolean delete_category_by_id(int category_id);
}
