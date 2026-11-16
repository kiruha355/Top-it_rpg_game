package topit.tools;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;

public final class CourtyardMapGenerator {
    private static final int WIDTH = 3200;
    private static final int HEIGHT = 2700;
    private static final int MASK_SCALE = 4;
    private static final int SOURCE_X = 320;
    private static final int FACADE_BOTTOM = 416;
    private static final double PIXELS_PER_METER = 12.5;
    private static final double VIEW_BEARING = Math.toRadians(153);
    private static final double VIEW_RIGHT_OFFSET = 35;
    private static final double VIEW_TOP_OFFSET = 151;
    private static final double STREET_SHIFT_X = 350;
    private static final double STREET_SHIFT_Y = 382;
    private static final double STREET_X = 2030;
    private static final double STREET_Y = 1130;
    private static final double STREET_ANGLE = Math.atan(0.915);
    private static final double ALONG_X = Math.cos(STREET_ANGLE);
    private static final double ALONG_Y = -Math.sin(STREET_ANGLE);
    private static final double ACROSS_X = Math.sin(STREET_ANGLE);
    private static final double ACROSS_Y = Math.cos(STREET_ANGLE);
    private static final int ROAD_WIDTH = 100;
    private static final int CURB_WIDTH = 108;
    private static final int SIDEWALK_WIDTH = 190;
    private static final int LANE_ROAD_WIDTH = 72;
    private static final int LANE_CURB_WIDTH = 80;
    private static final int LANE_SIDEWALK_WIDTH = 136;
    private static final int FLOOR_HEIGHT = 18;
    private static final int[][] SOURCE_OBSTACLES = {
        {0, 608, 1536, 416}, {502, 573, 496, 35}, {50, 363, 244, 281}, {1060, 480, 132, 190},
        {1156, 279, 344, 95}, {1275, 154, 100, 394}, {1209, 203, 245, 77}
    };
    private static final Color ROAD = new Color(70, 71, 80);
    private static final Color CURB = new Color(176, 176, 172);
    private static final Color SIDEWALK = new Color(136, 134, 142);
    private static final Color LAWN = new Color(82, 112, 66);
    private static final Color PAVING_LINE = new Color(206, 206, 200);
    private static final Color BOLLARD = new Color(48, 48, 56);
    private static final Color WINDOW = new Color(56, 106, 158);
    private static final Color WINDOW_LIGHT = new Color(116, 166, 206);
    private static final Color FENCE = new Color(36, 42, 50);
    private static final Color SHADOW = new Color(28, 26, 44, 96);
    private static final Color BENCH = new Color(112, 78, 52);
    private static final Font LABEL_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    private static final Shop[] SHOPS = {
        new Shop("Colorcoffee", new Color(120, 74, 46)),
        new Shop("Cofix", new Color(226, 150, 16)),
        new Shop("Кухня Фёдора", new Color(64, 128, 74)),
        new Shop("Авито", new Color(0, 150, 210)),
        new Shop("Копирка", new Color(86, 100, 128)),
        new Shop("Ozon", new Color(0, 84, 220)),
        new Shop("Топ Шаурма", new Color(184, 40, 30)),
        new Shop("Mr. Kebab", new Color(196, 88, 20))
    };

    private final BufferedImage source;
    private final BufferedImage map = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    private final BufferedImage mask = new BufferedImage(WIDTH / MASK_SCALE, HEIGHT / MASK_SCALE, BufferedImage.TYPE_INT_RGB);
    private final Graphics2D canvas = map.createGraphics();
    private final Graphics2D blocked = mask.createGraphics();
    private final Random random = new Random(20261030);
    private final List<Building> buildings = new ArrayList<>();
    private final List<Line2D> fences = new ArrayList<>();
    private final BufferedImage oak;
    private final BufferedImage spruce;

    private CourtyardMapGenerator(BufferedImage source, List<String> layout) {
        this.source = source;
        oak = cutTree(38, 368, 270, 300);
        spruce = cutTree(1055, 350, 140, 195);
        blocked.setColor(Color.WHITE);
        blocked.fillRect(0, 0, mask.getWidth(), mask.getHeight());
        blocked.setColor(Color.BLACK);
        blocked.scale(1.0 / MASK_SCALE, 1.0 / MASK_SCALE);
        for (String line : layout) {
            if (!line.trim().isEmpty()) buildings.add(Building.parse(line));
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedImage source = ImageIO.read(new File("art/maps/university-courtyard-source.png"));
        List<String> layout = Files.readAllLines(new File("art/maps/mai-courtyard-layout.txt").toPath(), StandardCharsets.UTF_8);
        new CourtyardMapGenerator(source, layout).generate();
    }

    private void generate() throws IOException {
        paintGround();
        paintRoadsAndLawn();
        paintPlaza();
        paintBuildings();
        paintFacadeSurroundings();
        blockSourceObstacles();
        paintSchoolFence();
        paintTrees();
        ImageIO.write(map, "png", new File("assets/maps/mai-courtyard.png"));
        ImageIO.write(mask, "png", new File("assets/maps/mai-courtyard-walk.png"));
    }

    private void paintGround() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                map.setRGB(x, y, source.getRGB(reflect(x, 330, 1040), reflect(y, 560, 1023)));
            }
        }
        canvas.drawImage(source, SOURCE_X, 0, null);
    }

    private static int reflect(int value, int low, int high) {
        int span = high - low;
        int offset = Math.floorMod(value - low, 2 * span);
        return low + (offset <= span ? offset : 2 * span - offset);
    }

    private void paintRoadsAndLawn() {
        fillTextured(sideOfStreet(), LAWN, 12);
        fillTextured(new Rectangle(292, 1100, 180, 1600), LAWN, 12);
        fillTextured(new Rectangle(1890, 0, 800, 300), LAWN, 12);
        Line2D street = new Line2D.Double(onStreet(-3200, 0), onStreet(3200, 0));
        Point2D lane = laneStart();
        Line2D laneLine = new Line2D.Double(lane, new Point2D.Double(lane.getX() + 2200, lane.getY() + 2430));
        fillTextured(stroke(laneLine, LANE_SIDEWALK_WIDTH), SIDEWALK, 8);
        fillTextured(stroke(street, SIDEWALK_WIDTH), SIDEWALK, 8);
        fillTextured(stroke(laneLine, LANE_CURB_WIDTH), CURB, 4);
        fillTextured(stroke(laneLine, LANE_ROAD_WIDTH), ROAD, 6);
        fillTextured(stroke(street, CURB_WIDTH), CURB, 4);
        fillTextured(stroke(street, ROAD_WIDTH), ROAD, 6);
        paintCrosswalk(-420);
        paintCrosswalk(760);
    }

    private Point2D laneStart() {
        return toCanvas(2.9, -42.3, true);
    }

    private Shape sideOfStreet() {
        Path2D side = new Path2D.Double();
        Point2D start = onStreet(-3200, SIDEWALK_WIDTH / 2.0);
        Point2D end = onStreet(3200, SIDEWALK_WIDTH / 2.0);
        side.moveTo(start.getX(), start.getY());
        side.lineTo(end.getX(), end.getY());
        side.lineTo(WIDTH + 2000, HEIGHT + 2000);
        side.lineTo(-2000, HEIGHT + 2000);
        side.closePath();
        return side;
    }

    private void paintCrosswalk(double along) {
        canvas.setColor(new Color(226, 226, 220));
        for (int stripe = -3; stripe <= 3; stripe++) {
            double across = stripe * 14;
            Point2D from = onStreet(along - 34, across);
            Point2D to = onStreet(along + 34, across);
            canvas.fill(stroke(new Line2D.Double(from, to), 7));
        }
    }

    private void paintPlaza() {
        Shape plaza = plazaOutline();
        canvas.setClip(plaza);
        canvas.setColor(PAVING_LINE);
        for (int line = 0; line < 14; line++) paintPavingLine(line);
        canvas.setClip(null);
        for (int bench = 0; bench < 6; bench++) {
            paintBench(onStreet(-1250 + bench * 170, -300 - bench * 40));
        }
    }

    private Shape plazaOutline() {
        Path2D plaza = new Path2D.Double();
        double edge = -SIDEWALK_WIDTH / 2.0 - 40;
        Point2D right = onStreet(alongAtY(930, edge), edge);
        Point2D bottom = onStreet(alongAtX(490, edge), edge);
        plaza.moveTo(490, 930);
        plaza.lineTo(right.getX(), right.getY());
        plaza.lineTo(bottom.getX(), bottom.getY());
        plaza.closePath();
        return plaza;
    }

    private void paintPavingLine(int index) {
        double across = -190 - index * 96;
        double along = -1900 + random.nextInt(320);
        Path2D path = new Path2D.Double();
        Point2D start = onStreet(along, across);
        path.moveTo(start.getX(), start.getY());
        for (int bend = 0; bend < 3; bend++) {
            along += 240 + random.nextInt(260);
            Point2D straight = onStreet(along, across);
            path.lineTo(straight.getX(), straight.getY());
            along += 48;
            across += bend % 2 == 0 ? 48 : -48;
            Point2D turned = onStreet(along, across);
            path.lineTo(turned.getX(), turned.getY());
        }
        canvas.setColor(PAVING_LINE);
        canvas.setStroke(new BasicStroke(6, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        canvas.draw(path);
        canvas.setColor(BOLLARD);
        canvas.fill(new Ellipse2D.Double(start.getX() - 8, start.getY() - 8, 16, 16));
    }

    private void paintBench(Point2D center) {
        Shape bench = AffineTransform.getRotateInstance(-STREET_ANGLE, center.getX(), center.getY())
            .createTransformedShape(new Rectangle((int) center.getX() - 48, (int) center.getY() - 10, 96, 20));
        canvas.setColor(BENCH);
        canvas.fill(bench);
        blocked.fill(bench);
    }

    private void paintBuildings() {
        for (Building building : buildings) paintBuilding(building);
        paintShops(find("house7"));
        Building culture = find("dkit");
        label("ДК МАИ", 110, 1250, new Color(40, 70, 130));
        blocked.fill(culture.roof);
        Building school = find("school");
        label("ШКОЛА", school.roof.getBounds().x + 40, school.roof.getBounds().y + 30, new Color(150, 96, 30));
    }

    private Building find(String name) {
        for (Building building : buildings) {
            if (building.name.equals(name)) return building;
        }
        throw new IllegalStateException("Missing building: " + name);
    }

    private void paintBuilding(Building building) {
        List<Wall> walls = building.visibleWalls();
        walls.sort(Comparator.comparingDouble(Wall::lowestY));
        for (Wall wall : walls) {
            paintWall(building, wall);
            blocked.fill(wall.outline(building.wallHeight()));
        }
        fillTextured(building.roof, building.roofColor(), 7);
        canvas.setClip(building.roof);
        canvas.setStroke(new BasicStroke(10));
        canvas.setColor(building.roofColor().darker());
        canvas.draw(building.roof);
        canvas.setClip(null);
        paintRoofVents(building);
        blocked.fill(building.roof);
    }

    private void paintWall(Building building, Wall wall) {
        int height = building.wallHeight();
        canvas.setColor(wall.shade(building.wallColor()));
        canvas.fill(wall.outline(height));
        double length = wall.length();
        for (int floor = 0; floor < building.floors; floor++) {
            int top = 6 + floor * FLOOR_HEIGHT;
            for (double along = 10; along + 18 < length; along += 32) {
                canvas.setColor(random.nextInt(5) == 0 ? WINDOW_LIGHT : WINDOW);
                canvas.fill(wall.windowOutline(along, top));
            }
        }
    }

    private void paintRoofVents(Building building) {
        Rectangle bounds = building.roof.getBounds();
        for (int attempt = 0; attempt < bounds.width * bounds.height / 14000; attempt++) {
            int x = bounds.x + random.nextInt(Math.max(1, bounds.width));
            int y = bounds.y + random.nextInt(Math.max(1, bounds.height));
            if (!building.roof.contains(x, y, 26, 20)) continue;
            canvas.setColor(new Color(164, 166, 170));
            canvas.fillRect(x, y, 22, 14);
            canvas.setColor(new Color(92, 94, 100));
            canvas.fillRect(x, y + 14, 22, 6);
        }
    }

    private void paintShops(Building house) {
        Wall front = house.plazaFacingWall();
        double step = front.length() / SHOPS.length;
        for (int index = 0; index < SHOPS.length; index++) {
            Shop shop = SHOPS[index];
            Shape awning = front.awningOutline(index * step + 3, step - 6, 20);
            canvas.setColor(shop.color);
            canvas.fill(awning);
            canvas.setColor(Color.WHITE);
            canvas.fill(front.awningOutline(index * step + step / 2 - 4, 8, 20));
            blocked.fill(awning);
            Point2D anchor = front.pointAt(index * step + step / 2);
            label(shop.name, (int) anchor.getX() + 10, (int) anchor.getY() - 4, shop.color);
        }
    }

    private void label(String text, int x, int y, Color background) {
        canvas.setFont(LABEL_FONT);
        FontMetrics metrics = canvas.getFontMetrics();
        int width = metrics.stringWidth(text) + 12;
        int height = metrics.getHeight() + 2;
        canvas.setColor(new Color(18, 20, 28));
        canvas.fillRect(x - 2, y - 2, width + 4, height + 4);
        canvas.setColor(background);
        canvas.fillRect(x, y, width, height);
        canvas.setColor(Color.WHITE);
        canvas.drawString(text, x + 6, y + metrics.getAscent() + 1);
    }

    private void paintFacadeSurroundings() {
        Rectangle roof = new Rectangle(0, 0, SOURCE_X + 14, FACADE_BOTTOM + 60);
        fillTextured(roof, find("dkit").roofColor(), 7);
        blocked.fill(roof);
        blocked.fillRect(0, 0, SOURCE_X + 1536, FACADE_BOTTOM);
    }

    private void blockSourceObstacles() {
        int sourceHeight = source.getHeight();
        for (int[] obstacle : SOURCE_OBSTACLES) {
            int top = sourceHeight - obstacle[1] - obstacle[3];
            blocked.fillRect(obstacle[0] + SOURCE_X, top, obstacle[2], obstacle[3]);
        }
    }

    private void paintSchoolFence() {
        Rectangle school = find("school").hull();
        double[] along = {Double.MAX_VALUE, -Double.MAX_VALUE};
        double[] across = {Double.MAX_VALUE, -Double.MAX_VALUE};
        for (int corner = 0; corner < 4; corner++) {
            double x = school.getX() + (corner % 2) * school.getWidth();
            double y = school.getY() + (corner / 2) * school.getHeight();
            double a = alongOf(x, y);
            double b = acrossOf(x, y);
            along[0] = Math.min(along[0], a);
            along[1] = Math.max(along[1], a);
            across[0] = Math.min(across[0], b);
            across[1] = Math.max(across[1], b);
        }
        double near = Math.max(SIDEWALK_WIDTH / 2.0 + 60, across[0] - 90);
        Point2D[] corners = {
            onStreet(along[0] - 110, near), onStreet(along[1] + 110, near),
            onStreet(along[1] + 110, across[1] + 500), onStreet(along[0] - 110, across[1] + 500)
        };
        for (int side = 0; side < corners.length; side++) {
            paintFenceLine(corners[side], corners[(side + 1) % corners.length]);
        }
    }

    private void paintFenceLine(Point2D from, Point2D to) {
        Line2D line = new Line2D.Double(from, to);
        fences.add(line);
        canvas.setColor(FENCE);
        canvas.fill(stroke(line, 4));
        blocked.fill(stroke(line, 12));
        double length = from.distance(to);
        for (double distance = 0; distance < length; distance += 34) {
            double x = from.getX() + (to.getX() - from.getX()) * distance / length;
            double y = from.getY() + (to.getY() - from.getY()) * distance / length;
            canvas.fillRect((int) x - 2, (int) y - 12, 4, 14);
        }
    }

    private void paintTrees() {
        List<Tree> trees = new ArrayList<>();
        for (int row = 0; row < 5; row++) trees.add(new Tree(392, 1240 + row * 320, row % 2 == 0 ? oak : spruce));
        trees.add(new Tree(2010, 240, oak));
        trees.add(new Tree(2270, 190, spruce));
        trees.add(new Tree(2530, 250, oak));
        for (double along = -1400; along < 1500; along += 300) {
            addTree(trees, onStreet(along, SIDEWALK_WIDTH / 2.0 + 90), along % 600 == 0 ? spruce : oak);
        }
        for (int attempt = 0; attempt < 170; attempt++) {
            addTree(trees, new Point2D.Double(random.nextInt(WIDTH), random.nextInt(HEIGHT)), random.nextBoolean() ? oak : spruce);
        }
        trees.sort(Comparator.comparingInt(tree -> tree.y));
        for (Tree tree : trees) paintTree(tree);
    }

    private void addTree(List<Tree> trees, Point2D place, BufferedImage sprite) {
        int x = (int) place.getX();
        int y = (int) place.getY();
        Rectangle area = new Rectangle(x - sprite.getWidth() / 2 - 20, y - sprite.getHeight(), sprite.getWidth() + 40, sprite.getHeight() + 20);
        double across = acrossOf(x, y);
        if (across < SIDEWALK_WIDTH / 2.0 + 50) return;
        if (nearLane(x, y) || !new Rectangle(0, 0, WIDTH, HEIGHT).contains(area)) return;
        for (Building building : buildings) {
            if (area.intersects(building.hull())) return;
        }
        for (Line2D fence : fences) {
            if (fence.ptSegDist(x, y) < 170) return;
        }
        for (Tree tree : trees) {
            if (Math.hypot(tree.x - x, tree.y - y) < 200) return;
        }
        trees.add(new Tree(x, y, sprite));
    }

    private boolean nearLane(int x, int y) {
        Point2D lane = laneStart();
        return new Line2D.Double(lane, new Point2D.Double(lane.getX() + 2200, lane.getY() + 2430)).ptSegDist(x, y) < 220;
    }

    private void paintTree(Tree tree) {
        int width = tree.sprite.getWidth();
        int height = tree.sprite.getHeight();
        canvas.setColor(SHADOW);
        canvas.fill(new Ellipse2D.Double(tree.x - width * 0.45, tree.y - 32, width * 0.95, 58));
        canvas.drawImage(tree.sprite, tree.x - width / 2, tree.y - height, null);
        blocked.fillRect(tree.x - width / 3, tree.y - height * 2 / 3, width * 2 / 3, height * 2 / 3);
    }

    private BufferedImage cutTree(int x, int y, int width, int height) {
        BufferedImage sprite = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                int rgb = source.getRGB(x + column, y + row);
                if (isTreePixel(rgb, y + row)) sprite.setRGB(column, row, 0xFF000000 | rgb);
            }
        }
        return sprite;
    }

    private static boolean isTreePixel(int rgb, int y) {
        int red = rgb >> 16 & 0xFF;
        int green = rgb >> 8 & 0xFF;
        int blue = rgb & 0xFF;
        boolean leaf = green >= red && green > blue + 12;
        boolean bark = red > green && green > blue && red - blue > 40 && red < 150;
        boolean outline = Math.max(red, Math.max(green, blue)) < 44 && y > FACADE_BOTTOM + 6;
        return leaf || bark || outline;
    }

    private void fillTextured(Shape shape, Color base, int variation) {
        canvas.setClip(shape);
        canvas.setColor(base);
        canvas.fill(shape);
        Rectangle bounds = shape.getBounds().intersection(new Rectangle(0, 0, WIDTH, HEIGHT));
        int speckles = bounds.width * bounds.height / 500;
        for (int speckle = 0; speckle < speckles; speckle++) {
            int shift = random.nextInt(2 * variation + 1) - variation;
            canvas.setColor(tint(base, shift));
            int x = bounds.x + random.nextInt(Math.max(1, bounds.width)) / 6 * 6;
            int y = bounds.y + random.nextInt(Math.max(1, bounds.height)) / 6 * 6;
            canvas.fillRect(x, y, 6 + 6 * random.nextInt(3), 6);
        }
        canvas.setClip(null);
    }

    private static Color tint(Color color, int shift) {
        return new Color(clamp(color.getRed() + shift), clamp(color.getGreen() + shift), clamp(color.getBlue() + shift));
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static Shape stroke(Line2D line, float width) {
        return new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER).createStrokedShape(line);
    }

    private static Point2D onStreet(double along, double across) {
        return new Point2D.Double(
            STREET_X + ALONG_X * along + ACROSS_X * across,
            STREET_Y + ALONG_Y * along + ACROSS_Y * across);
    }

    private static double alongOf(double x, double y) {
        return (x - STREET_X) * ALONG_X + (y - STREET_Y) * ALONG_Y;
    }

    private static double acrossOf(double x, double y) {
        return (x - STREET_X) * ACROSS_X + (y - STREET_Y) * ACROSS_Y;
    }

    private static double alongAtY(double y, double across) {
        return (y - STREET_Y - ACROSS_Y * across) / ALONG_Y;
    }

    private static double alongAtX(double x, double across) {
        return (x - STREET_X - ACROSS_X * across) / ALONG_X;
    }

    private static Point2D toCanvas(double east, double north, boolean beyondStreet) {
        double up = east * Math.sin(VIEW_BEARING) + north * Math.cos(VIEW_BEARING);
        double right = east * Math.cos(VIEW_BEARING) - north * Math.sin(VIEW_BEARING);
        double x = SOURCE_X + (right + VIEW_RIGHT_OFFSET) * PIXELS_PER_METER;
        double y = (VIEW_TOP_OFFSET - up) * PIXELS_PER_METER;
        return beyondStreet ? new Point2D.Double(x + STREET_SHIFT_X, y + STREET_SHIFT_Y) : new Point2D.Double(x, y);
    }

    private static final class Shop {
        private final String name;
        private final Color color;

        private Shop(String name, Color color) {
            this.name = name;
            this.color = color;
        }
    }

    private static final class Tree {
        private final int x;
        private final int y;
        private final BufferedImage sprite;

        private Tree(int x, int y, BufferedImage sprite) {
            this.x = x;
            this.y = y;
            this.sprite = sprite;
        }
    }

    private static final class Wall {
        private final Point2D from;
        private final Point2D to;
        private final double normalX;
        private final double normalY;

        private Wall(Point2D from, Point2D to, double normalX, double normalY) {
            this.from = from;
            this.to = to;
            this.normalX = normalX;
            this.normalY = normalY;
        }

        private double length() { return from.distance(to); }
        private double lowestY() { return Math.max(from.getY(), to.getY()); }

        private Point2D pointAt(double distance) {
            double share = distance / length();
            return new Point2D.Double(
                from.getX() + (to.getX() - from.getX()) * share,
                from.getY() + (to.getY() - from.getY()) * share);
        }

        private Shape outline(int height) {
            return quad(from, to, 0, height);
        }

        private Shape windowOutline(double along, int top) {
            return quad(pointAt(along), pointAt(along + 18), top, top + 11);
        }

        private Shape awningOutline(double along, double width, double depth) {
            Point2D start = pointAt(along);
            Point2D end = pointAt(along + width);
            Path2D awning = new Path2D.Double();
            awning.moveTo(start.getX(), start.getY());
            awning.lineTo(end.getX(), end.getY());
            awning.lineTo(end.getX() + normalX * depth, end.getY() + normalY * depth);
            awning.lineTo(start.getX() + normalX * depth, start.getY() + normalY * depth);
            awning.closePath();
            return awning;
        }

        private Color shade(Color color) {
            return tint(color, (int) (normalX * 22));
        }

        private static Shape quad(Point2D first, Point2D second, int top, int bottom) {
            Path2D shape = new Path2D.Double();
            shape.moveTo(first.getX(), first.getY() + top);
            shape.lineTo(second.getX(), second.getY() + top);
            shape.lineTo(second.getX(), second.getY() + bottom);
            shape.lineTo(first.getX(), first.getY() + bottom);
            shape.closePath();
            return shape;
        }
    }

    private static final class Building {
        private final String name;
        private final int floors;
        private final List<Point2D> points;
        private final Polygon roof = new Polygon();

        private Building(String name, int floors, List<Point2D> points) {
            this.name = name;
            this.floors = floors;
            this.points = points;
            for (Point2D point : points) roof.addPoint((int) point.getX(), (int) point.getY());
        }

        private static Building parse(String line) {
            String[] parts = line.split("\\|");
            boolean beyondStreet = parts[2].equals("street");
            List<Point2D> points = new ArrayList<>();
            for (String pair : parts[3].trim().split(" ")) {
                String[] numbers = pair.split(",");
                points.add(toCanvas(Double.parseDouble(numbers[0]), Double.parseDouble(numbers[1]), beyondStreet));
            }
            return new Building(parts[0], Integer.parseInt(parts[1]), points);
        }

        private int wallHeight() { return floors * FLOOR_HEIGHT + 8; }

        private Rectangle hull() {
            Rectangle bounds = roof.getBounds();
            bounds.height += wallHeight();
            return bounds;
        }

        private double signedArea() {
            double area = 0;
            for (int index = 0; index < points.size(); index++) {
                Point2D first = points.get(index);
                Point2D second = points.get((index + 1) % points.size());
                area += first.getX() * second.getY() - second.getX() * first.getY();
            }
            return area / 2;
        }

        private List<Wall> walls() {
            double orientation = Math.signum(signedArea());
            List<Wall> walls = new ArrayList<>();
            for (int index = 0; index < points.size(); index++) {
                Point2D first = points.get(index);
                Point2D second = points.get((index + 1) % points.size());
                double length = first.distance(second);
                double normalX = orientation * (second.getY() - first.getY()) / length;
                double normalY = -orientation * (second.getX() - first.getX()) / length;
                walls.add(new Wall(first, second, normalX, normalY));
            }
            return walls;
        }

        private List<Wall> visibleWalls() {
            List<Wall> visible = new ArrayList<>();
            for (Wall wall : walls()) {
                if (wall.normalY > 0.15) visible.add(wall);
            }
            return visible;
        }

        private Wall plazaFacingWall() {
            Wall longest = null;
            for (Wall wall : walls()) {
                boolean facesPlaza = wall.normalX < 0 && wall.normalY < 0;
                if (facesPlaza && (longest == null || wall.length() > longest.length())) longest = wall;
            }
            if (longest == null) throw new IllegalStateException("No plaza wall on " + name);
            boolean startsLow = longest.from.getY() > longest.to.getY();
            return startsLow ? longest : new Wall(longest.to, longest.from, longest.normalX, longest.normalY);
        }

        private Color wallColor() {
            if (name.equals("school")) return new Color(214, 188, 122);
            if (name.equals("dkit")) return new Color(198, 192, 178);
            if (name.equals("house7")) return new Color(204, 178, 150);
            if (name.equals("house5")) return new Color(192, 170, 150);
            return new Color(150, 150, 142);
        }

        private Color roofColor() {
            if (name.equals("school")) return new Color(112, 92, 84);
            if (name.equals("dkit")) return new Color(74, 76, 90);
            return new Color(88, 92, 102);
        }
    }
}
