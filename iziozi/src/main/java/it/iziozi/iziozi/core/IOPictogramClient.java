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

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import it.iziozi.iziozi.core.dbclasses.IOPictogram;

/**
 * Searches and downloads the ARASAAC pictograms (https://arasaac.org, CC BY-NC-SA).
 * Every callback runs on the main thread.
 */
public final class IOPictogramClient {

    public interface Callback<T> {
        void onSuccess(T result);

        void onFailure(Exception error);
    }

    private static final String TAG = "IOPictogramClient";

    private static final String SEARCH_URL = "https://api.arasaac.org/v1/pictograms/";
    private static final String IMAGE_URL = "https://static.arasaac.org/pictograms/%1$d/%1$d_500.png";

    private static final int MAX_CROSSED = 6;

    private static final int CONNECT_TIMEOUT = 15000;
    private static final int READ_TIMEOUT = 30000;

    private static final ExecutorService sExecutor = Executors.newFixedThreadPool(3);
    private static final Handler sMainThread = new Handler(Looper.getMainLooper());

    private IOPictogramClient() {
    }

    private interface Task<T> {
        T run() throws Exception;
    }

    public static void search(final String query, final Locale locale, final Callback<List<IOPictogram>> callback) {
        execute(new Task<List<IOPictogram>>() {
            @Override
            public List<IOPictogram> run() throws Exception {
                String text = query.trim().replace('\u2019', '\'');
                List<IOPictogram> pictograms = request(text, locale);
                if (startsWithExactMatch(pictograms, text))
                    return pictograms;

                String simplified = expandApostrophes(text, locale);
                if (!simplified.equals(text)) {
                    pictograms = request(simplified, locale);
                    if (startsWithExactMatch(pictograms, simplified))
                        return pictograms;
                }

                // Few pictograms say "not": the others can be crossed
                String positive = IOPhrase.withoutNegation(simplified, locale);
                if (positive.length() > 0 && IOPhrase.isNegative(simplified, locale))
                    pictograms = addCrossed(pictograms, simplified, request(positive, locale), positive, text, locale);
                return pictograms;
            }
        }, callback);
    }

    private static List<IOPictogram> request(String query, Locale locale) throws IOException, JSONException {
        HttpURLConnection connection = open(SEARCH_URL + locale.getLanguage()
                + "/search/" + Uri.encode(query.toLowerCase(locale)));
        try {
            // The service answers 404 when nothing matches the query
            if (connection.getResponseCode() == HttpURLConnection.HTTP_NOT_FOUND)
                return new ArrayList<>();

            checkResponse(connection);
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            copy(connection.getInputStream(), body);
            return parse(body.toString("UTF-8"), query, locale);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * The service splits the words at the apostrophes, so that "I'm" also finds the letter M.
     * This keeps the part with the meaning: "I'm" becomes "I", "don't" becomes "not" and
     * "l'acqua" becomes "acqua".
     */
    static String expandApostrophes(String query, Locale locale) {
        String language = locale.getLanguage();
        boolean articleComesFirst = "it".equals(language) || "fr".equals(language);

        StringBuilder result = new StringBuilder();
        for (String word : query.split("\\s+")) {
            int apostrophe = articleComesFirst ? word.lastIndexOf('\'') : word.indexOf('\'');
            if (apostrophe >= 0) {
                String before = word.substring(0, apostrophe);
                String after = word.substring(apostrophe + 1);
                if ("en".equals(language) && word.toLowerCase(locale).endsWith("n't"))
                    word = "not";
                else if (before.length() == 0 || articleComesFirst && after.length() > 0)
                    word = after;
                else
                    word = before;
            }
            if (result.length() > 0)
                result.append(' ');
            result.append(word);
        }
        return result.toString();
    }

    private static boolean startsWithExactMatch(List<IOPictogram> pictograms, String query) {
        return !pictograms.isEmpty()
                && query.equalsIgnoreCase(pictograms.get(0).getDescription().replace('\u2019', '\''));
    }

    /**
     * Adds the crossed version of the best pictograms of the opposite phrase, titled with the words
     * of the user. All together they stay sorted by how close they are to what was asked.
     */
    static List<IOPictogram> addCrossed(List<IOPictogram> pictograms, String query,
                                        List<IOPictogram> opposites, String positive,
                                        String title, Locale locale) {
        final Map<IOPictogram, Double> scores = new IdentityHashMap<>();
        List<IOPictogram> result = new ArrayList<>();

        for (IOPictogram opposite : opposites) {
            if (result.size() == MAX_CROSSED)
                break;
            if (IOPhrase.isNegative(opposite.getDescription(), locale))
                continue;

            IOPictogram crossed = new IOPictogram();
            crossed.setId(opposite.getId());
            crossed.setFilePath("crossed_" + opposite.getFilePath());
            crossed.setUrl(IOPictogramCross.addTo(opposite.getUrl()));
            crossed.setDescription(capitalize(title, locale));
            scores.put(crossed, IOPhrase.similarity(positive, opposite.getDescription(), locale));
            result.add(crossed);
        }
        for (IOPictogram pictogram : pictograms) {
            scores.put(pictogram, IOPhrase.similarity(query, pictogram.getDescription(), locale));
            result.add(pictogram);
        }

        sort(result, scores);
        return result;
    }

    private static void sort(List<IOPictogram> pictograms, final Map<IOPictogram, Double> scores) {
        // The order of the service stays among those with the same score
        Collections.sort(pictograms, new Comparator<IOPictogram>() {
            @Override
            public int compare(IOPictogram first, IOPictogram second) {
                return Double.compare(scores.get(second), scores.get(first));
            }
        });
    }

    /**
     * The target file appears only once the download is complete.
     */
    public static void download(final String url, final File target, final Callback<File> callback) {
        execute(new Task<File>() {
            @Override
            public File run() throws Exception {
                File folder = target.getParentFile();
                if (folder != null)
                    folder.mkdirs();

                File partial = File.createTempFile("download", ".part", folder);
                HttpURLConnection connection = open(url);
                try {
                    checkResponse(connection);
                    OutputStream out = new FileOutputStream(partial);
                    try {
                        copy(connection.getInputStream(), out);
                    } finally {
                        out.close();
                    }
                    if (IOPictogramCross.isIn(url))
                        cross(partial);
                    if (!partial.renameTo(target))
                        throw new IOException("Unable to save " + target);
                    return target;
                } finally {
                    connection.disconnect();
                    partial.delete();
                }
            }
        }, callback);
    }

    private static void cross(File image) throws IOException {
        Bitmap pictogram = BitmapFactory.decodeFile(image.getPath());
        if (pictogram == null)
            throw new IOException("Unable to read " + image);

        OutputStream out = new FileOutputStream(image);
        try {
            IOPictogramCross.draw(pictogram).compress(Bitmap.CompressFormat.PNG, 100, out);
        } finally {
            out.close();
        }
    }

    static List<IOPictogram> parse(String json, String query, Locale locale) throws JSONException {
        JSONArray response = new JSONArray(json);
        List<IOPictogram> pictograms = new ArrayList<>(response.length());
        Map<IOPictogram, Double> scores = new IdentityHashMap<>();

        for (int i = 0; i < response.length(); i++) {
            JSONObject item = response.getJSONObject(i);
            int id = item.getInt("_id");

            IOPictogram pictogram = new IOPictogram();
            pictogram.setId(id);
            pictogram.setFilePath("arasaac_" + id + ".png");
            pictogram.setUrl(String.format(Locale.US, IMAGE_URL, id));
            pictogram.setDescription(capitalize(bestKeyword(item.optJSONArray("keywords"), query, locale), locale));
            pictograms.add(pictogram);
            scores.put(pictogram, IOPhrase.similarity(query, pictogram.getDescription(), locale));
        }

        sort(pictograms, scores);
        return pictograms;
    }

    /**
     * A pictogram has several keywords: prefer the one closest to what the user was looking for.
     */
    private static String bestKeyword(JSONArray keywords, String query, Locale locale) {
        String best = query;
        double bestSimilarity = -1;
        for (int i = 0; keywords != null && i < keywords.length(); i++) {
            JSONObject entry = keywords.optJSONObject(i);
            String keyword = entry != null ? entry.optString("keyword") : "";
            double similarity = IOPhrase.similarity(query, keyword, locale);
            if (keyword.length() > 0 && similarity > bestSimilarity) {
                best = keyword;
                bestSimilarity = similarity;
            }
        }
        return best;
    }

    private static String capitalize(String text, Locale locale) {
        if (text.length() == 0)
            return text;
        return text.substring(0, 1).toUpperCase(locale) + text.substring(1);
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT);
        connection.setReadTimeout(READ_TIMEOUT);
        return connection;
    }

    private static void checkResponse(HttpURLConnection connection) throws IOException {
        int code = connection.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK)
            throw new IOException("HTTP " + code + " for " + connection.getURL());
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        try {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = in.read(buffer)) != -1)
                out.write(buffer, 0, length);
        } finally {
            in.close();
        }
    }

    private static <T> void execute(final Task<T> task, final Callback<T> callback) {
        sExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final T result = task.run();
                    sMainThread.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onSuccess(result);
                        }
                    });
                } catch (final Exception e) {
                    Log.w(TAG, "Request failed", e);
                    sMainThread.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onFailure(e);
                        }
                    });
                }
            }
        });
    }
}
