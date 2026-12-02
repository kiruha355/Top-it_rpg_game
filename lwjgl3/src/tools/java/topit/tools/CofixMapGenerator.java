package topit.tools;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public final class CofixMapGenerator {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 556;
    private static final int LEFT = 92;
    private static final int TOP = 92;
    private static final int ROOM_WIDTH = 616;
    private static final int ROOM_HEIGHT = 440;
    private static final int CELL = 4;
    private static final Path MAPS = Path.of("assets/maps");

    public static void main(String[] args) throws IOException {
        BufferedImage source = ImageIO.read(Path.of("art/maps/cofix-source.png").toFile());
        BufferedImage map = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = map.createGraphics();
        g.setColor(new Color(0x19191f));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(source, LEFT, TOP, ROOM_WIDTH, ROOM_HEIGHT, null);
        g.dispose();
        ImageIO.write(map, "png", MAPS.resolve("cofix.png").toFile());
        ImageIO.write(walkMask(source), "png", MAPS.resolve("cofix-walk.png").toFile());
    }

    private static BufferedImage walkMask(BufferedImage source) {
        BufferedImage mask = new BufferedImage(WIDTH / CELL, HEIGHT / CELL, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = mask.createGraphics();
        g.scale(1.0 / CELL, 1.0 / CELL);
        g.translate(LEFT, TOP);
        g.scale((double) ROOM_WIDTH / source.getWidth(), (double) ROOM_HEIGHT / source.getHeight());
        g.setColor(Color.WHITE);
        g.fillRect(150, 351, 1240, 664);
        g.fillRect(645, 1000, 196, 46);
        g.fillRect(90, 874, 90, 141);
        g.setColor(Color.BLACK);
        g.fillRect(769, 310, 636, 95);
        g.fillRect(151, 335, 78, 35);
        g.fillRect(650, 335, 76, 35);
        for (int center : new int[]{312, 445, 574}) {
            g.fillOval(center - 42, 324, 84, 76);
        }
        g.fillRect(146, 507, 36, 363);
        g.fillRoundRect(306, 559, 416, 189, 70, 70);
        g.fillRect(363, 517, 310, 269);
        g.fillOval(1285, 538, 135, 148);
        g.fillRect(1360, 738, 55, 144);
        g.dispose();
        return mask;
    }
}
