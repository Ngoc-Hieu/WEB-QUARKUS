package quarkus.haui.service;

import jakarta.enterprise.context.ApplicationScoped;
import quarkus.haui.model.master_data.User;
import quarkus.haui.repository.UserRepository;

@ApplicationScoped
public class UserService {
    private UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

}
