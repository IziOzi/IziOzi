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

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.webkit.MimeTypeMap;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import org.apache.commons.io.FileUtils;
import it.iziozi.iziozi.helpers.IOImages;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.SearchManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import it.iziozi.iziozi.gui.components.IOIcons;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;

import it.iziozi.iziozi.R;
import it.iziozi.iziozi.core.IOApplication;
import it.iziozi.iziozi.gui.components.IOApplicationPickerFragment;
import it.iziozi.iziozi.gui.components.IOMediaManagerFragment;
import it.iziozi.iziozi.helpers.IOHelper;


public class IOCreateButtonActivity extends AppCompatActivity {

    private final String TAG = "IOCreateButtonActivity";

    public final static String IMAGE_FILE = "image_file";
    public final static String VIDEO_FILE = "image_file";
    public final static String IMAGE_TITLE = "image_title";
    public final static String IMAGE_URL = "image_url";

    private final static int IMAGE_CAMERA_PICK_INTENT = 101;
    private final static int IMAGE_GALLERY_PICK_INTENT = 100;
    private final static int RECORD_AUDIO_PERMISSION = 102;

    private SearchView mSearchView;
    private ImageButton mImageButton;
    private EditText mTitleText, mTextText;
    private TextView mTapHereTextView;
    private TextView mAppStatusText;

    private String mImageFile = null;
    private String mVideoFile = null;
    private String mImageTitle = null;
    private String mImageText = null;
    private String mImageUrl = null;
    private String mAudioFile = null;
    private String mIntentName = null;
    private String mIntentPackageName = null;

    private TextView mPlayIcon;
    private TextView mRecordIcon;
    private TextView mDeleteIcon;

    private ViewGroup mMainView;
    private View mRecordingOverlay;

    /*
    * Multimedia fragment manager
    * */
    private ViewGroup mOverlayView;
    private FrameLayout mFragmentContainer;

    private File mFileDir, mDestinationFile;
    private String cameraFile = null;

    private int mButtonIndex;

    /*
    * Audio capture and playback
    * */
    private static final String LOG_TAG = "AudioRecordTest";

    private MediaRecorder mRecorder = null;
    private MediaPlayer mPlayer = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        Bundle extras = getIntent().getExtras();

        if (extras != null) {
            mImageTitle = extras.getString(IOBoardActivity.BUTTON_TITLE);
            mImageFile = extras.getString(IOBoardActivity.BUTTON_IMAGE_FILE);
            mImageText = extras.getString(IOBoardActivity.BUTTON_TEXT);
            mImageUrl = extras.getString(IOBoardActivity.BUTTON_URL);
            mAudioFile = extras.getString(IOBoardActivity.BUTTON_AUDIO_FILE);
            mVideoFile = extras.getString(IOBoardActivity.BUTTON_VIDEO_FILE);
            mIntentName = extras.getString(IOBoardActivity.BUTTON_INTENT_NAME);
            mIntentPackageName = extras.getString(IOBoardActivity.BUTTON_INTENT_PACKAGENAME);
        }

        if (savedInstanceState != null) {
            cameraFile = savedInstanceState.getString("cameraFile");
            mImageFile = savedInstanceState.getString(IOBoardActivity.BUTTON_IMAGE_FILE);
            mAudioFile = savedInstanceState.getString(IOBoardActivity.BUTTON_AUDIO_FILE);
            mVideoFile = savedInstanceState.getString(IOBoardActivity.BUTTON_VIDEO_FILE);
            mImageUrl = savedInstanceState.getString(IOBoardActivity.BUTTON_URL);
        }

        mButtonIndex = getIntent().getExtras().getInt(IOBoardActivity.BUTTON_INDEX);

        setContentView(R.layout.create_button_activity_layout);

        mMainView = (ViewGroup) findViewById(R.id.mainLayout);

        mImageButton = (ImageButton) findViewById(R.id.CreateButtonImageBtn);
        mTitleText = (EditText) findViewById(R.id.CreateButtonTitleText);
        mTextText = (EditText) findViewById(R.id.CreateButtonTextText);
        mTapHereTextView = (TextView) findViewById(R.id.CreateButtonTapLabel);
        mAppStatusText = (TextView) findViewById(R.id.app_status_text);

        mOverlayView = (ViewGroup) findViewById(R.id.createButtonOverlayView);
        mFragmentContainer = (FrameLayout) findViewById(R.id.createButtonFragmentContainer);

        if (mImageTitle != null)
            mTitleText.setText(mImageTitle);

        if (mImageText != null)
            mTextText.setText(mImageText);

        if (mImageFile != null && mImageFile.length() > 0) {
            mImageButton.setImageBitmap(IOImages.load(new File(mImageFile)));
            mTapHereTextView.setVisibility(View.INVISIBLE);

            mTapHereTextView.setVisibility(View.INVISIBLE);

        }

        if (mIntentName != null && mIntentName.length() > 0) {
            mAppStatusText.setText(mIntentName);
        }


        mPlayIcon = (TextView) findViewById(R.id.createButtonPlayIcon);
        mRecordIcon = (TextView) findViewById(R.id.createButtonRecordIcon);
        mDeleteIcon = (TextView) findViewById(R.id.createButtonDeleteIcon);

        TextView imageIcon = (TextView) findViewById(R.id.createButtonImageIcon);
        TextView saveIcon = (TextView) findViewById(R.id.createButtonSaveIcon);

        mPlayIcon.setText(null);
        mRecordIcon.setText(null);
        mDeleteIcon.setText(null);

        imageIcon.setText(null);
        saveIcon.setText(null);

        IOIcons.setIcon(mPlayIcon, IOIcons.PLAY);
        IOIcons.setIcon(mRecordIcon, IOIcons.CIRCLE);
        IOIcons.setIcon(mDeleteIcon, IOIcons.TRASH_O);
        IOIcons.setIcon(imageIcon, IOIcons.PICTURE_O);
        IOIcons.setIcon(saveIcon, IOIcons.SAVE);

        mPlayIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playAudio(null);
            }
        });

        mRecordIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                recordAudio(null);
            }
        });

        mDeleteIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAudio(null);
            }
        });

        imageIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doTapOnImage(null);
            }
        });

        saveIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doSave(null);
            }
        });

        updateAudioTextLabel();

    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("cameraFile", cameraFile);
        outState.putString(IOBoardActivity.BUTTON_IMAGE_FILE, mImageFile);
        outState.putString(IOBoardActivity.BUTTON_AUDIO_FILE, mAudioFile);
        outState.putString(IOBoardActivity.BUTTON_VIDEO_FILE, mVideoFile);
        outState.putString(IOBoardActivity.BUTTON_URL, mImageUrl);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        Bundle extras = intent.getExtras();
        String pictoFile = extras.getString(IMAGE_FILE);

        String pictoUrl = extras.getString(IMAGE_URL);
        String pictoTitle = extras.getString(IMAGE_TITLE);

        if (pictoFile != null) {
            mImageFile = pictoFile;

            mImageButton.setImageBitmap(IOImages.load(new File(pictoFile)));
            mTapHereTextView.setVisibility(View.INVISIBLE);
        }

        if (pictoUrl != null) {
            mImageUrl = pictoUrl;
        }

        mImageTitle = pictoTitle;

        mTitleText.setText(pictoTitle);
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideKeyboard();
/*
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
*/

    }

    @Override
    protected void onPause() {
        super.onPause();

        if (mRecorder != null) {
            mRecorder.release();
            mRecorder = null;
        }

        if (mPlayer != null) {
            mPlayer.release();
            mPlayer = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.create_button, menu);

        // Get the SearchView and set the searchable configuration
        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        SearchView searchView = (SearchView) menu.findItem(R.id.search).getActionView();

        if (null != searchView) {
            searchView.setSearchableInfo(searchManager.getSearchableInfo(getComponentName()));
            searchView.setSubmitButtonEnabled(true);


            searchView.setOnQueryTextFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (!hasFocus)
                        mSearchView.setIconified(true);
                    else
                        hideRecordingOverlay();
                }
            });
            mSearchView = searchView;
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        hideRecordingOverlay();

        switch (item.getItemId()) {

            case R.id.manageMedias:
                manageMedias();
                break;

            default:
                hideOverlayView();
                break;
        }


        return super.onOptionsItemSelected(item);
    }

    private void manageMedias() {
        if (IOHelper.isStorageAvailable()) {

            if (null != mOverlayView && mOverlayView.getVisibility() == View.INVISIBLE) {

                getFragmentManager().beginTransaction()
                        .add(mFragmentContainer.getId(), new IOMediaManagerFragment())
                        .commit();

                AlphaAnimation a = new AlphaAnimation(0.f, 1.f);
                a.setDuration(500);

                mOverlayView.setVisibility(View.VISIBLE);
                mOverlayView.startAnimation(a);
            }
        }
    }

    @Override
    public void onBackPressed() {

        if (mOverlayView != null && View.VISIBLE == mOverlayView.getVisibility()) {
            hideOverlayView();
        } else if (null != mRecordingOverlay)
            hideRecordingOverlay();
        else {
//            super.onBackPressed();
            showExitDialog(this);
        }
    }

    private void showExitDialog(final Activity activity) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.exit))
                .setCancelable(false)
                .setMessage(getString(R.string.alert_dialog_exit))
                .setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        activity.finish();
                    }
                })
                .setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .create();
        dialog.show();
    }

    private void hideKeyboard() {
        InputMethodManager inputManager = (InputMethodManager) this.getSystemService(Context.INPUT_METHOD_SERVICE);

        // check if no view has focus:
        View view = this.getCurrentFocus();
        if (view != null) {
            inputManager.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }

    private void updateAudioTextLabel() {
        TextView audioTextView = (TextView) findViewById(R.id.audioFileStatusTextView);

        if (null != mAudioFile && mAudioFile.length() > 0) {
            final SharedPreferences preferences = getSharedPreferences(IOApplication.APPLICATION_NAME, Context.MODE_PRIVATE);

            File aFile = new File(mAudioFile);

            String labeledName = preferences.getString(aFile.getName(), "");
            if (labeledName.length() == 0)
                labeledName = aFile.getName();
            audioTextView.setText(labeledName);
        } else {
            audioTextView.setText(getString(R.string.no_audio_file));
        }
    }

    private void hideOverlayView() {


        if (mOverlayView != null && mOverlayView.getVisibility() == View.VISIBLE) {

            AlphaAnimation a = new AlphaAnimation(1.0f, 0.f);
            a.setDuration(500);

            a.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    mOverlayView.setVisibility(View.INVISIBLE);

                    getFragmentManager().beginTransaction()
                            .remove(getFragmentManager().findFragmentById(mFragmentContainer.getId()))
                            .commit();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });

            mOverlayView.startAnimation(a);
        }
    }

    public void doSave(View v) {
        Intent resultIntent = new Intent();
        if (mImageFile != null)
            resultIntent.putExtra(IOBoardActivity.BUTTON_IMAGE_FILE, mImageFile);

        mImageTitle = mTitleText.getText().toString();

        if (mImageTitle != null && mImageTitle.length() > 0)
            resultIntent.putExtra(IOBoardActivity.BUTTON_TITLE, mImageTitle);

        mImageText = mTextText.getText().toString();

        if (mImageText != null && mImageText.length() > 0)
            resultIntent.putExtra(IOBoardActivity.BUTTON_TEXT, mImageText);

        if (mImageUrl != null && mImageUrl.length() > 0)
            resultIntent.putExtra(IOBoardActivity.BUTTON_URL, mImageUrl);

        if (mAudioFile != null && mAudioFile.length() > 0)
            resultIntent.putExtra(IOBoardActivity.BUTTON_AUDIO_FILE, mAudioFile);

        if (mVideoFile != null && mVideoFile.length() > 0)
            resultIntent.putExtra(IOBoardActivity.BUTTON_VIDEO_FILE, mVideoFile);

        if (mIntentName != null && mIntentName.length() > 0)
            resultIntent.putExtra(IOBoardActivity.BUTTON_INTENT_NAME, mIntentName);

        if (mIntentPackageName != null && mIntentPackageName.length() > 0)
            resultIntent.putExtra(IOBoardActivity.BUTTON_INTENT_PACKAGENAME, mIntentPackageName);

        resultIntent.putExtra(IOBoardActivity.BUTTON_INDEX, mButtonIndex);

        setResult(RESULT_OK, resultIntent);

        Toast.makeText(this, getString(R.string.save_done), Toast.LENGTH_SHORT).show();

        finish();
    }

    public void doTapOnImage(View v) {

        hideKeyboard();

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.select_dialog_item);
        adapter.add(getResources().getString(R.string.img_search));
        adapter.add(getResources().getString(R.string.img_gallery));
        adapter.add(getResources().getString(R.string.img_camera));

        adapter.add(getString(R.string.add_intent));
        adapter.add(getString(R.string.remove_intent));

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getResources().getString(R.string.choose))
                .setAdapter(adapter, new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Log.d("media_debug", "click on item " + which);
                        if (which == 0)
                            searchImage();
                        else if (which == 1)
                            pickFromGallery();
                        else if (which == 2 && getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY))
                            pickFromCamera();
                        else if (which == 3) {
                            //Link application
                            doLinkApplication();
                        } else if (which == 4) {
                            //remove application
                            doUnlinkApplication();
                        }

                    }
                }).setNegativeButton(getResources().getString(R.string.cancel), null)
                .create().show();


    }

    private void doLinkApplication() {

        if (null != mOverlayView && mOverlayView.getVisibility() == View.INVISIBLE) {

            IOApplicationPickerFragment pickerFragment = IOApplicationPickerFragment.getInstance(new IOApplicationPickerFragment.IOApplicationSelectionListener() {
                @Override
                public void onApplicationSelected(ResolveInfo resolveInfo) {

                    mIntentName = resolveInfo.activityInfo.name;
                    mIntentPackageName = resolveInfo.activityInfo.applicationInfo.packageName;

                    mAppStatusText.setText(mIntentName);

                    if (mImageFile == null || mImageFile.length() == 0) {
                        mTapHereTextView.setVisibility(View.INVISIBLE);

                        Drawable icon = null;
                        try {
                            icon = getPackageManager().getApplicationIcon(mIntentPackageName);
                            mImageButton.setImageDrawable(icon);
                        } catch (PackageManager.NameNotFoundException e) {
                            e.printStackTrace();
                        }

                    }

                    onBackPressed();

                }
            });

            getFragmentManager().beginTransaction()
                    .add(mFragmentContainer.getId(), pickerFragment)
                    .commit();

            AlphaAnimation a = new AlphaAnimation(0.f, 1.f);
            a.setDuration(500);

            mOverlayView.setVisibility(View.VISIBLE);
            mOverlayView.startAnimation(a);
        }

    }

    private void doUnlinkApplication() {
        mIntentName = "";
        mIntentPackageName = "";

        mAppStatusText.setText(getString(R.string.no_application));
    }

    private void searchImage() {
        mSearchView.setIconified(false);
        mSearchView.requestFocus();

    }

    private void pickFromCamera() {

        if (IOHelper.isStorageAvailable()) {

            mFileDir = new File(IOHelper.CONFIG_BASE_DIR + File.separator + "images");
            if (!mFileDir.isDirectory())
                mFileDir.mkdirs();

            mDestinationFile = new File(mFileDir, new Date().getTime() + ".jpg");
            cameraFile = mDestinationFile.getAbsolutePath();
            try {
                if (!mDestinationFile.createNewFile())
                    Log.e("check", "unable to create empty file");

                Intent i = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                Uri photoUri = IOHelper.getShareableUri(this, mDestinationFile);
                i.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                // Before Android 5.1 the permission is granted only through the clip data
                i.setClipData(ClipData.newRawUri(null, photoUri));
                i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivityForResult(i, IMAGE_CAMERA_PICK_INTENT);

            } catch (IOException | ActivityNotFoundException ex) {
                Log.e(TAG, "Unable to take a picture", ex);
                mDestinationFile.delete();
                Toast.makeText(this, getString(R.string.feature_unavailable), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void pickFromGallery() {
        if (IOHelper.isStorageAvailable()) {

            Intent pickIntent = new Intent(Intent.ACTION_GET_CONTENT);
            pickIntent.addCategory(Intent.CATEGORY_OPENABLE);
            pickIntent.setType("*/*");
            pickIntent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            try {
                startActivityForResult(pickIntent, IMAGE_GALLERY_PICK_INTENT);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, getString(R.string.feature_unavailable), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {


        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case IMAGE_GALLERY_PICK_INTENT: {
                    if (data != null && data.getData() != null)
                        importFromGallery(data.getData());
                    break;
                }

                case IMAGE_CAMERA_PICK_INTENT: {
                    if (cameraFile != null)
                        useImage(IOImages.load(new File(cameraFile)), new File(cameraFile));
                    break;
                }

                default:
                    super.onActivityResult(requestCode, resultCode, data);
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void importFromGallery(Uri selected) {
        String type = getContentResolver().getType(selected);
        long timestamp = new Date().getTime();
        File imageFile = new File(IOHelper.CONFIG_BASE_DIR, "images" + File.separator + timestamp + ".jpg");

        try {
            if (type != null && type.startsWith("video/")) {
                String extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(type);
                File videoFile = new File(IOHelper.CONFIG_BASE_DIR, "video" + File.separator + timestamp
                        + "." + (extension != null ? extension : "mp4"));
                copyToFile(selected, videoFile);

                mVideoFile = videoFile.toString();
                useImage(ThumbnailUtils.createVideoThumbnail(mVideoFile, MediaStore.Images.Thumbnails.MINI_KIND), imageFile);
            } else {
                copyToFile(selected, imageFile);
                useImage(IOImages.load(imageFile), imageFile);
            }
        } catch (IOException | SecurityException e) {
            Log.e(TAG, "Unable to import " + selected, e);
            Toast.makeText(this, getString(R.string.image_save_error), Toast.LENGTH_LONG).show();
        }
    }

    private void copyToFile(Uri source, File target) throws IOException {
        InputStream in = getContentResolver().openInputStream(source);
        if (in == null)
            throw new FileNotFoundException(source.toString());
        FileUtils.copyInputStreamToFile(in, target);
    }

    private void useImage(Bitmap bitmap, File target) {
        try {
            if (bitmap == null)
                throw new IOException("Not an image");
            IOImages.save(bitmap, target);
            mImageButton.setImageBitmap(bitmap);
            mTapHereTextView.setVisibility(View.INVISIBLE);
            mImageFile = target.toString();
        } catch (IOException e) {
            Log.e(TAG, "Unable to save " + target, e);
            target.delete();
            Toast.makeText(this, getString(R.string.image_save_error), Toast.LENGTH_LONG).show();
        }
    }


    public void recordAudio(View v) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_PERMISSION);
            return;
        }

        if (IOHelper.isStorageAvailable()) {

            hideKeyboard();
            onRecord(true);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == RECORD_AUDIO_PERMISSION && grantResults.length > 0) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED)
                recordAudio(null);
            else
                Toast.makeText(this, getString(R.string.audio_record_error), Toast.LENGTH_LONG).show();
        }
    }

    public void clearAudio(View v) {
        Log.d("audio_debug", "audio file:" + mAudioFile);
        mAudioFile = null;
        updateAudioTextLabel();

        Toast.makeText(this, getString(R.string.audio_deleted), Toast.LENGTH_SHORT).show();
    }

    public void playAudio(View v) {

        if (IOHelper.isStorageAvailable()) {

            if (mAudioFile == null || (mPlayer != null && mPlayer.isPlaying())) {

                if (mPlayer == null)
                    return;

                onPlay(false);
                return;
            }

            onPlay(true);
        }
    }

    public String getAudioFile() {
        return mAudioFile;
    }

    public void setAudioFile(String mAudioFile) {
        this.mAudioFile = mAudioFile;
        updateAudioTextLabel();
    }

    /*
    * Audio capture and playback methods
    * */


    private void onRecord(boolean start) {
        if (null == mRecordingOverlay) {

            mRecordingOverlay = getLayoutInflater().inflate(R.layout.recording_overlay_view, null);
            mRecordingOverlay.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));


            TextView iconTextView = (TextView) mRecordingOverlay.findViewById(R.id.recordingTextView);
            iconTextView.setText(null);
            IOIcons.setIcon(iconTextView, IOIcons.MICROPHONE);

            mMainView.addView(mRecordingOverlay);
            AlphaAnimation a = new AlphaAnimation(0.f, 1.f);
            a.setDuration(500);
            mRecordingOverlay.startAnimation(a);

            AnimationSet animationSet = (AnimationSet) AnimationUtils.loadAnimation(this, R.anim.pulse_animation);
            mRecordingOverlay.findViewById(R.id.recordingTextView).startAnimation(animationSet);

            startRecording();
        } else {

            hideRecordingOverlay();

        }
    }

    private void onPlay(boolean start) {
        if (start) {
            startPlaying();
        } else {
            stopPlaying();
        }
    }

    private void hideRecordingOverlay() {

        if (null == mRecordingOverlay)
            return;


        AlphaAnimation a = new AlphaAnimation(1.0f, 0.f);
        a.setDuration(500);

        a.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                stopRecording();
                mMainView.removeView(mRecordingOverlay);
                mRecordingOverlay = null;
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });

        mRecordingOverlay.startAnimation(a);
    }


    private void startPlaying() {

        mPlayer = new MediaPlayer();
        mPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);

        try {
            mPlayer.setDataSource(mAudioFile);
            mPlayer.prepare();

            mPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    stopPlaying();
                }
            });

            mPlayer.start();


        } catch (IOException e) {
            Log.e(LOG_TAG, "prepare() failed");
        }
    }

    private void stopPlaying() {
        mPlayer.reset();
        mPlayer.release();
        mPlayer = null;
    }

    private void startRecording() {

        mFileDir = new File(IOHelper.CONFIG_BASE_DIR + File.separator + "audio");
        if (!mFileDir.isDirectory())
            mFileDir.mkdirs();

        mRecorder = new MediaRecorder();
        mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);

        mRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        mRecorder.setAudioEncodingBitRate(96000);
        mRecorder.setAudioSamplingRate(44100);


        mAudioFile = mFileDir + "/" + new Date().getTime() + ".mp4";
        mRecorder.setOutputFile(mAudioFile);


        try {
            mRecorder.prepare();
            mRecorder.start();
        } catch (IOException | RuntimeException e) {
            Log.e(LOG_TAG, "Unable to record", e);
            mRecorder.release();
            mRecorder = null;
            discardRecording();
            Toast.makeText(this, getString(R.string.audio_record_error), Toast.LENGTH_LONG).show();
        }

    }

    private void stopRecording() {
        if (mRecorder != null) {
            try {
                mRecorder.stop();
            } catch (RuntimeException e) {
                // Thrown when the recording is too short to hold any sound
                Log.w(LOG_TAG, "Nothing was recorded", e);
                discardRecording();
            }
            mRecorder.release();
            mRecorder = null;
        }
        updateAudioTextLabel();
    }

    private void discardRecording() {
        if (mAudioFile != null)
            new File(mAudioFile).delete();
        mAudioFile = null;
    }


}
