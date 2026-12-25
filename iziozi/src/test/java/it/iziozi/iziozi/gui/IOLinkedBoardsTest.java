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

package it.iziozi.iziozi.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Spinner;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import it.iziozi.iziozi.R;
import it.iziozi.iziozi.core.IOGlobalConfiguration;
import it.iziozi.iziozi.core.IOLinkedBoards;
import it.iziozi.iziozi.core.IOSpeakableImageButton;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {23, 36})
public class IOLinkedBoardsTest {

    private Application mApplication;

    @Before
    public void skipTutorial() {
        mApplication = RuntimeEnvironment.getApplication();
        mApplication.getSharedPreferences("tutorial", Context.MODE_PRIVATE).edit()
                .putBoolean("showTutorial", false).commit();
    }

    @After
    public void leaveEditMode() {
        IOGlobalConfiguration.isEditing = false;
    }

    @Test
    public void linkedBoardOpensOnlyWhenEnabled() {
        IOGlobalConfiguration.isEditing = false;
        IOBoardActivity activity = Robolectric.buildActivity(IOBoardActivity.class).setup().get();
        IOGlobalConfiguration.isEditing = false;
        IOSpeakableImageButton cell = new IOSpeakableImageButton(activity);
        cell.setIsMatrioska(true);

        IOLinkedBoards.setEnabled(activity, false);
        activity.tapOnSpeakableButton(cell, 0);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(0, activity.getSupportFragmentManager().getBackStackEntryCount());

        IOLinkedBoards.setEnabled(activity, true);
        activity.tapOnSpeakableButton(cell, 0);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, activity.getSupportFragmentManager().getBackStackEntryCount());
    }

    @Test
    public void editMenuOffersLinkedBoardsOnlyWhenEnabled() {
        IOBoardActivity activity = Robolectric.buildActivity(IOBoardActivity.class).setup().get();
        IOGlobalConfiguration.isEditing = true;

        activity.tapOnSpeakableButton(new IOSpeakableImageButton(activity), 0);
        assertEquals(View.VISIBLE, ShadowAlertDialog.getLatestAlertDialog().findViewById(R.id.tree_layout).getVisibility());

        IOLinkedBoards.setEnabled(activity, false);
        activity.tapOnSpeakableButton(new IOSpeakableImageButton(activity), 0);
        assertEquals(View.GONE, ShadowAlertDialog.getLatestAlertDialog().findViewById(R.id.tree_layout).getVisibility());
    }

    @Test
    public void lookIsChosenInTheSettings() {
        assertTrue(IOLinkedBoards.isEnabled(mApplication));
        assertEquals(IOLinkedBoards.Style.FOLDER, IOLinkedBoards.getStyle(mApplication));

        ActivityController<IOSettingsActivity> settings = openSettings();
        Spinner styles = settings.get().findViewById(R.id.spinner_link_style);
        assertEquals(IOLinkedBoards.Style.values().length, styles.getCount());
        styles.setSelection(IOLinkedBoards.Style.CORNER.ordinal());
        settings.recreate();
        assertEquals(IOLinkedBoards.Style.FOLDER, IOLinkedBoards.getStyle(mApplication));
        settings.get().findViewById(R.id.settings_apply).performClick();
        assertEquals(IOLinkedBoards.Style.CORNER, IOLinkedBoards.getStyle(mApplication));

        settings = openSettings();
        styles = settings.get().findViewById(R.id.spinner_link_style);
        assertEquals(IOLinkedBoards.Style.CORNER.ordinal(), styles.getSelectedItemPosition());
        CompoundButton enabled = settings.get().findViewById(R.id.linked_checkbox);
        enabled.performClick();
        assertFalse(styles.isEnabled());
        settings.get().findViewById(R.id.settings_apply).performClick();
        assertFalse(IOLinkedBoards.isEnabled(mApplication));
        // The look is remembered for when they are turned on again
        assertEquals(IOLinkedBoards.Style.CORNER, IOLinkedBoards.getStyle(mApplication));
    }

    @Test
    public void questionMarkExplainsLinkedBoards() {
        IOSettingsActivity settings = openSettings().get();
        settings.findViewById(R.id.linked_help_button).performClick();

        AlertDialog help = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(help.isShowing());
        assertEquals(settings.getString(R.string.linked_help), shadowOf(help).getMessage().toString());
    }

    private static ActivityController<IOSettingsActivity> openSettings() {
        return Robolectric.buildActivity(IOSettingsActivity.class, new Intent()).setup();
    }
}
