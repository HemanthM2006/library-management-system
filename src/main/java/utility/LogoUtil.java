package utility;

import javax.swing.ImageIcon;
import java.awt.Image;
import java.net.URL;

/**
 * Utility for loading and scaling the ATRIA college logo.
 */
public final class LogoUtil {

    private static final String LOGO_PATH = "/images/atria_logo.png";

    private LogoUtil() {
    }

    /**
     * Loads the raw logo image for use as a window/dialog icon.
     */
    public static Image getWindowIcon() {
        URL imgUrl = LogoUtil.class.getResource(LOGO_PATH);
        if (imgUrl == null) {
            imgUrl = LogoUtil.class.getClassLoader().getResource("images/atria_logo.png");
        }
        if (imgUrl != null) {
            return new ImageIcon(imgUrl).getImage();
        }
        return null;
    }

    /**
     * Loads the logo image and scales it dynamically to fit within the specified bounds,
     * maintaining the original aspect ratio to prevent distortion.
     */
    public static ImageIcon getScaledLogo(int maxWidth, int maxHeight) {
        URL imgUrl = LogoUtil.class.getResource(LOGO_PATH);
        if (imgUrl == null) {
            imgUrl = LogoUtil.class.getClassLoader().getResource("images/atria_logo.png");
        }
        if (imgUrl != null) {
            ImageIcon icon = new ImageIcon(imgUrl);
            Image img = icon.getImage();
            int width = img.getWidth(null);
            int height = img.getHeight(null);
            if (width > 0 && height > 0) {
                double ratio = (double) width / height;
                int newWidth = maxWidth;
                int newHeight = (int) (newWidth / ratio);
                if (newHeight > maxHeight) {
                    newHeight = maxHeight;
                    newWidth = (int) (newHeight * ratio);
                }
                return new ImageIcon(img.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH));
            }
        }
        return null;
    }
}
