package donuthost;

import net.minecraft.client.gui.DrawContext;

/** A muted scene for each game, in GAMES order. */
final class Backdrops {
    private static final int TREES = 1, BRICKS = 2, PLANKS = 3, DOTS = 4, TILES = 5;
    // {sky or wall, floor, prop}
    private static final int[][] LOOK = {
        {0x34432C, 0x1F2A1B, TREES}, {0x1D2533, 0x2F5C2A, DOTS}, {0x4A3726, 0x2E2117, PLANKS}, {0x6E8796, 0x3F6230, TREES},
        {0x23232A, 0x3A2A24, DOTS}, {0x78909C, 0x4A6A34, TREES}, {0x17121F, 0x241B2E, DOTS}, {0x8E8C82, 0x55504A, TILES},
        {0x8593A0, 0xC9D2D8, DOTS}, {0x5C5A56, 0x5A4A32, BRICKS}, {0x55707F, 0x1F3F55, DOTS}, {0x2A2826, 0x161514, BRICKS},
        {0x8097A2, 0x4C6B35, TREES}, {0x76909B, 0x40602E, TREES}, {0x5A4028, 0x3A2818, PLANKS}, {0x35342F, 0x201F1C, BRICKS},
        {0x1F3A2C, 0x172C21, DOTS}, {0x5E2F25, 0x6B5A2E, PLANKS}, {0x401C1C, 0x2A1212, TILES}, {0x6F8A99, 0xB09A6A, DOTS},
        {0x2C2018, 0x1A130E, PLANKS}, {0x3B2A1E, 0x221810, PLANKS}, {0x45444A, 0x28272C, BRICKS}, {0x7E8E92, 0xA89466, TREES},
        {0x0B1020, 0x0A150C, TREES}, {0x24151C, 0x1A1014, DOTS}};

    static void draw(DrawContext g, int game, int w, int h) {
        int[] look = LOOK[game];
        int floor = h * 2 / 3, top = 0xFF000000 | look[0];
        g.fill(0, 0, w, floor, top);
        g.fill(0, floor, w, h, 0xFF000000 | look[1]);
        switch (look[2]) {
            case TREES -> {
                for (int x = 10; x < w; x += 46) {
                    g.fill(x + 8, floor - 18, x + 14, floor, 0xFF3A2A1A);
                    g.fill(x - 4, floor - 40, x + 26, floor - 16, game == 24 ? 0xFF0E2414 : 0xFF2F4A26);
                }
            }
            case BRICKS -> {
                for (int y = 0; y < floor; y += 14)
                    for (int x = (y / 14 % 2) * -14; x < w; x += 28) g.fill(x, y, x + 26, y + 1, 0x40000000);
                for (int x = 0; x < w; x += 28) g.fill(x, 0, x + 1, floor, 0x18000000);
            }
            case PLANKS -> { for (int x = 0; x < w; x += 22) g.fill(x, 0, x + 2, h, 0x30000000); }
            case TILES -> {
                for (int x = 0; x < w; x += 20) g.fill(x, 0, x + 1, h, 0x28FFFFFF);
                for (int y = 0; y < h; y += 20) g.fill(0, y, w, y + 1, 0x28FFFFFF);
            }
            default -> {
                for (int i = 0; i < 90; i++) {
                    int x = (i * 97) % w, y = (i * 53) % floor;
                    g.fill(x, y, x + 2, y + 2, 0x55FFFFFF);
                }
            }
        }
    }
}
