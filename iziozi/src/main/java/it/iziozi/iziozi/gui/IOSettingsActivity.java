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

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;

import it.iziozi.iziozi.R;
import it.iziozi.iziozi.core.IOConfiguration;
import it.iziozi.iziozi.core.IOLanguage;
import it.iziozi.iziozi.core.IOLinkedBoards;
import it.iziozi.iziozi.core.IOScanDelay;
import it.iziozi.iziozi.core.IOSpeakableImageButton;
import it.iziozi.iziozi.gui.components.IOBoardPreview;

/**
 * The settings. Nothing changes until "Apply"; rows and columns go back to the board with the result.
 */
public class IOSettingsActivity extends IOActivity {

    public static final String ROWS = "rows";
    public static final String COLS = "cols";

    private static final String SECONDS = "seconds";
    private static final int MAX_CELLS = 10;

    private int mRows;
    private int mCols;
    private int mSeconds;

    private CompoundButton mBorders;
    private CompoundButton mLabels;
    private CompoundButton mSwipe;
    private CompoundButton mBigNavigation;
    private Spinner mLanguage;
    private CompoundButton mLinkedBoards;
    private Spinner mLinkStyle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        // The title of the manifest would be in the language of the device
        setTitle(R.string.settings);

        mBorders = (CompoundButton) findViewById(R.id.bordersCheckbox);
        mLabels = (CompoundButton) findViewById(R.id.label_checkbox);
        mSwipe = (CompoundButton) findViewById(R.id.swipe_checkbox);
        mBigNavigation = (CompoundButton) findViewById(R.id.bignav_checkbox);
        mLanguage = (Spinner) findViewById(R.id.spinner_lang);

        mLinkedBoards = (CompoundButton) findViewById(R.id.linked_checkbox);
        mLinkStyle = (Spinner) findViewById(R.id.spinner_link_style);

        setChoices(mLanguage, R.array.languages_array);
        setChoices(mLinkStyle, R.array.linked_styles);

        // The preview is a real cell that opens a board
        IOSpeakableImageButton cell = (IOSpeakableImageButton) findViewById(R.id.link_preview);
        cell.setIsMatrioska(true);
        cell.setShowBorder(true);

        if (savedInstanceState == null) {
            mRows = getIntent().getIntExtra(ROWS, 1);
            mCols = getIntent().getIntExtra(COLS, 1);
            mSeconds = IOScanDelay.getSeconds(this);
            mBorders.setChecked(IOConfiguration.getShowBorders());
            mLabels.setChecked(IOConfiguration.isShowLabels());
            mSwipe.setChecked(IOConfiguration.isSwipeEnabled());
            mBigNavigation.setChecked(IOConfiguration.isBigNavigation());
            mLanguage.setSelection(IOLanguage.getSelection(this));
            mLinkedBoards.setChecked(IOLinkedBoards.isEnabled(this));
            mLinkStyle.setSelection(IOLinkedBoards.getStyle(this).ordinal());
        } else {
            // Switches and language are restored by Android
            mRows = savedInstanceState.getInt(ROWS);
            mCols = savedInstanceState.getInt(COLS);
            mSeconds = savedInstanceState.getInt(SECONDS);
        }

        CompoundButton.OnCheckedChangeListener refresh = new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton button, boolean checked) {
                refresh();
            }
        };
        mBorders.setOnCheckedChangeListener(refresh);
        mLabels.setOnCheckedChangeListener(refresh);
        mLinkedBoards.setOnCheckedChangeListener(refresh);
        mLinkStyle.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refresh();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        refresh();
    }

    private void setChoices(Spinner spinner, int texts) {
        ArrayAdapter<CharSequence> choices = ArrayAdapter.createFromResource(this, texts, R.layout.spinner_textview);
        choices.setDropDownViewResource(R.layout.spinner_textview);
        spinner.setAdapter(choices);
    }

    private IOLinkedBoards.Style getLinkStyle() {
        return IOLinkedBoards.Style.values()[mLinkStyle.getSelectedItemPosition()];
    }

    public void showLinkedBoardsHelp(View button) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.linked_boards)
                .setMessage(R.string.linked_help)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        refresh();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(ROWS, mRows);
        outState.putInt(COLS, mCols);
        outState.putInt(SECONDS, mSeconds);
    }

    public void changeValue(View button) {
        int id = button.getId();
        if (id == R.id.rows_less)
            mRows--;
        else if (id == R.id.rows_more)
            mRows++;
        else if (id == R.id.cols_less)
            mCols--;
        else if (id == R.id.cols_more)
            mCols++;
        else if (id == R.id.scan_less)
            mSeconds--;
        else if (id == R.id.scan_more)
            mSeconds++;
        refresh();
    }

    private void refresh() {
        refreshStepper(R.id.rows_less, R.id.numRowsLbl, R.id.rows_more, mRows, 1, MAX_CELLS);
        refreshStepper(R.id.cols_less, R.id.numColsLbl, R.id.cols_more, mCols, 1, MAX_CELLS);
        refreshStepper(R.id.scan_less, R.id.scanDelayLbl, R.id.scan_more, mSeconds,
                IOScanDelay.MIN_SECONDS, IOScanDelay.MAX_SECONDS);
        ((TextView) findViewById(R.id.scanDelayLbl)).setText(
                getResources().getQuantityString(R.plurals.seconds, mSeconds, mSeconds));

        ((IOBoardPreview) findViewById(R.id.board_preview))
                .setBoard(mRows, mCols, mBorders.isChecked(), mLabels.isChecked());

        boolean linked = mLinkedBoards.isChecked();
        mLinkStyle.setEnabled(linked);
        findViewById(R.id.link_style_row).setAlpha(linked ? 1f : 0.4f);
        ((IOSpeakableImageButton) findViewById(R.id.link_preview)).setLinkStyle(linked ? getLinkStyle() : null);
    }

    private void refreshStepper(int less, int label, int more, int value, int min, int max) {
        findViewById(less).setEnabled(value > min);
        findViewById(more).setEnabled(value < max);
        ((TextView) findViewById(label)).setText(String.valueOf(value));
    }

    public void cancel(View button) {
        finish();
    }

    public void apply(View button) {
        IOConfiguration.setShowBorders(mBorders.isChecked());
        IOConfiguration.setShowLabels(mLabels.isChecked());
        IOConfiguration.setSwipeEnabled(mSwipe.isChecked());
        IOConfiguration.setBigNavigation(mBigNavigation.isChecked());
        IOScanDelay.setSeconds(this, mSeconds);
        IOLinkedBoards.setEnabled(this, mLinkedBoards.isChecked());
        IOLinkedBoards.setStyle(this, getLinkStyle());
        if (mLanguage.getSelectedItemPosition() != IOLanguage.getSelection(this))
            IOLanguage.setSelection(this, mLanguage.getSelectedItemPosition());

        setResult(RESULT_OK, new Intent().putExtra(ROWS, mRows).putExtra(COLS, mCols));
        finish();
    }
}
