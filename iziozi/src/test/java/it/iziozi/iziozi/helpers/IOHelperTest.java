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

package it.iziozi.iziozi.helpers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.apache.commons.io.FileUtils;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {23, 35})
public class IOHelperTest {

    @Rule
    public TemporaryFolder mFolder = new TemporaryFolder();

    @Test
    public void exportedBoardCanBeUnzipped() throws Exception {
        File board = new File(IOHelper.getStorageRoot(), "iziozi/boards/casa mia");
        FileUtils.write(new File(board, "casa mia.json"), "{}", "UTF-8");
        FileUtils.write(new File(board, "images/a.png"), "png", "UTF-8");
        IOHelper.CONFIG_BASE_DIR = board.toString();

        assertTrue(IOHelper.exportBoard());

        File target = mFolder.newFolder();
        IOHelper.unzip(new File(IOHelper.getStorageRoot(), "iziozi/exports/casa mia.iziozi"), target);
        assertEquals("{}", FileUtils.readFileToString(new File(target, "casa mia/casa mia.json"), "UTF-8"));
        assertEquals("png", FileUtils.readFileToString(new File(target, "casa mia/images/a.png"), "UTF-8"));
    }

    @Test
    public void unzipNeverWritesOutsideTheDestination() throws Exception {
        File archive = mFolder.newFile();
        ZipOutputStream out = new ZipOutputStream(new FileOutputStream(archive));
        out.putNextEntry(new ZipEntry("../evil.txt"));
        out.write(1);
        out.close();
        File target = mFolder.newFolder();

        try {
            IOHelper.unzip(archive, target);
            fail("The archive should be refused");
        } catch (IOException expected) {
            assertFalse(new File(target.getParentFile(), "evil.txt").exists());
        }
    }

    @Test
    public void boardNamesAreValidFileNames() {
        assertEquals("scuola", IOHelper.toBoardName(" scuola.json "));
        assertEquals("a_b_c", IOHelper.toBoardName("a/b\\c"));
        assertEquals("", IOHelper.toBoardName(".."));
    }
}
