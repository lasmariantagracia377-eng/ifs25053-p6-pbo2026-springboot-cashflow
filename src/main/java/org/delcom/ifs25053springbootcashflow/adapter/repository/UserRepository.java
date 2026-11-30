package org.delcom.ifs25053springbootcashflow.adapter.repository;

import org.delcom.ifs25053springbootcashflow.domain.entity.Role;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import java.util.Optional;

public class UserRepository extends InMemoryRepository<User> implements IUserRepository {
    @Override protected int idOf(User u) { return u.id(); }

    @Override protected User withId(User u, int id) { return u.withId(id); }

    @Override
    public User create(String username, String passwordHash, String fullName, Role role) {
        return save(new User(0, username, passwordHash, fullName, role, null));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findBy(u -> u.username().equals(username)).stream().findFirst();
    }
}