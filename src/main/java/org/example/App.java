package org.example;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Hello world!
 *
 */
public class App 
{
    private static String getStartSymbol(Map<String, List<String>> grammarDict) {
        return grammarDict.keySet().iterator().next();
    }

    public static void main( String[] args )
    {
        try {
            // 1) خواندن گرامر از فایل JSON
            Map<String, List<String>> grammarDict = Parser.loadJsonGrammar("src/main/resources/grammar.json");

            // 2) تشخیص start symbol
            String startSymbol = getStartSymbol(grammarDict);

            // 3) آماده‌سازی گرامر
            Parser.Grammar grammar = Parser.prepareGrammar(grammarDict);

            // 4) محاسبه FIRST و FOLLOW
            Map<String, Set<String>> first = First.computeFirst(grammar);
            Map<String, Set<String>> follow = Follow.computeFollow(grammar);

            // 5) چاپ فقط غیرپایانه‌ها
            Map<String, Set<String>> filteredFirst = new HashMap<>();
            Map<String, Set<String>> filteredFollow = new HashMap<>();

            for (String nt : grammar.getNonterminals()) {
                filteredFirst.put(nt, first.get(nt));
                filteredFollow.put(nt, follow.get(nt));
            }

            // 6) چاپ نتایج
            Printer.printFirstSets(filteredFirst);
            Printer.printFollowSets(filteredFollow);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
