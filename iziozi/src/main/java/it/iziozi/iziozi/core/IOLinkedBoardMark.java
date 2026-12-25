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

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Draws the sign of the cells that open another board, inside the frame of the cell.
 */
final class IOLinkedBoardMark {

    private static final int ACCENT = 0xFFF59400;
    private static final int ACCENT_LIGHT = 0xFFFFE3B8;
    private static final int LINE = 0xFF222222;

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final IOLinkedBoards.Style mStyle;
    private final RectF mFrame;
    private final Paint mOutline;
    private final float mUnit;

    /**
     * @param outline how the frame of the cell is drawn
     */
    IOLinkedBoardMark(IOLinkedBoards.Style style, RectF frame, Paint outline) {
        mStyle = style;
        mFrame = frame;
        mOutline = outline;
        mUnit = Math.min(frame.width(), frame.height()) / 100f;
    }

    /**
     * Draws what is under the image.
     *
     * @return the space left to the image
     */
    RectF drawUnderImage(Canvas canvas) {
        switch (mStyle) {
            case FOLDER:
                return drawFolder(canvas);
            case SHEETS:
                return drawSheets(canvas);
            default:
                return null;
        }
    }

    void drawOverImage(Canvas canvas) {
        if (mStyle == IOLinkedBoards.Style.CORNER)
            drawCorner(canvas);
    }

    boolean hasOwnFrame() {
        return mStyle != IOLinkedBoards.Style.CORNER;
    }

    private RectF drawFolder(Canvas canvas) {
        float round = 4 * mUnit;
        RectF folder = new RectF(mFrame.left, mFrame.top + 10 * mUnit, mFrame.right, mFrame.bottom);

        // The lower part of the tab is hidden by the folder
        RectF tab = new RectF(mFrame.left, mFrame.top, mFrame.left + mFrame.width() * 0.45f, folder.top + 2 * round);
        fill(ACCENT);
        canvas.drawRoundRect(tab, round, round, mPaint);
        canvas.drawRoundRect(tab, round, round, mOutline);

        fill(ACCENT_LIGHT);
        canvas.drawRoundRect(folder, round, round, mPaint);
        canvas.drawRoundRect(folder, round, round, mOutline);

        RectF page = new RectF(folder);
        page.inset(6 * mUnit, 6 * mUnit);
        fill(Color.WHITE);
        canvas.drawRoundRect(page, round / 2, round / 2, mPaint);
        page.inset(2 * mUnit, 2 * mUnit);
        return page;
    }

    private RectF drawSheets(Canvas canvas) {
        float step = 5 * mUnit;
        Paint edge = new Paint(mOutline);
        edge.setColor(LINE);
        edge.setStrokeWidth(1.5f * mUnit);

        RectF sheet = new RectF(mFrame.left + 2 * step, mFrame.top, mFrame.right, mFrame.bottom - 2 * step);
        for (int i = 0; i < 3; i++) {
            fill(Color.WHITE);
            canvas.drawRect(sheet, mPaint);
            canvas.drawRect(sheet, i == 2 ? mOutline : edge);
            if (i < 2)
                sheet.offset(-step, step);
        }
        sheet.inset(4 * mUnit, 4 * mUnit);
        return sheet;
    }

    private void drawCorner(Canvas canvas) {
        float side = 30 * mUnit;
        Path corner = new Path();
        corner.moveTo(mFrame.right, mFrame.bottom - side);
        corner.lineTo(mFrame.right, mFrame.bottom);
        corner.lineTo(mFrame.right - side, mFrame.bottom);
        corner.close();
        fill(ACCENT);
        canvas.drawPath(corner, mPaint);

        float x = mFrame.right - 5 * mUnit;
        float y = mFrame.bottom - 9 * mUnit;
        Path arrow = new Path();
        arrow.moveTo(x - 10 * mUnit, y);
        arrow.lineTo(x, y);
        arrow.moveTo(x - 4 * mUnit, y - 4 * mUnit);
        arrow.lineTo(x, y);
        arrow.lineTo(x - 4 * mUnit, y + 4 * mUnit);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(2 * mUnit);
        mPaint.setColor(LINE);
        canvas.drawPath(arrow, mPaint);
    }

    private void fill(int color) {
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setColor(color);
    }
}
