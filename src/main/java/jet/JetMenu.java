package jet;

import com.mojang.blaze3d.Blaze3D;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class JetMenu extends Screen {
    private static final String[] TABS = {"Scoreboard", "Skins", "Capes", "Custom Sky", "Text", "Keyboard",
            "Steal Skin", "Subscribers", "Music", "Inventory", "360 Look", "HUD"};
    private static int tab = 0;
    private final Screen parent;
    private int left, top, row;
    private String note = "";

    public JetMenu(Screen parent) {
        super(Component.literal("Jet Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = width / 2 - 200;
        top = height / 2 - 115;
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            addRenderableWidget(new JetButton(left + 6, top + 8 + i * 18, 90, 16, TABS[i], i == tab,
                    () -> { tab = n; Textures.status = ""; rebuildWidgets(); }));
        }
        row = top + 30;
        note = "";
        Config c = JetClient.CFG;
        switch (tab) {
            case 0 -> {
                toggle("Hide scoreboard", c.scoreboardHidden, () -> c.scoreboardHidden ^= true);
                field("Background hex, e.g. 1E90FF", c.sbColor, 7, v -> c.sbColor = v);
                field("Title bar hex", c.sbTitleColor, 7, v -> c.sbTitleColor = v);
                field("Text hex (empty = server colors)", c.sbTextColor, 7, v -> c.sbTextColor = v);
                slider("Background opacity", 0, 100, c.sbOpacity, v -> c.sbOpacity = v);
                half(0, "Numbers: " + (c.sbNumbers ? "ON" : "OFF"), () -> c.sbNumbers ^= true);
                half(1, "Border: " + (c.sbBorder ? "ON" : "OFF"), () -> c.sbBorder ^= true);
                row += 22;
                slider("Left / right", -300, 0, c.sbX, v -> c.sbX = v);
                slider("Up / down", -100, 100, c.sbY, v -> c.sbY = v);
                slider("Size %", 50, 150, c.sbScale, v -> c.sbScale = v);
            }
            case 1 -> {
                button("Skin: " + label(c.skin), () -> { c.skin = next(Textures.list("skins"), c.skin); Textures.loadSaved(); });
                button("Arms: " + (c.slim ? "Slim" : "Wide"), () -> c.slim ^= true);
                folder("skins");
                note = "Drop 64x64 PNGs in the folder. Only you see it.";
            }
            case 2 -> {
                button("Cape: " + label(c.cape), () -> { c.cape = next(Textures.list("capes"), c.cape); Textures.loadSaved(); });
                folder("capes");
                note = "Custom capes: 64x32 PNG. Only you see it.";
            }
            case 3 -> {
                String[] skies = {"Vanilla", "Black", "Purple", "Sunset Orange", "Mint", "Rainbow"};
                String[] times = {"Server", "Morning", "Noon", "Sunset", "Night"};
                button("Sky color: " + skies[c.sky], () -> c.sky = (c.sky + 1) % skies.length);
                button("Time: " + times[c.time], () -> c.time = (c.time + 1) % times.length);
            }
            case 4 -> {
                toggle("Show text", c.showText, () -> c.showText ^= true);
                field("Your text", c.text, 48, s -> c.text = s);
                button("Color: " + JetClient.COLOR_NAMES[c.textColor], () -> c.textColor = (c.textColor + 1) % 7);
                button("Size: " + c.textSize + "%", () -> c.textSize = c.textSize >= 200 ? 75 : c.textSize + 25);
            }
            case 5 -> {
                String[] corners = {"Bottom right", "Bottom left", "Top right", "Top left"};
                toggle("Keyboard overlay", c.keys, () -> c.keys ^= true);
                button("Position: " + corners[c.keyCorner], () -> c.keyCorner = (c.keyCorner + 1) % 4);
                slider("Opacity", 0, 100, c.keyAlpha, v -> c.keyAlpha = v);
            }
            case 6 -> {
                EditBox name = field("Minecraft username", "", 16, s -> {});
                button("Steal skin", () -> Textures.steal(name.getValue().trim()));
                button("Back to my own skin", () -> { c.skin = ""; c.slim = false; Textures.loadSaved(); });
            }
            case 7 -> {
                field("@handle or channel link", c.ytChannel, 100, s -> c.ytChannel = s);
                EditBox key = field("YouTube API key", c.ytKey, 100, s -> c.ytKey = s);
                key.addFormatter((s, i) -> Component.literal("*".repeat(s.length())).getVisualOrderText());
                button("Link / refresh", Online::youtube);
                toggle("Show on screen", c.showSubs, () -> c.showSubs ^= true);
            }
            case 8 -> {
                field("Spotify Client ID", c.spotifyId, 64, s -> c.spotifyId = s);
                button("Connect Spotify", Online::connect);
                button("Play / Pause", () -> Online.control("PUT", Online.playing ? "/pause" : "/play"));
                button("Next song", () -> Online.control("POST", "/next"));
                button("Previous song", () -> Online.control("POST", "/previous"));
                toggle("Show song on screen", c.showSong, () -> c.showSong ^= true);
            }
            case 9 -> toggle("Black inventory", c.blackInventory, () -> c.blackInventory ^= true);
            case 10 -> {
                toggle("360 look", c.freelook, () -> c.freelook ^= true);
                note = "Hold Left Alt. Some servers ban freelook!";
            }
            default -> {
                slider("HUD background opacity", 0, 100, c.hudOpacity, v -> c.hudOpacity = v);
                toggle("FPS", c.fps, () -> c.fps ^= true);
                toggle("Armor stats", c.armor, () -> c.armor ^= true);
                toggle("Food saturation", c.saturation, () -> c.saturation ^= true);
            }
        }
    }

    private static String label(String s) { return s.isEmpty() ? "Default" : s.replace(".png", ""); }

    private static String next(List<String> list, String current) {
        return list.get((list.indexOf(current) + 1) % list.size());
    }

    private void button(String text, Runnable r) {
        addRenderableWidget(new JetButton(left + 120, row, 250, 18, text, false,
                () -> { r.run(); JetClient.CFG.save(); rebuildWidgets(); }));
        row += 22;
    }

    private void half(int side, String text, Runnable r) {
        addRenderableWidget(new JetButton(left + 120 + side * 127, row, 123, 18, text, false,
                () -> { r.run(); JetClient.CFG.save(); rebuildWidgets(); }));
    }

    private void slider(String name, int min, int max, int current, IntConsumer set) {
        double start = Math.max(0, Math.min(1, (current - min) / (double) (max - min)));
        addRenderableWidget(new AbstractSliderButton(left + 120, row, 250, 18, Component.literal(name + ": " + current), start) {
            private int get() { return min + (int) Math.round(value * (max - min)); }
            @Override
            protected void updateMessage() { setMessage(Component.literal(name + ": " + get())); }
            @Override
            protected void applyValue() { set.accept(get()); }
        });
        row += 22;
    }

    private void toggle(String text, boolean on, Runnable r) { button(text + ": " + (on ? "ON" : "OFF"), r); }

    private void folder(String name) {
        button("Open " + name + " folder", () -> Blaze3D.openPath(Config.DIR.resolve(name)));
    }

    private EditBox field(String hint, String value, int max, Consumer<String> change) {
        EditBox f = new EditBox(font, left + 120, row, 250, 18, Component.literal(hint));
        f.setMaxLength(max);
        f.setValue(value);
        f.setHint(Component.literal(hint));
        f.setResponder(change);
        addRenderableWidget(f);
        row += 22;
        return f;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
        JetClient.glass(c, left, top, 400, 230, 0xA0101014, 0x804FC3FF);
        c.fill(left + 102, top + 4, left + 103, top + 226, 0x30FFFFFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor c, int mouseX, int mouseY, float delta) {
        super.extractRenderState(c, mouseX, mouseY, delta);
        c.text(font, "JET  |  " + TABS[tab], left + 120, top + 8, 0xFF4FC3FF, true);
        String status = switch (tab) {
            case 1, 2, 6 -> Textures.status;
            case 7 -> "Subscribers: " + Online.subs;
            case 8 -> Online.spotifyStatus + "  " + Online.song;
            default -> "";
        };
        c.text(font, font.plainSubstrByWidth(status, 270), left + 120, top + 202, 0xFFFFFFFF, false);
        c.text(font, font.plainSubstrByWidth(note, 270), left + 120, top + 215, 0xFFA0A8B8, false);
    }

    @Override
    public void onClose() {
        JetClient.CFG.save();
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
