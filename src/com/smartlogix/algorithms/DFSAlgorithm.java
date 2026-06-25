package com.smartlogix.algorithms;

import java.util.*;

public class DFSAlgorithm {
    public static class DFSResult {
        public List<String> traversalOrder = new ArrayList<>();
        public List<String> path = new ArrayList<>();
        public boolean pathFound = false;
    }

    public static DFSResult runDFS(GraphNetwork graph, String startNode, String destNode) {
        DFSResult result = new DFSResult();
        Map<String, List<GraphNetwork.Edge>> adjList = graph.getAdjList();
        
        if (!adjList.containsKey(startNode)) {
            return result;
        }

        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();
        dfsHelper(startNode, destNode, visited, parent, result, adjList);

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

    private static void dfsHelper(String curr, String dest, Set<String> visited, Map<String, String> parent, DFSResult result, Map<String, List<GraphNetwork.Edge>> adjList) {
        if (result.pathFound) return;

        visited.add(curr);
        result.traversalOrder.add(curr);

        if (curr.equals(dest)) {
            result.pathFound = true;
            return;
        }

        for (GraphNetwork.Edge edge : adjList.get(curr)) {
            if (!visited.contains(edge.destination)) {
                parent.put(edge.destination, curr);
                dfsHelper(edge.destination, dest, visited, parent, result, adjList);
                if (result.pathFound) return;
            }
        }
    }
}
