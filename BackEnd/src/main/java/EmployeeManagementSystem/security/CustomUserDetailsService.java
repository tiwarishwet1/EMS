package EmployeeManagementSystem.security;

import EmployeeManagementSystem.entity.User;
import EmployeeManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads user credentials and normalized role authorities by username or email.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        if (identifier == null || identifier.isBlank()) {
            throw new UsernameNotFoundException("Username or email must not be blank");
        }

        String trimmedIdentifier = identifier.trim();
        User user = userRepository.findByIdentifierWithRoles(trimmedIdentifier)
            .orElseThrow(() -> new UsernameNotFoundException(
                "User not found with identifier: " + trimmedIdentifier));

        return new CustomUserDetails(user);
    }
}
