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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.apache.commons.io.FileUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.util.Arrays;

import it.iziozi.iziozi.helpers.IOHelper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {23, 35})
public class IOConfigurationTest {

    private File mBoards;

    @Before
    public void setUp() {
        mBoards = new File(IOHelper.getStorageRoot(), "iziozi/boards");
    }

    @After
    public void resetOptions() {
        IOConfiguration.setShowLabels(false);
        IOConfiguration.setShowBorders(true);
    }

    @Test
    public void savedBoardIsLoadedBack() throws Exception {
        IOConfiguration configuration = new IOConfiguration();
        assertTrue(configuration.save("scuola"));

        File image = new File(mBoards, "scuola/images/casa.png");
        FileUtils.write(image, "png", "UTF-8");

        IOSpeakableImageButton button = new IOSpeakableImageButton();
        button.setSentence("Voglio andare a casa");
        button.setmImageFile(image.toString());
        button.setSymbols(Arrays.asList(new File(mBoards, "scuola/images/andare.png").toString(), image.toString()));
        button.setIsMatrioska(true);
        button.getLevel().getBoardAtIndex(0).setCols(5);
        IOBoard board = new IOBoard();
        board.getButtons().add(button);
        configuration.getLevel().addInnerBoard(board);
        IOConfiguration.setShowLabels(true);
        IOConfiguration.setShowBorders(false);
        assertTrue(configuration.save("scuola"));
        IOConfiguration.setShowLabels(false);
        IOConfiguration.setShowBorders(true);

        // The absolute path depends on the device and must not end up in the file
        String json = FileUtils.readFileToString(new File(mBoards, "scuola/scuola.json"), "UTF-8");
        assertFalse(json, json.contains(mBoards.toString()));

        IOConfiguration loaded = IOConfiguration.getSavedConfiguration();
        assertNotNull(loaded);
        IOSpeakableImageButton loadedButton = loaded.getLevel().getBoardAtIndex(0).getButtons().get(0);
        assertEquals("Voglio andare a casa", loadedButton.getSentence());
        assertEquals(image.toString(), loadedButton.getmImageFile());
        assertEquals(Arrays.asList(new File(mBoards, "scuola/images/andare.png").toString(), image.toString()), loadedButton.getSymbols());
        assertEquals(Integer.valueOf(5), loadedButton.getLevel().getBoardAtIndex(0).getCols());
        assertTrue(IOConfiguration.isShowLabels());
        assertFalse(IOConfiguration.getShowBorders());
    }

    @Test
    public void oldXmlBoardIsRead() throws Exception {
        FileUtils.write(new File(mBoards, "vecchia.xml"), "<IOConfiguration showBorders=\"true\"><mLevel>"
                + "<IOBoard rows=\"1\" cols=\"2\"><IOSpeakableImageButton mIsMatrioska=\"false\">"
                + "<mSentence>ciao</mSentence></IOSpeakableImageButton></IOBoard>"
                + "</mLevel></IOConfiguration>", "UTF-8");

        IOConfiguration loaded = IOConfiguration.getSavedConfiguration("vecchia.xml");

        assertNotNull(loaded);
        IOBoard board = loaded.getLevel().getBoardAtIndex(0);
        assertEquals(Integer.valueOf(2), board.getCols());
        assertEquals("ciao", board.getButtons().get(0).getSentence());
        assertTrue(board.getButtons().get(0).getSymbols().isEmpty());
    }

    @Test
    public void pathOfAnotherDeviceFallsBackToTheBoardFolder() {
        IOHelper.CONFIG_BASE_DIR = new File(mBoards, "scuola").toString();
        IOSpeakableImageButton button = new IOSpeakableImageButton();
        button.setmImageFile("/storage/emulated/0/iziozi/boards/iziozi/images/a_12.png");

        assertEquals(new File(mBoards, "scuola/images/a_12.png").toString(), button.getmImageFile());
    }
}
