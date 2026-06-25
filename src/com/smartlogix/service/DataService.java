package com.smartlogix.service;

import com.smartlogix.model.Product;
import com.smartlogix.model.Route;
import com.smartlogix.model.Shipment;
import com.smartlogix.model.Warehouse;

import java.util.ArrayList;
import java.util.List;

import com.smartlogix.algorithms.AVLInventoryTree;
import com.smartlogix.algorithms.BSTShipmentTree;
import com.smartlogix.algorithms.BTreeWarehouseIndex;
import com.smartlogix.algorithms.BPlusTreeIndex;
import com.smartlogix.algorithms.SegmentTreeAnalytics;
import com.smartlogix.algorithms.FenwickTreeAnalytics;
import com.smartlogix.algorithms.GraphNetwork;

public class DataService {
    private BSTShipmentTree shipmentTree;
    private AVLInventoryTree inventoryTree;
    private BTreeWarehouseIndex warehouseTree;
    private BPlusTreeIndex<String, Warehouse> bPlusWarehouse;
    private BPlusTreeIndex<Integer, Product> bPlusProduct;
    private SegmentTreeAnalytics segmentTree;
    private FenwickTreeAnalytics fenwickTree;
    private GraphNetwork graphNetwork;
    private List<Route> routes;
    private List<Shipment> rawShipments;

    public DataService() {
        shipmentTree = new BSTShipmentTree();
        inventoryTree = new AVLInventoryTree();
        warehouseTree = new BTreeWarehouseIndex(3); // Degree 3
        bPlusWarehouse = new BPlusTreeIndex<>(4); // Order 4
        bPlusProduct = new BPlusTreeIndex<>(4);
        routes = new ArrayList<>();
        rawShipments = new ArrayList<>();
        graphNetwork = new GraphNetwork();

        initializeData();
    }

    private void initializeData() {
        // Sample Warehouses
        Warehouse w1 = new Warehouse("W001", "Central Hub", "New York");
        Warehouse w2 = new Warehouse("W002", "West Coast Hub", "Los Angeles");
        Warehouse w3 = new Warehouse("W003", "Midwest Hub", "Chicago");
        Warehouse w4 = new Warehouse("W004", "Southern Hub", "Houston");

        warehouseTree.insertWarehouse(w1);
        warehouseTree.insertWarehouse(w2);
        warehouseTree.insertWarehouse(w3);
        warehouseTree.insertWarehouse(w4);

        bPlusWarehouse.insert(w1.getWarehouseId(), w1);
        bPlusWarehouse.insert(w2.getWarehouseId(), w2);
        bPlusWarehouse.insert(w3.getWarehouseId(), w3);
        bPlusWarehouse.insert(w4.getWarehouseId(), w4);

        // Sample Inventory
        Product p1 = new Product("P100", "Laptops", 500);
        Product p2 = new Product("P101", "Smartphones", 1200);
        Product p3 = new Product("P102", "Monitors", 300);
        Product p4 = new Product("P103", "Keyboards", 800);

        inventoryTree.insertProduct(p1);
        inventoryTree.insertProduct(p2);
        inventoryTree.insertProduct(p3);
        inventoryTree.insertProduct(p4);

        bPlusProduct.insert(p1.getQuantity(), p1);
        bPlusProduct.insert(p2.getQuantity(), p2);
        bPlusProduct.insert(p3.getQuantity(), p3);
        bPlusProduct.insert(p4.getQuantity(), p4);

        // Sample Shipments
        addShipment(new Shipment("SHP-903", "Nexus Ltd", "Chicago", "Chennai", "Delivered", 2));
        addShipment(new Shipment("SHP-904", "Stark Ind", "Houston", "Bengaluru", "In Transit", 4));
        addShipment(new Shipment("SHP-901", "Acme Corp", "New York", "Hyderabad", "In Transit", 5));
        addShipment(new Shipment("SHP-902", "Global Tech", "Los Angeles", "Mumbai", "Pending", 3));

        // Sample Routes
        routes.add(new Route("New York", "Chicago", 790.5));
        routes.add(new Route("Chicago", "Los Angeles", 2015.3));
        routes.add(new Route("Los Angeles", "Houston", 1547.8));
        routes.add(new Route("Houston", "New York", 1628.4));
        routes.add(new Route("New York", "Los Angeles", 2789.1));

        rebuildGraph();

        // Initialize Segment and Fenwick Trees
        int[] dailyDeliveries = { 20, 25, 30, 15, 35, 20, 30 };
        segmentTree = new SegmentTreeAnalytics(dailyDeliveries);

        int[] inventoryMovements = { 5, 4, -2, 6, 3, 2 };
        fenwickTree = new FenwickTreeAnalytics(inventoryMovements);
    }

    public List<Shipment> getShipments() {
        return rawShipments;
    }

    public List<Product> getInventory() {
        return inventoryTree.inorderTraversal();
    }

    public BSTShipmentTree getShipmentTree() {
        return shipmentTree;
    }

    public AVLInventoryTree getInventoryTree() {
        return inventoryTree;
    }

    public BTreeWarehouseIndex getWarehouseTree() {
        return warehouseTree;
    }

    public BPlusTreeIndex<String, Warehouse> getBPlusWarehouse() {
        return bPlusWarehouse;
    }

    public BPlusTreeIndex<Integer, Product> getBPlusProduct() {
        return bPlusProduct;
    }

    public SegmentTreeAnalytics getSegmentTree() {
        return segmentTree;
    }

    public FenwickTreeAnalytics getFenwickTree() {
        return fenwickTree;
    }

    public GraphNetwork getGraphNetwork() {
        return graphNetwork;
    }

    public List<Warehouse> getWarehouses() {
        return warehouseTree.displayWarehouses();
    }

    public List<Route> getRoutes() {
        return routes;
    }

    public void rebuildGraph() {
        graphNetwork.clear();
        for (Route r : routes) {
            graphNetwork.addEdge(r.getSource(), r.getDestination(), r.getDistance());
        }
    }

    public void addRoute(Route route) {
        routes.add(route);
        rebuildGraph();
    }

    public boolean deleteRoute(String source, String destination) {
        boolean removed = routes.removeIf(
                r -> r.getSource().equalsIgnoreCase(source) && r.getDestination().equalsIgnoreCase(destination));
        if (removed) {
            rebuildGraph();
        }
        return removed;
    }

    public void updateRoute(int index, Route newRoute) {
        if (index >= 0 && index < routes.size()) {
            routes.set(index, newRoute);
            rebuildGraph();
        }
    }

    public boolean addProduct(Product p) {
        if (inventoryTree.searchProduct(p.getProductId()) != null) {
            return false; // Prevent duplicate insertion
        }
        inventoryTree.insertProduct(p);
        bPlusProduct.insert(p.getQuantity(), p);
        return true;
    }

    public void addShipment(Shipment s) {
        shipmentTree.insertShipment(s);
        rawShipments.add(s);
        recalculateShipmentRanks();
    }

    public void removeShipment(String id) {
        shipmentTree.deleteShipment(id);
        rawShipments.removeIf(s -> s.getShipmentId().equalsIgnoreCase(id));
        recalculateShipmentRanks();
    }

    public com.smartlogix.algorithms.DijkstraAlgorithm.ShortestPathResult runDijkstra(String start, String dest) {
        return com.smartlogix.algorithms.DijkstraAlgorithm.runDijkstra(graphNetwork, start, dest);
    }

    public com.smartlogix.algorithms.BellmanFordAlgorithm.BellmanFordResult runBellmanFord(String start, String dest) {
        return com.smartlogix.algorithms.BellmanFordAlgorithm.runBellmanFord(graphNetwork, start, dest);
    }

    public com.smartlogix.algorithms.FloydWarshallAlgorithm.FloydWarshallResult runFloydWarshall() {
        return com.smartlogix.algorithms.FloydWarshallAlgorithm.runFloydWarshall(graphNetwork);
    }

    public List<Shipment> getMergeSortedShipments() {
        return com.smartlogix.algorithms.MergeSortAlgorithm.sort(getShipments());
    }

    public List<Shipment> getQuickSortedShipments() {
        return com.smartlogix.algorithms.QuickSortAlgorithm.sort(getShipments());
    }

    public List<Shipment> getHeapSortedShipments() {
        return com.smartlogix.algorithms.HeapSortAlgorithm.sort(getShipments());
    }

    public List<Shipment> getRadixSortedShipments() {
        return com.smartlogix.algorithms.RadixSortAlgorithm.sort(getShipments());
    }

    public void recalculateShipmentRanks() {
        List<Shipment> sorted = com.smartlogix.algorithms.HeapSortAlgorithm.sort(getShipments());
        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setRank(i + 1);
        }
    }
}
