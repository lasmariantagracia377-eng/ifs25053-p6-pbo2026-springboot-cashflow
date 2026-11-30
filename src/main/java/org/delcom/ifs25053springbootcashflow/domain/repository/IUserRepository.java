package org.delcom.ifs25053springbootcashflow.domain.repository;

import org.delcom.ifs25053springbootcashflow.domain.entity.Role;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {
    User create(String username, String passwordHash, String fullName, Role role);
    Optional<User> findByUsername(String username);
}