package com.amkcrm.models;

import java.time.LocalDateTime;

public class Client {
    private int id;
    private String name;
    private String phone;
    private String address;
    private LocalDateTime createdAt;

    public Client(int id, String name, String phone, String address, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.createdAt = createdAt;
    }

    public Client(String name, String phone, String address) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.createdAt = LocalDateTime.now();
    }

    // геттеры и сеттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
}