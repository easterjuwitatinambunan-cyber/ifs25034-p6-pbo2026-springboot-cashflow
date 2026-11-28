package org.delcom.ifs25034springbootcashflow.usecase;

import org.delcom.ifs25034springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import java.util.Objects;

public class AuthUseCase {

    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) {
        this.users = users;
    }

    public User register(String username, String password, String fullName) throws ValidationException {
        if (blank(username)) {
            throw new ValidationException("Username wajib diisi");
        }
        if (username.trim().length() < 3) {
            throw new ValidationException("Username minimal 3 karakter");
        }
        if (blank(fullName)) {
            throw new ValidationException("Nama lengkap wajib diisi");
        }
        if (Objects.toString(password, "").length() < 6) {
            throw new ValidationException("Password minimal 6 karakter");
        }
        if (users.findByUsername(username.trim()).isPresent()) {
            throw new ValidationException("Username sudah digunakan");
        }
        return users.save(new User(null, username.trim(), PasswordHasher.hash(password),
                fullName.trim(), Role.USER, null));
    }

    public User login(String username, String password) throws ValidationException {
        return users.findByUsername(Objects.toString(username, "").trim())
                .filter(user -> PasswordHasher.verify(password, user.getPasswordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    /** Seed akun admin dari ROOT_USERNAME / ROOT_PASSWORD bila belum ada. */
    public void ensureRootAdmin(String username, String password) {
        if (users.findByUsername(username).isEmpty()) {
            users.save(new User(null, username, PasswordHasher.hash(password),
                    "Administrator", Role.ADMIN, null));
        }
    }

    private static boolean blank(String text) {
        return Objects.toString(text, "").isBlank();
    }
}
