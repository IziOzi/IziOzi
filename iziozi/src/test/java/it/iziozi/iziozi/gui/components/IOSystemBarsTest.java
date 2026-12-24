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

import static org.junit.Assert.assertEquals;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import it.iziozi.iziozi.gui.IORemoteImageSearchActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35, 36})
public class IOSystemBarsTest {

    private static final int STATUS_BAR = 60;
    private static final int NAVIGATION_BAR = 40;

    @Test
    public void contentStaysBetweenTheActionBarAndTheNavigationBar() {
        IORemoteImageSearchActivity activity = Robolectric.buildActivity(IORemoteImageSearchActivity.class).setup().get();
        View decorView = activity.getWindow().getDecorView();

        ViewCompat.dispatchApplyWindowInsets(decorView, new WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, STATUS_BAR, 0, 0))
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, NAVIGATION_BAR))
                .build());
        int width = decorView.getWidth();
        int height = decorView.getHeight();
        decorView.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        decorView.layout(0, 0, width, height);

        View content = activity.findViewById(android.R.id.content);
        int[] position = new int[2];
        content.getLocationInWindow(position);
        int contentTop = position[1] + content.getPaddingTop();
        int contentBottom = position[1] + content.getHeight() - content.getPaddingBottom();

        assertEquals(STATUS_BAR + activity.getSupportActionBar().getHeight(), contentTop);
        assertEquals(height - NAVIGATION_BAR, contentBottom);
    }
}
