package com.example.notify;

import java.util.List;

/**
 * Aggregated outcome of dispatching one notification across one or more
 * channels.
 */
public record DispatchResult(List<Delivery> deliveries) {

    public DispatchResult {
        deliveries = List.copyOf(deliveries);
    }

    /** True when at least one delivery was attempted and all of them succeeded. */
    public boolean allSucceeded() {
        return !deliveries.isEmpty() && deliveries.stream().allMatch(Delivery::success);
    }

    /** True when at least one delivery succeeded. */
    public boolean anySucceeded() {
        return deliveries.stream().anyMatch(Delivery::success);
    }

    public List<Delivery> successes() {
        return deliveries.stream().filter(Delivery::success).toList();
    }

    public List<Delivery> failures() {
        return deliveries.stream().filter(delivery -> !delivery.success()).toList();
    }

    /** Prints a human-readable per-channel summary. */
    public void printSummary() {
        for (Delivery delivery : deliveries) {
            if (delivery.success()) {
                System.out.printf("  [OK]   %-5s%n", delivery.channel());
            } else {
                System.out.printf("  [FAIL] %-5s %s%n", delivery.channel(), delivery.error());
            }
        }
    }
}
