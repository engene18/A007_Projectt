package com.amkcrm.models;

import java.sql.Timestamp;

public class Order {

    private int id;
    private int clientId;
    private String objectAddress;
    private double facadeArea;
    private boolean needsMontage;
    private boolean needsInsulation;
    private boolean installment;
    private Timestamp createdAt;

    // Полный конструктор (из БД)
    public Order(int id, int clientId, String objectAddress, double facadeArea,
                 boolean needsMontage, boolean needsInsulation, boolean installment,
                 Timestamp createdAt) {
        this.id = id;
        this.clientId = clientId;
        this.objectAddress = objectAddress;
        this.facadeArea = facadeArea;
        this.needsMontage = needsMontage;
        this.needsInsulation = needsInsulation;
        this.installment = installment;
        this.createdAt = createdAt;
    }

    // Конструктор для создания нового заказа
    public Order(int clientId, String objectAddress, double facadeArea,
                 boolean needsMontage, boolean needsInsulation, boolean installment) {
        this.clientId = clientId;
        this.objectAddress = objectAddress;
        this.facadeArea = facadeArea;
        this.needsMontage = needsMontage;
        this.needsInsulation = needsInsulation;
        this.installment = installment;
    }

    // Геттеры
    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public String getObjectAddress() { return objectAddress; }
    public double getFacadeArea() { return facadeArea; }
    public boolean isNeedsMontage() { return needsMontage; }
    public boolean isNeedsInsulation() { return needsInsulation; }
    public boolean isInstallment() { return installment; }
    public Timestamp getCreatedAt() { return createdAt; }

    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public void setObjectAddress(String objectAddress) { this.objectAddress = objectAddress; }
    public void setFacadeArea(double facadeArea) { this.facadeArea = facadeArea; }
    public void setNeedsMontage(boolean needsMontage) { this.needsMontage = needsMontage; }
    public void setNeedsInsulation(boolean needsInsulation) { this.needsInsulation = needsInsulation; }
    public void setInstallment(boolean installment) { this.installment = installment; }

    // Для отображения boolean в таблице
    public String getNeedsMontageDisplay() { return needsMontage ? "Да" : "Нет"; }
    public String getNeedsInsulationDisplay() { return needsInsulation ? "Да" : "Нет"; }
    public String getInstallmentDisplay() { return installment ? "Да" : "Нет"; }
}