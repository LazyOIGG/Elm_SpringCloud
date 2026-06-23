package ynu.edu.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ynu.edu.user.service.IUserService;
import ynu.edu.entity.User;
import ynu.edu.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public User getUserByIdByPass(String userId, String password) {
        return userRepository.findByUserIdAndPassword(userId, password).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean getUserById(String userId) {
        return userRepository.existsByUserId(userId);
    }

    @Override
    public User saveUser(User user) {
        if (user.getUserImg() == null) user.setUserImg("");
        if (user.getDelTag() == null) user.setDelTag(0);
        return userRepository.save(user);
    }
}
