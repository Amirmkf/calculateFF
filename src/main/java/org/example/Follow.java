package org.example;

import java.util.*;

/**
 * محاسبه FOLLOW sets
 */
public class Follow {

    public static final String EPSILON = "ε";

    /**
     * مقداردهی اولیه FOLLOW:
     *  - برای هر غیرپایانه یک مجموعه خالی
     *  - FOLLOW(start) = {"$"}
     */
    public static Map<String, Set<String>> initFollowSets(Parser.Grammar grammar) {
        Map<String, Set<String>> follow = new HashMap<>();

        // مقداردهی اولیه برای همهٔ غیرپایانه‌ها
        for (String nt : grammar.getNonterminals()) {
            follow.put(nt, new HashSet<>());
        }

        // نماد شروع = اولین کلید productions
        String startSymbol = grammar.getProductions()
                .keySet()
                .iterator()
                .next();
        follow.get(startSymbol).add("$");

        return follow;
    }

    /**
     * محاسبه FOLLOW برای همهٔ غیرپایانه‌ها
     */
    public static Map<String, Set<String>> computeFollow(Parser.Grammar grammar) {

        Map<String, Set<String>> follow = initFollowSets(grammar);
        Map<String, Set<String>> first = First.computeFirst(grammar);

        boolean changed = true;
        while (changed) {
            changed = false;

            for (Map.Entry<String, List<List<String>>> entry
                    : grammar.getProductions().entrySet()) {

                String A = entry.getKey();
                List<List<String>> rules = entry.getValue();

                for (List<String> rule : rules) {
                    for (int i = 0; i < rule.size(); i++) {

                        String B = rule.get(i);

                        // FOLLOW فقط برای غیرپایانه‌ها
                        if (!grammar.getNonterminals().contains(B)) {
                            continue;
                        }

                        int beforeSize = follow.get(B).size();

                        // β = نمادهای بعد از B
                        List<String> beta = rule.subList(i + 1, rule.size());

                        if (!beta.isEmpty()) {
                            // FIRST(β)
                            Set<String> firstBeta =
                                    First.firstOfSequence(beta, first);

                            // 1) FIRST(β) - {ε} ⊆ FOLLOW(B)
                            for (String s : firstBeta) {
                                if (!s.equals(EPSILON)) {
                                    follow.get(B).add(s);
                                }
                            }

                            // 2) اگر β ε‌پذیر باشد
                            if (firstBeta.contains(EPSILON)) {
                                follow.get(B).addAll(follow.get(A));
                            }

                        } else {
                            // 3) اگر B آخر باشد
                            follow.get(B).addAll(follow.get(A));
                        }

                        if (follow.get(B).size() != beforeSize) {
                            changed = true;
                        }
                    }
                }
            }
        }

        return follow;
    }
}
