package org.delcom.ifs25053springbootcashflow.usecase;

import org.delcom.ifs25053springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25053springbootcashflow.domain.entity.Role;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;

public class AuthUseCase {
    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) { this.users = users; }

    public User register(String username, String password, String fullName) throws DomainException {
        String u = Rules.clean(username);
        String n = Rules.clean(fullName);
        if (u.length() < 3) throw new ValidationException("Username minimal 3 karakter");
        if (n.isEmpty()) throw new ValidationException("Nama lengkap wajib diisi");
        Rules.password(password);
        if (users.findByUsername(u).isPresent()) throw new ValidationException("Username sudah dipakai");
        return users.create(u, PasswordHasher.hash(password), n, Role.USER);
    }

    public User login(String username, String password) throws DomainException {
        User user = users.findByUsername(Rules.clean(username))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
        if (password == null || !PasswordHasher.matches(password, user.passwordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        return user;
    }

    public void ensureRootAdmin(String username, String password) {
        String u = Rules.clean(username);
        if (users.findByUsername(u).isEmpty()) {
            users.create(u, PasswordHasher.hash(password), "Administrator", Role.ADMIN);
        }
    }
}