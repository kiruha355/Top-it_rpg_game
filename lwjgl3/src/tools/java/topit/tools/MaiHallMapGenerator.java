package topit.tools;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public final class MaiHallMapGenerator {
    private static final int SIZE = 1252;
    private static final int CELL = 4;
    private static final int CABINET_X = 956;
    private static final int CABINET_Y = 532;
    private static final int[][] GATES = {
        {187, 219}, {264, 296}, {354, 383}, {422, 447}, {496, 520},
        {734, 759}, {809, 836}, {875, 904}, {959, 992}, {1037, 1068}
    };

    public static void main(String[] args) throws IOException {
        BufferedImage source = ImageIO.read(new File("art/maps/mai-hall-source.png"));
        BufferedImage hall = source.getSubimage(0, 0, SIZE, SIZE);
        Graphics2D g = hall.createGraphics();
        drawSculptureLetter(g);
        drawCabinet(g);
        g.dispose();
        save(hall, "mai-hall");
        save(foreground(hall), "mai-hall-foreground");
        save(walkMask(), "mai-hall-walk");
    }

    private static void save(BufferedImage image, String name) throws IOException {
        ImageIO.write(image, "png", new File("assets/maps/" + name + ".png"));
    }

    private static Polygon polygon(int... coordinates) {
        Polygon p = new Polygon();
        for (int i = 0; i < coordinates.length; i += 2) {
            p.addPoint(coordinates[i], coordinates[i + 1]);
        }
        return p;
    }

    private static BufferedImage walkMask() {
        BufferedImage mask = new BufferedImage(SIZE / CELL, SIZE / CELL, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = mask.createGraphics();
        g.scale(1.0 / CELL, 1.0 / CELL);
        g.setColor(Color.WHITE);
        g.fill(polygon(211,218, 318,218, 336,184, 412,184, 412,196, 468,196,
            468,264, 506,264, 502,378, 753,378, 746,264, 788,264,
            788,196, 846,196, 846,184, 920,184, 940,218, 1040,218,
            1040,275, 1084,378, 1220,570, 1220,730, 36,730, 36,612,
            80,612, 152,447, 198,335, 211,278));
        g.fill(polygon(516,384, 542,159, 565,44, 689,44, 712,159, 738,384));
        g.fill(polygon(460,700, 794,700, 817,880, 436,880));
        g.fill(polygon(164,856, 418,856, 418,875, 837,875, 837,856, 1090,856,
            1124,1024, 1150,1066, 104,1066, 130,1024));
        g.setColor(Color.BLACK);
        g.fillRect(315, 692, 69, 48);
        g.fillRect(870, 692, 67, 48);
        g.fillRect(1051, 530, 112, 42);
        g.fillRect(CABINET_X - 26, CABINET_Y - 22, 52, 24);
        g.fillRect(545, 912, 164, 112);
        for (int[] gate : GATES) {
            g.fillRect(gate[0], 938, gate[1] - gate[0], 88);
        }
        for (int i : new int[]{0, 2, 6, 8}) {
            g.fillRect(GATES[i][1], 943, GATES[i + 1][0] - GATES[i][1], 10);
        }
        g.dispose();
        return mask;
    }

    private static BufferedImage foreground(BufferedImage hall) {
        BufferedImage layer = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = layer.createGraphics();
        copy(g, hall, 505,314, 527,154, 556,0, 564,0, 538,154, 516,374, 506,374);
        copy(g, hall, 748,314, 726,154, 697,0, 689,0, 715,154, 737,374, 747,374);
        copy(g, hall, 420,795, 441,660, 458,660, 433,872, 425,872);
        copy(g, hall, 833,795, 812,660, 795,660, 820,872, 828,872);
        copy(g, hall, 46,675, 318,675, 318,629, 326,598, 381,598, 381,675,
            429,675, 441,659, 457,659, 427,752, 46,752);
        copy(g, hall, 798,659, 813,659, 825,675, 873,675, 873,598, 927,598,
            935,629, 935,675, 1207,675, 1207,752, 825,752);
        copy(g, hall, 1038,477, 1059,451, 1054,437, 1059,420, 1073,413,
            1087,420, 1099,413, 1114,416, 1123,430, 1169,387, 1207,437,
            1106,543, 1076,543, 1060,518, 1063,511);
        copy(g, hall, CABINET_X - 24,CABINET_Y - 78, CABINET_X + 24,CABINET_Y - 78,
            CABINET_X + 26,CABINET_Y - 12, CABINET_X - 26,CABINET_Y - 12);
        copy(g, hall, 546,912, 609,912, 609,900, 649,900, 649,909, 706,909,
            706,959, 546,959);
        for (int[] gate : GATES) {
            int left = gate[0];
            int right = gate[1];
            copy(g, hall, left,963, left + 6,920, right - 4,920, right,963);
        }
        g.dispose();
        return layer;
    }

    private static void copy(Graphics2D g, BufferedImage hall, int... outline) {
        g.setClip(polygon(outline));
        g.drawImage(hall, 0, 0, null);
    }

    private static void drawSculptureLetter(Graphics2D g) {
        g.setColor(new Color(0xe4d6d4));
        g.fill(polygon(1046,477, 1063,459, 1081,487, 1065,505));
        g.setColor(new Color(0x454451));
        g.fill(polygon(1060,466, 1063,463, 1078,485, 1075,489));
        g.fill(polygon(1061,465, 1051,476, 1051,480, 1057,487, 1061,486,
            1069,478, 1067,475, 1059,482, 1055,477, 1064,468));
        g.fill(polygon(1061,483, 1065,480, 1067,495, 1064,499));
    }

    private static void drawCabinet(Graphics2D g) {
        g.translate(CABINET_X, CABINET_Y);
        g.setColor(new Color(32, 29, 58, 76));
        g.fill(polygon(-21,-10, 12,-15, 58,7, 2,7));
        g.setColor(new Color(0x161933));
        g.fill(polygon(-24,-72, -20,-78, 20,-78, 24,-72, 24,-59,
            21,-55, 21,-40, 26,-33, 26,-27, 21,-24, 21,0, -21,0,
            -21,-24, -26,-27, -26,-33, -21,-40, -21,-55, -24,-59));
        rect(g, 0x536e9c, -22,-72,44,2);
        rect(g, 0x3a527b, -19,-76,38,4);
        rect(g, 0x16478a, -21,-69,42,10);
        rect(g, 0x7dbad4, -20,-69,40,1);
        for (int x : new int[]{-15, -7, 1, 9}) {
            g.setColor(new Color(0xffc460));
            g.fill(polygon(x,-67, x+6,-67, x+3,-61, x-3,-61));
        }
        rect(g, 0x28549a, -20,-57,40,18);
        rect(g, 0x0c142e, -17,-57,34,18);
        rect(g, 0x264f74, -15,-55,30,15);
        rect(g, 0x133557, -14,-54,28,12);
        for (int i = -10; i <= 10; i += 5) {
            rect(g, 0xf98c66, i-1,-52,3,2);
            rect(g, 0x6fdddf, i-1,-48,3,2);
        }
        rect(g, 0xffffff, -2,-43,5,1);
        rect(g, 0xffffff, 0,-45,1,2);
        g.setColor(new Color(0x526594));
        g.fill(polygon(-20,-38, 20,-38, 24,-32, -24,-32));
        rect(g, 0x9ac4df, -24,-32,48,1);
        rect(g, 0x204278, -24,-31,48,3);
        rect(g, 0x14182f, -13,-38,3,5);
        rect(g, 0xe84a41, -14,-40,5,4);
        rect(g, 0xffc694, -13,-40,2,1);
        rect(g, 0xff6552, 7,-36,4,2);
        rect(g, 0xffc462, 13,-37,4,2);
        rect(g, 0x235092, -19,-26,38,23);
        rect(g, 0x1b2b51, -16,-26,32,21);
        rect(g, 0x10142b, -7,-24,14,14);
        rect(g, 0x676785, -5,-23,10,9);
        rect(g, 0x12182d, -3,-21,6,2);
        rect(g, 0xfa7050, -2,-17,4,2);
        rect(g, 0x4c79a9, -18,-3,36,1);
        rect(g, 0x79aacf, -19,-26,2,23);
        rect(g, 0x111730, 17,-26,3,23);
        rect(g, 0x69769b, -23,-69,2,9);
        rect(g, 0x8dbcd9, -19,-56,2,16);
        rect(g, 0x14203f, 18,-56,2,16);
        rect(g, 0xb5dfea, -20,-70,24,1);
    }

    private static void rect(Graphics2D g, int color, int x, int y, int w, int h) {
        g.setColor(new Color(color));
        g.fillRect(x, y, w, h);
    }
}
