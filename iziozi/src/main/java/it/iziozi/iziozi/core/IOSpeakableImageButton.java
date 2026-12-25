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

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.ImageButton;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import org.simpleframework.xml.Attribute;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import it.iziozi.iziozi.helpers.IOHelper;

@Root(name = "IOSpeakableImageButton")
public class IOSpeakableImageButton extends ImageButton {

    @Element(required = false)
    @SerializedName("sentence")
    @Expose
    private String mSentence = "";

    @Element(required = false)
    @SerializedName("imageFile")
    @Expose
    private String mImageFile = "";

    /*
    * The symbols that were put together in the image, when there is more than one. The image is
    * enough to show the cell: these are needed to edit it.
    * */
    @SerializedName("symbols")
    @Expose
    private List<String> mSymbols = new ArrayList<String>();

    @Element(required = false)
    @SerializedName("audioFile")
    @Expose
    private String mAudioFile = "";

    @Element(required = false)
    @SerializedName("videoFile")
    @Expose
    private String mVideoFile = "";

    @Element(required = false)
    @SerializedName("title")
    @Expose
    private String mTitle = "";

    @Element(required = false)
    @SerializedName("url")
    @Expose
    private String mUrl = "";

    @Element(required = false)
    @SerializedName("intentPackageName")
    @Expose
    private String mIntentPackageName = "";

    @Element(required = false)
    @SerializedName("intentName")
    @Expose
    private String mIntentName = "";

    /*
    * Nested boards
    * */
    @Attribute
    @SerializedName("isMatrioska")
    @Expose
    private Boolean mIsMatrioska = false;

    @Element(required = false)
    @SerializedName("level")
    @Expose
    private IOLevel mLevel;

    @SerializedName("isHighlighted")
    @Expose
    private Boolean mIsHiglighted = false;

    private Context mContext;

    @SerializedName("showBorder")
    @Expose
    private boolean mShowBorder;

    private int mPaddingWidth = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());


    public IOSpeakableImageButton(Context ctx) {
        super(ctx);
        mContext = ctx;

        setPadding(mPaddingWidth, mPaddingWidth, mPaddingWidth, mPaddingWidth);

        setScaleType(ScaleType.CENTER_INSIDE);

    }

    public IOSpeakableImageButton(@Element(name = "mSentence") String sentence) {
        super(IOApplication.CONTEXT);
        this.mSentence = sentence;

        setPadding(mPaddingWidth, mPaddingWidth, mPaddingWidth, mPaddingWidth);
    }

    public IOSpeakableImageButton() {
        super(IOApplication.CONTEXT);

        setPadding(mPaddingWidth, mPaddingWidth, mPaddingWidth, mPaddingWidth);
    }

    public IOSpeakableImageButton(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        setPadding(mPaddingWidth, mPaddingWidth, mPaddingWidth, mPaddingWidth);
        setScaleType(ScaleType.CENTER_INSIDE);
    }

    public IOSpeakableImageButton(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        setPadding(mPaddingWidth, mPaddingWidth, mPaddingWidth, mPaddingWidth);
        setScaleType(ScaleType.CENTER_INSIDE);
    }

    public String getIntentPackageName() {
        return mIntentPackageName;
    }

    public void setIntentPackageName(String mIntentPackageName) {
        this.mIntentPackageName = mIntentPackageName;
    }

    public String getIntentName() {
        return mIntentName;
    }

    public void setIntentName(String mIntentName) {
        this.mIntentName = mIntentName;
    }

    public String getmSentence() {
        return mSentence;
    }

    public void setmSentence(String mSentence) {
        this.mSentence = mSentence;
    }

    public Context getmContext() {
        return mContext;
    }

    public void setmContext(Context mContext) {
        this.mContext = mContext;
    }

    public void setSentence(String sentence) {
        mSentence = sentence;
    }

    public String getSentence() {
        return mSentence;
    }

    public String getmImageFile() {
        return resolveMediaFile(mImageFile, "images");
    }

    /**
     * Media files are stored in the folder of their board and referenced by name. Old boards can
     * hold absolute paths that are not valid on this device: only the file name is used then.
     */
    private static String resolveMediaFile(String fileName, String folder) {
        if (fileName == null || fileName.length() == 0)
            return fileName;

        File file = new File(fileName);
        if (file.isAbsolute() && file.exists())
            return fileName;

        return IOHelper.CONFIG_BASE_DIR + File.separator + folder + File.separator + file.getName();
    }

    /**
     * The path of a file that is already in the folder of the current board is reduced to its name,
     * so that the board can be renamed, copied or sent to another device.
     */
    private static String toMediaReference(String fileName, String folder) {
        if (fileName == null)
            return null;

        File file = new File(fileName);
        if (new File(IOHelper.CONFIG_BASE_DIR, folder).equals(file.getParentFile()))
            return file.getName();

        return fileName;
    }

    public void setmImageFile(String mImageFile) {
        this.mImageFile = toMediaReference(mImageFile, "images");
    }

    public List<String> getSymbols() {
        List<String> symbols = new ArrayList<String>();
        // Gson leaves null when the file says so
        if (mSymbols != null) {
            for (String symbol : mSymbols)
                symbols.add(resolveMediaFile(symbol, "images"));
        }
        return symbols;
    }

    public void setSymbols(List<String> symbols) {
        mSymbols = new ArrayList<String>();
        for (String symbol : symbols)
            mSymbols.add(toMediaReference(symbol, "images"));
    }

    public String getmTitle() {
        return mTitle;
    }

    public String getmUrl() {
        return mUrl;
    }

    public void setmUrl(String mUrl) {
        this.mUrl = mUrl;
    }

    public void setmTitle(String mTitle) {
        this.mTitle = mTitle;
    }

    public void setShowBorder(Boolean show) {
        mShowBorder = show;
    }

    public String getAudioFile() {
        return resolveMediaFile(mAudioFile, "audio");
    }

    public void setAudioFile(String mAudioFile) {
        this.mAudioFile = toMediaReference(mAudioFile, "audio");
    }

    public String getVideoFile() {
        return resolveMediaFile(mVideoFile, "video");
    }

    public void setVideoFile(String mVideoFile) {
        this.mVideoFile = toMediaReference(mVideoFile, "video");
    }

    public Boolean getIsMatrioska() {
        return mIsMatrioska;
    }

    public void setIsMatrioska(Boolean mIsMatrioska) {
        this.mIsMatrioska = mIsMatrioska;
    }

    public IOLevel getLevel() {

        if (null == mLevel)
            mLevel = new IOLevel();

        if (mLevel.getBoardAtIndex(0) == null) {
            mLevel.addInnerBoard(new IOBoard());
        }

        return mLevel;
    }

    public void setmLevel(IOLevel mLevel) {
        this.mLevel = mLevel;
    }

    public Boolean getIsHiglighted() {
        return mIsHiglighted;
    }

    public void setIsHiglighted(Boolean mIsHiglighted) {
        this.mIsHiglighted = mIsHiglighted;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (mShowBorder) {

            float[] f = new float[9];
            getImageMatrix().getValues(f);

            final float scaleX = f[Matrix.MSCALE_X];
            final float scaleY = f[Matrix.MSCALE_Y];

            final Drawable d = getDrawable();

            if (null == d)
                return;

            final int origW = d.getIntrinsicWidth();
            final int origH = d.getIntrinsicHeight();

            final int actW = Math.round(origW * scaleX);
            final int actH = Math.round(origH * scaleY);

            int borderWidth = mIsHiglighted ? 6 : 4;

            Paint paint = new Paint();
            paint.setColor(mIsHiglighted ? Color.RED : Color.BLACK);
            paint.setStrokeWidth((mIsHiglighted ? 3 : 2) * borderWidth);
            paint.setStyle(Paint.Style.STROKE);


            Rect r = new Rect();

            if (getTag() != null && (getTag().equals("leftArrow") || getTag().equals("rightArrow"))) {
                r.top = 12;
                r.bottom = getHeight() - 12;
                r.left = 12;
                r.right = getWidth() - 12;
            } else {
                r.top = Math.max(mPaddingWidth / 2, getHeight() / 2 - actH / 2 - mPaddingWidth);
                r.left = Math.max(mPaddingWidth / 2, getWidth() / 2 - actW / 2 - mPaddingWidth);
                r.right = Math.min(getWidth() - mPaddingWidth / 2, getWidth() / 2 + actW / 2 + mPaddingWidth);
                r.bottom = Math.min(getHeight() - mPaddingWidth / 2, getHeight() / 2 + actH / 2 + mPaddingWidth);
            }
            canvas.drawRect(r, paint);
        }

    }
}
