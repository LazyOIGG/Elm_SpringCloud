package elm.user.service;

import elm.common.entity.User;

public interface IUserService {
    User getUserByIdByPass(String userId, String password);
    boolean getUserById(String userId);
    User saveUser(User user);
}
