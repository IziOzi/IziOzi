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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Every text of the application must exist in every language that can be chosen in the settings.
 */
public class IOTranslationsTest {

    private static final Pattern PLACEHOLDER = Pattern.compile("%(\\d+\\$)?[sd]");

    @Test
    public void everyLanguageHasEveryText() throws Exception {
        Map<String, Element> original = load("values");
        assertTrue(original.size() > 100);

        for (Locale locale : translations())
            assertEquals(locale.toString(), original.keySet(), load("values-" + locale.getLanguage()).keySet());
    }

    @Test
    public void translationsKeepThePlaceholders() throws Exception {
        Map<String, Element> original = load("values");

        for (Locale locale : translations()) {
            Map<String, Element> translated = load("values-" + locale.getLanguage());
            for (String name : original.keySet()) {
                // The singular of a plural may spell the number out
                if (original.get(name).getTagName().equals("string"))
                    assertEquals(locale + " " + name, placeholders(original.get(name)), placeholders(translated.get(name)));
            }
        }
    }

    @Test
    public void languageNamesFollowTheOrderOfTheSavedPosition() throws Exception {
        for (Locale locale : IOLanguage.LANGUAGES) {
            String folder = locale.getLanguage().equals("en") ? "values" : "values-" + locale.getLanguage();
            NodeList items = load(folder).get("languages_array").getElementsByTagName("item");
            assertEquals(folder, IOLanguage.LANGUAGES.size(), items.getLength());

            for (int i = 0; i < items.getLength(); i++) {
                String expected = IOLanguage.LANGUAGES.get(i).getDisplayLanguage(locale);
                assertEquals(folder, expected.toLowerCase(locale), items.item(i).getTextContent().toLowerCase(locale));
            }
        }
    }

    private static List<Locale> translations() {
        List<Locale> translations = new ArrayList<>(IOLanguage.LANGUAGES);
        translations.remove(Locale.US);
        return translations;
    }

    private static List<String> placeholders(Element element) {
        List<String> placeholders = new ArrayList<>();
        Matcher matcher = PLACEHOLDER.matcher(element.getTextContent());
        while (matcher.find())
            placeholders.add(matcher.group());
        return placeholders;
    }

    private static Map<String, Element> load(String folder) throws Exception {
        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new File("src/main/res/" + folder + "/strings.xml"));

        Map<String, Element> texts = new TreeMap<>();
        for (String tag : new String[]{"string", "plurals", "string-array"}) {
            NodeList elements = document.getElementsByTagName(tag);
            for (int i = 0; i < elements.getLength(); i++) {
                Element element = (Element) elements.item(i);
                texts.put(element.getAttribute("name"), element);
            }
        }
        return texts;
    }
}
