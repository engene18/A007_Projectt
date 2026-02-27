package com.amkcrm.models;

import java.sql.Timestamp;

public class Order {

    private int id;
    private int clientId;
    private int managerId;
    private String area;
    private double price;
    private Timestamp createdAt;

    public Order(int id, int clientId, int managerId, String area, double price, Timestamp createdAt) {
        this.id = id;
        this.clientId = clientId;
        this.managerId = managerId;
        this.area = area;
        this.price = price;
        this.createdAt = createdAt;
    }

    public Order(int clientId, int managerId, String area, double price) {
        this.clientId = clientId;
        this.managerId = managerId;
        this.area = area;
        this.price = price;
    }

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public int getManagerId() { return managerId; }
    public String getArea() { return area; }
    public double getPrice() { return price; }
    public Timestamp getCreatedAt() { return createdAt; }
}