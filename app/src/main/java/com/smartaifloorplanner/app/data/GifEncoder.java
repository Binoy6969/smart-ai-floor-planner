package com.smartaifloorplanner.app.data;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Original, dependency-free animated GIF89a encoder (3-3-2 palette, LZW).
 * Pure Java so it can run on any Android version and be unit-tested on a desktop JVM.
 */
public final class GifEncoder {

    private GifEncoder() {}

    /**
     * Encodes frames as an infinitely looping animated GIF.
     *
     * @param width      frame width in pixels
     * @param height     frame height in pixels
     * @param argbFrames frames as ARGB pixel arrays of length width * height
     * @param delayCs    delay between frames in centiseconds (e.g. 8 = 80 ms)
     * @return GIF bytes, or an empty array when the input is invalid
     */
    public static byte[] encode(int width, int height, int[][] argbFrames, int delayCs) {
        if (width <= 0 || height <= 0 || argbFrames == null || argbFrames.length == 0) return new byte[0];
        ByteArrayOutputStream out = new ByteArrayOutputStream(64 * 1024);
        try {
            out.write("GIF89a".getBytes(StandardCharsets.US_ASCII));

            // Logical screen descriptor
            writeShort(out, width);
            writeShort(out, height);
            out.write(0xF7); // global colour table, 8-bit colour resolution, 256 entries
            out.write(0x00); // background colour index
            out.write(0x00); // pixel aspect ratio

            // Global colour table: 3 bits red, 3 bits green, 2 bits blue (256 colours)
            for (int i = 0; i < 256; i++) {
                int r3 = (i >> 5) & 7;
                int g3 = (i >> 2) & 7;
                int b2 = i & 3;
                out.write((r3 * 255) / 7);
                out.write((g3 * 255) / 7);
                out.write((b2 * 255) / 3);
            }

            // NETSCAPE2.0 looping extension: loop forever
            out.write(0x21);
            out.write(0xFF);
            out.write(0x0B);
            out.write("NETSCAPE2.0".getBytes(StandardCharsets.US_ASCII));
            out.write(0x03);
            out.write(0x01);
            writeShort(out, 0);
            out.write(0x00);

            byte[] indices = new byte[width * height];
            for (int[] frame : argbFrames) {
                if (frame == null || frame.length < width * height) continue;
                for (int i = 0; i < indices.length; i++) {
                    int c = frame[i];
                    int r3 = ((c >> 16) & 0xFF) >> 5;
                    int g3 = ((c >> 8) & 0xFF) >> 5;
                    int b2 = (c & 0xFF) >> 6;
                    indices[i] = (byte) ((r3 << 5) | (g3 << 2) | b2);
                }

                // Graphic control extension: keep previous frame, delay, no transparency
                out.write(0x21);
                out.write(0xF9);
                out.write(0x04);
                out.write(0x04);
                writeShort(out, Math.max(1, delayCs));
                out.write(0x00);
                out.write(0x00);

                // Image descriptor (full frame, no local colour table)
                out.write(0x2C);
                writeShort(out, 0);
                writeShort(out, 0);
                writeShort(out, width);
                writeShort(out, height);
                out.write(0x00);

                // LZW compressed image data (min code size 8 for a 256-colour table)
                out.write(8);
                byte[] compressed = lzwEncode(indices, 8);
                int pos = 0;
                while (pos < compressed.length) {
                    int n = Math.min(255, compressed.length - pos);
                    out.write(n);
                    out.write(compressed, pos, n);
                    pos += n;
                }
                out.write(0x00);
            }

            out.write(0x3B); // trailer
        } catch (IOException e) {
            return new byte[0];
        }
        return out.toByteArray();
    }

    /** LZW encoder for GIF image data. Pure logic, no Android dependencies. */
    static byte[] lzwEncode(byte[] pixels, int minCodeSize) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(pixels.length / 2 + 16);
        BitWriter bw = new BitWriter(out);
        int clearCode = 1 << minCodeSize;
        int eofCode = clearCode + 1;
        int codeSize = minCodeSize + 1;
        int nextCode = eofCode + 1;
        // Dictionary keyed by (prefix << 8 | suffix); stores assigned code + 1, 0 = empty.
        int[] dict = new int[1 << 20];

        bw.write(clearCode, codeSize);
        if (pixels.length == 0) {
            bw.write(eofCode, codeSize);
            bw.flush();
            return out.toByteArray();
        }
        int prefix = pixels[0] & 0xFF;
        for (int i = 1; i < pixels.length; i++) {
            int suffix = pixels[i] & 0xFF;
            int key = (prefix << 8) | suffix;
            int found = dict[key];
            if (found != 0) {
                prefix = found - 1;
                continue;
            }
            bw.write(prefix, codeSize);
            dict[key] = nextCode + 1;
            nextCode++;
            // The decoder assigns the matching dictionary entry one code later, so the
            // encoder grows its code size once its own next code passes the limit.
            if (nextCode > (1 << codeSize) && codeSize < 12) {
                codeSize++;
            }
            if (nextCode == 4096) {
                bw.write(clearCode, codeSize);
                Arrays.fill(dict, 0);
                nextCode = eofCode + 1;
                codeSize = minCodeSize + 1;
            }
            prefix = suffix;
        }
        bw.write(prefix, codeSize);
        bw.write(eofCode, codeSize);
        bw.flush();
        return out.toByteArray();
    }

    private static void writeShort(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >> 8) & 0xFF);
    }

    private static final class BitWriter {
        private final ByteArrayOutputStream out;
        private int bitBuf = 0;
        private int bitCount = 0;

        BitWriter(ByteArrayOutputStream out) {
            this.out = out;
        }

        void write(int code, int size) {
            bitBuf |= (code & ((1 << size) - 1)) << bitCount;
            bitCount += size;
            while (bitCount >= 8) {
                out.write(bitBuf & 0xFF);
                bitBuf >>>= 8;
                bitCount -= 8;
            }
        }

        void flush() {
            if (bitCount > 0) {
                out.write(bitBuf & 0xFF);
                bitBuf = 0;
                bitCount = 0;
            }
        }
    }
}
