package com.smartlogix.algorithms;

import com.smartlogix.model.Shipment;
import java.util.ArrayList;
import java.util.List;

public class QuickSortAlgorithm {
    public static List<Shipment> sort(List<Shipment> shipments) {
        if (shipments == null || shipments.size() <= 1) {
            return shipments;
        }
        List<Shipment> list = new ArrayList<>(shipments);
        quickSort(list, 0, list.size() - 1);
        return list;
    }

    private static void quickSort(List<Shipment> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quickSort(list, low, pi - 1);
            quickSort(list, pi + 1, high);
        }
    }

    private static int partition(List<Shipment> list, int low, int high) {
        int pivot = list.get(high).getPriority();
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            // Sort descending: highest priority first
            if (list.get(j).getPriority() >= pivot) {
                i++;
                Shipment temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }
        Shipment temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);
        return i + 1;
    }
}
