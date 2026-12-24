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

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.speech.RecognizerIntent;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The language of the application: texts, pictogram search, voice and dictation all take it from
 * here. It never relies on Locale.getDefault(), which Android sets back to the language of the device.
 */
public final class IOLanguage {

    private static final String PREFERENCES = "lang";
    private static final String KEY = "lang";

    // Same order as R.array.languages_array in every translation. The position is what gets saved.
    static final List<Locale> LANGUAGES = Arrays.asList(
            Locale.ITALY, Locale.US, new Locale("es", "ES"), Locale.FRANCE, Locale.GERMANY);

    private static final int ENGLISH = 1;

    private IOLanguage() {
    }

    /**
     * The language chosen in the settings. Without a choice, the one of the device if IziOzi is
     * translated, English otherwise.
     */
    public static int getSelection(Context context) {
        int selection = preferences(context).getInt(KEY, -1);
        if (selection >= 0 && selection < LANGUAGES.size())
            return selection;

        for (int i = 0; i < LANGUAGES.size(); i++) {
            if (LANGUAGES.get(i).getLanguage().equals(deviceLocale().getLanguage()))
                return i;
        }
        return ENGLISH;
    }

    public static void setSelection(Context context, int selection) {
        preferences(context).edit().putInt(KEY, selection).commit();
    }

    /**
     * Language and country: the country is the one of the device when it speaks the same language.
     */
    public static Locale getLocale(Context context) {
        Locale locale = LANGUAGES.get(getSelection(context));
        Locale device = deviceLocale();
        boolean sameLanguage = device.getLanguage().equals(locale.getLanguage()) && device.getCountry().length() > 0;
        return sameLanguage ? device : locale;
    }

    /**
     * A context whose resources are in the language of the application.
     */
    public static Context wrap(Context context) {
        Configuration override = new Configuration();
        // Only the language must differ from the original configuration
        override.fontScale = 0;
        override.setLocale(getLocale(context));
        return context.createConfigurationContext(override);
    }

    public static Intent createDictationIntent(Context context) {
        String tag = getLocale(context).toLanguageTag();

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, tag);
        return intent;
    }

    private static Locale deviceLocale() {
        return Resources.getSystem().getConfiguration().locale;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
