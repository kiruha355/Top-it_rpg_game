package topit.tools;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;

public final class CourtyardMapGenerator {
    private static final int WIDTH = 3200;
    private static final int HEIGHT = 2700;
    private static final int CELL = 4;
    private static final Path ART = Path.of("art/maps");
    private static final Path MAPS = Path.of("assets/maps");
    private static final double SLOPE = -0.55;
    private static final int INTERCEPT = 2120;
    private static final int GUK_X = 320;
    private final BufferedImage ground = read("university-courtyard-source");
    private final BufferedImage facades = read("mai-facades");
    private final BufferedImage street = read("mai-street");
    private final BufferedImage map = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    private final BufferedImage mask = new BufferedImage(WIDTH / CELL, HEIGHT / CELL, BufferedImage.TYPE_INT_RGB);
    private final Graphics2D g = map.createGraphics();
    private final Graphics2D solid = mask.createGraphics();
    private final Random random = new Random(20261217);
    private final List<Prop> props = new ArrayList<>();

    private record Prop(BufferedImage sprite, int x, int y, int w, int h, int base, int depth) {}

    private CourtyardMapGenerator() throws IOException {
        solid.setColor(Color.WHITE);
        solid.fillRect(0, 0, WIDTH / CELL, HEIGHT / CELL);
        solid.setColor(Color.BLACK);
        solid.scale(1.0 / CELL, 1.0 / CELL);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    public static void main(String[] args) throws IOException {
        new CourtyardMapGenerator().generate();
    }

    private static BufferedImage read(String name) throws IOException {
        return ImageIO.read(ART.resolve(name + ".png").toFile());
    }

    private void generate() throws IOException {
        ground();
        promenades();
        gardens();
        plaza();
        roads();
        buildings();
        landscaping();
        furniture();
        props.sort(Comparator.comparingInt(Prop::y));
        for (Prop prop : props) draw(prop);
        g.dispose();
        solid.dispose();
        ImageIO.write(map, "png", MAPS.resolve("mai-courtyard.png").toFile());
        ImageIO.write(mask, "png", MAPS.resolve("mai-courtyard-walk.png").toFile());
    }

    private void ground() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int sample = ground.getRGB(reflect(x - GUK_X, 335, 1030), reflect(y, 560, 1023));
                int shade = ((sample >> 8) & 255) / 8 * 8 + 3;
                map.setRGB(x, y, (shade + 1) << 16 | shade << 8 | (shade + 15));
            }
        }
        g.drawImage(ground, GUK_X, 0, null);
        solid.fillRect(GUK_X, 0, 1536, 418);
        solid.fillRect(820, 405, 500, 46);
        solid.fillRect(838, 440, 24, 85);
        solid.fillRect(1276, 440, 24, 85);
        solid.fillRect(404, 491, 175, 161);
        solid.fillRect(1400, 454, 85, 84);
        solid.fill(polygon(1648,450,1680,607,1817,701,1817,748,1716,733,1750,819,1701,815,
            1701,872,1595,872,1595,816,1546,819,1578,733,1475,748,1475,701,1616,607));
    }

    private static int reflect(int value, int low, int high) {
        int span = high - low;
        int offset = Math.floorMod(value - low, 2 * span);
        return low + Math.min(offset, 2 * span - offset);
    }

    private static Polygon polygon(int... coords) {
        Polygon shape = new Polygon();
        for (int i = 0; i < coords.length; i += 2) shape.addPoint(coords[i], coords[i + 1]);
        return shape;
    }

    private void outline(Shape shape, int rgb, int width) {
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(rgb));
        g.draw(shape);
    }

    private void texture(Shape shape, int rgb, int density, int variation) {
        Rectangle r = shape.getBounds().intersection(new Rectangle(0, 0, WIDTH, HEIGHT));
        g.setClip(shape);
        g.setColor(new Color(rgb));
        g.fill(shape);
        for (int i = 0; i < r.width * r.height / density; i++) {
            int x = r.x + random.nextInt(r.width);
            int y = r.y + random.nextInt(r.height);
            int shift = (random.nextInt(7) - 3) * variation / 3;
            g.setColor(new Color(rgb + shift * 0x010101));
            g.fillRect(x, y, 3 + random.nextInt(9), 2 + random.nextInt(4));
        }
        g.setClip(null);
    }

    private void garden(int... points) {
        Polygon bed = polygon(points);
        outline(bed, 0x474e59, 18);
        outline(bed, 0xc0bdb2, 12);
        texture(bed, 0x608449, 62, 18);
        g.setClip(bed);
        Rectangle b = bed.getBounds();
        for (int i = 0; i < b.width * b.height / 160; i++) {
            int x = b.x + random.nextInt(b.width);
            int y = b.y + random.nextInt(b.height);
            g.setColor(new Color(random.nextBoolean() ? 0x85a84d : 0x406c3e));
            g.fillRect(x, y, 5, 2);
            g.fillRect(x + 1, y - 2, 2, 3);
            g.fillRect(x + 6, y - 3, 2, 4);
        }
        g.setClip(null);
        outline(bed, 0x495945, 3);
    }

    private void promenades() {
        paving(polygon(0,527,472,543,506,717,312,1666,0,1666));
        paving(polygon(700,2104,1136,1855,1640,1723,1760,1968,942,2440));
        paving(polygon(1860,1410,2240,1170,3190,1840,2720,2134));
        paving(polygon(2770,1192,3200,930,3200,1350,2910,1530,2710,1374));
        paving(polygon(2030,853,2030,722,2280,580,2280,-20,2390,-20,2390,665));
    }

    private void paving(Polygon path) {
        Rectangle bounds = path.getBounds();
        g.setClip(path);
        for (int y = bounds.y; y < bounds.y + bounds.height; y += 14) {
            int offset = (y / 14) % 2 * 14;
            for (int x = bounds.x - offset; x < bounds.x + bounds.width; x += 28) {
                int tone = 146 + random.nextInt(4) * 3;
                g.setColor(new Color(tone, tone-2, tone+2));
                g.fillRect(x, y, 27, 13);
                g.setColor(new Color(tone+11, tone+9, tone+14));
                g.fillRect(x, y, 27, 1);
            }
        }
        g.setClip(null);
        outline(path, 0xb8b6b6, 6);
    }

    private void gardens() {
        garden(-20,-20,305,-20,305,300,-20,300);
        garden(1875,-20,2260,-20,2260,396,1875,396);
        garden(1875,502,2260,502,2260,696,1920,884,1875,884);
        garden(2400,-20,3220,-20,3220,170,2840,384,2400,384);
        garden(2400,507,2620,507,2400,622);
        garden(-20,1714,259,1714,-20,1873);
        garden(2435,1000,2610,908,2655,1070,2570,1130);
        garden(2965,721,3220,584,3220,900);
        garden(40,2290,620,1970,625,2190,215,2440,10,2440);
        garden(1780,1773,2610,2412,2340,2412,1780,1984);
        garden(1260,2408,1690,2162,2010,2408);
        garden(2890,2120,3230,1910,3230,2420);
        garden(-20,2560,600,2560,600,2720,-20,2720);
        garden(740,2510,1460,2510,1460,2720,740,2720);
        garden(1700,2530,2890,2530,3100,2720,1700,2720);
    }

    private void plaza() {
        for (int i = 0; i < 9; i++) {
            int x = 482 + i * 95;
            int y = 1568 - i * 42;
            int stop = 895 + Math.abs(4-i) * 20;
            Path2D line = new Path2D.Double();
            line.moveTo(x, y);
            line.lineTo(x + 132, y - 198);
            line.lineTo(x + 132, y - 245);
            line.lineTo(x + 132 + (y - 245 - stop) * 0.64, stop);
            outline(line, 0x666776, 9);
            outline(line, 0xc3c0b7, 6);
            g.setColor(new Color(0x434754));
            g.fillOval(x - 9, y - 5, 18, 13);
            g.setColor(new Color(0xe2dcc5));
            g.fillOval(x - 7, y - 7, 14, 10);
        }
    }

    private void roads() {
        Path2D avenue = new Path2D.Double();
        avenue.moveTo(-100, INTERCEPT - 100 * SLOPE);
        avenue.lineTo(3400, INTERCEPT + 3400 * SLOPE);
        Path2D lane = new Path2D.Double();
        lane.moveTo(1460,1317);
        lane.lineTo(3300,2752);
        for (int width : new int[] {254,244,151,145,134,126}) {
            int color = switch (width) {
                case 254 -> 0x575b6a;
                case 244 -> 0xa39fa1;
                case 151 -> 0x464a56;
                case 145 -> 0xdedbd1;
                case 134 -> 0x333b48;
                default -> 0x4b505f;
            };
            outline(lane, color, width - 24);
            outline(avenue, color, width);
        }
        g.setColor(new Color(0xa2a3a4));
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 0, new float[]{40,42}, 0));
        g.draw(avenue);
        g.draw(lane);
        AffineTransform saved = g.getTransform();
        g.translate(0, INTERCEPT);
        g.rotate(Math.atan(SLOPE));
        for (int x = -1200; x < 4000; x += 32) {
            g.setColor(new Color(0x817e85));
            g.fillRect(x, -122, 2, 47);
            if (x < 1500 || x > 1825) g.fillRect(x, 76, 2, 46);
        }
        for (int x : new int[]{600,1412,2620}) {
            g.setColor(new Color(0xeae7d9));
            for (int y = -55; y < 60; y += 17) g.fillRect(x - 47, y, 94, 9);
            g.setColor(new Color(0xe0ae50));
            for (int y : new int[]{-92,78}) g.fillRect(x - 47, y, 94, 14);
        }
        g.setTransform(saved);
        g.setColor(new Color(0xeae7d9));
        g.translate(1460, 1317);
        g.rotate(Math.atan(0.78));
        for (int y = -44; y <= 44; y += 16) g.fillRect(293, y, 90, 8);
        g.setTransform(saved);
    }
    private static BufferedImage sprite(BufferedImage sheet, int left, int top, int right, int bottom) {
        BufferedImage result = new BufferedImage(right - left, bottom - top, BufferedImage.TYPE_INT_ARGB);
        for (int y = top; y < bottom; y++) {
            for (int x = left; x < right; x++) {
                int rgb = sheet.getRGB(x, y);
                int r = rgb >> 16 & 255;
                int g = rgb >> 8 & 255;
                int b = rgb & 255;
                if (Math.min(r, b) > g + 64 && r > 140) continue;
                if (Math.min(r, b) > g + 32 && r > g * 1.5) rgb = 0xff28273b;
                result.setRGB(x - left, y - top, rgb);
            }
        }
        return result;
    }

    private BufferedImage cafeBlock() {
        BufferedImage house = new BufferedImage(1218, 456, BufferedImage.TYPE_INT_ARGB);
        Graphics2D wall = house.createGraphics();
        wall.drawImage(sprite(facades, 18, 36, 1236, 237), 0, 0, null);
        wall.drawImage(sprite(facades, 18, 169, 1236, 424), 0, 201, null);
        wall.dispose();
        return house;
    }

    private record Edge(int x, int y, int endX, int endY) {
        int dx() { return endX - x; }
        int dy() { return endY - y; }
        int length() { return (int) Math.hypot(dx(), dy()); }
        int depth() { return y + endY; }

        Polygon face(int rise, int lean) {
            return polygon(x, y, endX, endY, endX + lean, endY - rise, x + lean, y - rise);
        }
    }

    private record Building(String name, int rise, int lean, Polygon footprint) {
        static Building parse(String line) {
            String[] fields = line.split(" +");
            Polygon plan = new Polygon();
            for (int i = 3; i < fields.length; i++) {
                String[] xy = fields[i].split(",");
                plan.addPoint(Integer.parseInt(xy[0]), Integer.parseInt(xy[1]));
            }
            return new Building(fields[0], Integer.parseInt(fields[1]), Integer.parseInt(fields[2]), plan);
        }

        List<Edge> visibleEdges() {
            List<Edge> edges = new ArrayList<>();
            for (int i = 0; i < footprint.npoints; i++) {
                int j = (i + 1) % footprint.npoints;
                Edge edge = new Edge(footprint.xpoints[i], footprint.ypoints[i], footprint.xpoints[j], footprint.ypoints[j]);
                if (edge.dx() * rise + edge.dy() * lean < 0) edges.add(edge);
            }
            edges.sort(Comparator.comparingInt(Edge::depth));
            return edges;
        }
    }

    private static final List<String> BUILDING_LAYOUT = List.of(
        "dkit 224 -45 -220,489 410,507 151,1628 -245,1615",
        "school 170 0 2720,1028 2896,919 3052,1038 3077,1022 3151,1079 3125,1095 3279,1213 3087,1330 3067,1315 2854,1445 2773,1382 2995,1247 2843,1128 2823,1107",
        "house5 205 0 1964,1461 2357,1221 3156,1837 2756,2081 2591,1954 2856,1793 2367,1417 2112,1573",
        "house7 216 0 716,2114 1409,1718 1652,1917 1354,2088 1303,2049 1064,2185 1123,2232 967,2321"
    );

    private void buildings() {
        for (String line : BUILDING_LAYOUT) {
            Building building = Building.parse(line);
            Polygon roof = new Polygon(building.footprint.xpoints, building.footprint.ypoints, building.footprint.npoints);
            roof.translate(building.lean, -building.rise);
            List<Edge> edges = building.visibleEdges();
            Area volume = new Area(roof);
            for (Edge edge : edges) volume.add(new Area(edge.face(building.rise, building.lean)));
            solid.fill(volume);
            g.setColor(new Color(24, 31, 51, 82));
            g.fill(AffineTransform.getTranslateInstance(43, 36).createTransformedShape(volume));
            g.setColor(new Color(23, 30, 48, 62));
            g.fill(AffineTransform.getTranslateInstance(12, 9).createTransformedShape(volume));
            g.setColor(new Color(0x293347));
            g.fill(volume);
            for (Edge edge : edges) wall(building, edge);
            roof(roof, building.name);
            if (building.name.equals("dkit")) palaceStairs(building);
        }
    }

    private void wall(Building building, Edge edge) {
        Polygon face = edge.face(building.rise, building.lean);
        boolean entrance = building.name.equals("house7") && edge.x == building.footprint.getBounds().getMaxX();
        BufferedImage panel = switch (building.name) {
            case "school" -> street.getSubimage(36, 149, 1182, 309);
            case "dkit" -> facades.getSubimage(28, 925, 1196, 276);
            case "house5" -> facades.getSubimage(30, 528, 1192, 248);
            case "house7" -> cafeBlock().getSubimage(entrance ? 877 : 18, 68, entrance ? 326 : 981, 384);
            default -> throw new IllegalArgumentException(building.name);
        };
        int h = building.rise;
        int span = edge.length();
        int crop = Math.min(panel.getWidth(), (int) (span * 1.22));
        if (entrance || building.name.equals("dkit") && span > 800) crop = panel.getWidth();
        g.setClip(face);
        AffineTransform saved = g.getTransform();
        g.transform(new AffineTransform(-edge.dx() / (double) span, -edge.dy() / (double) span,
            -building.lean / (double) h, 1, edge.endX + building.lean, edge.endY - h));
        g.drawImage(panel, 0, 0, span, h, 0, 0, crop, panel.getHeight(), null);
        g.setColor(new Color(20, 34, 64, 82));
        g.fillRect(0, 0, span, 12);
        g.fillRect(0, h - 10, span, 10);
        if (entrance) steps(span * 212 / 326, h);
        g.setTransform(saved);
        g.setClip(null);
        if (edge.dy() < 0) {
            g.setColor(new Color(24, 39, 78, 55));
            g.fill(face);
        }
        outline(face, 0x263044, 2);
    }

    private void palaceStairs(Building palace) {
        Polygon plan = palace.footprint;
        int dx = plan.xpoints[2] - plan.xpoints[1];
        int dy = plan.ypoints[2] - plan.ypoints[1];
        int midX = plan.xpoints[1] + dx / 2;
        int midY = plan.ypoints[1] + dy / 2;
        AffineTransform saved = g.getTransform();
        g.transform(new AffineTransform(1, 0.03, (double) dx / dy, 1, midX, midY));
        g.setColor(new Color(29, 34, 52, 94));
        g.fillRect(0, -117, 78, 257);
        for (int i = 0; i < 6; i++) {
            int width = 64 - 8 * i;
            int half = 127 - 3 * i;
            g.setColor(new Color(0x465269));
            g.fillRect(0, -half, width, half * 2);
            g.setColor(new Color(0xc3c2bd));
            g.fillRect(0, -half+2, width-3, half*2-4);
            g.setColor(new Color(0xf6efda));
            g.fillRect(width-4, -half+2, 1, half*2-4);
        }
        for (int y : new int[]{-124, -42, 42, 124}) {
            g.setColor(new Color(0x283449));
            g.fillRect(-2, y-3, 70, 7);
            g.setColor(new Color(0xe4e7e9));
            g.fillRect(-2, y-2, 68, 3);
        }
        g.setTransform(saved);
    }

    private void steps(int center, int h) {
        g.setClip(null);
        for (int i = 0; i < 4; i++) {
            int w = 98 + 6 * i;
            int y = h - 9 + 6 * i;
            g.setColor(new Color(0x474655));
            g.fillRect(center - w / 2, y, w, 7);
            g.setColor(new Color(0xd9c4a8));
            g.fillRect(center - w / 2 + 2, y, w - 4, 4);
        }
    }

    private void roof(Polygon shape, String name) {
        Rectangle r = shape.getBounds();
        boolean palace = name.equals("dkit");
        texture(shape, palace ? 0x68748a : 0x606b80, 120, 6);
        g.setClip(shape);
        double slope = palace ? 0.029 : name.equals("house7") ? -0.571 : 0.77;
        double cross = palace ? -4.33 : name.equals("house7") ? 0.815 : -0.608;
        roofLines(r, slope, 37, 0x414f68, 0x788398);
        roofLines(r, cross, 64, 0x4c586f, 0x707c91);
        outline(shape, 0x354158, 28);
        outline(shape, 0xb9c0c6, 18);
        outline(shape, 0xe9e6d9, 8);
        for (int y = r.y + 44; y < r.getMaxY(); y += 84) {
            if (palace) {
                int x = (int) (r.getMaxX() - (y-r.y) / 4.33) - 119;
                if (y > r.y + 90 && y < r.getMaxY() - 70 && (y - r.y) / 84 % 4 != 0) skylight(x, y);
                continue;
            }
            int offset = ((y - r.y) / 84 % 2) * 62;
            for (int x = r.x + 37 + offset; x < r.getMaxX(); x += 155) {
                if (!shape.contains(x-39, y-27, 80, 56) || (x + y) % 3 == 0) continue;
                vent(x, y, slope);
            }
        }
        g.setClip(null);
        outline(shape, 0x29354a, 2);
    }

    private void roofLines(Rectangle r, double slope, int spacing, int dark, int light) {
        int dy = (int) Math.round(r.width * slope);
        int step = (int) (spacing * Math.hypot(1, slope));
        g.setStroke(new BasicStroke(1));
        for (int y = r.y - Math.max(dy, 0); y < r.getMaxY() - Math.min(dy, 0); y += step) {
            g.setColor(new Color(dark));
            g.drawLine(r.x, y, r.x + r.width, y + dy);
            g.setColor(new Color(light));
            g.drawLine(r.x, y+1, r.x + r.width, y + dy + 1);
        }
    }

    private void skylight(int x, int y) {
        g.setColor(new Color(0x3d485c));
        g.fillRect(x+5, y+7, 74, 30);
        g.drawImage(sprite(facades, 269, 843, 370, 883), x, y, 75, 30, null);
    }

    private void vent(int x, int y, double slope) {
        AffineTransform saved = g.getTransform();
        g.translate(x, y);
        if (slope > 0) g.scale(-1, 1);
        g.setColor(new Color(0x434d63));
        g.fillPolygon(polygon(-10,6,13,-8,37,4,36,14,12,24));
        Polygon side = polygon(3,-2,23,-14,23,5,3,17);
        Polygon front = polygon(-11,-13,3,-2,3,17,-11,6);
        Polygon top = polygon(-11,-13,10,-25,23,-14,3,-2);
        g.setColor(new Color(0x566178));
        g.fill(side);
        g.setColor(new Color(0x939eaf));
        g.fill(front);
        g.setColor(new Color(0xd0d5d9));
        g.fill(top);
        outline(front, 0x29354a, 2);
        outline(side, 0x29354a, 2);
        outline(top, 0x29354a, 2);
        g.setColor(new Color(0x202c44));
        for (int i = 0; i < 3; i++) g.drawLine(7, 1+i*4, 20, -7+i*4);
        g.setTransform(saved);
    }

    private void tree(int type, int x, int y, int height) {
        BufferedImage crown = switch (type) {
            case 0 -> sprite(street, 23, 505, 321, 818);
            case 1 -> sprite(street, 350, 504, 568, 818);
            case 2 -> sprite(street, 617, 510, 837, 818);
            default -> sprite(street, 850, 501, 1237, 816);
        };
        int width = height * crown.getWidth() / crown.getHeight();
        props.add(new Prop(crown, x, y, width, height, width * 2 / 3, height * 2 / 3));
    }

    private void landscaping() {
        for (int x = 25; x < 320; x += 116) {
            for (int y = 55; y < 270; y += 160) {
                tree(random.nextInt(4), x + random.nextInt(33), y, 182 + random.nextInt(57));
            }
        }
        for (int x = 1940; x < 3300; x += 135) {
            for (int y = 40; y < 1910 + x * SLOPE; y += 146) {
                if (Math.abs(x - 2345) < 70 || Math.abs(y - 473) < 55 || random.nextInt(7) == 1) continue;
                tree(random.nextInt(4), x + random.nextInt(28), y, 176 + random.nextInt(78));
            }
        }
        tree(1,416,872,172);
        tree(2,315,1440,169);
        tree(0,77,1846,183);
        tree(1,2512,1025,152);
        tree(2,2590,1020,174);
        tree(0,3074,810,190);
        tree(1,3174,741,192);
        tree(1,617,2188,164);
        tree(3,433,2282,201);
        tree(0,259,2378,193);
        tree(2,76,2410,201);
        tree(1,1869,1959,183);
        tree(2,1952,1978,195);
        tree(0,2094,2105,201);
        tree(1,2264,2223,186);
        tree(3,2461,2380,209);
        tree(0,1450,2443,190);
        tree(1,1740,2302,188);
        tree(3,1910,2395,242);
        tree(1,3006,2106,153);
        tree(2,3165,2055,222);
        for (int x : new int[]{65,234,492,871,1112,1310,1800,2040,2320,2480,2710,2871}) {
            tree(random.nextInt(4), x, 2660 + random.nextInt(97), 180 + random.nextInt(74));
        }
    }

    private void furniture() {
        BufferedImage seat = sprite(street, 46, 895, 278, 1015);
        BufferedImage litter = sprite(street, 338, 900, 412, 1008);
        BufferedImage flowers = sprite(street, 458, 904, 785, 1005);
        BufferedImage shrubs = sprite(street, 818, 896, 1085, 1008);
        BufferedImage lamp = sprite(street, 1124, 814, 1209, 1015);
        for (int[] p : new int[][]{{740,716},{1260,716},{412,1257},{391,1535},{1267,2263},
            {1472,2147},{2060,2304},{2152,1617},{2516,1940},{2690,1192}}) {
            props.add(new Prop(seat, p[0], p[1], 76, 39, 76, 30));
            props.add(new Prop(litter, p[0]+61, p[1], 22, 32, 22, 24));
        }
        for (int[] p : new int[][]{{746,486},{1389,605},{393,1208},{441,929},{947,2390},{1382,2192},
            {1430,2078},{1686,2035},{2295,1587},{2250,636}}) {
            props.add(new Prop(flowers, p[0], p[1], 98, 31, 96, 24));
        }
        for (int[] p : new int[][]{{522,899},{691,1488},{1320,1228},{1874,917},{1718,1947},
            {823,2330},{2310,1722},{2760,2196},{1888,1787},{2630,1185},{1150,2357}}) {
            props.add(new Prop(lamp, p[0], p[1], 53, 130, 26, 30));
        }
        for (int x : new int[]{790,897,1002,1106,1210,1316,1420,1940,2045,2150,2255,2360}) {
            props.add(new Prop(shrubs, x, 2550, 113, 46, 110, 34));
        }
    }

    private void draw(Prop prop) {
        int x = prop.x;
        int y = prop.y;
        g.setColor(new Color(22,28,48,67));
        g.fillOval(x - prop.w / 3, y - prop.h / 8, prop.w, prop.h / 5 + 4);
        g.setColor(new Color(24,26,39,84));
        g.fillOval(x - prop.w / 3, y - prop.h / 14, prop.w * 3 / 4, prop.h / 10 + 4);
        g.drawImage(prop.sprite, x-prop.w/2, y-prop.h, prop.w, prop.h, null);
        solid.fillRect(x-prop.base/2, y-prop.depth, prop.base, prop.depth);
    }
}
