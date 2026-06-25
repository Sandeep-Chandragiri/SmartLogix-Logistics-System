package com.smartlogix.algorithms;

import com.smartlogix.model.Shipment;
import java.util.ArrayList;
import java.util.List;

public class MergeSortAlgorithm {
    public static List<Shipment> sort(List<Shipment> shipments) {
        if (shipments == null || shipments.size() <= 1) {
            return shipments;
        }
        List<Shipment> list = new ArrayList<>(shipments);
        mergeSort(list, 0, list.size() - 1);
        return list;
    }

    private static void mergeSort(List<Shipment> list, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(list, left, mid);
            mergeSort(list, mid + 1, right);
            merge(list, left, mid, right);
        }
    }

    private static void merge(List<Shipment> list, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        List<Shipment> L = new ArrayList<>(n1);
        List<Shipment> R = new ArrayList<>(n2);

        for (int i = 0; i < n1; ++i) L.add(list.get(left + i));
        for (int j = 0; j < n2; ++j) R.add(list.get(mid + 1 + j));

        int i = 0, j = 0;
        int k = left;
        while (i < n1 && j < n2) {
            if (L.get(i).getShipmentId().compareTo(R.get(j).getShipmentId()) <= 0) {
                list.set(k, L.get(i));
                i++;
            } else {
                list.set(k, R.get(j));
                j++;
            }
            k++;
        }

        while (i < n1) {
            list.set(k, L.get(i));
            i++;
            k++;
        }

        while (j < n2) {
            list.set(k, R.get(j));
            j++;
            k++;
        }
    }
}
