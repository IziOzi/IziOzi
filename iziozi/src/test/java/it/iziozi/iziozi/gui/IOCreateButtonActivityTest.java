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
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.View;
import android.widget.EditText;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlertDialog;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

import it.iziozi.iziozi.R;
import it.iziozi.iziozi.helpers.IOHelper;
import it.iziozi.iziozi.helpers.IOImages;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = {26, 35})
public class IOCreateButtonActivityTest {

    private String mRed;
    private String mGreen;
    private String mBlue;

    @Before
    public void createPictograms() throws IOException {
        IOHelper.CONFIG_BASE_DIR = new File(IOHelper.getStorageRoot(), "iziozi/boards/casa").toString();
        mRed = createPictogram("voglio.png", Color.RED);
        mGreen = createPictogram("andare.png", Color.GREEN);
        mBlue = createPictogram("casa.png", Color.BLUE);
    }

    @Test
    public void oneSymbolIsSavedAsItIs() {
        ActivityController<IOCreateButtonActivity> editor = open(new Intent());
        choose(editor, mRed, "voglio");

        Intent result = save(editor);

        assertEquals(mRed, result.getStringExtra(IOBoardActivity.BUTTON_IMAGE_FILE));
        assertEquals("https://example.org/voglio", result.getStringExtra(IOBoardActivity.BUTTON_URL));
        assertTrue(result.getStringArrayListExtra(IOBoardActivity.BUTTON_SYMBOLS).isEmpty());
    }

    @Test
    public void severalSymbolsBecomeOnePictureReadFromLeftToRight() {
        ActivityController<IOCreateButtonActivity> editor = open(new Intent());
        choose(editor, mRed, "voglio");
        tapSlot(editor, R.id.symbol_2);
        choose(editor, mGreen, "andare");
        tapSlot(editor, R.id.symbol_3);
        choose(editor, mBlue, "casa");
        assertEquals("voglio andare casa", title(editor));

        Intent result = save(editor);

        assertEquals(Arrays.asList(mRed, mGreen, mBlue), result.getStringArrayListExtra(IOBoardActivity.BUTTON_SYMBOLS));
        // The address of a single symbol would bring back the wrong picture
        assertEquals("", result.getStringExtra(IOBoardActivity.BUTTON_URL));
        Bitmap picture = BitmapFactory.decodeFile(result.getStringExtra(IOBoardActivity.BUTTON_IMAGE_FILE));
        int side = picture.getWidth();
        assertEquals(side, picture.getHeight());
        assertEquals(Color.RED, picture.getPixel(side / 4, side / 4));
        assertEquals(Color.GREEN, picture.getPixel(side * 3 / 4, side / 4));
        assertEquals(Color.BLUE, picture.getPixel(side / 2, side * 3 / 4));
    }

    @Test
    public void writtenTitleIsKeptWhenASymbolIsAdded() {
        ActivityController<IOCreateButtonActivity> editor = open(new Intent());
        choose(editor, mRed, "voglio");
        ((EditText) editor.get().findViewById(R.id.CreateButtonTitleText)).setText("Voglio andare via");
        tapSlot(editor, R.id.symbol_2);
        choose(editor, mGreen, "andare");

        assertEquals("Voglio andare via", title(editor));
    }

    @Test
    public void symbolsCanBeMovedAndRemoved() {
        ActivityController<IOCreateButtonActivity> editor = open(cell(mRed, mRed, mGreen, mBlue));

        clickAction(editor, R.id.symbol_1, 1);
        clickAction(editor, R.id.symbol_3, 2);

        Intent result = save(editor);
        assertEquals(Arrays.asList(mGreen, mRed), result.getStringArrayListExtra(IOBoardActivity.BUTTON_SYMBOLS));
        assertNotEquals(mRed, result.getStringExtra(IOBoardActivity.BUTTON_IMAGE_FILE));
    }

    @Test
    public void pictureIsNotDrawnAgainWhenTheSymbolsAreTheSame() {
        String picture = new File(IOHelper.CONFIG_BASE_DIR, "images/symbols_1.png").toString();

        Intent result = save(open(cell(picture, mRed, mGreen)));

        assertEquals(picture, result.getStringExtra(IOBoardActivity.BUTTON_IMAGE_FILE));
        assertEquals(Arrays.asList(mRed, mGreen), result.getStringArrayListExtra(IOBoardActivity.BUTTON_SYMBOLS));
        assertFalse(result.hasExtra(IOBoardActivity.BUTTON_URL));
    }

    @Test
    public void fifthSymbolIsRefused() {
        ActivityController<IOCreateButtonActivity> editor = open(cell(mRed, mRed, mGreen, mBlue, mRed));
        choose(editor, mGreen, "andare");

        assertEquals(4, save(editor).getStringArrayListExtra(IOBoardActivity.BUTTON_SYMBOLS).size());
    }

    @Test
    public void symbolsSurviveARotation() {
        ActivityController<IOCreateButtonActivity> editor = open(new Intent());
        choose(editor, mRed, "voglio");
        tapSlot(editor, R.id.symbol_2);
        editor.recreate();
        choose(editor, mGreen, "andare");

        assertEquals("voglio andare", title(editor));
        assertEquals(Arrays.asList(mRed, mGreen), save(editor).getStringArrayListExtra(IOBoardActivity.BUTTON_SYMBOLS));
    }

    private static String createPictogram(String name, int color) throws IOException {
        File file = new File(IOHelper.CONFIG_BASE_DIR, "images/" + name);
        Bitmap bitmap = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(color);
        IOImages.save(bitmap, file);
        return file.toString();
    }

    private static Intent cell(String picture, String... symbols) {
        return new Intent().putExtra(IOBoardActivity.BUTTON_IMAGE_FILE, picture)
                .putStringArrayListExtra(IOBoardActivity.BUTTON_SYMBOLS, new ArrayList<>(Arrays.asList(symbols)));
    }

    private static ActivityController<IOCreateButtonActivity> open(Intent intent) {
        return Robolectric.buildActivity(IOCreateButtonActivity.class, intent.putExtra(IOBoardActivity.BUTTON_INDEX, 0)).setup();
    }

    /** What the search does when a pictogram is chosen */
    private static void choose(ActivityController<IOCreateButtonActivity> editor, String file, String title) {
        editor.newIntent(new Intent().putExtra(IOCreateButtonActivity.IMAGE_FILE, file)
                .putExtra(IOCreateButtonActivity.IMAGE_URL, "https://example.org/" + title)
                .putExtra(IOCreateButtonActivity.IMAGE_TITLE, title));
    }

    private static void tapSlot(ActivityController<IOCreateButtonActivity> editor, int slot) {
        View view = editor.get().findViewById(slot);
        assertEquals(View.VISIBLE, view.getVisibility());
        view.performClick();
        // The gallery, that is not there: the place asked for is remembered anyway
        shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(1);
    }

    private static void clickAction(ActivityController<IOCreateButtonActivity> editor, int slot, int action) {
        editor.get().findViewById(slot).performClick();
        shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(action);
    }

    private static String title(ActivityController<IOCreateButtonActivity> editor) {
        return ((EditText) editor.get().findViewById(R.id.CreateButtonTitleText)).getText().toString();
    }

    private static Intent save(ActivityController<IOCreateButtonActivity> editor) {
        editor.get().doSave(null);
        return shadowOf(editor.get()).getResultIntent();
    }
}
