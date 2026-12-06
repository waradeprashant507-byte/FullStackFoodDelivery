package com.data.service;

import java.util.List;

import com.data.model.User;

public interface UserService {

	boolean add_user(User user);

	List<User> get_all_user();

	boolean delete_user_by_id(int user_id);

	User get_user_by_id(int user_id);

	User get_user_by_email(String email);

	boolean email_exists(String email);

	void create_admin_if_not_exists(String name, String email, String raw_password);
	
	User save_address(String email, String address, String phone);
}