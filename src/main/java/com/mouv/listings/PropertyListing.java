package com.mouv.listings;

import io.quarkus.mongodb.panache.PanacheMongoEntity;
import io.quarkus.mongodb.panache.common.MongoEntity;
import org.mouv.users.model.UserEntity;

import java.util.UUID;

@MongoEntity(database = "mouv", collection = "property")
public class PropertyListing extends PanacheMongoEntity {
    public UUID propertyId;
    public String name;
    public String city;
    public String landMark;
    public UserEntity owner;
    public double latitude;
    public double longitude;

    public static PropertyListing saveProperty(PropertyListing propertyListing){
        PropertyListing.persist(propertyListing);
        return propertyListing;
    }
}
