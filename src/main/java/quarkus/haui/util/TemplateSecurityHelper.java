package quarkus.haui.util;

import io.quarkus.security.identity.SecurityIdentity;

public class TemplateSecurityHelper {

    public static class SecurityHelper {

        private final SecurityIdentity identity;

        public SecurityHelper(SecurityIdentity identity) {
            this.identity = identity;
        }

        public boolean isAdmin() {
            return !identity.isAnonymous() && identity.hasRole("admin");
        }

        public boolean isPharmacist() {
            return !identity.isAnonymous() && identity.hasRole("Pharmacist");
        }

        public boolean isStorekeeper() {
            return !identity.isAnonymous() && identity.hasRole("Storekeeper");
        }

        public String getUsername() {
            return identity.isAnonymous() ? "Khách" : identity.getPrincipal().getName();
        }

        public String getRole() {
            if (identity.isAnonymous())
                return "Chưa đăng nhập";
            if (identity.hasRole("admin"))
                return "Quản lý";
            if (identity.hasRole("Pharmacist"))
                return "Nhân viên bán hàng";
            if (identity.hasRole("Storekeeper"))
                return "Nhân viên kho";
            return "Không xác định";
        }

        public String getRoleBadgeClass() {
            if (identity.hasRole("admin"))
                return "bg-danger";
            if (identity.hasRole("Pharmacist"))
                return "bg-primary";
            if (identity.hasRole("Storekeeper"))
                return "bg-success";
            return "bg-secondary";
        }
    }
}