package org.delcom.ifs25034springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25034springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserUseCaseTest {

    private UserRepository repo;
    private UserUseCase useCase;
    private int id;

    @BeforeEach
    void setUp() {
        repo = new UserRepository();
        useCase = new UserUseCase(repo);
        repo.save(new User(null, "zed", PasswordHasher.hash("lama123"), "Zed", Role.USER, null));
        id = repo.save(new User(null, "Amir", PasswordHasher.hash("lama123"), "Amir", Role.USER, null)).getId();
    }

    @Test
    void listUsersIsSortedByUsername() {
        List<String> names = useCase.listUsers().stream().map(User::getUsername).toList();
        assertEquals(List.of("Amir", "zed"), names);
    }

    @Test
    void getUserFoundAndMissing() throws Exception {
        assertEquals("Amir", useCase.getUser(id).getUsername());
        assertThrows(EntityNotFoundException.class, () -> useCase.getUser(999));
    }

    @Test
    void updateProfileWithoutAndWithPassword() throws Exception {
        String oldHash = repo.findById(id).orElseThrow().getPasswordHash();
        User same = useCase.updateProfile(id, "  Amir Baru ", "");
        assertEquals("Amir Baru", same.getFullName());
        assertEquals(oldHash, same.getPasswordHash());
        User changed = useCase.updateProfile(id, "Amir Baru", "baru1234");
        assertEquals(PasswordHasher.hash("baru1234"), changed.getPasswordHash());
        assertEquals(changed.getPasswordHash(), useCase.updateProfile(id, "Amir", null).getPasswordHash());
    }

    @Test
    void updateProfileValidation() {
        assertThrows(ValidationException.class, () -> useCase.updateProfile(id, " ", null));
        assertThrows(ValidationException.class, () -> useCase.updateProfile(id, "Amir", "123"));
        assertThrows(EntityNotFoundException.class, () -> useCase.updateProfile(999, "Amir", null));
    }

    @Test
    void updatePhotoStoresPath() throws Exception {
        assertEquals("foto.png", useCase.updatePhoto(id, "foto.png").getPhotoPath());
        assertThrows(EntityNotFoundException.class, () -> useCase.updatePhoto(999, "x.png"));
    }
}
