package EmployeeManagementSystem.security;

import EmployeeManagementSystem.entity.Role;
import EmployeeManagementSystem.entity.User;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Spring Security {@link UserDetails} adapter backed by {@link User}.
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long userId;
    private final String username;
    private final String email;
    private final String password;
    private final String accountStatus;
    private final List<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.userId = user.getUserId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.password = user.getPasswordHash();
        this.accountStatus = user.getAccountStatus();
        this.authorities = user.getRoles().stream()
            .map(Role::getRoleName)
            .map(CustomUserDetails::normalizeRoleName)
            .distinct()
            .<GrantedAuthority>map(SimpleGrantedAuthority::new)
            .toList();
    }

    /**
     * Ensures role authorities consistently carry the {@code ROLE_} prefix.
     */
    public static String normalizeRoleName(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException("Role name must not be blank");
        }
        String normalized = roleName.trim().toUpperCase(Locale.ROOT);
        return normalized.startsWith("ROLE_") ? normalized : "ROLE_" + normalized;
    }

    public List<String> getRoleNames() {
        return authorities.stream()
            .map(GrantedAuthority::getAuthority)
            .toList();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !"LOCKED".equalsIgnoreCase(accountStatus);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return "ACTIVE".equalsIgnoreCase(accountStatus);
    }
}
