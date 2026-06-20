package ynu.edu.user.service;

import ynu.edu.entity.User;

public interface IUserService {
    User getUserByIdByPass(String userId, String password);
    boolean getUserById(String userId);
    User saveUser(User user);
}
