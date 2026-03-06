package security;

import model.User;
import model.UserRole;
import repository.UserRepository;

public interface AuthenticationService {
    User login(String username, String password);
    void logout();
    User getCurrentUser();
    boolean isAuthenticated();
    boolean hasPermission(UserRole requiredRole);
}
