package com.smartlogix.algorithms;

import com.smartlogix.model.Shipment;
import java.util.ArrayList;
import java.util.List;

public class HeapSortAlgorithm {
    public static List<Shipment> sort(List<Shipment> shipments) {
        if (shipments == null || shipments.size() <= 1) {
            return shipments;
        }
        List<Shipment> list = new ArrayList<>(shipments);
        int n = list.size();

        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(list, n, i);
        }

        for (int i = n - 1; i > 0; i--) {
            Shipment temp = list.get(0);
            list.set(0, list.get(i));
            list.set(i, temp);
            heapify(list, i, 0);
        }
        return list;
    }

    private static void heapify(List<Shipment> list, int n, int i) {
        int smallest = i; 
        int l = 2 * i + 1;
        int r = 2 * i + 2;

        if (l < n && list.get(l).getPriority() < list.get(smallest).getPriority()) {
            smallest = l;
        }

        if (r < n && list.get(r).getPriority() < list.get(smallest).getPriority()) {
            smallest = r;
        }

        if (smallest != i) {
            Shipment swap = list.get(i);
            list.set(i, list.get(smallest));
            list.set(smallest, swap);
            heapify(list, n, smallest);
        }
    }
}
