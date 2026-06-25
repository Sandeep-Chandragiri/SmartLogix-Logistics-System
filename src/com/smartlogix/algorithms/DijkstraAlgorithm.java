package com.smartlogix.algorithms;

import java.util.*;

public class DijkstraAlgorithm {
    public static class ShortestPathResult {
        public List<String> path = new ArrayList<>();
        public double totalDistance = 0.0;
        public int nodesVisited = 0;
        public boolean pathFound = false;
    }

    private static class NodeRecord {
        double distance;
        String node;

        public NodeRecord(double distance, String node) {
            this.distance = distance;
            this.node = node;
        }
    }

    public static ShortestPathResult runDijkstra(GraphNetwork graph, String startNode, String destNode) {
        ShortestPathResult result = new ShortestPathResult();
        Map<String, List<GraphNetwork.Edge>> adjList = graph.getAdjList();

        if (!adjList.containsKey(startNode) || !adjList.containsKey(destNode)) {
            return result;
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        for (String node : adjList.keySet()) {
            dist.put(node, Double.MAX_VALUE);
        }
        dist.put(startNode, 0.0);

        PriorityQueue<NodeRecord> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a.distance));
        pq.add(new NodeRecord(0.0, startNode));

        Set<String> visited = new HashSet<>();

        while (!pq.isEmpty()) {
            NodeRecord current = pq.poll();
            String u = current.node;

            if (visited.contains(u)) continue;
            visited.add(u);
            result.nodesVisited++;

            if (u.equals(destNode)) {
                break; // Target reached
            }

            for (GraphNetwork.Edge edge : adjList.get(u)) {
                String v = edge.destination;
                double weight = edge.weight;

                if (!visited.contains(v) && dist.get(u) + weight < dist.get(v)) {
                    dist.put(v, dist.get(u) + weight);
                    parent.put(v, u);
                    pq.add(new NodeRecord(dist.get(v), v));
                }
            }
        }

        if (dist.get(destNode) != Double.MAX_VALUE) {
            result.pathFound = true;
            result.totalDistance = dist.get(destNode);
            String step = destNode;
            while (step != null) {
                result.path.add(step);
                step = parent.get(step);
            }
            Collections.reverse(result.path);
        }

        return result;
    }
}
