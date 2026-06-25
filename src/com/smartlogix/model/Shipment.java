package com.smartlogix.model;

public class Shipment {
    private String shipmentId;
    private String customerName;
    private String source;
    private String destination;
    private String status;
    private int priority;
    private int rank;

    public Shipment(String shipmentId, String customerName, String source, String destination, String status) {
        this(shipmentId, customerName, source, destination, status, 3); // Default Medium priority
    }

    public Shipment(String shipmentId, String customerName, String source, String destination, String status, int priority) {
        this.shipmentId = shipmentId;
        this.customerName = customerName;
        this.source = source;
        this.destination = destination;
        this.status = status;
        this.priority = priority;
    }

    public String getShipmentId() { return shipmentId; }
    public void setShipmentId(String shipmentId) { this.shipmentId = shipmentId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
}
