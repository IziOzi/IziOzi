package it.iziozi.iziozi.core.pdfcreator;

import com.bumptech.glide.Glide;
import android.graphics.RectF;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfDocument;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;


import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import it.iziozi.iziozi.R;
import it.iziozi.iziozi.core.IOApplication;
import it.iziozi.iziozi.core.IOBoard;
import it.iziozi.iziozi.core.IOLevel;
import it.iziozi.iziozi.core.IOLinkedBoards;
import it.iziozi.iziozi.core.IOSpeakableImageButton;
import it.iziozi.iziozi.helpers.IOHelper;

/**
 * Created by Daniel on 12/11/2015.
 */
public class PdfCreatorTask extends AsyncTask<IOLevel, Void, Integer> {

    private static final String TAG = "IziOzi";
    Context context;

    int pageNum;

    // A4 at about 100 dpi
    private static final int PDF_WIDTH = 894;
    private static final int PDF_HEIGHT = 1260;

    private static final String PDF_NAME = "page.pdf";

    IOHelper.Orientation orientation;

    PdfDocument document;

    public PdfCreatorTask(Context context, IOHelper.Orientation orientation) {
        this.context = context;
        pageNum = 0;
        this.orientation = orientation;
        document = new PdfDocument();
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }


    @Override
    protected Integer doInBackground(IOLevel... level) {

        for (int i = 0; i < level[0].getInnerBoards().size(); i++) {
            IOBoard board = level[0].getBoardAtIndex(i);
            dfs(board);
        }

        OutputStream os;
        File file;

        try {
            File folder = new File(IOHelper.getStorageRoot(), IOApplication.APPLICATION_NAME + "/exports");
            folder.mkdirs();
            file = new File(folder, PDF_NAME);
            os = new BufferedOutputStream(new FileOutputStream(file));
            document.writeTo(os);
            os.close();

            return 0;

        } catch (IOException e) {
            Log.d(TAG, e.toString());

            return 1;
        }
    }

    @Override
    protected void onPostExecute(Integer returnCode) {
        if (returnCode != 0) {
            Toast.makeText(context, context.getString(R.string.pdf_create_error), Toast.LENGTH_LONG)
                    .show();
        }
        else
            IOHelper.shareFile(context, new File(IOHelper.getStorageRoot(), IOApplication.APPLICATION_NAME + "/exports/" + PDF_NAME),
                    "application/pdf", context.getString(R.string.pdf_created));
    }

    private PdfDocument.Page initNewPdfPage() {
        PdfDocument.PageInfo pageInfo;

        if (orientation.equals(IOHelper.Orientation.HORIZONTAL)) {
            pageInfo = new PdfDocument.PageInfo.Builder(PDF_HEIGHT, PDF_WIDTH, ++pageNum).create();
        }
        else {
            pageInfo = new PdfDocument.PageInfo.Builder(PDF_WIDTH, PDF_HEIGHT, ++pageNum).create();
        }

        return document.startPage(pageInfo);
    }

    private static boolean hasImage(IOSpeakableImageButton button) {
        return button.getmImageFile() != null && button.getmImageFile().length() > 0;
    }

    private void dfs(IOBoard board) {
        // first check if they are all empty pictograms on a board and short circuit
        boolean foundImg = false;
        for (int i = 0; i < board.getRows(); i++) {
            if (foundImg) break;

            for (int j = 0; j < board.getCols(); j++) {
                int index = i * board.getCols() + j;
                // The empty cells of a board that was never opened are not listed
                if (index >= board.getButtons().size()) break;

                IOSpeakableImageButton img = board.getButtons().get(index);
                if (hasImage(img)) {
                    foundImg = true;
                    break;
                }
            }
        }

        if (foundImg) {
            PdfDocument.Page page = initNewPdfPage();
            createPdfPage(board, page);
        }

        // now dfs for every linked board
        for (int i=0; i < board.getButtons().size(); i++) {
            IOSpeakableImageButton btn = board.getButtons().get(i);
            if (btn.getIsMatrioska() && btn.getLevel() != null && IOLinkedBoards.isEnabled(context)) {
                // it's a nested board
                IOLevel level = btn.getLevel();

                for (int j = 0; j < level.getInnerBoards().size(); j++) {
                    IOBoard innerBoard = level.getBoardAtIndex(j);
                    dfs(innerBoard);
                }
            }
        }
    }

    private void createPdfPage(IOBoard board, PdfDocument.Page page) {
        int pageWidth = page.getInfo().getPageWidth();
        int pageHeight = page.getInfo().getPageHeight();

        int sizeWidth = pageWidth / board.getCols();
        int sizeHeight = pageHeight / board.getRows();

        int picSize = sizeWidth < sizeHeight ? sizeWidth : sizeHeight;

        int marginLeft = (pageWidth - (picSize * board.getCols())) / (board.getCols() + 1);
        int marginTop = (pageHeight - (picSize * board.getRows())) / (board.getRows() + 1);

        for (int i = 0; i < board.getRows(); i++) {
            int top = (marginTop * (i+1)) + (picSize * i);

            for (int j=0; j < board.getCols(); j++) {
                int index = i * board.getCols() + j;
                if (index >= board.getButtons().size()) break;
                IOSpeakableImageButton btn = board.getButtons().get(index);

                Bitmap b = null;

                if (hasImage(btn)) {
                    try {
                        b = Glide.with(context.getApplicationContext()).asBitmap()
                                .load(new File(btn.getmImageFile()))
                                .submit(picSize, picSize)
                                .get();
                    } catch (Exception e) {
                        Log.w(TAG, "Image skipped: " + btn.getmImageFile(), e);
                    }
                }

                if (b != null) {
                    int left = (marginLeft * (j+1)) + (picSize * j);

                    // Keep the proportions and centre the image in its cell
                    float scale = Math.min(picSize / (float) b.getWidth(), picSize / (float) b.getHeight());
                    float width = b.getWidth() * scale;
                    float height = b.getHeight() * scale;
                    float x = left + (picSize - width) / 2;
                    float y = top + (picSize - height) / 2;
                    page.getCanvas().drawBitmap(b, null, new RectF(x, y, x + width, y + height), null);
                }
            }
        }

        document.finishPage(page);
    }
}
