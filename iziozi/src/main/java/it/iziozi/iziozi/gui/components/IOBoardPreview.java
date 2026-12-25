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

package it.iziozi.iziozi.gui.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * A small drawing of the board, to see the effect of the settings while they are being chosen.
 */
public class IOBoardPreview extends View {

    private static final float GAP = 0.12f;

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mCell = new RectF();

    private int mRows = 1;
    private int mCols = 1;
    private boolean mShowBorders;
    private boolean mShowLabels;

    public IOBoardPreview(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setBoard(int rows, int cols, boolean showBorders, boolean showLabels) {
        mRows = rows;
        mCols = cols;
        mShowBorders = showBorders;
        mShowLabels = showLabels;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float density = getResources().getDisplayMetrics().density;
        float width = (getWidth() - getPaddingLeft() - getPaddingRight()) / (float) mCols;
        float height = (getHeight() - getPaddingTop() - getPaddingBottom()) / (float) mRows;
        float gap = GAP * Math.min(width, height);

        for (int row = 0; row < mRows; row++) {
            for (int col = 0; col < mCols; col++) {
                float left = getPaddingLeft() + col * width + gap;
                float top = getPaddingTop() + row * height + gap;
                float bottom = top + height - 2 * gap;
                float label = mShowLabels ? (bottom - top) * 0.28f : 0;

                mCell.set(left, top, left + width - 2 * gap, bottom - label);
                mPaint.setStyle(Paint.Style.FILL);
                mPaint.setColor(0xFFFFE3B8);
                canvas.drawRect(mCell, mPaint);

                if (mShowBorders) {
                    mPaint.setStyle(Paint.Style.STROKE);
                    mPaint.setStrokeWidth(1.5f * density);
                    mPaint.setColor(0xFF222222);
                    canvas.drawRect(mCell, mPaint);
                }

                if (mShowLabels) {
                    mPaint.setStyle(Paint.Style.FILL);
                    mPaint.setColor(0xFF8A8A8A);
                    float inset = mCell.width() * 0.2f;
                    canvas.drawRect(mCell.left + inset, bottom - label * 0.55f, mCell.right - inset, bottom - label * 0.2f, mPaint);
                }
            }
        }
    }
}
