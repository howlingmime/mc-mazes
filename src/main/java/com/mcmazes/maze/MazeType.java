package com.mcmazes.maze;

public enum MazeType {
    MINOTAUR("minotaur", "Maze of Minos", true),
    CHURCH("church", "Church Labyrinth", false),
    EGYPTIAN("egyptian", "Egyptian Pyramid Maze", true),
    HEDGE("hedge", "Hedge Maze", false),
    CAVERN("cavern", "Cavern Maze", true),
    CELTIC("celtic", "Celtic Knot Labyrinth", false);

    public final String id;
    public final String displayName;
    public final boolean hasTeleporters;

    MazeType(String id, String displayName, boolean hasTeleporters) {
        this.id = id;
        this.displayName = displayName;
        this.hasTeleporters = hasTeleporters;
    }

    public static MazeType fromId(String id) {
        for (MazeType t : values()) {
            if (t.id.equalsIgnoreCase(id)) return t;
        }
        return MINOTAUR;
    }
}
