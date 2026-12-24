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

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.util.Log;

import androidx.exifinterface.media.ExifInterface;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Loads and saves the pictures of the boards at a size that old devices can handle.
 */
public final class IOImages {

    private static final int MAX_SIZE = 1024;

    private IOImages() {
    }

    /**
     * @return the picture, upright and at most 1024 pixels per side, or null if it can't be read
     */
    public static Bitmap load(File file) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.toString(), options);

        int size = Math.max(options.outWidth, options.outHeight);
        if (size <= 0)
            return null;

        options.inJustDecodeBounds = false;
        options.inSampleSize = Integer.highestOneBit(Math.max(1, size / MAX_SIZE));
        Bitmap bitmap = BitmapFactory.decodeFile(file.toString(), options);
        if (bitmap == null)
            return null;

        float scale = Math.min(1f, MAX_SIZE / (float) Math.max(bitmap.getWidth(), bitmap.getHeight()));
        int rotation = rotationOf(file);
        if (scale == 1f && rotation == 0)
            return bitmap;

        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);
        matrix.postRotate(rotation);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    public static void save(Bitmap bitmap, File file) throws IOException {
        File folder = file.getParentFile();
        if (folder != null)
            folder.mkdirs();

        Bitmap.CompressFormat format = bitmap.hasAlpha() ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG;
        FileOutputStream out = new FileOutputStream(file);
        try {
            if (!bitmap.compress(format, 90, out))
                throw new IOException("Unable to write " + file);
        } finally {
            out.close();
        }
    }

    private static int rotationOf(File file) {
        try {
            return new ExifInterface(file).getRotationDegrees();
        } catch (IOException e) {
            Log.w("IOImages", "No orientation for " + file, e);
            return 0;
        }
    }
}
