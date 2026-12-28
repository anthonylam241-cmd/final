package donuthost;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** One animation per game. These only draw: winners are still picked by DonutHost. */
final class Scenes {
    /** Draws duellist 0 (left) or 1 (right) with feet near y + 16 * size. */
    interface Actor { void draw(int side, int x, int y, float size, float turn); }

    /** A 150 x 90 duel cell. first = the left player wins. */
    static void duel(DrawContext g, TextRenderer font, int game, float part, boolean done, boolean first, int seed, Actor who) {
        double t = System.currentTimeMillis() / 1000.0;
        int win = first ? 0 : 1, dir = first ? -1 : 1;
        float late = Math.max(0, (part - 0.7f) * 3.3f); // the decisive final moment
        int[] x = {30, 120};
        float[] turn = {0, 0};
        int[] up = {0, 0};
        if (game == 3) { x[0] += dir * (int) (late * 14); x[1] += dir * (int) (late * 14); }
        if (game == 4 && !done) { int hit = (int) (Math.abs(Math.sin(t * 9 + seed)) * 28); x[0] += hit; x[1] -= 28 - hit; }
        if (game == 6 && !done) for (int s = 0; s < 2; s++) { up[s] = (int) (Math.abs(Math.sin(t * 8 + s * 1.6)) * 9); turn[s] = (float) Math.sin(t * 6 + s * 3) * 0.35f; }
        if (game == 9) { int run = (int) (Math.min(1, part * 1.2f) * 34); x[0] += run; x[1] -= run; }
        if (done) { turn[1 - win] = win == 0 ? 1.57f : -1.57f; up[win] = (int) (Math.abs(Math.sin(t * 7)) * 10); }

        for (int s = 0; s < 2; s++) {
            if (game == 6) g.fill(x[s] - 18, 66, x[s] + 18, 70, (int) (t * 4 + s) % 2 == 0 ? 0xFFFF4FC3 : 0xFF33D6E0);
            if (game == 9) g.fill(x[s] - 12, 56, x[s] + 12, 66, 0xFF8B5A2B); // mount
            who.draw(s, x[s], 42 - up[s], 1.5f, turn[s]);
        }
        switch (game) {
            case 2 -> { // Rock paper scissors: shake, then reveal
                Item[] hand = {Items.STONE, Items.PAPER, Items.SHEARS};
                int best = seed % 3, worst = (best + 2) % 3;
                for (int s = 0; s < 2; s++) {
                    Item shown = done ? hand[s == win ? best : worst] : Items.STONE;
                    item(g, shown, s == 0 ? 52 : 82, 30 + (done ? 0 : (int) (Math.sin(part * 25) * 8)), 1);
                }
                if (!done) g.drawCenteredTextWithShadow(font, String.valueOf(3 - Math.min(2, (int) (part * 3))), 75, 8, 0xFFFFD23F);
            }
            case 3 -> { // Tug of war: rope and flag slide to the winner
                int mid = 75 + dir * (int) (late * 20) + (done ? 0 : (int) (Math.sin(t * 7 + seed) * 8 * (1 - late)));
                g.fill(x[0] + 6, 45, x[1] - 6, 47, 0xFFD2B07A);
                g.fill(mid - 2, 40, mid + 2, 56, 0xFFFF4040);
                g.fill(74, 62, 76, 70, 0xFFFFFFFF);
            }
            case 4 -> { // Boxing: health bars drain
                for (int s = 0; s < 2; s++) {
                    int hp = done && s != win ? 0 : (int) (50 - part * (s == win ? 28 : 34) - Math.abs(Math.sin(part * 9 + s * 2)) * 6);
                    g.fill(s == 0 ? 8 : 92, 6, s == 0 ? 58 : 142, 11, 0xFF401010);
                    g.fill(s == 0 ? 8 : 92, 6, (s == 0 ? 8 : 92) + Math.max(0, hp), 11, 0xFF40E060);
                }
                if (!done && (int) (t * 6) % 2 == 0) g.drawCenteredTextWithShadow(font, "POW!", 75, 28, 0xFFFFD23F);
            }
            case 5 -> { // Archery: only the winner's arrow finds the bullseye
                for (int r = 12, c = 0; r > 0; r -= 4, c++) g.fill(75 - r, 30 - r, 75 + r, 30 + r, c % 2 == 0 ? 0xFFE04040 : 0xFFFFFFFF);
                float f = Math.min(1, part * 1.3f);
                for (int s = 0; s < 2; s++) {
                    int to = s == win ? 30 : 8;
                    item(g, Items.ARROW, (int) (x[s] + (67 - x[s]) * f), (int) (40 + (to - 48) * f - Math.sin(f * Math.PI) * 14) + (f < 1 ? 0 : 8), 1);
                }
            }
            case 6 -> { // Dance off: flashing floor and rising notes
                for (int i = 0; i < 4; i++) {
                    int ny = 40 - (int) ((t * 22 + i * 13) % 36);
                    g.drawCenteredTextWithShadow(font, "\u266B", 55 + i * 13, ny, i % 2 == 0 ? 0xFFFF4FC3 : 0xFF33D6E0);
                }
            }
            case 7 -> { // Cooking: the pot bubbles, then the dishes are served
                if (!done) {
                    item(g, Items.CAULDRON, 59, 36, 2);
                    for (int i = 0; i < 5; i++) g.fill(64 + i * 5, 34 - (int) ((t * 20 + i * 7) % 20), 66 + i * 5, 36 - (int) ((t * 20 + i * 7) % 20), 0xAAFFFFFF);
                } else for (int s = 0; s < 2; s++) item(g, s == win ? Items.CAKE : Items.ROTTEN_FLESH, s == 0 ? 50 : 76, 26, 1.5f);
            }
            case 8 -> { // Snowball fight: throws both ways, last one lands
                if (!done) for (int s = 0; s < 2; s++) {
                    float f = (float) ((t * 1.4 + s * 0.5) % 1);
                    item(g, Items.SNOWBALL, (int) (x[s] - 8 + (x[1 - s] - x[s]) * f), (int) (32 - Math.sin(f * Math.PI) * 24), 1);
                } else item(g, Items.SNOW_BLOCK, x[1 - win] - 12, 44, 1.5f);
            }
            case 9 -> { // Jousting: charge and clash
                for (int s = 0; s < 2; s++) g.fill(s == 0 ? x[0] : x[1] - 34, 40, s == 0 ? x[0] + 34 : x[1], 43, 0xFFCCCCCC);
                if (part > 0.8f && !done) g.drawCenteredTextWithShadow(font, "CLASH!", 75, 18, 0xFFFF8040);
            }
            default -> { }
        }
    }

    /** Lower half of a 70 x 90 luck cell. */
    static void luck(DrawContext g, int game, float part, boolean done, boolean safe, int seed) {
        double t = System.currentTimeMillis() / 1000.0;
        int shake = done ? 0 : (int) (Math.sin(t * (10 + part * 30) + seed) * 3 * part);
        switch (game) {
            case 15 -> { // Mystery chest
                item(g, done ? (safe ? Items.DIAMOND : Items.BONE) : Items.CHEST, 23 + shake, 52, 1.5f);
            }
            case 16 -> { // Scratch card: foil is scratched away
                g.fill(14, 54, 56, 74, 0xFFFFF0C0);
                item(g, safe ? Items.EMERALD : Items.BONE, 27, 56, 1);
                if (!done) g.fill(14 + (int) (part * 24), 54, 56, 74, 0xFFA8A8B0);
            }
            case 17 -> { // Golden egg: wobbles, cracks, hatches
                if (!done) {
                    item(g, Items.EGG, 23 + shake, 52, 1.5f);
                    if (part > 0.6f) { g.fill(32, 58, 34, 62, 0xFF402000); g.fill(34, 61, 38, 63, 0xFF402000); }
                } else item(g, safe ? Items.GOLD_BLOCK : Items.ROTTEN_FLESH, 23, 52, 1.5f);
            }
            case 18 -> { // Fortune cookie: splits to show the slip
                int gap = done ? 12 : 0;
                item(g, Items.COOKIE, 23 - gap + shake, 52, 1.5f);
                if (done) { item(g, Items.COOKIE, 35, 52, 1.5f); g.fill(22, 62, 48, 68, safe ? 0xFF60E080 : 0xFFE06060); }
            }
            case 19 -> { // Treasure dig: the hole gets deeper
                int deep = done ? 14 : (int) (part * 14);
                g.fill(12, 58, 58, 76, 0xFF8B5A2B);
                g.fill(24, 58, 46, 58 + deep, 0xFF2A1808);
                if (done) item(g, safe ? Items.GOLD_INGOT : Items.BONE, 27, 58, 1);
                else item(g, Items.IRON_SHOVEL, 40, 44 + (int) (Math.abs(Math.sin(t * 8 + seed)) * 10), 1);
            }
            default -> { }
        }
    }

    /** One contest row, 22 pixels high. progress is 0..1 of the leader's score. */
    static void lane(DrawContext g, int game, int x, int y, int w, double progress, int row) {
        double t = System.currentTimeMillis() / 1000.0 + row;
        int reach = (int) (w * progress), bob = (int) (Math.sin(t * 8) * 2);
        int[] ground = {0xFF1F5C9A, 0xFF4A4A52, 0xFF3F7A36, 0xFF6AA8E0, 0xFF7A5230};
        g.fill(x, y, x + w, y + 20, ground[game - 10]);
        g.fill(x, y + 18, x + reach, y + 20, 0xFFFFD23F);
        int head = x + Math.max(0, reach - 16);
        switch (game) {
            case 10 -> { // Fishing: a line and a jumping catch
                g.fill(head + 8, y, head + 9, y + 8 + bob, 0xFFFFFFFF);
                item(g, row % 2 == 0 ? Items.COD : Items.SALMON, head, y + 3 + bob, 1);
            }
            case 11 -> { // Mining: tunnel full of diamonds
                g.fill(x, y + 3, x + reach, y + 17, 0xFF222228);
                for (int i = 4; i < reach - 24; i += 26) item(g, Items.DIAMOND, x + i, y + 2, 1);
                item(g, Items.DIAMOND_PICKAXE, head, y + 2 + bob, 1);
            }
            case 12 -> { // Egg hunt: eggs collected along the path
                for (int i = 4; i < w - 16; i += 22) if (i > reach) item(g, Items.EGG, x + i, y + 2, 1);
                item(g, Items.BUNDLE, head, y + 1 + bob, 1);
            }
            case 13 -> { // Apple catch: apples fall into a moving bucket
                item(g, Items.APPLE, head, y - 2 + (int) ((t * 30) % 12), 1);
                item(g, Items.BUCKET, head, y + 6, 1);
            }
            default -> { // Cookie clicker: pile grows, big cookie pulses
                for (int i = 4; i < reach - 24; i += 9) item(g, Items.COOKIE, x + i, y + 6, 0.7f);
                item(g, Items.COOKIE, head - 2, y - 1, 1.1f + (float) Math.abs(Math.sin(t * 12)) * 0.2f);
            }
        }
    }

    private static void item(DrawContext g, Item item, int x, int y, float size) {
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(x, y);
        g.getMatrices().scale(size, size);
        g.drawItem(new ItemStack(item), 0, 0);
        g.getMatrices().popMatrix();
    }
}
