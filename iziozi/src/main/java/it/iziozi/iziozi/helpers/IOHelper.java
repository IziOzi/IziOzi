/*
 * Copyright (c) 2015 Martino Lessio -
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

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.net.Uri;
import android.view.Display;

import androidx.core.content.FileProvider;

import org.apache.commons.io.FileUtils;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import it.iziozi.iziozi.core.IOApplication;

/**
 * Created by martinolessio on 14/03/15.
 */
public class IOHelper {

    public enum Orientation {
        VERTICAL,
        HORIZONTAL
    }

    public static String CONFIG_BASE_DIR = "";

    public static int mod(int x, int y) {
        int result = x % y;
        return result < 0 ? result + y : result;
    }

    /**
     * Root of everything the user creates. It belongs to the app, so no permission is needed and
     * it works with the storage rules of every Android version. The internal memory is always
     * present, while the external one can be a card that is missing or replaced.
     */
    public static File getStorageRoot() {
        return IOApplication.CONTEXT.getFilesDir();
    }

    public static boolean isStorageAvailable() {
        File root = getStorageRoot();
        return root.isDirectory() || root.mkdirs();
    }

    /**
     * Name typed by the user, without the characters that can't be used in a file name.
     */
    public static String toBoardName(String typedName) {
        return typedName.trim().replaceAll("(?i)\\.(xml|json)$", "").replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_")
                .replaceAll("^\\.+", "").trim();
    }

    /**
     * Uri that lets another app (camera, mail, messages...) use one of our files.
     */
    public static Uri getShareableUri(Context context, File file) {
        return FileProvider.getUriForFile(context, context.getPackageName() + ".files", file);
    }

    public static void shareFile(Context context, File file, String mimeType, String title) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        Uri uri = getShareableUri(context, file);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.setClipData(ClipData.newRawUri(null, uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, title));
    }

    /**
     * Copies the images, sounds and videos of a board next to its copy.
     */
    public static void copyBoardMedia(File sourceDir, File targetDir) throws IOException {
        for (String name : new String[]{"images", "audio", "video"}) {
            File source = new File(sourceDir, name);
            if (source.isDirectory())
                FileUtils.copyDirectory(source, new File(targetDir, name));
        }
    }

    public static Orientation getOrientation(Activity activity) {
        Display display = activity.getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);

        if (size.x > size.y) return Orientation.HORIZONTAL;
        return Orientation.VERTICAL;
    }

/*
 *
 * Zips a file at a location and places the resulting zip file at the toLocation
 * Example: zipFileAtPath("downloads/myfolder", "downloads/myFolder.zip");
 */

    public static boolean exportBoard() {
        final int BUFFER = 2048;

        File sourceFile = new File(IOHelper.CONFIG_BASE_DIR);
        new File(IOHelper.getStorageRoot() + File.separator + IOApplication.APPLICATION_NAME + File.separator + "exports").mkdirs();

        try {
            BufferedInputStream origin = null;
            FileOutputStream dest = new FileOutputStream(new File(IOHelper.getStorageRoot() + File.separator + IOApplication.APPLICATION_NAME + File.separator + "exports", sourceFile.getName() + ".iziozi"));
            ZipOutputStream out = new ZipOutputStream(new BufferedOutputStream(
                    dest));
            if (sourceFile.isDirectory()) {
                zipSubFolder(out, sourceFile, sourceFile.getParent().length());
            } else {
                byte data[] = new byte[BUFFER];
                FileInputStream fi = new FileInputStream(sourceFile);
                origin = new BufferedInputStream(fi, BUFFER);
                ZipEntry entry = new ZipEntry(getLastPathComponent(IOHelper.CONFIG_BASE_DIR));
                out.putNextEntry(entry);
                int count;
                while ((count = origin.read(data, 0, BUFFER)) != -1) {
                    out.write(data, 0, count);
                }
            }
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

/*
 *
 * Zips a subfolder
 *
 */

    private static void zipSubFolder(ZipOutputStream out, File folder,
                                     int basePathLength) throws IOException {

        final int BUFFER = 2048;

        File[] fileList = folder.listFiles();
        BufferedInputStream origin = null;
        for (File file : fileList) {

            if (file.isDirectory()) {
                zipSubFolder(out, file, basePathLength);
            } else {
                byte data[] = new byte[BUFFER];
                String unmodifiedFilePath = file.getPath();
                String relativePath = unmodifiedFilePath
                        .substring(basePathLength);
                FileInputStream fi = new FileInputStream(unmodifiedFilePath);
                origin = new BufferedInputStream(fi, BUFFER);
                ZipEntry entry = new ZipEntry(relativePath);
                out.putNextEntry(entry);
                int count;
                while ((count = origin.read(data, 0, BUFFER)) != -1) {
                    out.write(data, 0, count);
                }
                origin.close();
            }
        }
    }

    /*
     * gets the last path component
     *
     * Example: getLastPathComponent("downloads/example/fileToZip");
     * Result: "fileToZip"
     */
    public static String getLastPathComponent(String filePath) {
        String[] segments = filePath.split("/");
        if (segments.length == 0)
            return "";
        String lastPathComponent = segments[segments.length - 1];
        return lastPathComponent;
    }


    public static void unzip(File zipFile, File destinationFolder) throws IOException {
        String destinationPath = destinationFolder.getCanonicalPath() + File.separator;

        ZipInputStream zin = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)));
        try {
            ZipEntry ze;
            while ((ze = zin.getNextEntry()) != null) {
                File f = new File(destinationFolder, ze.getName());

                // The file can come from anyone: never write outside the destination folder
                if (!(f.getCanonicalPath() + File.separator).startsWith(destinationPath))
                    throw new IOException("Invalid entry " + ze.getName());

                if (ze.isDirectory()) {
                    f.mkdirs();
                } else {
                    f.getParentFile().mkdirs();
                    FileOutputStream fout = new FileOutputStream(f);
                    try {
                        byte[] buffer = new byte[8192];
                        int length;
                        while ((length = zin.read(buffer)) != -1)
                            fout.write(buffer, 0, length);
                    } finally {
                        fout.close();
                    }
                }
                zin.closeEntry();
            }
        } finally {
            zin.close();
        }
    }
}
