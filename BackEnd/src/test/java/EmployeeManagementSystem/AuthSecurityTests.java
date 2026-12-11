package EmployeeManagementSystem;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import EmployeeManagementSystem.entity.Role;
import EmployeeManagementSystem.entity.User;
import EmployeeManagementSystem.repository.UserRepository;
import EmployeeManagementSystem.security.CustomUserDetails;
import EmployeeManagementSystem.security.JwtService;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class AuthSecurityTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
            .apply(springSecurity())
            .build();
    }

    @Test
    void loginWithValidCredentialsReturnsJwtAndNormalizedRoles() throws Exception {
        User activeUser = User.builder()
            .userId(1L)
            .username("admin")
            .email("admin@ems.local")
            .passwordHash(passwordEncoder.encode("secret123"))
            .accountStatus("ACTIVE")
            .roles(Set.of(Role.builder().roleId(1L).roleName("ADMIN").build()))
            .build();

        when(userRepository.findByIdentifierWithRoles("admin")).thenReturn(Optional.of(activeUser));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identifier":"admin","password":"secret123"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.userId").value(1))
            .andExpect(jsonPath("$.username").value("admin"))
            .andExpect(jsonPath("$.email").value("admin@ems.local"))
            .andExpect(jsonPath("$.accountStatus").value("ACTIVE"))
            .andExpect(jsonPath("$.roles", containsInAnyOrder("ROLE_ADMIN")));
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        User activeUser = User.builder()
            .userId(1L)
            .username("admin")
            .email("admin@ems.local")
            .passwordHash(passwordEncoder.encode("secret123"))
            .accountStatus("ACTIVE")
            .roles(Set.of(Role.builder().roleId(1L).roleName("ROLE_ADMIN").build()))
            .build();

        when(userRepository.findByIdentifierWithRoles("admin")).thenReturn(Optional.of(activeUser));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identifier":"admin","password":"wrong"}
                    """))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void loginWithInactiveAccountReturns403() throws Exception {
        User disabledUser = User.builder()
            .userId(2L)
            .username("inactive")
            .email("inactive@ems.local")
            .passwordHash(passwordEncoder.encode("secret123"))
            .accountStatus("INACTIVE")
            .roles(Set.of(Role.builder().roleId(2L).roleName("EMPLOYEE").build()))
            .build();

        when(userRepository.findByIdentifierWithRoles("inactive")).thenReturn(Optional.of(disabledUser));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identifier":"inactive","password":"secret123"}
                    """))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void protectedEndpointRejectsMissingTokenAndAcceptsValidJwt() throws Exception {
        mockMvc.perform(get("/api/employees"))
            .andExpect(status().isUnauthorized());

        User activeUser = User.builder()
            .userId(1L)
            .username("admin")
            .email("admin@ems.local")
            .passwordHash(passwordEncoder.encode("secret123"))
            .accountStatus("ACTIVE")
            .roles(Set.of(Role.builder().roleId(1L).roleName("ADMIN").build()))
            .build();

        when(userRepository.findByIdentifierWithRoles("admin")).thenReturn(Optional.of(activeUser));
        String token = jwtService.generateToken(new CustomUserDetails(activeUser));

        // No /api/employees controller exists yet, so authenticated requests pass security and return 404.
        mockMvc.perform(get("/api/employees")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
            .andExpect(status().isNotFound());
    }
}
