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
import android.graphics.RectF;

import java.util.List;

/**
 * Draws the symbols of a cell as one picture: all of the same size, read from left to right and
 * then from top to bottom. The picture is square, like the pictograms.
 */
public final class IOSymbolSheet {

    public static final int MAX_SYMBOLS = 4;

    private static final int SIDE = 1000;
    private static final int GAP = 30;
    private static final int TILE = (SIDE - GAP) / 2;
    private static final int TILE_PADDING = 25;
    private static final int TILE_COLOR = 0xFFF2F1EE;

    private IOSymbolSheet() {
    }

    /**
     * @return left and top of every symbol
     */
    static int[][] positions(int count) {
        int[][] positions = new int[count][];
        int rows = (count + 1) / 2;
        int top = (SIDE - rows * TILE - (rows - 1) * GAP) / 2;

        for (int i = 0; i < count; i++) {
            boolean aloneInRow = i == count - 1 && i % 2 == 0;
            int left = aloneInRow ? (SIDE - TILE) / 2 : i % 2 * (TILE + GAP);
            positions[i] = new int[]{left, top + i / 2 * (TILE + GAP)};
        }
        return positions;
    }

    public static Bitmap draw(List<Bitmap> symbols) {
        Bitmap sheet = Bitmap.createBitmap(SIDE, SIDE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(sheet);
        Paint tile = new Paint(Paint.ANTI_ALIAS_FLAG);
        tile.setColor(TILE_COLOR);
        Paint smooth = new Paint(Paint.FILTER_BITMAP_FLAG);

        int[][] positions = positions(symbols.size());
        for (int i = 0; i < positions.length; i++) {
            RectF area = new RectF(positions[i][0], positions[i][1], positions[i][0] + TILE, positions[i][1] + TILE);
            canvas.drawRoundRect(area, TILE_PADDING, TILE_PADDING, tile);

            area.inset(TILE_PADDING, TILE_PADDING);
            Bitmap symbol = symbols.get(i);
            float scale = Math.min(area.width() / symbol.getWidth(), area.height() / symbol.getHeight());
            area.inset((area.width() - symbol.getWidth() * scale) / 2, (area.height() - symbol.getHeight() * scale) / 2);
            canvas.drawBitmap(symbol, null, area, smooth);
        }
        return sheet;
    }
}
