package com.mouv.listings;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.mouv.users.model.UserService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PropertyListingService {

    @Inject
    UserService userService;

    public PropertyListing save(PropertyListing propertyListing, String userId){
        var user = userService.getUserById(userId);
        propertyListing.propertyId= UUID.randomUUID();
        propertyListing.owner = user;
        PropertyListing.persist(propertyListing);
        return propertyListing;
    }

    public Optional<PropertyListing> findById(UUID propertyId){
        Optional<PropertyListing> propertyListing = PropertyListing
                .find("propertyId", propertyId).firstResultOptional();
        return propertyListing;
    }

    public List<PropertyListing> searchProperty(String searchTerm) {
        return PropertyListing.list("{'$text': {'$search': ?1}}", searchTerm);
    }

    public List<PropertyListing> listAll() {
        return PropertyListing.listAll();
    }
}
