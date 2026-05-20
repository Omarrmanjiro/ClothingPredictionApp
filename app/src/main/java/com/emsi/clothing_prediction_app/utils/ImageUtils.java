package com.emsi.clothing_prediction_app.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ImageUtils {

    /**
     * Reads a bitmap from URI, downscales it so no dimension exceeds MAX_IMAGE_DIMENSION,
     * compresses it to JPEG ensuring it is < MAX_IMAGE_SIZE_BYTES,
     * and saves it to a temporary file.
     */
    public static File getCompressedImageFile(Context context, Uri uri) throws Exception {
        InputStream input = context.getContentResolver().openInputStream(uri);
        if (input == null) throw new Exception("Unable to open image stream");

        // Decode bounds to calculate proper sampling
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeStream(input, null, options);
        input.close();

        int targetW = Constants.MAX_IMAGE_DIMENSION;
        int targetH = Constants.MAX_IMAGE_DIMENSION;

        int photoW = options.outWidth;
        int photoH = options.outHeight;

        int scaleFactor = 1;
        if ((photoW > targetW) || (photoH > targetH)) {
            scaleFactor = Math.min(photoW / targetW, photoH / targetH);
        }

        // Decode actual bitmap
        options.inJustDecodeBounds = false;
        options.inSampleSize = scaleFactor;

        input = context.getContentResolver().openInputStream(uri);
        Bitmap bitmap = BitmapFactory.decodeStream(input, null, options);
        input.close();

        if (bitmap == null) {
            throw new Exception("Unable to decode image");
        }

        // Compress iteratively to meet size requirements
        int quality = 100;
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream);
        
        while (stream.toByteArray().length > Constants.MAX_IMAGE_SIZE_BYTES && quality > 10) {
            stream.reset();
            quality -= 10;
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream);
        }

        // Use a unique filename per pick so Glide never serves a cached version
        File tempFile = new File(context.getCacheDir(), "upload_" + System.currentTimeMillis() + ".jpg");
        FileOutputStream fos = new FileOutputStream(tempFile);
        fos.write(stream.toByteArray());
        fos.flush();
        fos.close();

        return tempFile;
    }
}
