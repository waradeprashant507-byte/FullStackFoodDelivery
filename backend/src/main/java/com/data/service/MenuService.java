package com.data.service;

import java.util.List;

import com.data.model.MenuItem;

public interface MenuService {

	boolean add_menu_item(MenuItem item);

	
	List<MenuItem> get_all_menu_item();

	
	List<MenuItem> get_available_menu_item(Integer category_id, String keyword);

	MenuItem get_menu_item_by_id(int item_id);

	boolean update_menu_item(int item_id, MenuItem item);

	boolean delete_menu_item_by_id(int item_id);

	boolean set_menu_item_availability(int item_id, boolean available);
}
