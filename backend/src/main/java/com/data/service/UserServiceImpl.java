package com.data.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.data.model.Role;
import com.data.model.User;
import com.data.repository.UserRepository;

@Service // service annotation tells Spring this class is a service bean
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository repo; // save, findAll, delete methods are provided by JpaRepository

	@Autowired
	private PasswordEncoder passwordEncoder; // used to hash the password (BCrypt)

	@Override
	public boolean add_user(User user) {
		// basic validation
		if (user == null || user.getName() == null || user.getName().isBlank()
				|| user.getEmail() == null || user.getEmail().isBlank()
				|| user.getPassword() == null || user.getPassword().isBlank()) {
			return false;
		}

		String email = user.getEmail().trim().toLowerCase();

		// email must be unique
		if (repo.existsByEmail(email)) {
			return false;
		}

		user.setId(null);
		user.setName(user.getName().trim());
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(user.getPassword())); // never store plain password
		user.setRole(Role.CUSTOMER); // registration always creates a customer

		User u = repo.save(user);
		if (u != null) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public List<User> get_all_user() {
		List<User> list = repo.findAll();
		if (list != null && !list.isEmpty()) {
			return list;
		} else {
			return null;
		}
	}

	@Override
	public boolean delete_user_by_id(int user_id) {
		Optional<User> id = repo.findById((long) user_id);
		if (!id.isEmpty()) {
			User user = id.get();
			try {
				repo.delete(user);
				return true;
			} catch (DataIntegrityViolationException e) {
				// user has orders, so it cannot be deleted
				return false;
			}
		} else {
			return false;
		}
	}

	@Override
	public User get_user_by_id(int user_id) {
		Optional<User> id = repo.findById((long) user_id);
		if (!id.isEmpty()) {
			User user = id.get();
			return user;
		} else {
			return null;
		}
	}

	@Override
	public User get_user_by_email(String email) {
		Optional<User> user = repo.findByEmail(email.trim().toLowerCase());
		if (!user.isEmpty()) {
			return user.get();
		} else {
			return null;
		}
	}

	@Override
	public boolean email_exists(String email) {
		return repo.existsByEmail(email.trim().toLowerCase());
	}

	@Override
	public void create_admin_if_not_exists(String name, String email, String raw_password) {
		if (!repo.existsByEmail(email)) {
			User admin = new User();
			admin.setName(name);
			admin.setEmail(email);
			admin.setPassword(passwordEncoder.encode(raw_password));
			admin.setRole(Role.ADMIN);
			repo.save(admin);
		}
		
	}
		public User save_address(String email, String address, String phone) {
		    User user = get_user_by_email(email);
		    if (user == null) {
		        return null;
		    }
		    user.setAddress(address == null || address.isBlank() ? null : address.trim());
		    if (phone != null && phone.matches("^[0-9]{10}$")) {
		        user.setPhone(phone);
		    }
		    return repo.save(user);
		
	}
}
