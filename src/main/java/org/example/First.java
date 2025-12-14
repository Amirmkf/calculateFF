package org.example;

import java.util.*;

/**
 * محاسبه FIRST sets
 */
public class First {

    public static final String EPSILON = "ε";

    /**
     * مقداردهی اولیه FIRST:
     *  - برای هر غیرپایانه: مجموعه خالی
     *  - برای هر پایانه: FIRST[t] = {t}
     */
    public static Map<String, Set<String>> initFirstSets(Parser.Grammar grammar) {
        Map<String, Set<String>> first = new HashMap<>();

        // غیرپایانه‌ها: ابتدا خالی
        for (String nt : grammar.getNonterminals()) {
            first.put(nt, new HashSet<>());
        }

        // پایانه‌ها: FIRST[a] = {a}
        for (String t : grammar.getTerminals()) {
            Set<String> set = new HashSet<>();
            set.add(t);
            first.put(t, set);
        }

        // تضمین وجود ε
        if (!first.containsKey(EPSILON)) {
            Set<String> epsSet = new HashSet<>();
            epsSet.add(EPSILON);
            first.put(EPSILON, epsSet);
        }

        return first;
    }

    /**
     * محاسبه FIRST برای یک دنباله α = X1 X2 X3 ...
     */
    public static Set<String> firstOfSequence(
            List<String> sequence,
            Map<String, Set<String>> first
    ) {
        Set<String> result = new HashSet<>();

        // FIRST(ε) = {ε}
        if (sequence.isEmpty()) {
            result.add(EPSILON);
            return result;
        }

        for (String symbol : sequence) {
            Set<String> symbolFirst = first.getOrDefault(symbol, new HashSet<>());

            // FIRST(symbol) - {ε}
            for (String s : symbolFirst) {
                if (!s.equals(EPSILON)) {
                    result.add(s);
                }
            }

            // اگر ε نداشت، متوقف شو
            if (!symbolFirst.contains(EPSILON)) {
                return result;
            }
        }

        // اگر همه نمادها ε داشتند
        result.add(EPSILON);
        return result;
    }

    /**
     * محاسبه FIRST برای تمام نمادها
     */
    public static Map<String, Set<String>> computeFirst(Parser.Grammar grammar) {
        Map<String, Set<String>> first = initFirstSets(grammar);

        boolean changed = true;
        while (changed) {
            changed = false;

            for (Map.Entry<String, List<List<String>>> entry
                    : grammar.getProductions().entrySet()) {

                String A = entry.getKey();
                List<List<String>> rules = entry.getValue();

                for (List<String> rule : rules) {
                    Set<String> seqFirst = firstOfSequence(rule, first);

                    int beforeSize = first.get(A).size();
                    first.get(A).addAll(seqFirst);

                    if (first.get(A).size() != beforeSize) {
                        changed = true;
                    }
                }
            }
        }

        return first;
    }
}
