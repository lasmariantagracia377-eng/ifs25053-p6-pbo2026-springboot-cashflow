package org.delcom.ifs25053springbootcashflow.usecase;

import org.delcom.ifs25053springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import java.util.List;

public class UserUseCase {
    private final IUserRepository users;

    public UserUseCase(IUserRepository users) { this.users = users; }

    public List<User> listUsers() { return users.findAll(); }

    public User getUser(int id) throws EntityNotFoundException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User user = getUser(id);
        String name = Rules.clean(fullName);
        if (name.isEmpty()) throw new ValidationException("Nama lengkap wajib diisi");
        String hash = user.passwordHash();
        if (newPassword != null && !newPassword.isBlank()) {
            Rules.password(newPassword);
            hash = PasswordHasher.hash(newPassword);
        }
        return users.save(user.withProfile(name, hash));
    }

    public User updatePhoto(int id, String photoPath) throws EntityNotFoundException {
        return users.save(getUser(id).withPhoto(photoPath));
    }
}