package com.houserental.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.File;
import java.io.InputStream;

public class ImageUtil {

    private static Image placeholderImage;

    public static Image loadImage(String absolutePath) {
        if (absolutePath != null && !absolutePath.isBlank()) {
            File f = new File(absolutePath);
            if (f.exists() && f.isFile()) {
                try { return new Image(f.toURI().toString(), true); }
                catch (Exception e) { System.err.println("[ImageUtil] " + absolutePath); }
            }
        }
        return getPlaceholder();
    }

    public static void setImage(ImageView iv, String absolutePath, double width, double height) {
        iv.setFitWidth(width); iv.setFitHeight(height);
        iv.setPreserveRatio(false); iv.setSmooth(true); iv.setCache(true);
        iv.setImage(loadImage(absolutePath));
    }

    public static Image getPlaceholder() {
        if (placeholderImage == null) {
            try {
                InputStream is = ImageUtil.class.getResourceAsStream("/com/houserental/images/placeholder.png");
                placeholderImage = is != null ? new Image(is)
                    : new Image("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==");
            } catch (Exception e) { System.err.println("[ImageUtil] Placeholder introuvable"); }
        }
        return placeholderImage;
    }
}
