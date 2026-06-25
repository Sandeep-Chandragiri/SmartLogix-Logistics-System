package com.smartlogix.algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LongestIncreasingSubsequence {
    public static class Result {
        public List<Integer> sequence = new ArrayList<>();
        public int length = 0;
    }

    public static Result run(int[] arr) {
        Result res = new Result();
        if (arr == null || arr.length == 0) return res;

        int n = arr.length;
        int[] dp = new int[n];
        int[] parent = new int[n];

        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            parent[i] = -1;
        }

        int maxLength = 1;
        int bestEnd = 0;

        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (arr[i] > arr[j] && dp[i] < dp[j] + 1) {
                    dp[i] = dp[j] + 1;
                    parent[i] = j;
                }
            }
            if (dp[i] > maxLength) {
                maxLength = dp[i];
                bestEnd = i;
            }
        }

        res.length = maxLength;
        int curr = bestEnd;
        while (curr != -1) {
            res.sequence.add(arr[curr]);
            curr = parent[curr];
        }
        Collections.reverse(res.sequence);

        return res;
    }
}
