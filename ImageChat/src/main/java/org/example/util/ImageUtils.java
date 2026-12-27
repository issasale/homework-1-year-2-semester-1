
package org.example.util;

import org.example.protocol.MessageCodec;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.Base64;
import java.util.Iterator;
import java.util.Locale;

public final class ImageUtils {

    public static final int MAX_WIDTH = 320;
    public static final int MAX_HEIGHT = 240;

    private static final long MAX_PIXELS = 20_000_000L;

    private ImageUtils() {
    }

    public static String encodeFile(Path path)
            throws IOException {

        if (Files.size(path) > MessageCodec.MAX_FILE_SIZE) {
            throw new IOException(
                    "Размер файла превышает 2 МБ");
        }

        byte[] bytes;

        try (InputStream input = Files.newInputStream(path)) {
            bytes = input.readNBytes(
                    MessageCodec.MAX_FILE_SIZE + 1);
        }

        if (bytes.length > MessageCodec.MAX_FILE_SIZE) {
            throw new IOException(
                    "Размер файла превышает 2 МБ");
        }

        readImage(bytes);

        return Base64.getEncoder().encodeToString(bytes);
    }

    public static BufferedImage decodeImage(String base64)
            throws IOException {

        if (base64 == null
                || base64.length() > MessageCodec.MAX_BASE64_SIZE) {

            throw new IOException(
                    "Изображение слишком большое");
        }

        byte[] bytes;

        try {
            bytes = Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Некорректные данные Base64", e);
        }

        return readImage(bytes);
    }

    private static BufferedImage readImage(byte[] bytes)
            throws IOException {

        if (bytes.length == 0
                || bytes.length > MessageCodec.MAX_FILE_SIZE) {

            throw new IOException(
                    "Недопустимый размер изображения");
        }

        try (ImageInputStream input =
                     ImageIO.createImageInputStream(
                             new ByteArrayInputStream(bytes))) {

            if (input == null) {
                throw new IOException(
                        "Не удалось открыть изображение");
            }

            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw new IOException(
                        "Повреждённое изображение");
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(input, true, true);

                String format = reader.getFormatName()
                        .toLowerCase(Locale.ROOT);

                if (!format.equals("png")
                        && !format.equals("jpeg")
                        && !format.equals("jpg")) {

                    throw new IOException(
                            "Поддерживаются только PNG и JPEG");
                }

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0
                        || (long) width * height > MAX_PIXELS) {

                    throw new IOException(
                            "Слишком большое разрешение");
                }

                BufferedImage image = reader.read(0);

                if (image == null) {
                    throw new IOException(
                            "Не удалось прочитать изображение");
                }

                return image;

            } finally {
                reader.dispose();
            }
        }
    }

    public static BufferedImage createThumbnail(
            BufferedImage original) {

        double scale = Math.min(
                (double) MAX_WIDTH / original.getWidth(),
                (double) MAX_HEIGHT / original.getHeight()
        );

        scale = Math.min(scale, 1.0);

        int width = Math.max(1,
                (int) (original.getWidth() * scale));

        int height = Math.max(1,
                (int) (original.getHeight() * scale));

        BufferedImage thumbnail = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D graphics = thumbnail.createGraphics();

        try {
            graphics.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            graphics.drawImage(
                    original, 0, 0, width, height, null);

        } finally {
            graphics.dispose();
        }

        return thumbnail;
    }
}
