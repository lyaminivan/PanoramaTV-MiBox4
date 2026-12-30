package com.gathin.tvhome;

import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.graphics.Color;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PhotosExifTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    // Four grey quadrants let us distinguish clockwise and counterclockwise turns.
    private File jpeg(int orientation) throws IOException {
        Bitmap image = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                int grey = (y < 16 ? 32 : 160) + (x < 32 ? 0 : 64);
                image.setPixel(x, y, Color.rgb(grey, grey, grey));
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertTrue(image.compress(Bitmap.CompressFormat.JPEG, 95, bytes));
        image.recycle();
        byte[] jpeg = bytes.toByteArray();
        File file = tmp.newFile("photo-" + orientation + ".jpg");
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) {
            out.write(jpeg, 0, 2);
            if (orientation != 0) {
                // One big-endian EXIF entry in JPEG APP1. A negative argument truncates
                // the metadata while leaving the JPEG image itself intact.
                out.writeShort(0xffe1);
                out.writeShort(orientation < 0 ? 8 : 34);
                out.writeBytes("Exif\0\0");
                if (orientation > 0) {
                    out.writeBytes("MM");
                    out.writeShort(42);
                    out.writeInt(8);
                    out.writeShort(1);
                    out.writeShort(0x0112); // Orientation, one SHORT
                    out.writeShort(3);
                    out.writeInt(1);
                    out.writeShort(orientation);
                    out.writeShort(0);
                    out.writeInt(0);
                }
            }
            out.write(jpeg, 2, jpeg.length - 2);
        }
        return file;
    }

    private void check(int tag, int width, int height, int... corners) throws IOException {
        File file = jpeg(tag);
        assertArrayEquals(new int[]{width, height}, Photos.size(file));
        Bitmap decoded = Photos.decode(file, width, height);
        assertNotNull(decoded);
        try {
            assertEquals(width, decoded.getWidth());
            assertEquals(height, decoded.getHeight());
            for (int i = 0; i < 4; i++) {
                int x = (i % 2 == 0 ? 1 : 3) * width / 4;
                int y = (i < 2 ? 1 : 3) * height / 4;
                // Allow for JPEG encoding and RGB_565 quantization.
                assertEquals("EXIF " + tag + ", quadrant " + i,
                        corners[i], Color.green(decoded.getPixel(x, y)), 12);
            }
        } finally {
            decoded.recycle();
        }
    }

    @Test public void orientationMatchesDecodedDimensionsAndPixels() throws IOException {
        check(1, 64, 32, 32, 96, 160, 224);
        check(6, 32, 64, 160, 32, 224, 96);
        check(3, 64, 32, 224, 160, 96, 32);
        check(8, 32, 64, 96, 224, 32, 160);
    }

    @Test public void mirroredExifAppliesTheFlipBeforeTheRotation() throws IOException {
        check(2, 64, 32, 96, 32, 224, 160);
        check(4, 64, 32, 160, 224, 32, 96);
        check(5, 32, 64, 32, 160, 96, 224);
        check(7, 32, 64, 224, 96, 160, 32);
    }

    @Test public void missingOrBrokenExifLeavesValidImageUpright() throws IOException {
        check(0, 64, 32, 32, 96, 160, 224);
        check(-1, 64, 32, 32, 96, 160, 224);
    }

    @Test public void invalidImageIsSkipped() throws IOException {
        File file = tmp.newFile("invalid.jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(new byte[]{1, 2, 3, 4});
        }
        assertNull(Photos.size(file));
        assertNull(Photos.decode(file, 64, 32));
    }
}
