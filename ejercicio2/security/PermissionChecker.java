package security;

import model.UserRole;

public interface PermissionChecker {
    boolean canDirector();
    boolean canChiefRestorer();
    boolean canCatalogManager();
    boolean canVisitor();
    void requireDirector();
    void requireChiefRestorer();
    void requireCatalogManager();
    void requireVisitor();
}
