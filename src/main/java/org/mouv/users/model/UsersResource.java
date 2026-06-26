package org.mouv.users.model;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

@Path("users")
public class UsersResource {

    @Inject private UserService userService;

    @POST
    public Response addUser(@Valid UserEn        tity userEntity){
        var createdUser = userService.addUser(userEntity);
        return Response.status(201).entity(createdUser).build();
    }

    @POST
    @Path("user-approval")
    public Response getUserById(UserApprovalRequest userApprovalRequest){
        userService.approveUser(userApprovalRequest.userId());
        return Response.ok().build();
    }

    @POST
    @Path("auth")
    public Response authenticteUser(UserAuthRequest authRequest){
        var auth = userService.authenticateUser(authRequest.email(), authRequest.password());
        return Response.ok(auth).build();
    }

    @GET
    public Response getAllUsers(@QueryParam("status") String status){
        var users = userService.getUsers(status);
        return Response.ok(users).build();
    }

}
