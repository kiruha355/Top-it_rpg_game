package topit.arcade.blocks;

enum Tetromino {
    I("....", "####", "....", "...."),
    O("##", "##"),
    T(".#.", "###", "..."),
    J("#..", "###", "..."),
    L("..#", "###", "..."),
    S(".##", "##.", "..."),
    Z("##.", ".##", "...");

    static final int ROTATION_COUNT = 4;
    private static final char BLOCK_SYMBOL = '#';

    final int size;
    private final boolean[][][] turns;

    Tetromino(String... rows) {
        size = rows.length;
        turns = new boolean[ROTATION_COUNT][size][size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                turns[0][y][x] = rows[y].charAt(x) == BLOCK_SYMBOL;
            }
        }
        for (int turn = 1; turn < ROTATION_COUNT; turn++) {
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    turns[turn][x][size - 1 - y] = turns[turn - 1][y][x];
                }
            }
        }
    }

    boolean contains(int turn, int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size && turns[turn][y][x];
    }
}
