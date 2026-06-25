package com.smartlogix.algorithms;

import java.util.*;

public class GraphNetwork {
    private Map<String, List<Edge>> adjList;

    public static class Edge {
        public String destination;
        public double weight;

        public Edge(String destination, double weight) {
            this.destination = destination;
            this.weight = weight;
        }
    }

    public GraphNetwork() {
        this.adjList = new HashMap<>();
    }

    public void addEdge(String source, String destination, double weight) {
        adjList.putIfAbsent(source, new ArrayList<>());
        adjList.putIfAbsent(destination, new ArrayList<>());
        
        // Undirected graph for routing
        adjList.get(source).add(new Edge(destination, weight));
        adjList.get(destination).add(new Edge(source, weight));
    }

    public void clear() {
        adjList.clear();
    }

    public Map<String, List<Edge>> getAdjList() {
        return adjList;
    }
}
