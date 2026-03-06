package security;

import model.UserRole;

public class PermissionCheckerImpl implements PermissionChecker {
    private final AuthenticationService authenticationService;

    public PermissionCheckerImpl(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public boolean canDirector() {
        return authenticationService.hasPermission(UserRole.DIRECTOR);
    }

    @Override
    public boolean canChiefRestorer() {
        return authenticationService.hasPermission(UserRole.CHIEF_RESTORER);
    }

    @Override
    public boolean canCatalogManager() {
        return authenticationService.hasPermission(UserRole.CATALOG_MANAGER);
    }

    @Override
    public boolean canVisitor() {
        return authenticationService.isAuthenticated();
    }

    @Override
    public void requireDirector() {
        if (!canDirector()) {
            throw new SecurityException("Director permission required");
        }
    }

    @Override
    public void requireChiefRestorer() {
        if (!canChiefRestorer()) {
            throw new SecurityException("Chief Restorer permission required");
        }
    }

    @Override
    public void requireCatalogManager() {
        if (!canCatalogManager()) {
            throw new SecurityException("Catalog Manager permission required");
        }
    }

    @Override
    public void requireVisitor() {
        if (!canVisitor()) {
            throw new SecurityException("Authentication required");
        }
    }
}
