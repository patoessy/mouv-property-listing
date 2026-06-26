package org.mouv.users.model;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@ApplicationScoped
public class UserService {
    @Inject
    private UserRepository userRepository;

    public UserEntity addUser(UserEntity userEntity){
        userEntity.id = UUID.randomUUID();
        userRepository.saveUser(userEntity);
        return userEntity;
    }

    public UserAuth authenticateUser(String userEmail, String password){
        try {
            var user = userRepository.getUserByEmail(userEmail)
                    .get()
                    .orElseThrow(()->new NotFoundException("User not found Exception"));
            if(user.password.equals(password)){
                var token = UUID.randomUUID().toString().replace("-", "");
                return new UserAuth(token, new UserResponse(
                        user.id.toString(),
                        user.email,
                        user.phoneNumber,
                        user.status.name()));
            }
            throw new BadRequestException("Wrong credentials");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public void approveUser(String userId){
        try {
            var user = userRepository.findUserById(userId)
                    .get()
                    .orElseThrow(()->new NotFoundException("User not found Exception"));
            user.status = UserStatus.APPROVED;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public UserEntity getUserById(String userId){
        try {
            var user = userRepository.findUserById(userId)
                    .get()
                    .orElseThrow(()->new NotFoundException("User not found Exception"));
            return user;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public List<UserResponse> getUsers(String status){
        try{
        if(status!=null&&!status.isBlank()){
            var users = userRepository.getAllUsers().get();
            return UserResponse.fromModels(users);
        }
            UserStatus userStatus = UserStatus.fromValue(status);
            var users = userRepository.getUsersByStatus(userStatus).get();
            return UserResponse.fromModels(users);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}
