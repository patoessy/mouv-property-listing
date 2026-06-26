package org.mouv.users.model;

import com.google.firebase.database.*;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@ApplicationScoped
public class FirebaseUserRepository implements UserRepository {

    private DatabaseReference dbReference;

    @Inject
    FirebaseDatabase database;

    @Inject
    ExecutorService executorService;

    @PostConstruct
    public void init(){
        dbReference = database.getReference("users_db");
    }

    @Override
    public void saveUser(UserEntity userEntity) {
        dbReference.push().setValueAsync(userEntity)
                .addListener(()->{

                }, executorService);
    }

    @Override
    public void deleteUser(UserEntity userEntity) {
        dbReference.child(userEntity.id.toString())
                .removeValueAsync()
                .addListener(()->{
                    //deleted
                }, executorService);
    }

    @Override
    public void editUser(UserEntity updatedUser) {
        dbReference.child(updatedUser.id.toString()).setValueAsync(updatedUser)
                .addListener(()->{}, executorService);
    }

    @Override
    public CompletableFuture<Optional<UserEntity>> findUserById(String userId) {
        CompletableFuture<Optional<UserEntity>> future = new CompletableFuture<>();
        dbReference.child(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        UserEntity userEntity = snapshot.getValue(UserEntity.class);
                        future.complete(Optional.of(userEntity));
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        future.completeExceptionally(error.toException());
                    }
                });
        return future;
    }

    @Override
    public CompletableFuture<List<UserEntity>> getAllUsers() {
        CompletableFuture<List<UserEntity>> future = new CompletableFuture<>();
        dbReference.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        List<UserEntity> users = new ArrayList<>();
                        for(DataSnapshot dataSnapshot: snapshot.getChildren()){
                            UserEntity user = dataSnapshot.getValue(UserEntity.class);
                            users.add(user);
                        }
                        future.complete(users);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        future.completeExceptionally(error.toException());
                    }
                });
        return future;
    }

    @Override
    public CompletableFuture<List<UserEntity>> getUsersByStatus(UserStatus userStatus) {
        Query query = dbReference.orderByChild("status").equalTo(userStatus.name());
        CompletableFuture<List<UserEntity>> future = new CompletableFuture<>();
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<UserEntity> users = new ArrayList<>();
                for(DataSnapshot dataSnapshot: snapshot.getChildren()){
                    UserEntity user = dataSnapshot.getValue(UserEntity.class);
                    users.add(user);
                }
                future.complete(users);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                future.completeExceptionally(error.toException());
            }
        });
        return future;
    }

    @Override
    public CompletableFuture<Optional<UserEntity>> getUserByEmail(String userEmail) {
        Query query = dbReference.orderByChild("email").equalTo(userEmail);
        CompletableFuture<Optional<UserEntity>> future = new CompletableFuture<>();
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                    UserEntity user = snapshot.getValue(UserEntity.class);
                future.complete(Optional.of(user));
            }

            @Override
            public void onCancelled(DatabaseError error) {
                future.completeExceptionally(error.toException());
            }
        });
        return future;
    }
}
