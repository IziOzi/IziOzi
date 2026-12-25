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
import android.content.SharedPreferences;

/**
 * Whether a cell can open another board, and how such a cell is recognised. The choice belongs to
 * the device: the links stay in the boards also when they are turned off.
 */
public final class IOLinkedBoards {

    /**
     * In the order of the list in the settings.
     */
    public enum Style {FOLDER, SHEETS, CORNER}

    private static final String PREFERENCES = "linked_boards";
    private static final String ENABLED = "enabled";
    private static final String STYLE = "style";

    private IOLinkedBoards() {
    }

    public static boolean isEnabled(Context context) {
        return preferences(context).getBoolean(ENABLED, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(ENABLED, enabled).apply();
    }

    public static Style getStyle(Context context) {
        String name = preferences(context).getString(STYLE, null);
        for (Style style : Style.values()) {
            if (style.name().equals(name))
                return style;
        }
        return Style.FOLDER;
    }

    public static void setStyle(Context context, Style style) {
        preferences(context).edit().putString(STYLE, style.name()).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
