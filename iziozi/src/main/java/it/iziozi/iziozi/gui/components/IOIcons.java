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

package it.iziozi.iziozi.gui.components;

import android.content.Context;
import android.graphics.Typeface;
import android.widget.TextView;

/**
 * Icons drawn with the bundled FontAwesome 4 font (assets/fontawesome.ttf, SIL OFL 1.1).
 */
public final class IOIcons {

    public static final String ARROW_LEFT = "\uf060";
    public static final String ARROW_RIGHT = "\uf061";
    public static final String ARROW_UP = "\uf062";
    public static final String CIRCLE = "\uf111";
    public static final String HOME = "\uf015";
    public static final String MICROPHONE = "\uf130";
    public static final String PENCIL = "\uf040";
    public static final String PICTURE_O = "\uf03e";
    public static final String PLAY = "\uf04b";
    public static final String PLUS = "\uf067";
    public static final String SAVE = "\uf0c7";
    public static final String TIMES_CIRCLE_O = "\uf05c";
    public static final String TRASH_O = "\uf014";

    private static Typeface sTypeface;

    private IOIcons() {
    }

    public static void setIcon(TextView view, String icon) {
        view.setTypeface(getTypeface(view.getContext()));
        view.setText(icon);
    }

    private static synchronized Typeface getTypeface(Context context) {
        if (sTypeface == null)
            sTypeface = Typeface.createFromAsset(context.getApplicationContext().getAssets(), "fontawesome.ttf");
        return sTypeface;
    }
}
