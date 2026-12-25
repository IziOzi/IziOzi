/*
 * Copyright (c) 2014 Martino Lessio -
 * www.martinolessio.com
 * martino [at] iziozi [dot] org
 *
 *
 * This file is part of the IziOzi project.
 *
 * IziOzi is free software:
 * you can redistribute it and/or modify it under the terms of the GNU General Public
 * License as published by the Free Software Foundation, either version 3 of the License,
 * or (at your option) any later version.
 *
 * IziOzi is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with IziOzi.
 * If not, see http://www.gnu.org/licenses/.
 */

package it.iziozi.iziozi.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Compares the phrases typed by the user with the keywords of the pictograms.
 */
final class IOPhrase {

    private static final Map<String, Set<String>> NEGATIONS = new HashMap<>();

    static {
        NEGATIONS.put("it", words("non"));
        NEGATIONS.put("en", words("not"));
        NEGATIONS.put("es", words("no"));
        NEGATIONS.put("fr", words("ne", "n", "pas"));
        NEGATIONS.put("de", words("nicht", "kein", "keine", "keinen", "keinem", "keiner"));
    }

    // Articles, prepositions and the like say little about the subject
    private static final int SHORT_WORD = 2;
    private static final double SHORT_WORD_WEIGHT = 0.3;
    // "lavare" and "lavarsi"
    private static final double SAME_ROOT = 0.7;

    private IOPhrase() {
    }

    static boolean isNegative(String text, Locale locale) {
        return !Collections.disjoint(split(text, locale), negations(locale));
    }

    /**
     * "non ho fame" becomes "ho fame".
     */
    static String withoutNegation(String text, Locale locale) {
        List<String> words = new ArrayList<>(split(text, locale));
        words.removeAll(negations(locale));

        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (result.length() > 0)
                result.append(' ');
            result.append(word);
        }
        return result.toString();
    }

    /**
     * From 0, nothing in common, to 1, the same words.
     */
    static double similarity(String first, String second, Locale locale) {
        List<String> firstWords = split(first, locale);
        List<String> secondWords = split(second, locale);

        double total = weight(firstWords) + weight(secondWords);
        if (total == 0)
            return 0;

        double common = 0;
        List<String> left = new ArrayList<>(secondWords);
        for (String word : firstWords) {
            String best = null;
            double bestMatch = 0;
            for (String other : left) {
                double match = match(word, other);
                if (match > bestMatch) {
                    best = other;
                    bestMatch = match;
                }
            }
            if (best != null) {
                left.remove(best);
                common += bestMatch * (weight(word) + weight(best));
            }
        }
        return common / total;
    }

    private static double match(String first, String second) {
        if (first.equals(second))
            return 1;

        int root = Math.max(3, Math.max(first.length(), second.length()) - 2);
        return first.regionMatches(0, second, 0, root) ? SAME_ROOT : 0;
    }

    private static double weight(List<String> words) {
        double weight = 0;
        for (String word : words)
            weight += weight(word);
        return weight;
    }

    private static double weight(String word) {
        return word.length() <= SHORT_WORD ? SHORT_WORD_WEIGHT : 1;
    }

    private static List<String> split(String text, Locale locale) {
        List<String> words = new ArrayList<>();
        for (String word : text.toLowerCase(locale).split("[^\\p{L}\\p{N}]+")) {
            if (word.length() > 0)
                words.add(word);
        }
        return words;
    }

    private static Set<String> negations(Locale locale) {
        Set<String> negations = NEGATIONS.get(locale.getLanguage());
        return negations != null ? negations : Collections.<String>emptySet();
    }

    private static Set<String> words(String... words) {
        return new HashSet<>(Arrays.asList(words));
    }
}
