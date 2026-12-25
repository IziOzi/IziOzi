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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import it.iziozi.iziozi.core.dbclasses.IOPictogram;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {23, 35})
public class IOPictogramClientTest {

    @Test
    public void readsTheArasaacResponse() throws Exception {
        List<IOPictogram> pictograms = IOPictogramClient.parse("[{\"_id\":5989,\"keywords\":["
                + "{\"type\":2,\"keyword\":\"edificio\"},{\"type\":2,\"keyword\":\"casa\"}]},{\"_id\":7}]", "Casa", Locale.ITALY);

        assertEquals(2, pictograms.size());
        assertEquals(Integer.valueOf(5989), pictograms.get(0).getId());
        assertEquals("Casa", pictograms.get(0).getDescription());
        assertEquals("https://static.arasaac.org/pictograms/5989/5989_500.png", pictograms.get(0).getUrl());
        assertEquals("arasaac_5989.png", pictograms.get(0).getFilePath());
        assertEquals("Casa", pictograms.get(1).getDescription());
    }

    @Test
    public void searchesTheMeaningfulPartOfWordsWithAnApostrophe() {
        assertEquals("I not hungry", IOPictogramClient.expandApostrophes("I'm not hungry", Locale.US));
        assertEquals("not", IOPictogramClient.expandApostrophes("don't", Locale.US));
        assertEquals("acqua", IOPictogramClient.expandApostrophes("l'acqua", Locale.ITALY));
        assertEquals("bottiglia acqua", IOPictogramClient.expandApostrophes("bottiglia d'acqua", Locale.ITALY));
        assertEquals("po", IOPictogramClient.expandApostrophes("po'", Locale.ITALY));
        assertEquals("eau", IOPictogramClient.expandApostrophes("l'eau", Locale.FRANCE));
        assertEquals("casa", IOPictogramClient.expandApostrophes("casa", Locale.ITALY));
    }

    @Test
    public void pictogramsOfTheSearchedWordComeFirst() throws Exception {
        List<IOPictogram> pictograms = IOPictogramClient.parse("[{\"_id\":1,\"keywords\":[{\"keyword\":\"I need help\"}]},"
                + "{\"_id\":2,\"keywords\":[{\"keyword\":\"I\"}]},{\"_id\":3,\"keywords\":[{\"keyword\":\"me\"},{\"keyword\":\"i\"}]}]", "I", Locale.US);

        assertEquals(Integer.valueOf(2), pictograms.get(0).getId());
        assertEquals(Integer.valueOf(3), pictograms.get(1).getId());
        assertEquals(Integer.valueOf(1), pictograms.get(2).getId());
    }

    @Test
    public void phrasesFindTheClosestPictogramFirst() throws Exception {
        List<IOPictogram> pictograms = IOPictogramClient.parse("[{\"_id\":1,\"keywords\":[{\"keyword\":\"mani alla pancia\"}]},"
                + "{\"_id\":2,\"keywords\":[{\"keyword\":\"mal di stomaco\"},{\"keyword\":\"mal di pancia\"}]},"
                + "{\"_id\":3,\"keywords\":[{\"keyword\":\"casa vacanza\"}]}]", "mi fa male la pancia", Locale.ITALY);

        assertEquals(Integer.valueOf(2), pictograms.get(0).getId());
        assertEquals("Mal di pancia", pictograms.get(0).getDescription());
        assertEquals(Integer.valueOf(3), pictograms.get(2).getId());
    }

    @Test
    public void negativePhrasesOfferTheCrossedPictogram() throws Exception {
        String hunger = "[{\"_id\":7272,\"keywords\":[{\"keyword\":\"avere fame\"},{\"keyword\":\"fame\"}]}]";
        String unwanted = "[{\"_id\":6156,\"keywords\":[{\"keyword\":\"non volere\"}]}]";

        List<IOPictogram> pictograms = IOPictogramClient.addCrossed(
                IOPictogramClient.parse(hunger, "non ho fame", Locale.ITALY), "non ho fame",
                IOPictogramClient.parse(hunger, "ho fame", Locale.ITALY), "ho fame", "non ho fame", Locale.ITALY);

        assertEquals(2, pictograms.size());
        assertEquals("Non ho fame", pictograms.get(0).getDescription());
        assertTrue(IOPictogramCross.isIn(pictograms.get(0).getUrl()));
        assertNotEquals(pictograms.get(0).getFilePath(), pictograms.get(1).getFilePath());
        assertFalse(IOPictogramCross.isIn(pictograms.get(1).getUrl()));

        // What already says "not" must not be crossed
        assertEquals(0, IOPictogramClient.addCrossed(new ArrayList<IOPictogram>(), "non voglio",
                IOPictogramClient.parse(unwanted, "voglio", Locale.ITALY), "voglio", "non voglio", Locale.ITALY).size());
    }

    @Test
    public void negationIsKnownInEveryLanguage() {
        assertEquals("ho fame", IOPhrase.withoutNegation("Non ho fame", Locale.ITALY));
        assertEquals("i am hungry", IOPhrase.withoutNegation("I am not hungry", Locale.US));
        assertEquals("tengo hambre", IOPhrase.withoutNegation("No tengo hambre", new Locale("es")));
        assertEquals("ich habe hunger", IOPhrase.withoutNegation("Ich habe keinen Hunger", Locale.GERMANY));
        assertEquals("je ai faim", IOPhrase.withoutNegation(IOPictogramClient.expandApostrophes("Je n'ai pas faim", Locale.FRANCE), Locale.FRANCE));
        assertFalse(IOPhrase.isNegative("nonna", Locale.ITALY));
    }
}
