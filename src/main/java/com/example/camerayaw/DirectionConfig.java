package com.example.camerayaw;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/** Saves/loads the selected direction in config/camerayaw.cfg so it survives restarts. */
public final class DirectionConfig {

    private static final String CATEGORY = "general";
    private static final String KEY = "direction";
    private static final String COMMENT = "Selected 45 strafe direction: Left or Right.";

    private static Configuration config;

    private DirectionConfig() {}

    /** Returns the saved direction, or LEFT if there is none (or the file is unreadable). */
    public static Direction load(File file) {
        try {
            config = new Configuration(file);
            config.load();
            String saved = config.getString(KEY, CATEGORY, Direction.LEFT.getLabel(), COMMENT);
            if (config.hasChanged()) {
                config.save(); // creates the file with the default on first launch
            }
            for (Direction d : Direction.values()) {
                if (d.getLabel().equalsIgnoreCase(saved.trim())) {
                    return d;
                }
            }
        } catch (Throwable ignored) {
            // fall through to the default
        }
        return Direction.LEFT;
    }

    public static void save(Direction direction) {
        if (config == null) return;
        try {
            config.get(CATEGORY, KEY, Direction.LEFT.getLabel(), COMMENT).set(direction.getLabel());
            config.save();
        } catch (Throwable ignored) {
            // never let a disk problem affect gameplay
        }
    }
}
