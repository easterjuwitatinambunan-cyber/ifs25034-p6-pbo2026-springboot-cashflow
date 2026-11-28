package org.delcom.ifs25034springbootcashflow.usecase;

import org.delcom.ifs25034springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class UserUseCase {

    private final IUserRepository users;

    public UserUseCase(IUserRepository users) {
        this.users = users;
    }

    public List<User> listUsers() {
        return users.findAll().stream()
                .sorted(Comparator.comparing(User::getUsername, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public User getUser(int id) throws DomainException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna", id));
    }

    /** newPassword kosong berarti password tidak diubah. */
    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User user = getUser(id);
        if (Objects.toString(fullName, "").isBlank()) {
            throw new ValidationException("Nama lengkap wajib diisi");
        }
        String password = Objects.toString(newPassword, "");
        if (!password.isEmpty() && password.length() < 6) {
            throw new ValidationException("Password baru minimal 6 karakter");
        }
        user.setFullName(fullName.trim());
        if (!password.isEmpty()) {
            user.setPasswordHash(PasswordHasher.hash(password));
        }
        return users.save(user);
    }

    public User updatePhoto(int id, String photoPath) throws DomainException {
        User user = getUser(id);
        user.setPhotoPath(photoPath);
        return users.save(user);
    }
}
