package com.ngay3.Ngay3.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ngay3.Ngay3.entity.User;
import com.ngay3.Ngay3.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;
	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	public List<User> getAll() {
		return userRepository.findAll();
	}

	public User getById(Long id) {
		return userRepository.findById(id).orElse(null);
	}

	public User create(User user) {
		user.setId(null);
		return userRepository.save(user);
	}

	public User update(Long id, User newData) {
		User user = userRepository.findById(id).orElse(null);
		if (user == null) {
			return null;
		}
		user.setName(newData.getName());
		user.setAge(newData.getAge());
		user.setAddress(newData.getAddress());
		user.setPhone(newData.getPhone());
		user.setEmail(newData.getEmail());

		return userRepository.save(user);
	}

	public boolean delete(Long id) {
		if (!userRepository.existsById(id)) {
			return false;
		}
		userRepository.deleteById(id);
		return true;
	}
}
