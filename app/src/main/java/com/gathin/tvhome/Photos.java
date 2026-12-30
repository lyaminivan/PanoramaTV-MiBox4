package com.gathin.tvhome;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import androidx.exifinterface.media.ExifInterface;

import java.io.File;
import java.io.IOException;

/** EXIF-aware image decoding adapted from Photo Prints by @shivamsingh262 (#936). */
final class Photos {
    private Photos() {}

    /** Read the bounds and EXIF once per decode, before allocating the bitmap. */
    private static final class Header {
        final int width, height, rotation;
        final boolean flipped;

        Header(BitmapFactory.Options bounds, int rotation, boolean flipped) {
            this.rotation = rotation;
            this.flipped = flipped;
            boolean sideways = rotation == 90 || rotation == 270;
            width = sideways ? bounds.outHeight : bounds.outWidth;
            height = sideways ? bounds.outWidth : bounds.outHeight;
        }
    }

    private static Header header(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        try {
            ExifInterface exif = new ExifInterface(file);
            return new Header(bounds, exif.getRotationDegrees(), exif.isFlipped());
        } catch (IOException | RuntimeException ignored) {
            // A readable image may have missing or malformed metadata.
            return new Header(bounds, 0, false);
        }
    }

    static int[] size(File file) {
        Header info = header(file);
        return info == null ? null : new int[]{info.width, info.height};
    }

    /** Decodes at the smallest power-of-two size that still covers w x h, upright per EXIF; null on failure. */
    static Bitmap decode(File file, int w, int h) {
        try {
            Header info = header(file);
            if (info == null) return null;
            int sample = WallpaperSize.sampleSize(info.width, info.height, w, h);
            if (!WallpaperSize.accepted(info.width / sample, info.height / sample)) return null;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap bitmap = BitmapFactory.decodeFile(file.getPath(), opts);
            if (bitmap == null || (info.rotation == 0 && !info.flipped)) return bitmap;
            Matrix m = new Matrix();
            if (info.flipped) m.postScale(-1f, 1f);
            m.postRotate(info.rotation);
            Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, true);
            if (rotated != bitmap) bitmap.recycle();
            return rotated;
        } catch (OutOfMemoryError | RuntimeException e) {
            return null;
        }
    }
}
