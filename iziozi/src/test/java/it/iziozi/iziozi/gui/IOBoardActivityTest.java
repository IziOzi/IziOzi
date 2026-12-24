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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import org.apache.commons.io.FileUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.File;

import it.iziozi.iziozi.R;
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
}
