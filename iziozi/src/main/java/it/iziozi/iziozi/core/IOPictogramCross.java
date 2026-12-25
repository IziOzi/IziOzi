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

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import androidx.annotation.NonNull;

import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;

import java.security.MessageDigest;

/**
 * The red cross that means "not" over a pictogram. It is part of the address of the image, so that
 * the cross comes back when the image has to be downloaded again.
 */
public final class IOPictogramCross extends BitmapTransformation {

    private static final String MARK = "#crossed";

    static String addTo(String url) {
        return url + MARK;
    }

    public static boolean isIn(String url) {
        return url.endsWith(MARK);
    }

    static Bitmap draw(Bitmap pictogram) {
        Bitmap result = Bitmap.createBitmap(pictogram.getWidth(), pictogram.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        canvas.drawBitmap(pictogram, 0, 0, null);

        float side = Math.min(result.getWidth(), result.getHeight());
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);

        // A white outline keeps the cross readable over red and dark pictograms
        paint.setColor(0xFFFFFFFF);
        paint.setStrokeWidth(side * 0.09f);
        drawCross(canvas, paint, side * 0.07f);
        paint.setColor(0xFFE2001A);
        paint.setStrokeWidth(side * 0.06f);
        drawCross(canvas, paint, side * 0.08f);
        return result;
    }

    private static void drawCross(Canvas canvas, Paint paint, float margin) {
        float right = canvas.getWidth() - margin;
        float bottom = canvas.getHeight() - margin;
        canvas.drawLine(margin, margin, right, bottom, paint);
        canvas.drawLine(right, margin, margin, bottom, paint);
    }

    @Override
    protected Bitmap transform(@NonNull BitmapPool pool, @NonNull Bitmap source, int width, int height) {
        return draw(source);
    }

    @Override
    public void updateDiskCacheKey(@NonNull MessageDigest digest) {
        digest.update(MARK.getBytes(CHARSET));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof IOPictogramCross;
    }

    @Override
    public int hashCode() {
        return MARK.hashCode();
    }
}
