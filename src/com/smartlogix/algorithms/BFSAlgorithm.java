package com.smartlogix.algorithms;

import java.util.*;

public class BFSAlgorithm {
    public static class BFSResult {
        public List<String> traversalOrder = new ArrayList<>();
        public List<String> path = new ArrayList<>();
        public boolean pathFound = false;
    }

    public static BFSResult runBFS(GraphNetwork graph, String startNode, String destNode) {
        BFSResult result = new BFSResult();
        Map<String, List<GraphNetwork.Edge>> adjList = graph.getAdjList();
        
        if (!adjList.containsKey(startNode)) {
            return result;
        }

        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        Map<String, String> parent = new HashMap<>();

        visited.add(startNode);
        queue.add(startNode);

        while (!queue.isEmpty()) {
            String curr = queue.poll();
            result.traversalOrder.add(curr);

            if (curr.equals(destNode)) {
                result.pathFound = true;
                break;
            }

            for (GraphNetwork.Edge edge : adjList.get(curr)) {
                if (!visited.contains(edge.destination)) {
                    visited.add(edge.destination);
                    parent.put(edge.destination, curr);
                    queue.add(edge.destination);
                }
            }
        }

        if (result.pathFound) {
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
