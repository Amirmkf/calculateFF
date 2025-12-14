package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * نگه‌دارنده کل گرامر آماده‌شده
 */
public class Parser {

    /**
     * تبدیل یک تولید مانند 'T E\'' به ['T', "E'"]
     */
    public static List<String> tokenizeProduction(String production) {
        return Arrays.asList(production.split("\\s+"));
    }

    /**
     * تشخیص غیرپایانه (حرف بزرگ یا شامل ')
     */
    public static boolean isNonterminal(String symbol) {
        return symbol.charAt(0) >= 'A' && symbol.charAt(0) <= 'Z' || symbol.contains("'");
    }

    /**
     * نگه‌دارنده گرامر
     */
    public static class Grammar {
        private final Map<String, List<List<String>>> productions;
        private final Set<String> nonterminals;
        private final Set<String> terminals;

        public Grammar(Map<String, List<List<String>>> productions, Set<String> nonterminals, Set<String> terminals) {
            this.productions = productions;
            this.nonterminals = nonterminals;
            this.terminals = terminals;
        }

        public Map<String, List<List<String>>> getProductions() {
            return productions;
        }

        public Set<String> getNonterminals() {
            return nonterminals;
        }

        public Set<String> getTerminals() {
            return terminals;
        }

        @Override
        public String toString() {
            return String.format("Grammar(\n  NonTerminals=%s,\n  Terminals=%s,\n  Productions=%s\n)",
                    nonterminals, terminals, productions);
        }
    }

    /**
     * خواندن گرامر از فایل JSON با استفاده از Jackson
     */
    public static Map<String, List<String>> loadJsonGrammar(String filePath) throws IOException {
        // ایجاد ObjectMapper از Jackson
        ObjectMapper objectMapper = new ObjectMapper();

        // خواندن فایل JSON و تبدیل به Map
        return objectMapper.readValue(new File(filePath), Map.class);
    }

    /**
     * مرحلهٔ اصلی آماده‌سازی گرامر:
     * - توکنایز کردن تولیدات
     * - تشخیص پایانه‌ها / غیرپایانه‌ها
     */
    public static Grammar prepareGrammar(Map<String, List<String>> grammarDict) {
        Map<String, List<List<String>>> productions = new HashMap<>();
        Set<String> nonterminals = grammarDict.keySet();
        Set<String> terminals = new HashSet<>();

        for (String nt : grammarDict.keySet()) {
            List<List<String>> processedRules = new ArrayList<>();
            for (String rule : grammarDict.get(nt)) {
                List<String> tokens = tokenizeProduction(rule);
                processedRules.add(tokens);

                // استخراج پایانه‌ها
                for (String token : tokens) {
                    if (!token.equals("ε") && !isNonterminal(token)) {
                        terminals.add(token);
                    }
                }
            }
            productions.put(nt, processedRules);
        }

        terminals.add("ε");  // اپسیلون یک پایانهٔ خاص است

        return new Grammar(productions, nonterminals, terminals);
    }
}
