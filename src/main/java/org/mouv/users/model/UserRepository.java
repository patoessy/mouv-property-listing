package org.mouv.users.model;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface UserRepository {
    public void saveUser(UserEntity userEntity);
    public void deleteUser(UserEntity userEntity);
    public void editUser(UserEntity newUser);
    public CompletableFuture<Optional<UserEntity>> findUserById(String userId);
    public CompletableFuture<List<UserEntity>> getAllUsers();
    public CompletableFuture<List<UserEntity>> getUsersByStatus(UserStatus userStatus);
    public CompletableFuture<Optional<UserEntity>> getUserByEmail(String userEmail);
}
