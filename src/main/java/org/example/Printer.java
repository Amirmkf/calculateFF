package org.example;

import java.util.*;

/**
 * چاپ مجموعه‌ها (اولویت‌بندی‌شده)
 */
public class Printer {

    /**
     * چاپ یک دیکشنری از نوع:
     * KEY -> Set(...)
     * با فرمت استاندارد:
     * TITLE(KEY) = { 'a', 'b', ... }
     */
    private static void printSetMap(String title, Map<String, Set<String>> mapping) {
        System.out.println("--- " + title + " ---");
        for (Map.Entry<String, Set<String>> entry : mapping.entrySet()) {
            String symbol = entry.getKey();
            Set<String> values = entry.getValue();

            // مرتب‌سازی مقادیر
            List<String> sortedValues = new ArrayList<>(values);
            Collections.sort(sortedValues);

            // فرمت خروجی
            String formatted = String.join(", ", sortedValues);
            System.out.println(title + "(" + symbol + ") = { " + formatted + " }");
        }
        System.out.println();
    }

    /**
     * چاپ مجموعه‌های FIRST به فرمت استاندارد.
     */
    public static void printFirstSets(Map<String, Set<String>> first) {
        printSetMap("FIRST", first);
    }

    /**
     * چاپ مجموعه‌های FOLLOW به فرمت استاندارد.
     */
    public static void printFollowSets(Map<String, Set<String>> follow) {
        printSetMap("FOLLOW", follow);
    }
}
