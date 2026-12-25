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

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.resource.bitmap.FitCenter;
import it.iziozi.iziozi.core.IOLanguage;
import it.iziozi.iziozi.core.IOPictogramClient;
import it.iziozi.iziozi.core.IOPictogramCross;
import android.app.Activity;
import android.app.ProgressDialog;
import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;



import java.io.File;
import java.util.ArrayList;
import java.util.List;

import it.iziozi.iziozi.R;
import it.iziozi.iziozi.core.dbclasses.IOPictogram;
import it.iziozi.iziozi.helpers.IOHelper;

public class IORemoteImageSearchActivity extends IOActivity {

    private GridView mGridView;
    private List<IOPictogram> mPictograms;

    private TextView mEmptyTextView;

    private ProgressDialog mRingProgressDialog;

    boolean isSpeechBoardSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_smimages_search);

        mGridView = (GridView) findViewById(R.id.ImageSearchGridView);
        mEmptyTextView = (TextView) findViewById(R.id.ImageSearchNotFoundText);
        mEmptyTextView.setText(getString(R.string.no_picto_found));
        mEmptyTextView.setVisibility(View.INVISIBLE);

/*
        mGridView.setNumColumns(5);
*/
        mGridView.setAdapter(new RemoteImagesGridAdapter(this, R.layout.image_grid_cell));

        mGridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                final IOPictogram pictogram = mPictograms.get(position);
                final File pictoFile = new File(IOHelper.CONFIG_BASE_DIR, "images" + File.separator + pictogram.getFilePath());

                if (pictoFile.exists()) {
                    returnPictogram(pictogram, pictoFile);
                    return;
                }

                final ProgressDialog progressDialog = ProgressDialog.show(IORemoteImageSearchActivity.this,
                        getString(R.string.image_download_title), getString(R.string.download_text), true);

                IOPictogramClient.download(pictogram.getUrl(), pictoFile, new IOPictogramClient.Callback<File>() {
                    @Override
                    public void onSuccess(File file) {
                        if (isDestroyed())
                            return;
                        progressDialog.dismiss();
                        returnPictogram(pictogram, file);
                    }

                    @Override
                    public void onFailure(Exception error) {
                        if (isDestroyed())
                            return;
                        progressDialog.dismiss();
                        Toast.makeText(getApplicationContext(), getString(R.string.download_error), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        handleIntent(getIntent());

    }

    @Override
    protected void onNewIntent(Intent intent) {
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (Intent.ACTION_SEARCH.equals(intent.getAction())) {
            String query = intent.getStringExtra(SearchManager.QUERY);
            isSpeechBoardSearch = intent.getBooleanExtra(SpeechBoardActivity.class.getSimpleName(), false);
            searchImages(query);
        }
    }

    private void returnPictogram(IOPictogram pictogram, File file) {
        if (isSpeechBoardSearch) {
            Intent result = new Intent();
            result.putExtra(SpeechBoardActivity.IMAGE_URL, pictogram.getUrl());
            result.putExtra(SpeechBoardActivity.IMAGE_TITLE, pictogram.getDescription());
            result.putExtra(SpeechBoardActivity.IMAGE_FILE, file.toString());
            setResult(RESULT_OK, result);
            finish();
        } else {
            Intent backIntent = new Intent(this, IOCreateButtonActivity.class);
            backIntent.putExtra(IOCreateButtonActivity.IMAGE_URL, pictogram.getUrl());
            backIntent.putExtra(IOCreateButtonActivity.IMAGE_TITLE, pictogram.getDescription());
            backIntent.putExtra(IOCreateButtonActivity.IMAGE_FILE, file.toString());
            finish();
            startActivity(backIntent);
        }
    }

    private void searchImages(String queryString) {

        mPictograms = new ArrayList<IOPictogram>();
        mEmptyTextView.setVisibility(View.INVISIBLE);

        if (queryString == null || queryString.trim().length() == 0) {
            mEmptyTextView.setVisibility(View.VISIBLE);
            return;
        }

        if (mRingProgressDialog != null)
            mRingProgressDialog.dismiss();
        mRingProgressDialog = ProgressDialog.show(this, getString(R.string.please_wait), getString(R.string.search_in_progress), true);

        IOPictogramClient.search(queryString, IOLanguage.getLocale(this), new IOPictogramClient.Callback<List<IOPictogram>>() {
            @Override
            public void onSuccess(List<IOPictogram> pictograms) {
                if (isDestroyed())
                    return;
                mRingProgressDialog.dismiss();
                mPictograms = pictograms;
                mEmptyTextView.setVisibility(pictograms.isEmpty() ? View.VISIBLE : View.INVISIBLE);
                ((RemoteImagesGridAdapter) mGridView.getAdapter()).notifyDataSetChanged();
            }

            @Override
            public void onFailure(Exception error) {
                if (isDestroyed())
                    return;
                mRingProgressDialog.dismiss();
                Toast.makeText(getApplicationContext(), getString(R.string.request_error), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        //getMenuInflater().inflate(R.menu.smimages_search, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private class RemoteImagesGridAdapter extends ArrayAdapter<IOPictogram> {

        private int resId;

        public RemoteImagesGridAdapter(Context context, int resId) {
            super(context, resId);
            this.resId = resId;
        }

        @Override
        public int getCount() {
            return mPictograms != null ? mPictograms.size() : 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            if (convertView == null)
                convertView = getLayoutInflater().inflate(resId, parent, false);

            ImageView imageView = (ImageView) convertView.findViewById(R.id.ImageSearchCellImageView);

            TextView titleText = (TextView) convertView.findViewById(R.id.ImageSearchCellTitleText);
            TextView categoryText = (TextView) convertView.findViewById(R.id.ImageSearchCellCategoryText);

            IOPictogram pictogram = mPictograms.get(position);

            RequestBuilder<Drawable> image = Glide.with(IORemoteImageSearchActivity.this).load(pictogram.getUrl());
            if (IOPictogramCross.isIn(pictogram.getUrl()))
                image = image.transform(new FitCenter(), new IOPictogramCross());
            else
                image = image.fitCenter();
            image.into(imageView);

            Log.d("pictogram debug", pictogram.getUrl());

            categoryText.setText(pictogram.getType());
            titleText.setText(pictogram.getDescription());


            return convertView;
        }
    }


}
