package com.smartlogix.algorithms;

import com.smartlogix.model.Shipment;
import java.util.ArrayList;
import java.util.List;

public class RadixSortAlgorithm {
    public static List<Shipment> sort(List<Shipment> shipments) {
        if (shipments == null || shipments.size() <= 1) {
            return shipments;
        }
        List<Shipment> list = new ArrayList<>(shipments);
        
        int max = getMaxNumericPart(list);
        for (int exp = 1; max / exp > 0; exp *= 10) {
            countSort(list, exp);
        }
        return list;
    }

    public static int getNumericPart(String shipmentId) {
        try {
            return Integer.parseInt(shipmentId.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static int getMaxNumericPart(List<Shipment> list) {
        int mx = getNumericPart(list.get(0).getShipmentId());
        for (int i = 1; i < list.size(); i++) {
            int val = getNumericPart(list.get(i).getShipmentId());
            if (val > mx) {
                mx = val;
            }
        }
        return mx;
    }

    private static void countSort(List<Shipment> list, int exp) {
        int n = list.size();
        List<Shipment> output = new ArrayList<>(n);
        for (int i = 0; i < n; i++) output.add(null);
        int[] count = new int[10];

        for (int i = 0; i < n; i++) {
            count[(getNumericPart(list.get(i).getShipmentId()) / exp) % 10]++;
        }

        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }

        for (int i = n - 1; i >= 0; i--) {
            int index = (getNumericPart(list.get(i).getShipmentId()) / exp) % 10;
            output.set(count[index] - 1, list.get(i));
            count[index]--;
        }

        for (int i = 0; i < n; i++) {
            list.set(i, output.get(i));
        }
    }
}
