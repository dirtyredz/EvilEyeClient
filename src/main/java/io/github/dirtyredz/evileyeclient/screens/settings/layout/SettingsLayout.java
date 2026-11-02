package io.github.dirtyredz.evileyeclient.screens.settings.layout;

public record SettingsLayout(Rect rail, Rect tabs, Rect list, Rect description, int footer, boolean compact) {
    public record Rect(int x, int y, int width, int height) {
        public boolean contains(double px, double py) { return px >= x && py >= y && px < x + width && py < y + height; }
        public boolean intersects(Rect b) { return x < b.x + b.width && x + width > b.x && y < b.y + b.height && y + height > b.y; }
    }
    public static SettingsLayout of(int width, int height) {
        int footer = height - 40;
        boolean compact = width < 560;
        int content = Math.max(160, width - 76);
        int listWidth = compact ? content : content - 200;
        int descriptionHeight = compact ? (height < 300 ? 0 : 64) : height - 100;
        int listHeight = Math.max(48, height - 132 - (compact && descriptionHeight > 0 ? descriptionHeight + 8 : 0));
        return new SettingsLayout(new Rect(16, 52, 36, height - 100),
                new Rect(60, 52, listWidth, 24), new Rect(60, 84, listWidth, listHeight),
                compact ? new Rect(60, 84 + listHeight + 8, listWidth, descriptionHeight)
                        : new Rect(width - 208, 52, 192, height - 100), footer, compact);
    }
}

