package com.example.atm;

import static spark.Spark.*;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

 import com.google.gson.GsonBuilder;
import java.time.LocalDateTime;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;

public class ATMWebApp {

    public static void main(String[] args) {
        port(8080);                 
        staticFileLocation("/public"); 

        BankServer bankServer = new BankServer();
        Map<String, String> sessions = new ConcurrentHashMap<>();
       
// ...

Gson gson = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class,
                (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                        new com.google.gson.JsonPrimitive(
                                src.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                        )
        )
        .registerTypeAdapter(LocalDateTime.class,
                (JsonDeserializer<LocalDateTime>) (json, type, context) ->
                        LocalDateTime.parse(
                                json.getAsJsonPrimitive().getAsString(),
                                java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME
                        )
        )
        .create();


        post("/api/login", (req, res) -> {
            res.type("application/json");
            JsonObject body = gson.fromJson(req.body(), JsonObject.class);
            String card = body.get("cardNumber").getAsString();
            String pin = body.get("pin").getAsString();

            Map<String, Object> response = new HashMap<>();

            if (!bankServer.isValidCard(card)) {
                response.put("success", false);
                response.put("message", "Invalid card number");
                return gson.toJson(response);
            }

            if (!bankServer.verifyPIN(card, pin)) {
                response.put("success", false);
                response.put("message", "Wrong PIN");
                return gson.toJson(response);
            }

            String sessionId = UUID.randomUUID().toString();
            sessions.put(sessionId, card);

            response.put("success", true);
            response.put("message", "Login successful");
            response.put("sessionId", sessionId);
            response.put("holderName", bankServer.getAccountHolderName(card));
            return gson.toJson(response);
        });

        spark.Route needSession = (req, res) -> {
            res.type("application/json");
            String sessionId = req.queryParams("sessionId");
            Map<String, Object> resp = new HashMap<>();
            if (sessionId == null || !sessions.containsKey(sessionId)) {
                resp.put("success", false);
                resp.put("message", "Invalid or expired session. Please login again.");
                return gson.toJson(resp);
            }
            return null;
        };

        get("/api/balance", (req, res) -> {
            String error = (String) needSession.handle(req, res);
            if (error != null) return error;

            String card = sessions.get(req.queryParams("sessionId"));
            double bal = bankServer.getBalance(card);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("balance", bal);
            return gson.toJson(resp);
        });

        post("/api/withdraw", (req, res) -> {
            res.type("application/json");

            JsonObject body = gson.fromJson(req.body(), JsonObject.class);
            String sessionId = body.get("sessionId").getAsString();
            Map<String, Object> resp = new HashMap<>();

            String card = sessions.get(sessionId);
            if (card == null) {
                resp.put("success", false);
                resp.put("message", "Session expired. Please login again.");
                return gson.toJson(resp);
            }

            double amount = body.get("amount").getAsDouble();
            if (amount <= 0) {
                resp.put("success", false);
                resp.put("message", "Amount must be positive.");
                return gson.toJson(resp);
            }

            boolean ok = bankServer.withdraw(card, amount);
            if (ok) {
                resp.put("success", true);
                resp.put("message", "Please collect your cash: ₹" + amount);
                resp.put("balance", bankServer.getBalance(card));
            } else {
                resp.put("success", false);
                resp.put("message", "Insufficient balance.");
                resp.put("balance", bankServer.getBalance(card));
            }

            return gson.toJson(resp);
        });

        post("/api/fastcash", (req, res) -> {
            res.type("application/json");
            JsonObject body = gson.fromJson(req.body(), JsonObject.class);
            String sessionId = body.get("sessionId").getAsString();
            Map<String, Object> resp = new HashMap<>();

            String card = sessions.get(sessionId);
            if (card == null) {
                resp.put("success", false);
                resp.put("message", "Session expired. Please login again.");
                return gson.toJson(resp);
            }

            double amount = 1000.0;
            boolean ok = bankServer.withdraw(card, amount);
            if (ok) {
                resp.put("success", true);
                resp.put("message", "Fast cash success. Collected ₹" + amount);
                resp.put("balance", bankServer.getBalance(card));
            } else {
                resp.put("success", false);
                resp.put("message", "Insufficient balance.");
                resp.put("balance", bankServer.getBalance(card));
            }
            return gson.toJson(resp);
        });

        post("/api/changepin", (req, res) -> {
            res.type("application/json");
            JsonObject body = gson.fromJson(req.body(), JsonObject.class);
            String sessionId = body.get("sessionId").getAsString();
            String oldPin = body.get("oldPin").getAsString();
            String newPin = body.get("newPin").getAsString();

            Map<String, Object> resp = new HashMap<>();

            String card = sessions.get(sessionId);
            if (card == null) {
                resp.put("success", false);
                resp.put("message", "Session expired. Please login again.");
                return gson.toJson(resp);
            }

            if (!bankServer.verifyPIN(card, oldPin)) {
                resp.put("success", false);
                resp.put("message", "Old PIN incorrect.");
                return gson.toJson(resp);
            }

            boolean changed = bankServer.changePIN(card, newPin);
            resp.put("success", changed);
            resp.put("message", changed ? "PIN changed successfully." : "Failed to change PIN.");
            return gson.toJson(resp);
        });

        // ---------- MINI STATEMENT ----------
        // 
        get("/api/ministatement", (req, res) -> {
        res.type("application/json");
        String sessionId = req.queryParams("sessionId");

        Map<String, Object> resp = new HashMap<>();
        String card = sessions.get(sessionId);

        if (card == null) {
            resp.put("success", false);
            resp.put("message", "Session expired. Please login again.");
        return gson.toJson(resp);
    }

        String accNo = bankServer.getAccountNumberForCard(card);
        List<Transaction> list = bankServer.getMiniStatement(accNo);

        resp.put("success", true);
        resp.put("transactions", list); // returns full JSON objects
        return gson.toJson(resp); 
        });


        System.out.println("ATM Web App running at http://localhost:8080");
    }
}
