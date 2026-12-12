package com.example.camerayaw;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

/**
 * The two selectable 45-strafe configurations. Each one is just data:
 * which yaw to look at and which strafe key to hold. Everything else is shared.
 */
public enum Direction {
    /** Original behaviour: look at -45 degrees and hold Strafe Right (D). */
    LEFT("Left", -45.0F) {
        @Override
        public KeyBinding getStrafeKey(GameSettings settings) {
            return settings.keyBindRight;
        }
    },
    /** Mirror of LEFT: look at 45 degrees and hold Strafe Left (A). */
    RIGHT("Right", 45.0F) {
        @Override
        public KeyBinding getStrafeKey(GameSettings settings) {
            return settings.keyBindLeft;
        }
    };

    private final String label;
    private final float yaw;

    Direction(String label, float yaw) {
        this.label = label;
        this.yaw = yaw;
    }

    public String getLabel() {
        return label;
    }

    public float getYaw() {
        return yaw;
    }

    /** The key that gets held while this direction is active (follows the player's key rebinds). */
    public abstract KeyBinding getStrafeKey(GameSettings settings);

    public Direction toggle() {
        return this == LEFT ? RIGHT : LEFT;
    }
}
