package com.example.demo.service;

import java.util.List;

import com.example.demo.model.User;

public interface IUserService {

	User registerUser(User user);

	List<User> getUsers();

	void deleteUser(String email);

	User getUser(String email);

}
