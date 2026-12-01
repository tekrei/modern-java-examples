package lanwhiteboard;

public sealed interface BoardMessage permits BoardMessage.Stroke, BoardMessage.Clear {
    record Stroke(int x1, int y1, int x2, int y2, int rgb) implements BoardMessage {
        private static final int MAX_COORDINATE = 8192;

        public Stroke {
            if (x1 < 0 || y1 < 0 || x2 < 0 || y2 < 0
                    || x1 > MAX_COORDINATE || y1 > MAX_COORDINATE
                    || x2 > MAX_COORDINATE || y2 > MAX_COORDINATE
                    || rgb < 0 || rgb > 0xFFFFFF) {
                throw new IllegalArgumentException("Invalid drawing coordinates or color");
            }
        }
    }

    record Clear() implements BoardMessage {
    }
}
