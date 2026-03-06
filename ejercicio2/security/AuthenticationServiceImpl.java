package security;

import model.User;
import model.UserRole;
import repository.UserRepository;

public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private User currentUser;

    public AuthenticationServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid password");
        }
        
        this.currentUser = user;
        return user;
    }

    @Override
    public void logout() {
        this.currentUser = null;
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    @Override
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    @Override
    public boolean hasPermission(UserRole requiredRole) {
        if (currentUser == null) {
            return false;
        }
        return currentUser.getRole() == requiredRole;
    }
}
