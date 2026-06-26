package com.mouv.listings;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@ServerEndpoint("/listing/{userId}")
public class ProductListingWebSocker {

    @Inject
    PropertyListingService listingService;

    Map<String, Session> sessions = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId){
        sessions.put(userId, session);
        broadcast("connected", userId);
    }

    @OnMessage
    public void onMessage(String message, @PathParam("userId") String userId){
        var session = sessions.get(userId);
        String queryString = session.getRequestURI().getQuery();

        if (queryString != null) {
            // 2. Parse the query parameters into a map
            Map<String, String> queryParams = Arrays.stream(queryString.split("&"))
                    .map(param -> param.split("="))
                    .collect(Collectors.toMap(
                            part -> part[0],
                            part -> part.length > 1 ? part[1] : ""
                    ));
            var listings = listingService.searchProperty(queryParams.get("searchTerm"));
            broadcast(listings);
        }
        var listings = listingService.listAll();
        broadcast(listings);
    }

    private void broadcast(List<PropertyListing> listings) {
        try {
            var listingJson = new ObjectMapper().writeValueAsString(listings);
            sessions.values().forEach(s -> {
                sendMessage(listingJson, s);
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private void broadcast(List<PropertyListing> listings, String userId) {
        try {
            var listingJson = new ObjectMapper().writeValueAsString(listings);
            var session = sessions.get(userId);
            sendMessage(listingJson, session);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private void broadcast(String message) {
            sessions.values().forEach(s -> {
                sendMessage(message, s);
            });
    }

    private void broadcast(String message, String userId) {
        Session session = sessions.get(userId);
        sendMessage(message, session);
    }

    private void sendMessage(String message, Session session) {
        session.getAsyncRemote().sendObject(message, result ->  {
            if (result.getException() != null) {
                System.out.println("Unable to send message: " + result.getException());
            }
        });
    }
}
