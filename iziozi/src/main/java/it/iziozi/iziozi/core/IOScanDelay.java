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
 * How long scan mode stays on each cell. It depends on who uses the device, not on the board:
 * this is why it is not saved in IOConfiguration, which is shared together with the board.
 */
public final class IOScanDelay {

    public static final int MIN_SECONDS = 1;
    public static final int MAX_SECONDS = 15;

    private static final int DEFAULT_SECONDS = 5;

    private static final String PREFERENCES = "scan";
    private static final String KEY = "seconds";

    private IOScanDelay() {
    }

    public static int getSeconds(Context context) {
        return limit(preferences(context).getInt(KEY, DEFAULT_SECONDS));
    }

    public static void setSeconds(Context context, int seconds) {
        preferences(context).edit().putInt(KEY, limit(seconds)).apply();
    }

    public static long getMilliseconds(Context context) {
        return getSeconds(context) * 1000L;
    }

    private static int limit(int seconds) {
        return Math.max(MIN_SECONDS, Math.min(MAX_SECONDS, seconds));
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
