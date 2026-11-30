package ma.dentinos.service.impl;

import ma.dentinos.repository.api.UserRepository;
import ma.dentinos.service.api.AuthService;

/** Default authentication service implementation. */
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }
}
