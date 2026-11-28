package org.delcom.ifs25034springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25034springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthUseCaseTest {

    private UserRepository users;
    private AuthUseCase auth;

    @BeforeEach
    void setUp() {
        users = new UserRepository();
        auth = new AuthUseCase(users);
    }

    @Test
    void registerCreatesUserWithHashedPassword() throws Exception {
        User user = auth.register("  easter  ", "rahasia1", " Easter J ");
        assertEquals(1, user.getId());
        assertEquals("easter", user.getUsername());
        assertEquals("Easter J", user.getFullName());
        assertEquals(Role.USER, user.getRole());
        assertEquals(PasswordHasher.hash("rahasia1"), user.getPasswordHash());
    }

    @Test
    void registerValidatesInput() throws Exception {
        assertThrows(ValidationException.class, () -> auth.register(null, "rahasia1", "Nama"));
        assertThrows(ValidationException.class, () -> auth.register("ab", "rahasia1", "Nama"));
        assertThrows(ValidationException.class, () -> auth.register("abc", "rahasia1", " "));
        assertThrows(ValidationException.class, () -> auth.register("abc", null, "Nama"));
        assertThrows(ValidationException.class, () -> auth.register("abc", "12345", "Nama"));
        auth.register("abc", "123456", "Nama");
        ValidationException dup = assertThrows(ValidationException.class,
                () -> auth.register("ABC", "123456", "Nama Lain"));
        assertEquals("Username sudah digunakan", dup.getMessage());
    }

    @Test
    void loginSucceedsAndFails() throws Exception {
        auth.register("abc", "123456", "Nama");
        assertEquals("abc", auth.login(" abc ", "123456").getUsername());
        assertThrows(ValidationException.class, () -> auth.login("abc", "salah"));
        assertThrows(ValidationException.class, () -> auth.login("tidak-ada", "123456"));
        assertThrows(ValidationException.class, () -> auth.login(null, "123456"));
    }

    @Test
    void ensureRootAdminSeedsOnlyOnce() throws Exception {
        auth.ensureRootAdmin("admin", "admin");
        auth.ensureRootAdmin("admin", "admin");
        assertEquals(1, users.findAll().size());
        User admin = auth.login("admin", "admin");
        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals("Administrator", admin.getFullName());
    }
}
