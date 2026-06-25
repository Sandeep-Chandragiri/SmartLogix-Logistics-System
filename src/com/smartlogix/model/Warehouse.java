package com.smartlogix.model;

public class Warehouse {
    private String warehouseId;
    private String warehouseName;
    private String city;

    public Warehouse(String warehouseId, String warehouseName, String city) {
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.city = city;
    }

    public String getWarehouseId() { return warehouseId; }
    public void setWarehouseId(String warehouseId) { this.warehouseId = warehouseId; }

    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String warehouseName) { this.warehouseName = warehouseName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
