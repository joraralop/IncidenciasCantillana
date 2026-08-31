package com.incidenciascantillana.service;

import com.incidenciascantillana.entities.User;
import java.util.List;

public interface UserService {
    User findById(Integer id);
    User updateProfile(Integer id, User newData);
    User saveEmployee(User user);
    List<User> findAllEmployees();
    List<User> findAll();
    User updateRole(Integer id, Integer roleId);
    User toggleBlock(Integer id);
    void delete(Integer id);
    User registerCitizen(User user);
	User fullUpdate(Integer id, User newData);
}
