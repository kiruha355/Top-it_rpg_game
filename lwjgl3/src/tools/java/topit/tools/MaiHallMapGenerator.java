package topit.tools;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

public final class MaiHallMapGenerator {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 760;
    private static final int SCALE = 2;
    private static final int MASK_CELL = 4;

    private static final int SIDE_CAP = 14;
    private static final int INNER_LEFT = 64;
    private static final int INNER_RIGHT = 736;
    private static final int NORTH_CAP_BOTTOM = 30;
    private static final int NORTH_FACE_BOTTOM = 80;
    private static final int STAIR_LEFT = 340;
    private static final int STAIR_RIGHT = 460;
    private static final int STAIR_BOTTOM = 238;
    private static final int BALCONY_EDGE = 500;
    private static final int LOWER_FLOOR_TOP = 556;
    private static final int OPENING_LEFT = 286;
    private static final int OPENING_RIGHT = 514;
    private static final int GATE_TOP = 600;
    private static final int GATE_BOTTOM = 632;
    private static final int FACADE_TOP = 700;

    private static final int FACE_TOP = NORTH_CAP_BOTTOM;
    private static final int FACE_BOTTOM = NORTH_FACE_BOTTOM;
    private static final int STORE_Y = 232;
    private static final int STORE_LENGTH = 86;
    private static final int VOLUNTEER_Y = 330;
    private static final int VOLUNTEER_LENGTH = 108;
    private static final int BANNER_Y = 232;
    private static final int BANNER_LENGTH = 156;
    private static final int WHITE_DOORS_Y = 400;

    private static final Color OUTLINE = new Color(34, 36, 46);
    private static final Color CAP = new Color(62, 66, 80);
    private static final Color CAP_EDGE = new Color(104, 110, 126);
    private static final Color STONE = new Color(222, 216, 202);
    private static final Color STONE_JOINT = new Color(178, 170, 156);
    private static final Color PLINTH = new Color(150, 120, 112);
    private static final Color SHADOW = new Color(30, 28, 40, 70);
    private static final Color GROUT = new Color(196, 192, 180);
    private static final Color[] GRANITE = {
        new Color(170, 114, 104), new Color(146, 100, 96), new Color(188, 136, 124),
        new Color(128, 100, 100), new Color(160, 124, 118), new Color(110, 92, 96)
    };
    private static final Color STEEL = new Color(198, 204, 212);
    private static final Color STEEL_DARK = new Color(118, 126, 138);
    private static final Color STEEL_LIGHT = new Color(244, 246, 250);
    private static final Color RAIL_BLUE = new Color(44, 108, 196);
    private static final Color RAIL_BLUE_DARK = new Color(24, 64, 136);
    private static final Color GLASS = new Color(166, 200, 222);
    private static final Color GLASS_LIGHT = new Color(206, 226, 238);
    private static final Color GLASS_DEEP = new Color(70, 120, 190);
    private static final Color WALL_YELLOW = new Color(226, 212, 170);
    private static final Color WHITE_PANEL = new Color(238, 239, 240);
    private static final Color DOOR_GREY = new Color(170, 176, 184);
    private static final Color BENCH_BLACK = new Color(40, 42, 52);
    private static final Color BENCH_SEAT = new Color(60, 64, 80);
    private static final Color NAVY = new Color(32, 42, 68);
    private static final Color MAI_BLUE = new Color(22, 70, 170);
    private static final Color LED_BLUE = new Color(90, 170, 255);
    private static final Color SIGN_RED = new Color(206, 40, 40);
    private static final Color EXIT_GREEN = new Color(30, 150, 80);
    private static final Color INK = new Color(28, 28, 32);

    private final BufferedImage art = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    private final BufferedImage blockedArt = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    private final Graphics2D blocked = blockedArt.createGraphics();
    private final Random random = new Random(20261211);
    private Graphics2D g = art.createGraphics();
    private boolean blocking = true;
    private PixelFont font;

    public static void main(String[] args) throws IOException {
        new MaiHallMapGenerator().generate();
    }

    private void generate() throws IOException {
        font = PixelFont.load("assets/fonts/pixel.fnt", "assets/fonts/pixel.png");
        blocked.setColor(Color.WHITE);
        blocked.fillRect(0, 0, WIDTH, HEIGHT);
        blocked.setColor(Color.BLACK);

        paintFloor();
        paintFloorPattern();
        paintNorthWall();
        paintSideWallCaps();
        paintCentralStair();
        paintBalcony();
        paintLowerStair();
        paintEntranceGates();
        paintFacade();
        paintFurniture();
        g.dispose();

        BufferedImage result = upscale(art);
        Graphics2D out = result.createGraphics();
        paintSideWalls(out);
        paintFloorLabels(out);
        out.dispose();
        blocked.dispose();

        ImageIO.write(result, "png", new File("assets/maps/mai-hall.png"));
        ImageIO.write(buildMask(), "png", new File("assets/maps/mai-hall-walk.png"));
    }

    private void paintFloor() {
        for (int rowTop = 0; rowTop < HEIGHT; rowTop += 10) {
            int x = -random.nextInt(18);
            while (x < WIDTH) {
                int width = 12 + 2 * random.nextInt(7);
                paintTile(x, rowTop, width, 10);
                x += width;
            }
        }
    }

    private void paintTile(int x, int y, int width, int height) {
        int shift = random.nextInt(17) - 8;
        boolean greenish = random.nextInt(3) == 0;
        Color tone = new Color(
            clamp(226 + shift - (greenish ? 8 : 0)),
            clamp(220 + shift),
            clamp(206 + shift + (greenish ? 4 : 0))
        );
        fill(tone, x, y, width, height);
        if (random.nextInt(3) == 0) {
            g.setColor(darker(tone, 14));
            int vx = x + 2 + random.nextInt(Math.max(1, width - 4));
            g.drawLine(vx, y + 1, vx + random.nextInt(5) - 2, y + height - 2);
        }
        fill(GROUT, x + width - 1, y, 1, height);
        fill(GROUT, x, y + height - 1, width, 1);
    }

    private void paintFloorPattern() {
        int[] stripeXs = {292, 334, 396, 460, 502};
        for (int stripeX : stripeXs) {
            granite(stripeX, STAIR_BOTTOM, 8, BALCONY_EDGE - STAIR_BOTTOM, true);
        }
        granite(INNER_LEFT, NORTH_FACE_BOTTOM, INNER_RIGHT - INNER_LEFT, 6, false);
        granite(INNER_LEFT, NORTH_FACE_BOTTOM + 6, 6, BALCONY_EDGE - NORTH_FACE_BOTTOM - 6, true);
        granite(INNER_RIGHT - 6, NORTH_FACE_BOTTOM + 6, 6, BALCONY_EDGE - NORTH_FACE_BOTTOM - 6, true);

        inlay(164, 170, 116, 74);
        inlay(636, 170, 116, 74);
        inlay(146, 380, 120, 84);
        inlay(650, 410, 118, 78);

        int[] lowerStripes = {120, 200, 600, 680};
        for (int stripeX : lowerStripes) {
            granite(stripeX, LOWER_FLOOR_TOP, 8, GATE_TOP - LOWER_FLOOR_TOP - 4, true);
            granite(stripeX, GATE_BOTTOM + 6, 8, FACADE_TOP - GATE_BOTTOM - 6, true);
        }
    }

    private void granite(int x, int y, int width, int height, boolean vertical) {
        int length = vertical ? height : width;
        int position = 0;
        while (position < length) {
            int segment = Math.min(length - position, 10 + random.nextInt(14));
            Color tone = GRANITE[random.nextInt(GRANITE.length)];
            int sx = vertical ? x : x + position;
            int sy = vertical ? y + position : y;
            int sw = vertical ? width : segment;
            int sh = vertical ? segment : height;
            fill(tone, sx, sy, sw, sh);
            for (int i = 0; i < 2; i++) {
                g.setColor(random.nextBoolean() ? darker(tone, 26) : lighter(tone, 22));
                if (vertical) {
                    int ly = sy + random.nextInt(Math.max(1, sh));
                    g.drawLine(sx, ly, sx + sw - 1, Math.min(sy + sh - 1, ly + 2));
                } else {
                    int lx = sx + random.nextInt(Math.max(1, sw));
                    g.drawLine(lx, sy, Math.min(sx + sw - 1, lx + 3), sy + sh - 1);
                }
            }
            if (vertical) {
                fill(darker(tone, 30), sx, sy + sh - 1, sw, 1);
            } else {
                fill(darker(tone, 30), sx + sw - 1, sy, 1, sh);
            }
            position += segment;
        }
    }

    private void inlay(int centerX, int centerY, int width, int height) {
        int left = centerX - width / 2;
        int top = centerY - height / 2;
        int band = 7;
        granite(left, top, width, band, false);
        granite(left, top + height - band, width, band, false);
        granite(left, top + band, band, height - 2 * band, true);
        granite(left + width - band, top + band, band, height - 2 * band, true);
        int coreW = Math.max(16, width / 5);
        int coreH = Math.max(12, height / 4);
        int coreX = centerX - coreW / 2;
        int coreY = centerY - coreH / 2;
        fill(GRANITE[0], coreX, coreY, coreW / 2, coreH / 2);
        fill(GRANITE[3], coreX + coreW / 2, coreY, coreW - coreW / 2, coreH / 2);
        fill(GRANITE[4], coreX, coreY + coreH / 2, coreW / 2, coreH - coreH / 2);
        fill(GRANITE[1], coreX + coreW / 2, coreY + coreH / 2, coreW - coreW / 2, coreH - coreH / 2);
        g.setColor(darker(GRANITE[1], 30));
        g.drawRect(coreX, coreY, coreW - 1, coreH - 1);
    }

    private void paintNorthWall() {
        fill(CAP, 0, 0, WIDTH, NORTH_CAP_BOTTOM);
        fill(CAP_EDGE, 0, NORTH_CAP_BOTTOM - 2, WIDTH, 2);
        stoneFace(SIDE_CAP, NORTH_CAP_BOTTOM, WIDTH - 2 * SIDE_CAP, NORTH_FACE_BOTTOM - NORTH_CAP_BOTTOM);
        floorShadow(INNER_LEFT, NORTH_FACE_BOTTOM + 6, INNER_RIGHT - INNER_LEFT, 4);
        block(0, 0, WIDTH, NORTH_FACE_BOTTOM + 4);

        paintWindowBay(84, 160);
        paintGlassCorridorDoor(272);
        paintGlassCorridorDoor(498);
        paintWindowBay(556, 160);
    }

    private void stoneFace(int x, int y, int width, int height) {
        fill(STONE, x, y, width, height);
        for (int rowTop = y; rowTop < y + height - 3; rowTop += 12) {
            int bx = x - random.nextInt(20);
            while (bx < x + width) {
                int blockWidth = 22 + random.nextInt(14);
                int shift = random.nextInt(13) - 6;
                Color tone = new Color(clamp(222 + shift), clamp(216 + shift), clamp(202 + shift));
                int left = Math.max(x, bx);
                int right = Math.min(x + width, bx + blockWidth);
                int bottom = Math.min(y + height - 3, rowTop + 12);
                if (right > left) {
                    fill(tone, left, rowTop, right - left, bottom - rowTop);
                    if (random.nextInt(2) == 0) {
                        g.setColor(darker(tone, 16));
                        int vx = left + random.nextInt(Math.max(1, right - left));
                        g.drawLine(vx, rowTop + 2, vx + 4, bottom - 2);
                    }
                    fill(STONE_JOINT, right - 1, rowTop, 1, bottom - rowTop);
                    fill(STONE_JOINT, left, bottom - 1, right - left, 1);
                }
                bx += blockWidth;
            }
        }
        fill(PLINTH, x, y + height - 3, width, 3);
    }

    private void paintWindowBay(int x, int width) {
        fill(WALL_YELLOW, x, NORTH_CAP_BOTTOM + 2, width, NORTH_FACE_BOTTOM - NORTH_CAP_BOTTOM - 5);
        int paneWidth = (width - 16) / 3;
        for (int i = 0; i < 3; i++) {
            int px = x + 4 + i * (paneWidth + 4);
            fill(OUTLINE, px - 1, NORTH_CAP_BOTTOM + 3, paneWidth + 2, 30);
            fill(new Color(240, 238, 230), px, NORTH_CAP_BOTTOM + 4, paneWidth, 28);
            fill(GLASS, px + 2, NORTH_CAP_BOTTOM + 6, paneWidth - 4, 24);
            g.setColor(GLASS_LIGHT);
            for (int gx = px + 6; gx < px + paneWidth - 2; gx += 6) {
                g.drawLine(gx, NORTH_CAP_BOTTOM + 6, gx, NORTH_CAP_BOTTOM + 29);
            }
            for (int gy = NORTH_CAP_BOTTOM + 10; gy < NORTH_CAP_BOTTOM + 30; gy += 6) {
                g.drawLine(px + 2, gy, px + paneWidth - 3, gy);
            }
            fill(new Color(240, 238, 230), px + paneWidth / 2 - 1, NORTH_CAP_BOTTOM + 4, 2, 28);
        }
        fill(new Color(206, 204, 196), x + 2, NORTH_CAP_BOTTOM + 34, width - 4, 2);
        paintRadiator(x + 16, 40);
        paintRadiator(x + width - 56, 40);
    }

    private void paintRadiator(int x, int width) {
        int y = NORTH_FACE_BOTTOM - 14;
        fill(OUTLINE, x - 1, y - 1, width + 2, 10);
        fill(new Color(214, 216, 220), x, y, width, 8);
        g.setColor(new Color(160, 164, 172));
        for (int rx = x + 2; rx < x + width; rx += 3) {
            g.drawLine(rx, y + 1, rx, y + 7);
        }
    }

    private void paintGlassCorridorDoor(int x) {
        int width = 30;
        int top = NORTH_CAP_BOTTOM + 6;
        int bottom = NORTH_FACE_BOTTOM - 3;
        fill(OUTLINE, x - 1, top - 1, width + 2, bottom - top + 1);
        fill(STEEL, x, top, width, bottom - top);
        int gx = x + 3;
        int gy = top + 3;
        int gw = width - 6;
        int gh = bottom - top - 3;
        fill(GLASS_DEEP, gx, gy, gw, gh);
        fill(new Color(120, 170, 220), gx + gw / 2 - 4, gy + 6, 8, gh - 6);
        g.setColor(STEEL_LIGHT);
        for (int i = 0; i < 4; i++) {
            int ly = gy + 2 + i * 4;
            int inset = i * 2;
            g.drawLine(gx + 1 + inset, ly, gx + gw - 2 - inset, ly);
        }
        g.setColor(new Color(230, 90, 60));
        g.drawLine(gx + 2, gy + 10, gx + 2, gy + gh - 2);
        g.drawLine(gx + gw - 3, gy + 10, gx + gw - 3, gy + gh - 2);
        fill(STEEL_DARK, x + width / 2 - 1, top, 2, bottom - top);
        fill(STEEL_LIGHT, x + width / 2 - 4, top + 18, 1, 12);
        fill(STEEL_LIGHT, x + width / 2 + 3, top + 18, 1, 12);
        fill(EXIT_GREEN, x + width + 4, top + 2, 10, 6);
        fill(Color.WHITE, x + width + 6, top + 4, 3, 2);
    }

    private void paintElevator(int x) {
        int width = 34;
        int top = NORTH_CAP_BOTTOM + 8;
        int bottom = NORTH_FACE_BOTTOM - 3;
        fill(OUTLINE, x - 2, top - 2, width + 4, bottom - top + 2);
        fill(STEEL_DARK, x - 1, top - 1, width + 2, bottom - top + 1);
        fill(DOOR_GREY, x + 1, top + 1, width - 2, bottom - top - 1);
        fill(new Color(190, 196, 204), x + 2, top + 2, width / 2 - 3, bottom - top - 3);
        fill(OUTLINE, x + width / 2 - 1, top + 1, 1, bottom - top - 1);
        fill(new Color(180, 186, 194), x + width / 2 + 1, top + 2, width / 2 - 3, bottom - top - 3);
        fill(SIGN_RED, x + 10, NORTH_CAP_BOTTOM + 2, 14, 4);
        fill(Color.WHITE, x + 12, NORTH_CAP_BOTTOM + 3, 10, 1);
        fill(STEEL_DARK, x + width + 3, top + 14, 3, 6);
        fill(LED_BLUE, x + width + 4, top + 16, 1, 2);
    }

    private void paintLiftScreen(int x) {
        int top = NORTH_CAP_BOTTOM + 10;
        fill(OUTLINE, x, top, 14, 22);
        fill(new Color(40, 90, 170), x + 2, top + 2, 10, 18);
        fill(new Color(160, 210, 120), x + 3, top + 10, 8, 6);
        fill(Color.WHITE, x + 3, top + 4, 8, 3);
        fill(SIGN_RED, x + 1, NORTH_CAP_BOTTOM + 2, 12, 5);
        fill(Color.WHITE, x + 3, NORTH_CAP_BOTTOM + 4, 8, 1);
    }

    private void paintExitSign(int x, int y) {
        fill(EXIT_GREEN, x, y, 14, 8);
        fill(Color.WHITE, x + 3, y + 3, 8, 2);
    }

    private void paintSideWallCaps() {
        fill(CAP, 0, 0, SIDE_CAP, HEIGHT);
        fill(CAP_EDGE, SIDE_CAP - 2, NORTH_CAP_BOTTOM, 2, HEIGHT - NORTH_CAP_BOTTOM);
        fill(CAP, WIDTH - SIDE_CAP, 0, SIDE_CAP, HEIGHT);
        fill(CAP_EDGE, WIDTH - SIDE_CAP, NORTH_CAP_BOTTOM, 2, HEIGHT - NORTH_CAP_BOTTOM);
        floorShadow(INNER_LEFT, NORTH_FACE_BOTTOM, 4, FACADE_TOP - NORTH_FACE_BOTTOM);
        block(0, 0, INNER_LEFT + 2, HEIGHT);
        block(INNER_RIGHT - 2, 0, WIDTH - INNER_RIGHT + 2, HEIGHT);
    }

    private void paintSideWalls(Graphics2D out) {
        int length = FACADE_TOP - NORTH_CAP_BOTTOM;
        int depth = INNER_LEFT - SIDE_CAP;
        BufferedImage west = elevation(length, NORTH_FACE_BOTTOM, () -> paintSideWallElevation(true, length), this::labelWestWall);
        BufferedImage east = elevation(length, NORTH_FACE_BOTTOM, () -> paintSideWallElevation(false, length), this::labelEastWall);
        BufferedImage westFace = crop(west, 0, NORTH_CAP_BOTTOM, length, depth);
        BufferedImage eastFace = crop(east, 0, NORTH_CAP_BOTTOM, length, depth);

        Polygon westClip = scaledPolygon(
            new int[]{SIDE_CAP, INNER_LEFT, INNER_LEFT, SIDE_CAP},
            new int[]{NORTH_CAP_BOTTOM, NORTH_FACE_BOTTOM, FACADE_TOP, FACADE_TOP}
        );
        Polygon eastClip = scaledPolygon(
            new int[]{WIDTH - SIDE_CAP, INNER_RIGHT, INNER_RIGHT, WIDTH - SIDE_CAP},
            new int[]{NORTH_CAP_BOTTOM, NORTH_FACE_BOTTOM, FACADE_TOP, FACADE_TOP}
        );
        drawClipped(out, rotateCounterClockwise(westFace), SIDE_CAP, NORTH_CAP_BOTTOM, westClip);
        drawClipped(out, rotateClockwise(eastFace), INNER_RIGHT, NORTH_CAP_BOTTOM, eastClip);
    }

    private void paintSideWallElevation(boolean west, int length) {
        stoneFace(0, NORTH_CAP_BOTTOM, length, NORTH_FACE_BOTTOM - NORTH_CAP_BOTTOM);
        paintElevator(wallPosition(west, 100, 34));
        paintLiftScreen(wallPosition(west, 140, 14));
        paintElevator(wallPosition(west, 160, 34));
        paintZoneSign(wallPosition(west, 208, 18), NORTH_CAP_BOTTOM + 10);
        if (west) {
            paintStoreFront(wallPosition(true, STORE_Y, STORE_LENGTH), STORE_LENGTH);
            paintVolunteerCentre(wallPosition(true, VOLUNTEER_Y, VOLUNTEER_LENGTH), VOLUNTEER_LENGTH);
        } else {
            paintStoreBanner(wallPosition(false, BANNER_Y, BANNER_LENGTH), BANNER_LENGTH);
            paintWhiteDoors(wallPosition(false, WHITE_DOORS_Y, 34), 34);
        }
        paintExitSign(wallPosition(west, 462, 14), NORTH_CAP_BOTTOM + 8);
        paintZoneSign(wallPosition(west, 586, 18), NORTH_CAP_BOTTOM + 10);
        paintExitSign(wallPosition(west, 640, 14), NORTH_CAP_BOTTOM + 8);
    }

    private void labelWestWall(Graphics2D out) {
        int volunteerCenter = wallPosition(true, VOLUNTEER_Y, VOLUNTEER_LENGTH) + VOLUNTEER_LENGTH / 2;
        int storeCenter = wallPosition(true, STORE_Y, STORE_LENGTH) + STORE_LENGTH / 2;
        int top = (FACE_TOP + 1) * SCALE;
        font.draw(out, "ВОЛОНТЁРСКИЙ", Color.WHITE, volunteerCenter * SCALE, top + 1, 1);
        font.draw(out, "ЦЕНТР", Color.WHITE, volunteerCenter * SCALE, top + 12, 1);
        font.draw(out, "МАИ СТОР", Color.WHITE, storeCenter * SCALE, top + 2, 1);
    }

    private void labelEastWall(Graphics2D out) {
        int bannerX = wallPosition(false, BANNER_Y, BANNER_LENGTH);
        int textCenter = (bannerX + 74 + (BANNER_LENGTH - 74) / 2) * SCALE;
        int top = (FACE_TOP + 2) * SCALE;
        font.draw(out, "СКОРО ЗДЕСЬ БУДЕТ", INK, textCenter, top + 4, 1);
        font.draw(out, "ОБНОВЛЁННЫЙ", INK, textCenter, top + 17, 2);
        font.draw(out, "МАИ СТОР", INK, textCenter, top + 42, 3);
    }

    private int wallPosition(boolean west, int worldY, int length) {
        return west ? FACADE_TOP - worldY - length : worldY - NORTH_CAP_BOTTOM;
    }

    private void paintCentralStair() {
        int left = STAIR_LEFT;
        int right = STAIR_RIGHT;
        fill(new Color(120, 112, 104), left - 4, NORTH_CAP_BOTTOM, 4, STAIR_BOTTOM - NORTH_CAP_BOTTOM);
        fill(new Color(120, 112, 104), right, NORTH_CAP_BOTTOM, 4, STAIR_BOTTOM - NORTH_CAP_BOTTOM);
        floorShadow(right + 4, NORTH_FACE_BOTTOM, 5, STAIR_BOTTOM - NORTH_FACE_BOTTOM);
        fill(new Color(96, 92, 100), left, 0, right - left, NORTH_CAP_BOTTOM + 4);
        fill(new Color(150, 146, 150), left, NORTH_CAP_BOTTOM - 6, right - left, 10);

        int stepDepth = 8;
        int steps = (STAIR_BOTTOM - (NORTH_CAP_BOTTOM + 4)) / stepDepth;
        for (int i = 0; i < steps; i++) {
            int y = STAIR_BOTTOM - (i + 1) * stepDepth;
            int light = Math.min(22, i);
            Color tread = new Color(clamp(212 + light), clamp(206 + light), clamp(194 + light));
            fill(tread, left, y, right - left, stepDepth);
            for (int seam = left + 10 + random.nextInt(12); seam < right - 6; seam += 22 + random.nextInt(14)) {
                fill(darker(tread, 12), seam, y + 1, 1, stepDepth - 3);
            }
            fill(darker(tread, 40), left, y + stepDepth - 2, right - left, 2);
            fill(lighter(tread, 18), left, y, right - left, 1);
        }
        paintSteelRail(left + 3, NORTH_CAP_BOTTOM + 6, STAIR_BOTTOM + 4);
        paintSteelRail(right - 5, NORTH_CAP_BOTTOM + 6, STAIR_BOTTOM + 4);
        paintSteelRail((left + right) / 2 - 1, NORTH_CAP_BOTTOM + 6, STAIR_BOTTOM + 2);
        block(left - 6, 0, right - left + 12, STAIR_BOTTOM + 6);
    }

    private void paintSteelRail(int x, int top, int bottom) {
        floorShadow(x + 3, top + 2, 2, bottom - top);
        fill(STEEL_DARK, x, top, 3, bottom - top);
        fill(STEEL_LIGHT, x, top, 1, bottom - top);
        for (int py = top + 4; py < bottom; py += 18) {
            fill(OUTLINE, x - 1, py, 5, 4);
            fill(STEEL, x, py + 1, 3, 2);
        }
        fill(STEEL, x - 1, bottom - 4, 5, 5);
        fill(OUTLINE, x - 1, bottom, 5, 1);
    }

    private void paintVolunteerCentre(int x, int width) {
        int top = FACE_TOP + 1;
        int bottom = FACE_BOTTOM - 3;
        fill(WHITE_PANEL, x, top, width, bottom - top);
        int doorX = x + width / 2 - 9;
        fill(OUTLINE, doorX - 1, top + 13, 20, bottom - top - 13);
        fill(DOOR_GREY, doorX, top + 14, 18, bottom - top - 14);
        fill(darker(DOOR_GREY, 18), doorX + 2, top + 16, 14, bottom - top - 18);
        fill(OUTLINE, doorX + 14, top + 29, 2, 4);
        fill(NAVY, x + width / 2 - 19, top, 38, 12);
        paintPosterStand(x + 3, top + 6, 30);
        paintPosterStand(x + width - 33, top + 6, 30);
    }

    private void paintPosterStand(int x, int y, int width) {
        Polygon board = new Polygon(
            new int[]{x, x + width, x + width - 3, x + 2},
            new int[]{y + 2, y, y + 30, y + 32},
            4
        );
        g.setColor(new Color(200, 206, 214));
        g.fillPolygon(board);
        g.setColor(STEEL_DARK);
        g.drawPolygon(board);
        fill(MAI_BLUE, x + 3, y + 3, width - 8, 5);
        Color[] photos = {new Color(170, 60, 60), new Color(80, 110, 170), new Color(210, 190, 150), new Color(60, 70, 90)};
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                fill(photos[(row + col) % photos.length], x + 3 + col * 6, y + 11 + row * 6, 5, 4);
            }
        }
        fill(new Color(70, 130, 210), x + width - 12, y + 26, 8, 3);
    }

    private void paintStoreFront(int x, int width) {
        int top = FACE_TOP + 1;
        int bottom = FACE_BOTTOM - 3;
        fill(OUTLINE, x - 1, top - 1, width + 2, bottom - top + 2);
        fill(new Color(232, 236, 240), x, top, width, bottom - top);
        fill(new Color(36, 46, 66), x + 1, top, width - 2, 8);
        for (int i = 0; i < 5; i++) {
            g.setColor(i % 2 == 0 ? Color.WHITE : new Color(30, 30, 36));
            int sx = x + 3 + i * 4;
            g.fillPolygon(new int[]{sx, sx + 4, sx + 10, sx + 6}, new int[]{bottom - 1, bottom - 1, top + 9, top + 9}, 4);
        }
        Color[] clothes = {
            new Color(30, 30, 36), new Color(226, 208, 186), new Color(212, 160, 170),
            new Color(240, 240, 244), new Color(120, 40, 56), new Color(80, 110, 160), new Color(196, 98, 70)
        };
        fill(STEEL_DARK, x + 28, top + 11, width - 32, 1);
        for (int cx = x + 29; cx < x + width - 5; cx += 4) {
            fill(clothes[random.nextInt(clothes.length)], cx, top + 12, 3, 11 + random.nextInt(5));
        }
        fill(STEEL_DARK, x + 28, top + 32, width - 32, 1);
        for (int cx = x + 29; cx < x + width - 5; cx += 4) {
            fill(clothes[random.nextInt(clothes.length)], cx, top + 33, 3, 6 + random.nextInt(4));
        }
        g.setColor(new Color(255, 255, 255, 90));
        g.fillRect(x + 1, top + 8, width - 2, bottom - top - 8);
        g.setColor(STEEL_DARK);
        for (int mx = x + 26; mx < x + width; mx += 28) {
            g.drawLine(mx, top + 8, mx, bottom - 1);
        }
        g.drawLine(x, top + 8, x + width - 1, top + 8);
    }

    private void paintZoneSign(int x, int y) {
        fill(OUTLINE, x - 1, y - 1, 20, 22);
        fill(NAVY, x, y, 18, 20);
        g.setColor(Color.WHITE);
        for (int row = 0; row < 3; row++) {
            int ly = y + 3 + row * 6;
            g.drawLine(x + 2, ly, x + 9, ly);
            fill(Color.WHITE, x + 12, ly - 1, 4, 3);
            fill(NAVY, x + 13, ly, 2, 1);
        }
    }

    private void paintStoreBanner(int x, int width) {
        int top = FACE_TOP + 2;
        int bottom = FACE_BOTTOM - 4;
        fill(OUTLINE, x - 1, top - 1, width + 2, bottom - top + 2);
        fill(new Color(246, 246, 244), x, top, width, bottom - top);
        fill(new Color(206, 230, 70), x + 52, top, 22, bottom - top);
        fill(new Color(140, 200, 60), x + 52, top + 26, 22, bottom - top - 26);
        g.setColor(new Color(226, 70, 170));
        g.fillOval(x + 40, top + 6, 14, 14);
        g.setColor(new Color(240, 210, 190));
        g.fillOval(x + 10, top + 14, 26, 26);
        fill(new Color(110, 40, 60), x + 14, top + 30, 8, 10);
        fill(new Color(110, 40, 60), x + 24, top + 30, 8, 10);
        fill(new Color(240, 220, 150), x + 15, top + 19, 6, 6);
        fill(new Color(90, 60, 40), x + 25, top + 19, 6, 6);
        g.setColor(new Color(186, 60, 150));
        g.drawArc(x + 6, top + 10, 34, 34, 20, 300);
        fill(new Color(40, 40, 40), x + 60, top + 34, 6, 6);
        fill(new Color(255, 230, 0), x + 62, top + 36, 2, 2);
    }

    private void paintWhiteDoors(int x, int width) {
        int top = FACE_TOP + 6;
        int bottom = FACE_BOTTOM - 3;
        fill(OUTLINE, x - 1, top - 1, width + 2, bottom - top + 1);
        fill(WHITE_PANEL, x, top, width, bottom - top);
        int leaf = width / 2;
        for (int i = 0; i < 2; i++) {
            int lx = x + i * leaf;
            fill(GLASS_LIGHT, lx + 2, top + 3, leaf - 4, 14);
            fill(new Color(220, 224, 228), lx + 2, top + 21, leaf - 4, bottom - top - 24);
            g.setColor(STEEL_DARK);
            g.drawRect(lx + 2, top + 3, leaf - 5, 13);
        }
        fill(STEEL_DARK, x + leaf - 1, top, 2, bottom - top);
        fill(OUTLINE, x + leaf - 4, top + 19, 2, 6);
        fill(OUTLINE, x + leaf + 2, top + 19, 2, 6);
        fill(EXIT_GREEN, x + leaf - 6, top - 5, 12, 4);
    }

    private void paintBalcony() {
        stoneFace(INNER_LEFT, BALCONY_EDGE + 2, OPENING_LEFT - INNER_LEFT, LOWER_FLOOR_TOP - BALCONY_EDGE - 2);
        stoneFace(OPENING_RIGHT, BALCONY_EDGE + 2, INNER_RIGHT - OPENING_RIGHT, LOWER_FLOOR_TOP - BALCONY_EDGE - 2);
        floorShadow(INNER_LEFT, LOWER_FLOOR_TOP, OPENING_LEFT - INNER_LEFT, 4);
        floorShadow(OPENING_RIGHT, LOWER_FLOOR_TOP, INNER_RIGHT - OPENING_RIGHT, 4);
        fill(new Color(200, 194, 182), INNER_LEFT, BALCONY_EDGE - 1, OPENING_LEFT - INNER_LEFT, 3);
        fill(new Color(200, 194, 182), OPENING_RIGHT, BALCONY_EDGE - 1, INNER_RIGHT - OPENING_RIGHT, 3);

        paintBlueRailing(INNER_LEFT, OPENING_LEFT, BALCONY_EDGE - 4);
        paintBlueRailing(OPENING_RIGHT, INNER_RIGHT, BALCONY_EDGE - 4);
        paintZoneSign(160, BALCONY_EDGE + 14);
        paintZoneSign(622, BALCONY_EDGE + 14);
        paintExitSign(84, BALCONY_EDGE + 18);
        paintExitSign(INNER_RIGHT - 34, BALCONY_EDGE + 18);
        block(INNER_LEFT, BALCONY_EDGE - 8, OPENING_LEFT - INNER_LEFT, LOWER_FLOOR_TOP - BALCONY_EDGE + 10);
        block(OPENING_RIGHT, BALCONY_EDGE - 8, INNER_RIGHT - OPENING_RIGHT, LOWER_FLOOR_TOP - BALCONY_EDGE + 10);

        paintColumn(OPENING_LEFT - 22, BALCONY_EDGE - 38);
        paintColumn(OPENING_RIGHT + 2, BALCONY_EDGE - 38);
    }

    private void paintBlueRailing(int left, int right, int y) {
        floorShadow(left, y + 6, right - left, 3);
        g.setColor(RAIL_BLUE);
        for (int px = left + 4; px < right; px += 6) {
            g.drawLine(px, y - 2, px + 1, y + 6);
        }
        fill(RAIL_BLUE_DARK, left, y + 5, right - left, 2);
        fill(OUTLINE, left, y - 4, right - left, 4);
        fill(STEEL, left, y - 3, right - left, 2);
        fill(STEEL_LIGHT, left, y - 3, right - left, 1);
    }

    private void paintBlueRailingVertical(int x, int top, int bottom) {
        fill(OUTLINE, x - 1, top, 4, bottom - top);
        fill(STEEL, x, top, 2, bottom - top);
        fill(STEEL_LIGHT, x, top, 1, bottom - top);
        g.setColor(RAIL_BLUE);
        for (int py = top + 4; py < bottom; py += 5) {
            g.drawLine(x + 3, py, x + 5, py + 3);
        }
        fill(RAIL_BLUE_DARK, x + 2, top, 2, bottom - top);
    }

    private void paintColumn(int x, int y) {
        int size = 20;
        floorShadow(x + 4, y + size + 18, size, 4);
        fill(CAP, x, y, size, 10);
        fill(CAP_EDGE, x, y + 8, size, 2);
        fill(new Color(214, 210, 204), x, y + 10, size, 26);
        fill(new Color(190, 186, 180), x, y + 10, 2, 26);
        fill(STONE_JOINT, x, y + 22, size, 1);
        fill(new Color(120, 120, 126), x, y + 34, size, 2);
        fill(OUTLINE, x - 1, y - 1, size + 2, 1);
        fill(OUTLINE, x - 1, y - 1, 1, 38);
        fill(OUTLINE, x + size, y - 1, 1, 38);
        fill(SIGN_RED, x + 5, y + 12, 10, 4);
        fill(Color.WHITE, x + 6, y + 13, 8, 2);
        fill(EXIT_GREEN, x + 6, y + 24, 8, 5);
        block(x, y + 16, size, 22);
    }

    private void paintLowerStair() {
        fill(new Color(156, 108, 98), OPENING_LEFT, BALCONY_EDGE - 2, OPENING_RIGHT - OPENING_LEFT, 4);
        int stepDepth = 7;
        int y = BALCONY_EDGE + 2;
        int index = 0;
        while (y < LOWER_FLOOR_TOP) {
            int depth = Math.min(stepDepth, LOWER_FLOOR_TOP - y);
            int shade = -index * 3;
            int x = OPENING_LEFT;
            while (x < OPENING_RIGHT) {
                int width = Math.min(OPENING_RIGHT - x, 14 + random.nextInt(16));
                Color base = GRANITE[random.nextInt(GRANITE.length)];
                Color tread = new Color(clamp(base.getRed() + 16 + shade), clamp(base.getGreen() + 12 + shade), clamp(base.getBlue() + 10 + shade));
                fill(tread, x, y, width, depth);
                if (random.nextInt(3) == 0) {
                    g.setColor(darker(tread, 24));
                    g.drawLine(x + 1, y + 2, x + width - 2, y + 3);
                }
                fill(darker(tread, 20), x + width - 1, y, 1, depth);
                x += width;
            }
            fill(new Color(96, 70, 68), OPENING_LEFT, y + depth - 2, OPENING_RIGHT - OPENING_LEFT, 2);
            fill(new Color(210, 170, 160), OPENING_LEFT, y, OPENING_RIGHT - OPENING_LEFT, 1);
            y += depth;
            index++;
        }
        paintBlueRailingVertical(OPENING_LEFT, BALCONY_EDGE - 6, LOWER_FLOOR_TOP + 6);
        paintBlueRailingVertical(OPENING_RIGHT - 4, BALCONY_EDGE - 6, LOWER_FLOOR_TOP + 6);
        block(OPENING_LEFT - 2, BALCONY_EDGE - 8, 8, LOWER_FLOOR_TOP - BALCONY_EDGE + 14);
        block(OPENING_RIGHT - 6, BALCONY_EDGE - 8, 8, LOWER_FLOOR_TOP - BALCONY_EDGE + 14);
    }

    private void paintEntranceGates() {
        fill(new Color(44, 46, 52), 306, LOWER_FLOOR_TOP + 6, 50, 24);
        g.setColor(new Color(58, 60, 68));
        for (int mx = 308; mx < 354; mx += 3) {
            g.drawLine(mx, LOWER_FLOOR_TOP + 8, mx, LOWER_FLOOR_TOP + 27);
        }

        for (int k = 0; k < 8; k++) {
            paintGateCabinet(340 - 30 * k);
            paintGateCabinet(452 + 30 * k);
        }
        for (int k = 0; k < 7; k++) {
            paintGateFlaps(348 - 30 * k - 22, 22);
            paintGateFlaps(460 + 30 * k, 22);
        }
        paintGlassFence(INNER_LEFT, 130);
        paintMetalDetector(690);
        paintGlassFence(724, INNER_RIGHT);
        paintGuardDesk(362, 76);

        paintColumn(84, 640);
        paintColumn(696, 640);
    }

    private void paintGateCabinet(int x) {
        int top = GATE_TOP;
        floorShadow(x + 3, top + 4, 8, GATE_BOTTOM - top);
        fill(OUTLINE, x - 1, top - 1, 10, GATE_BOTTOM - top + 2);
        fill(new Color(70, 74, 86), x, top, 8, GATE_BOTTOM - top - 6);
        fill(new Color(150, 156, 166), x, GATE_BOTTOM - 6, 8, 6);
        fill(new Color(40, 42, 50), x + 1, top + 2, 6, 10);
        fill(LED_BLUE, x + 3, top + 4, 2, 2);
        fill(LED_BLUE, x + 3, GATE_BOTTOM - 4, 2, 2);
        block(x - 1, top, 10, GATE_BOTTOM - top);
    }

    private void paintGateFlaps(int x, int width) {
        int y = (GATE_TOP + GATE_BOTTOM) / 2 - 2;
        g.setColor(new Color(210, 230, 245, 170));
        g.fillRect(x, y, width / 2 - 2, 3);
        g.fillRect(x + width / 2 + 2, y, width / 2 - 2, 3);
        g.setColor(new Color(120, 160, 200));
        g.drawLine(x, y, x + width / 2 - 3, y);
        g.drawLine(x + width / 2 + 2, y, x + width - 1, y);
    }

    private void paintGlassFence(int left, int right) {
        int y = (GATE_TOP + GATE_BOTTOM) / 2;
        floorShadow(left, y + 4, right - left, 3);
        g.setColor(new Color(200, 224, 240, 160));
        g.fillRect(left, y - 6, right - left, 8);
        fill(STEEL, left, y - 7, right - left, 2);
        fill(STEEL_DARK, left, y + 2, right - left, 1);
        for (int px = left; px < right; px += 22) {
            fill(OUTLINE, px, y - 8, 3, 12);
        }
        block(left, y - 8, right - left, 12);
    }

    private void paintMetalDetector(int x) {
        int top = GATE_TOP - 6;
        int bottom = GATE_BOTTOM + 4;
        floorShadow(x + 4, top + 6, 30, bottom - top);
        fill(OUTLINE, x - 1, top - 1, 6, bottom - top + 2);
        fill(new Color(196, 200, 206), x, top, 4, bottom - top);
        fill(OUTLINE, x + 29, top - 1, 6, bottom - top + 2);
        fill(new Color(196, 200, 206), x + 30, top, 4, bottom - top);
        fill(OUTLINE, x - 1, top - 1, 36, 5);
        fill(new Color(214, 218, 224), x, top, 34, 3);
        fill(new Color(90, 200, 120), x + 15, top + 1, 4, 1);
        block(x - 1, top, 6, bottom - top);
        block(x + 29, top, 6, bottom - top);
    }

    private void paintGuardDesk(int x, int width) {
        int top = GATE_TOP - 10;
        int face = GATE_TOP + 4;
        int bottom = GATE_BOTTOM + 6;
        floorShadow(x + 4, bottom, width, 5);
        fill(OUTLINE, x - 1, top - 1, width + 2, bottom - top + 2);
        fill(new Color(36, 80, 180), x, top, width, face - top);
        fill(new Color(70, 120, 214), x, top, width, 2);
        fill(new Color(220, 226, 236), x + 6, top + 3, width - 12, face - top - 5);
        fill(new Color(90, 96, 110), x + width / 2 - 6, top + 4, 12, 6);
        fill(new Color(54, 60, 40), x + width / 2 - 4, top + 5, 8, 4);
        fill(new Color(28, 72, 176), x, face, width, bottom - face);
        fill(new Color(20, 54, 140), x, bottom - 3, width, 3);
        fill(new Color(230, 50, 100), x + 16, bottom - 9, width - 32, 2);
        block(x, top, width, bottom - top + 2);
    }

    private void paintFacade() {
        int capTop = HEIGHT - 10;
        fill(CAP, 0, capTop, WIDTH, 10);
        fill(CAP_EDGE, 0, capTop, WIDTH, 2);
        int[][] piers = {{SIDE_CAP, INNER_LEFT - SIDE_CAP}, {258, 30}, {512, 30}, {INNER_RIGHT, WIDTH - SIDE_CAP - INNER_RIGHT}};
        int[][] bays = {{INNER_LEFT, 194}, {288, 224}, {542, 194}};
        for (int[] bay : bays) {
            paintGlassBay(bay[0], bay[1]);
        }
        for (int[] pier : piers) {
            stoneFace(pier[0], FACADE_TOP, pier[1], capTop - FACADE_TOP);
            fill(OUTLINE, pier[0], FACADE_TOP, 1, capTop - FACADE_TOP);
            fill(OUTLINE, pier[0] + pier[1] - 1, FACADE_TOP, 1, capTop - FACADE_TOP);
        }
        fill(OUTLINE, 0, FACADE_TOP - 1, WIDTH, 1);
        block(0, FACADE_TOP - 4, WIDTH, HEIGHT - FACADE_TOP + 4);
    }

    private void paintGlassBay(int x, int width) {
        int top = FACADE_TOP;
        int bottom = HEIGHT - 10;
        fill(new Color(170, 200, 220), x, top, width, bottom - top);
        fill(new Color(200, 224, 236), x, top, width, 14);
        g.setColor(new Color(220, 232, 240));
        for (int i = 0; i < 6; i++) {
            int gx = x + 10 + i * 36;
            g.drawLine(gx, top + 18, gx + 10, top + 30);
        }
        int doorWidth = 44;
        int doorX = x + (width - doorWidth) / 2;
        paintBlueBrace(x, doorX, top, bottom);
        paintBlueBrace(doorX + doorWidth, x + width, top, bottom);
        for (int mx = x; mx <= x + width; mx += 24) {
            fill(STEEL_DARK, mx, top, 2, bottom - top);
        }
        fill(STEEL_DARK, x, top + 14, width, 2);
        fill(OUTLINE, doorX - 2, top + 12, doorWidth + 4, bottom - top - 12);
        fill(STEEL, doorX - 1, top + 13, doorWidth + 2, bottom - top - 13);
        for (int i = 0; i < 2; i++) {
            int lx = doorX + 1 + i * (doorWidth / 2);
            fill(GLASS, lx, top + 16, doorWidth / 2 - 2, bottom - top - 18);
            g.setColor(GLASS_LIGHT);
            g.drawLine(lx + 2, top + 30, lx + doorWidth / 2 - 6, top + 20);
        }
        fill(OUTLINE, doorX + doorWidth / 2 - 4, top + 26, 2, 10);
        fill(OUTLINE, doorX + doorWidth / 2 + 2, top + 26, 2, 10);
        fill(EXIT_GREEN, doorX + doorWidth / 2 - 8, top + 4, 16, 6);
        fill(new Color(44, 46, 52), doorX - 6, top - 22, doorWidth + 12, 18);
        g.setColor(new Color(58, 60, 68));
        for (int mx = doorX - 4; mx < doorX + doorWidth + 6; mx += 3) {
            g.drawLine(mx, top - 20, mx, top - 6);
        }
    }

    private void paintBlueBrace(int left, int right, int top, int bottom) {
        if (right - left < 10) {
            return;
        }
        int middle = (left + right) / 2;
        g.setColor(new Color(36, 110, 210));
        g.fillPolygon(new int[]{left, left + 8, middle + 3, middle - 3}, new int[]{top + 16, top + 16, bottom, bottom}, 4);
        g.fillPolygon(new int[]{right - 8, right, middle + 3, middle - 3}, new int[]{top + 16, top + 16, bottom, bottom}, 4);
        g.setColor(RAIL_BLUE_DARK);
        g.drawLine(left + 8, top + 16, middle + 3, bottom - 1);
        g.drawLine(right - 8, top + 16, middle - 3, bottom - 1);
    }

    private void paintFurniture() {
        paintBench(104, NORTH_FACE_BOTTOM + 8, 120);
        paintBench(576, NORTH_FACE_BOTTOM + 8, 120);
        paintTrashBin(322, NORTH_FACE_BOTTOM + 6);
        paintTrashBin(470, NORTH_FACE_BOTTOM + 6);
        paintBench(84, BALCONY_EDGE - 24, 80);
        paintBench(640, BALCONY_EDGE - 24, 80);
        paintYaMaiSign(650, 300);
        paintFloorScrubber(708, 300);
        paintTrashBin(74, 324);
    }

    private void paintBench(int x, int y, int width) {
        floorShadow(x + 3, y + 12, width, 4);
        fill(OUTLINE, x - 1, y - 1, width + 2, 14);
        fill(BENCH_BLACK, x, y, width, 12);
        int seat = 18;
        for (int sx = x + 1; sx + seat <= x + width; sx += seat + 2) {
            fill(BENCH_SEAT, sx, y + 1, seat, 7);
            fill(new Color(84, 90, 110), sx + 1, y + 2, seat - 2, 2);
        }
        fill(STEEL_DARK, x + 2, y + 9, 3, 4);
        fill(STEEL_DARK, x + width - 5, y + 9, 3, 4);
        block(x, y, width, 14);
    }

    private void paintTrashBin(int x, int y) {
        floorShadow(x + 3, y + 12, 9, 3);
        fill(OUTLINE, x - 1, y - 1, 10, 14);
        fill(STEEL, x, y, 8, 12);
        fill(STEEL_LIGHT, x + 1, y + 1, 2, 10);
        fill(new Color(60, 62, 70), x + 1, y, 6, 3);
        block(x, y, 8, 13);
    }

    private void paintFloorScrubber(int x, int y) {
        floorShadow(x + 3, y + 18, 16, 4);
        fill(OUTLINE, x - 1, y - 1, 18, 20);
        fill(new Color(70, 72, 80), x, y, 16, 18);
        fill(new Color(230, 190, 30), x + 2, y + 2, 12, 5);
        fill(new Color(40, 40, 44), x - 2, y + 16, 20, 3);
        fill(STEEL_DARK, x + 6, y - 6, 4, 6);
        block(x - 2, y, 20, 19);
    }

    private void paintYaMaiSign(int cx, int cy) {
        floorShadow(cx - 34, cy + 22, 72, 6);
        fill(OUTLINE, cx - 36, cy + 12, 72, 12);
        fill(new Color(240, 242, 246), cx - 35, cy + 13, 70, 10);
        fill(new Color(196, 200, 208), cx - 35, cy + 19, 70, 4);

        AffineTransform saved = g.getTransform();
        g.translate(cx + 4, cy);
        g.rotate(Math.toRadians(-38));
        g.setColor(OUTLINE);
        g.fillRect(-36, -9, 72, 18);
        g.setColor(new Color(246, 247, 250));
        g.fillRect(-35, -8, 70, 16);
        g.setColor(new Color(206, 210, 218));
        g.fillRect(-35, 4, 70, 4);
        g.setTransform(saved);

        Path2D heart = new Path2D.Double();
        double hx = cx - 4;
        double hy = cy - 16;
        double size = 18;
        heart.moveTo(hx, hy + size * 0.3);
        heart.curveTo(hx - size * 0.5, hy - size * 0.4, hx - size * 1.1, hy + size * 0.3, hx, hy + size * 1.15);
        heart.curveTo(hx + size * 1.1, hy + size * 0.3, hx + size * 0.5, hy - size * 0.4, hx, hy + size * 0.3);
        heart.closePath();
        g.setColor(OUTLINE);
        g.fill(AffineTransform.getTranslateInstance(1, 1).createTransformedShape(heart));
        g.setColor(MAI_BLUE);
        g.fill(heart);
        g.setColor(new Color(60, 110, 210));
        g.fillRect((int) hx - 8, (int) hy + 2, 3, 2);
        block(cx - 36, cy + 4, 72, 22);
    }

    private void paintFloorLabels(Graphics2D out) {
        font.draw(out, "НАВСЕГДА", Color.WHITE, 400 * SCALE, (GATE_TOP + 4) * SCALE + 4, 2);
        font.draw(out, "В ТВОЁМ СЕРДЦЕ", Color.WHITE, 400 * SCALE, (GATE_TOP + 4) * SCALE + 30, 1);

        AffineTransform saved = out.getTransform();
        out.translate((650 + 4) * SCALE, 300 * SCALE);
        out.rotate(Math.toRadians(-38));
        Color signInk = new Color(60, 70, 88);
        font.draw(out, "Я", signInk, -44, -12, 2);
        font.draw(out, "МАИ", signInk, 30, -12, 2);
        out.setTransform(saved);

        int[] exitXs = {INNER_LEFT + 97, 400, 542 + 97};
        for (int exitX : exitXs) {
            font.draw(out, "ВЫХОД", Color.WHITE, exitX * SCALE, (FACADE_TOP + 4) * SCALE + 1, 1);
        }
    }

    private BufferedImage elevation(int width, int height, Runnable painter, Consumer<Graphics2D> labels) {
        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D saved = g;
        g = canvas.createGraphics();
        blocking = false;
        painter.run();
        g.dispose();
        g = saved;
        blocking = true;
        BufferedImage scaled = upscale(canvas);
        if (labels != null) {
            Graphics2D out = scaled.createGraphics();
            labels.accept(out);
            out.dispose();
        }
        return scaled;
    }

    private static BufferedImage crop(BufferedImage scaled, int x, int y, int width, int height) {
        return scaled.getSubimage(x * SCALE, y * SCALE, width * SCALE, height * SCALE);
    }

    private static BufferedImage rotateCounterClockwise(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        BufferedImage rotated = new BufferedImage(height, width, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                rotated.setRGB(y, width - 1 - x, source.getRGB(x, y));
            }
        }
        return rotated;
    }

    private static BufferedImage rotateClockwise(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        BufferedImage rotated = new BufferedImage(height, width, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                rotated.setRGB(height - 1 - y, x, source.getRGB(x, y));
            }
        }
        return rotated;
    }

    private static Polygon scaledPolygon(int[] xs, int[] ys) {
        Polygon polygon = new Polygon();
        for (int i = 0; i < xs.length; i++) {
            polygon.addPoint(xs[i] * SCALE, ys[i] * SCALE);
        }
        return polygon;
    }

    private static void drawClipped(Graphics2D out, BufferedImage image, int x, int y, Shape clip) {
        Shape saved = out.getClip();
        if (clip != null) {
            out.setClip(clip);
        }
        out.drawImage(image, x * SCALE, y * SCALE, null);
        out.setClip(saved);
    }

    private static final class PixelFont {
        private final BufferedImage atlas;
        private final Map<Integer, int[]> glyphs = new HashMap<>();
        private int lineHeight;

        private PixelFont(BufferedImage atlas) {
            this.atlas = atlas;
        }

        static PixelFont load(String descriptor, String atlasPath) throws IOException {
            PixelFont font = new PixelFont(ImageIO.read(new File(atlasPath)));
            for (String line : Files.readAllLines(new File(descriptor).toPath(), StandardCharsets.UTF_8)) {
                if (line.startsWith("common ")) {
                    font.lineHeight = field(line, "lineHeight");
                } else if (line.startsWith("char ")) {
                    font.glyphs.put(field(line, "id"), new int[]{
                        field(line, "x"), field(line, "y"), field(line, "width"), field(line, "height"),
                        field(line, "xoffset"), field(line, "yoffset"), field(line, "xadvance")
                    });
                }
            }
            return font;
        }

        private static int field(String line, String name) {
            Matcher matcher = Pattern.compile("\\b" + name + "=(-?\\d+)").matcher(line);
            return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
        }

        int width(String value) {
            int width = 0;
            for (int i = 0; i < value.length(); i++) {
                int[] glyph = glyphs.get((int) value.charAt(i));
                width += glyph == null ? 0 : glyph[6];
            }
            return Math.max(0, width - 1);
        }

        void draw(Graphics2D target, String value, Color color, int centerX, int top, int scale) {
            BufferedImage line = new BufferedImage(Math.max(1, width(value)), lineHeight, BufferedImage.TYPE_INT_ARGB);
            int penX = 0;
            for (int i = 0; i < value.length(); i++) {
                int[] glyph = glyphs.get((int) value.charAt(i));
                if (glyph == null) {
                    continue;
                }
                for (int gy = 0; gy < glyph[3]; gy++) {
                    for (int gx = 0; gx < glyph[2]; gx++) {
                        int alpha = atlas.getRGB(glyph[0] + gx, glyph[1] + gy) >>> 24;
                        int px = penX + glyph[4] + gx;
                        int py = glyph[5] + gy;
                        if (alpha > 127 && px < line.getWidth() && py < lineHeight) {
                            line.setRGB(px, py, color.getRGB() | 0xFF000000);
                        }
                    }
                }
                penX += glyph[6];
            }
            target.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int scaledWidth = line.getWidth() * scale;
            target.drawImage(line, centerX - scaledWidth / 2, top, scaledWidth, lineHeight * scale, null);
        }
    }

    private void fill(Color color, int x, int y, int width, int height) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
    }

    private void floorShadow(int x, int y, int width, int height) {
        fill(SHADOW, x, y, width, height);
    }

    private void block(int x, int y, int width, int height) {
        if (blocking) {
            blocked.fillRect(x, y, width, height);
        }
    }

    private static BufferedImage upscale(BufferedImage source) {
        int width = source.getWidth() * SCALE;
        int height = source.getHeight() * SCALE;
        BufferedImage scaled = new BufferedImage(width, height, source.getType());
        Graphics2D target = scaled.createGraphics();
        target.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        target.drawImage(source, 0, 0, width, height, null);
        target.dispose();
        return scaled;
    }

    private BufferedImage buildMask() {
        int ratio = MASK_CELL / SCALE;
        int columns = WIDTH / ratio;
        int rows = HEIGHT / ratio;
        BufferedImage mask = new BufferedImage(columns, rows, BufferedImage.TYPE_INT_RGB);
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                boolean walkable = true;
                for (int dy = 0; dy < ratio && walkable; dy++) {
                    for (int dx = 0; dx < ratio; dx++) {
                        if ((blockedArt.getRGB(column * ratio + dx, row * ratio + dy) & 0xFF) < 128) {
                            walkable = false;
                            break;
                        }
                    }
                }
                mask.setRGB(column, row, walkable ? 0xFFFFFF : 0x000000);
            }
        }
        return mask;
    }

    private static Color darker(Color color, int amount) {
        return new Color(clamp(color.getRed() - amount), clamp(color.getGreen() - amount), clamp(color.getBlue() - amount), color.getAlpha());
    }

    private static Color lighter(Color color, int amount) {
        return darker(color, -amount);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
