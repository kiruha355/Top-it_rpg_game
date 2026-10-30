package topit;

import com.badlogic.gdx.graphics.Color;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class PixelFont {
    private static final int WIDTH = 5;
    private static final int HEIGHT = 7;
    private static final Map<Character, String[]> GLYPHS = new HashMap<>();
    static {
        GLYPHS.put('И', new String[]{"10001", "10001", "10011", "10101", "11001", "10001", "10001"});
        GLYPHS.put('Г', new String[]{"11111", "10000", "10000", "10000", "10000", "10000", "10000"});
        GLYPHS.put('Р', new String[]{"11110", "10001", "10001", "11110", "10000", "10000", "10000"});
        GLYPHS.put('А', new String[]{"01110", "10001", "10001", "11111", "10001", "10001", "10001"});
        GLYPHS.put('Т', new String[]{"11111", "00100", "00100", "00100", "00100", "00100", "00100"});
        GLYPHS.put('Ь', new String[]{"10000", "10000", "10000", "11110", "10001", "10001", "11110"});
        GLYPHS.put('О', new String[]{"01110", "10001", "10001", "10001", "10001", "10001", "01110"});
        GLYPHS.put('П', new String[]{"11111", "10001", "10001", "10001", "10001", "10001", "10001"});
        GLYPHS.put('Й', new String[]{"01010", "00100", "10001", "10011", "10101", "11001", "10001"});
        GLYPHS.put(' ', new String[]{"00000", "00000", "00000", "00000", "00000", "00000", "00000"});
        GLYPHS.put('В', new String[]{"11110", "10001", "10001", "11110", "10001", "10001", "11110"});
        GLYPHS.put('Е', new String[]{"11111", "10000", "10000", "11110", "10000", "10000", "11111"});
        GLYPHS.put('Д', new String[]{"01110", "01010", "01010", "01010", "01010", "11111", "10001"});
        GLYPHS.put('Л', new String[]{"00111", "01001", "01001", "01001", "01001", "01001", "10001"});
        GLYPHS.put('!', new String[]{"00100", "00100", "00100", "00100", "00100", "00000", "00100"});
    }
    private final String[][] letters;

    public PixelFont(String text) {
        String uppercase = text.toUpperCase(Locale.ROOT);
        letters = new String[uppercase.length()][];
        for (int i = 0; i < uppercase.length(); i++) {
            letters[i] = GLYPHS.get(uppercase.charAt(i));
            if (letters[i] == null) throw new IllegalArgumentException("Unsupported glyph: " + uppercase.charAt(i));
        }
    }
    public int width(int scale) { return (letters.length * (WIDTH + 1) - 1) * scale; }
    public int height(int scale) { return HEIGHT * scale; }
    public void draw(Painter painter, float x, float y, int scale, Color color) {
        for (String[] letter : letters) {
            for (int row = 0; row < HEIGHT; row++) {
                for (int col = 0; col < WIDTH; col++) {
                    if (letter[row].charAt(col) == '1') {
                        painter.fillRect(x + col * scale, y + (HEIGHT - 1 - row) * scale, scale, scale, color);
                    }
                }
            }
            x += (WIDTH + 1) * scale;
        }
    }
}
