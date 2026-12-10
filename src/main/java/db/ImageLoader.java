package db;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URI;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class ImageLoader {

    public static ImageIcon loadScaledIcon(String path, int width, int height) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        try {
            BufferedImage img = null;
            File file = new File(path);
            if (file.exists() && file.isFile()) {
                img = ImageIO.read(file);
            } else {
                URL res = ImageLoader.class.getResource(path.startsWith("/") ? path : "/" + path);
                if (res != null) {
                    img = ImageIO.read(res);
                } else if (path.startsWith("http://") || path.startsWith("https://")) {
                    img = ImageIO.read(URI.create(path).toURL());
                }
            }
            if (img != null) {
                Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static JLabel createImageLabel(String path, int width, int height, String fallbackText) {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setBounds(0, 0, width, height);
        ImageIcon icon = loadScaledIcon(path, width, height);
        if (icon != null) {
            lbl.setIcon(icon);
        } else {
            lbl.setText(fallbackText != null ? fallbackText : "No Image");
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lbl.setForeground(new Color(140, 135, 125));
        }
        return lbl;
    }
}