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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.TextView;

import org.apache.commons.io.FileUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.concurrent.TimeUnit;

import it.iziozi.iziozi.R;
import it.iziozi.iziozi.core.IOBoard;
import it.iziozi.iziozi.core.IOConfiguration;
import it.iziozi.iziozi.core.IOLanguage;
import it.iziozi.iziozi.core.IOScanDelay;
import it.iziozi.iziozi.core.IOSpeakableImageButton;
import it.iziozi.iziozi.helpers.IOHelper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {23, 36})
public class IOBoardActivityTest {

    private Application mApplication;

    @Before
    public void skipTutorial() {
        mApplication = RuntimeEnvironment.getApplication();
        mApplication.getSharedPreferences("tutorial", Context.MODE_PRIVATE).edit()
                .putBoolean("showTutorial", false).commit();
    }

    @Test
    public void opensOnABoard() {
        IOBoardActivity activity = Robolectric.buildActivity(IOBoardActivity.class).setup().get();

        assertFalse(activity.isFinishing());
        assertNotNull(activity.findViewById(R.id.rootContainer));
    }

    @Test
    public void importsASharedBoardWithoutReplacingTheExistingOne() throws Exception {
        File boards = new File(IOHelper.getStorageRoot(), "iziozi/boards");
        File board = new File(boards, "casa");
        FileUtils.write(new File(board, "casa.json"), "{}", "UTF-8");
        FileUtils.write(new File(board, "images/a.png"), "png", "UTF-8");
        IOHelper.CONFIG_BASE_DIR = board.toString();
        assertTrue(IOHelper.exportBoard());

        Uri uri = Uri.parse("content://other.app/casa.iziozi");
        byte[] shared = FileUtils.readFileToByteArray(new File(IOHelper.getStorageRoot(), "iziozi/exports/casa.iziozi"));
        shadowOf(mApplication.getContentResolver()).registerInputStream(uri, new ByteArrayInputStream(shared));
        Intent intent = new Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/octet-stream");

        Robolectric.buildActivity(IOBoardActivity.class, intent).setup();

        assertTrue(new File(board, "casa.json").isFile());
        assertTrue(new File(boards, "casa_2/casa_2.json").isFile());
        assertEquals("png", FileUtils.readFileToString(new File(boards, "casa_2/images/a.png"), "UTF-8"));
    }

    @Test
    public void lockedBoardIsLeftOnlyThroughTheUnlockQuestion() {
        IOBoardActivity activity = Robolectric.buildActivity(IOBoardActivity.class).setup().get();

        shadowOf(activity).clickMenuItem(R.id.action_lock);
        assertFalse(activity.getSupportActionBar().isShowing());

        activity.onBackPressed();
        AlertDialog question = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(question.isShowing());
        assertFalse(activity.isFinishing());

        question.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertFalse(activity.getSupportActionBar().isShowing());

        activity.onBackPressed();
        question = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(question.isShowing());
        question.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(activity.getSupportActionBar().isShowing());

        activity.onBackPressed();
        assertTrue(activity.isFinishing());
    }

    @Test
    @Config(sdk = {23, 36}, qualifiers = "en-rUS-w360dp-h760dp-xxhdpi")
    public void scanModeLeavesTheBoardOnAPhoneScreen() {
        IOBoardActivity activity = Robolectric.buildActivity(IOBoardActivity.class).setup().get();
        View board = activity.findViewById(R.id.mainLayoutTableContainer);
        View root = activity.findViewById(R.id.rootContainer);

        shadowOf(activity).clickMenuItem(R.id.scanMode);
        shadowOf(Looper.getMainLooper()).idle();

        assertTrue(root.getWidth() > 0);
        assertEquals(root.getWidth(), board.getWidth());
    }

    @Test
    @Config(sdk = {23, 36})
    public void scanDelayChosenInTheSettingsIsUsed() {
        IOBoard board = new IOBoard();
        for (int i = 0; i < 3; i++) {
            IOSpeakableImageButton button = new IOSpeakableImageButton(mApplication);
            button.setmImageFile("image" + i + ".png");
            board.getButtons().add(button);
        }
        IOConfiguration configuration = new IOConfiguration();
        configuration.getLevel().addInnerBoard(board);
        assertTrue(configuration.save());

        IOBoardActivity activity = Robolectric.buildActivity(IOBoardActivity.class).setup().get();
        assertEquals(5, IOScanDelay.getSeconds(activity));

        ActivityController<IOSettingsActivity> settings = openSettings(activity);
        for (int i = 0; i < 3; i++)
            settings.get().findViewById(R.id.scan_less).performClick();
        settings.get().findViewById(R.id.settings_apply).performClick();
        assertEquals(2, IOScanDelay.getSeconds(activity));

        shadowOf(activity).clickMenuItem(R.id.scanMode);
        shadowOf(Looper.getMainLooper()).idleFor(1900, TimeUnit.MILLISECONDS);
        int before = activity.mActualScanIndex;
        shadowOf(Looper.getMainLooper()).idleFor(200, TimeUnit.MILLISECONDS);
        assertNotEquals(before, activity.mActualScanIndex);
    }

    @Test
    @Config(sdk = {23, 36})
    public void settingsChangeTheBoardOnlyWhenApplied() {
        IOBoardActivity activity = Robolectric.buildActivity(IOBoardActivity.class).setup().get();
        IOConfiguration.setShowLabels(false);

        ActivityController<IOSettingsActivity> settings = openSettings(activity);
        assertEquals("2", text(settings, R.id.numRowsLbl));
        assertEquals("3", text(settings, R.id.numColsLbl));
        settings.get().findViewById(R.id.rows_less).performClick();
        assertFalse(settings.get().findViewById(R.id.rows_less).isEnabled());
        settings.get().findViewById(R.id.cols_more).performClick();
        settings.get().findViewById(R.id.label_checkbox).performClick();

        // The choices survive the rotation of the screen
        settings.recreate();
        assertEquals("1", text(settings, R.id.numRowsLbl));
        assertEquals("4", text(settings, R.id.numColsLbl));
        assertFalse(IOConfiguration.isShowLabels());

        settings.get().findViewById(R.id.settings_apply).performClick();
        assertTrue(IOConfiguration.isShowLabels());
        Intent result = shadowOf(settings.get()).getResultIntent();
        assertEquals(1, result.getIntExtra(IOSettingsActivity.ROWS, 0));
        assertEquals(4, result.getIntExtra(IOSettingsActivity.COLS, 0));

        activity.onActivityResult(IOBoardActivity.SETTINGS_CODE, Activity.RESULT_OK, result);
        ActivityController<IOSettingsActivity> again = openSettings(activity);
        assertEquals("1", text(again, R.id.numRowsLbl));
        assertEquals("4", text(again, R.id.numColsLbl));
        IOConfiguration.setShowLabels(false);
    }

    private static ActivityController<IOSettingsActivity> openSettings(Activity activity) {
        shadowOf(activity).clickMenuItem(R.id.action_settings);
        Intent intent = shadowOf(activity).getNextStartedActivityForResult().intent;
        assertEquals(IOSettingsActivity.class.getName(), intent.getComponent().getClassName());
        return Robolectric.buildActivity(IOSettingsActivity.class, intent).setup();
    }

    private static String text(ActivityController<IOSettingsActivity> settings, int id) {
        return ((TextView) settings.get().findViewById(id)).getText().toString();
    }

    @Test
    @Config(sdk = {23, 36}, qualifiers = "en-rUS")
    public void languageOfTheApplicationWinsOverTheOneOfTheDevice() {
        IOLanguage.setSelection(mApplication, 0);

        IOBoardActivity activity = Robolectric.buildActivity(IOBoardActivity.class).setup().get();
        assertEquals("Impostazioni", activity.getString(R.string.settings));

        RuntimeEnvironment.setQualifiers("+land");
        activity.onConfigurationChanged(RuntimeEnvironment.getApplication().getResources().getConfiguration());
        assertEquals("Impostazioni", activity.getString(R.string.settings));
        assertEquals("it", IOLanguage.getLocale(activity).getLanguage());
        assertEquals("it-IT", IOLanguage.createDictationIntent(activity).getStringExtra(RecognizerIntent.EXTRA_LANGUAGE));
    }

    @Test
    @Config(sdk = {23, 36}, qualifiers = "es-rMX")
    public void languageFollowsTheDeviceUntilChosen() {
        assertEquals("es-MX", IOLanguage.getLocale(mApplication).toLanguageTag());

        RuntimeEnvironment.setQualifiers("ja-rJP");
        assertEquals("en-US", IOLanguage.getLocale(mApplication).toLanguageTag());
    }
}
