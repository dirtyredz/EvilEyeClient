package io.github.dirtyredz.evileyeclient.inventory.sidebar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The inventory sidebar buttons (the FTB Library and FTB Essentials sidebar the pack used). Each one sends a
 * command the server already has; a button is shown only while the server's command tree offers its root
 * command to this player, so operator buttons appear only for operators and the trash can only where Evil
 * Eye Essentials provides {@code /trashcan}. Pure: the command depends only on the {@link World} snapshot.
 */
public enum SidebarButton {
    /** Creative and survival (from any other mode, creative). */
    GAMEMODE("gamemode", "minecraft:diamond_sword", null, "gamemode"),
    DAY("day", "minecraft:sunflower", null, "time"),
    NIGHT("night", "minecraft:red_bed", null, "time"),
    /** Clear while raining, rain otherwise. */
    RAIN("rain", "minecraft:water_bucket", null, "weather"),
    /** Evil Eye Essentials' trash can. */
    TRASH_CAN("trash_can", null, "evileye_client:textures/gui/sidebar/trash_can.png", "trashcan");

    private final String id;
    private final String icon;
    private final String texture;
    private final String rootCommand;

    SidebarButton(String id, String icon, String texture, String rootCommand) {
        this.id = id;
        this.icon = icon;
        this.texture = texture;
        this.rootCommand = rootCommand;
    }

    /** What the commands depend on: the player's mode and the weather they see. */
    public record World(boolean creative, boolean raining) {
    }

    /** Config id ({@code trash_can}). */
    public String id() {
        return id;
    }

    /** Item id drawn as the icon, or {@code null} when the button draws its own {@link #texture()}. */
    public String icon() {
        return icon;
    }

    /** 16x16 texture file drawn as the icon instead of an item, or {@code null}. */
    public String texture() {
        return texture;
    }

    /** The literal that must be in the player's command tree for the button to show. */
    public String rootCommand() {
        return rootCommand;
    }

    public String translationKey() {
        return "evileye_client.sidebar." + id;
    }

    /** The command to send (no slash). */
    public String command(World world) {
        return switch (this) {
            case GAMEMODE -> world.creative() ? "gamemode survival" : "gamemode creative";
            case DAY -> "time set day";
            case NIGHT -> "time set night";
            case RAIN -> world.raining() ? "weather clear" : "weather rain";
            case TRASH_CAN -> "trashcan";
        };
    }

    /** Buttons for config ids in order; unknown ids and repeats are skipped. */
    public static List<SidebarButton> parse(List<String> ids) {
        List<SidebarButton> out = new ArrayList<>();
        for (String raw : ids) {
            String wanted = raw.strip().toLowerCase(Locale.ROOT);
            for (SidebarButton button : values()) {
                if (button.id.equals(wanted) && !out.contains(button)) {
                    out.add(button);
                }
            }
        }
        return out;
    }

    /** Config ids for {@code buttons}. */
    public static List<String> ids(List<SidebarButton> buttons) {
        return buttons.stream().map(SidebarButton::id).toList();
    }
}
