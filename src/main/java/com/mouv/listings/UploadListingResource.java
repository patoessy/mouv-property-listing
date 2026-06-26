package com.mouv.listings;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

@Path("listing")
public class UploadListingResource {

    @Inject PropertyListingService listingService;

    @POST
    @Path("{userId}")
    public Response uploadListing(PropertyListing listing, @PathParam("{userId}") String userId){
        var createdListing = listingService.save(listing, userId);
        return Response.status(201).entity(createdListing).build();
    }
}
