package donuthost;

import net.minecraft.client.gui.DrawContext;

/** Replays real games that end in checkmate, with pixel-art pieces. */
final class Chess {
    private static final String[] WHITE_WINS = {
        "e2e4 e7e5 g1f3 d7d6 d2d4 c8g4 d4e5 g4f3 d1f3 d6e5 f1c4 g8f6 f3b3 d8e7 b1c3 c7c6 c1g5 b7b5 c3b5 c6b5 c4b5 b8d7 e1c1 a8d8 d1d7 d8d7 h1d1 e7e6 b5d7 f6d7 b3b8 d7b8 d1d8",
        "e2e4 e7e5 g1f3 d7d6 f1c4 c8g4 b1c3 g7g6 f3e5 g4d1 c4f7 e8e7 c3d5"};
    private static final String[] BLACK_WINS = {
        "e2e4 e7e5 g1f3 b8c6 f1c4 c6d4 f3e5 d8g5 e5f7 g5g2 h1f1 g2e4 c4e2 d4f3"};
    // P N B R Q K, 7 wide
    private static final String[][] ART = {
        {"       ", "       ", "  ###  ", "  ###  ", "   #   ", "  ###  ", " ##### "},
        {"  ##   ", " ####  ", "## ### ", "#####  ", "  ###  ", " ####  ", "###### "},
        {"   #   ", "  # #  ", "  ## # ", "  ###  ", "   #   ", "  ###  ", " ##### "},
        {" # # # ", " ##### ", "  ###  ", "  ###  ", "  ###  ", " ##### ", "#######"},
        {"#  #  #", "## # ##", " ##### ", "  ###  ", "  ###  ", " ##### ", "#######"},
        {"   #   ", "  ###  ", "## # ##", "#######", " ##### ", " ##### ", "#######"}};

    static boolean whiteWins(int seed) { return Math.floorMod(seed, 3) != 0; }

    static void draw(DrawContext g, int x, int y, float part, int seed) {
        String[] list = whiteWins(seed) ? WHITE_WINS : BLACK_WINS;
        String[] moves = list[Math.floorMod(seed, list.length)].split(" ");
        char[] board = ("rnbqkbnr" + "p".repeat(8) + " ".repeat(32) + "P".repeat(8) + "RNBQKBNR").toCharArray();
        int played = Math.min(moves.length, (int) (part * (moves.length + 1)));
        int from = -1, to = -1;
        for (int i = 0; i < played; i++) {
            String m = moves[i];
            from = square(m, 0);
            to = square(m, 2);
            board[to] = board[from];
            board[from] = ' ';
            if (Character.toLowerCase(board[to]) == 'k' && Math.abs(to - from) == 2) { // castling moves the rook too
                int rook = to < from ? to - 2 : to + 1, dest = (from + to) / 2;
                board[dest] = board[rook];
                board[rook] = ' ';
            }
        }
        for (int s = 0; s < 64; s++) {
            int px = x + s % 8 * 16, py = y + s / 8 * 16;
            g.fill(px, py, px + 16, py + 16, s == from || s == to ? 0xFFBBCB44 : (s % 8 + s / 8) % 2 == 0 ? 0xFFF0D9B5 : 0xFFB58863);
            if (board[s] != ' ') piece(g, "pnbrqk".indexOf(Character.toLowerCase(board[s])), px + 1, py + 1, 2, Character.isUpperCase(board[s]));
        }
    }

    private static int square(String m, int at) { return (8 - (m.charAt(at + 1) - '0')) * 8 + m.charAt(at) - 'a'; }

    static void piece(DrawContext g, int kind, int x, int y, int size, boolean white) {
        int body = white ? 0xFFFFFFFF : 0xFF181818, edge = white ? 0xFF303030 : 0xFFB0B0B0;
        for (int pass = 0; pass < 2; pass++)
            for (int r = 0; r < 7; r++)
                for (int c = 0; c < 7; c++) {
                    if (ART[kind][r].charAt(c) != '#') continue;
                    int px = x + c * size, py = y + r * size, o = pass == 0 ? 1 : 0;
                    g.fill(px - o, py - o, px + size + o, py + size + o, pass == 0 ? edge : body);
                }
    }
}
