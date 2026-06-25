package com.smartlogix.algorithms;

import java.util.*;

public class FloydWarshallAlgorithm {
    public static class FloydWarshallResult {
        public List<String> nodes = new ArrayList<>();
        public double[][] distMatrix;
    }

    public static FloydWarshallResult runFloydWarshall(GraphNetwork graph) {
        FloydWarshallResult result = new FloydWarshallResult();
        Map<String, List<GraphNetwork.Edge>> adjList = graph.getAdjList();

        result.nodes = new ArrayList<>(adjList.keySet());
        Collections.sort(result.nodes); // Sort alphabetically for presentation
        int V = result.nodes.size();

        result.distMatrix = new double[V][V];

        // Initialize matrix
        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) {
                if (i == j) {
                    result.distMatrix[i][j] = 0.0;
                } else {
                    result.distMatrix[i][j] = Double.MAX_VALUE;
                }
            }
        }

        // Add edges to matrix
        for (int i = 0; i < V; i++) {
            String u = result.nodes.get(i);
            for (GraphNetwork.Edge edge : adjList.get(u)) {
                int j = result.nodes.indexOf(edge.destination);
                if (j != -1) {
                    result.distMatrix[i][j] = edge.weight;
                }
            }
        }

        // Floyd-Warshall DP
        for (int k = 0; k < V; k++) {
            for (int i = 0; i < V; i++) {
                for (int j = 0; j < V; j++) {
                    if (result.distMatrix[i][k] != Double.MAX_VALUE && result.distMatrix[k][j] != Double.MAX_VALUE) {
                        if (result.distMatrix[i][k] + result.distMatrix[k][j] < result.distMatrix[i][j]) {
                            result.distMatrix[i][j] = result.distMatrix[i][k] + result.distMatrix[k][j];
                        }
                    }
                }
            }
        }

        return result;
    }
}
