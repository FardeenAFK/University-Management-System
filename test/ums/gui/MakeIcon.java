package ums.gui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Writes the app icon as a PNG: java -cp out ums.gui.MakeIcon icon.png 1024 */
public final class MakeIcon {
    private MakeIcon() { }

    public static void main(String[] a) throws Exception {
        int n = Integer.parseInt(a[1]);
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Ui.smooth(img.getGraphics());
        int pad = n / 10;
        g.translate(pad, pad);
        Ui.paintLogo(g, n - 2 * pad);
        g.dispose();
        ImageIO.write(img, "png", new File(a[0]));
    }
}
