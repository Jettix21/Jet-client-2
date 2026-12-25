package jet;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.util.List;
import java.util.function.Consumer;

public class JetMenu extends Screen {
    private static final String[] TABS = {"Scoreboard", "Skins", "Capes", "Custom Sky", "Text", "Keyboard",
            "Steal Skin", "Subscribers", "Music", "Inventory", "360 Look", "HUD"};
    private static int tab = 0;
    private final Screen parent;
    private int left, top, row;
    private String note = "";

    public JetMenu(Screen parent) {
        super(Text.literal("Jet Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = width / 2 - 200;
        top = height / 2 - 115;
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            addDrawableChild(new JetButton(left + 6, top + 8 + i * 18, 90, 16, TABS[i], i == tab,
                    () -> { tab = n; Textures.status = ""; clearAndInit(); }));
        }
        row = top + 30;
        note = "";
        Config c = JetClient.CFG;
        switch (tab) {
            case 0 -> {
                toggle("Hide scoreboard", c.scoreboardHidden, () -> c.scoreboardHidden ^= true);
                button("Move left / right: " + c.sbX, () -> c.sbX = c.sbX <= -200 ? 0 : c.sbX - 20);
                button("Move up / down: " + c.sbY, () -> c.sbY = c.sbY >= 80 ? -80 : c.sbY + 20);
                button("Size: " + c.sbScale + "%", () -> c.sbScale = c.sbScale >= 150 ? 50 : c.sbScale + 25);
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
                String[] opacity = {"Light", "Medium", "Dark"};
                toggle("Keyboard overlay", c.keys, () -> c.keys ^= true);
                button("Position: " + corners[c.keyCorner], () -> c.keyCorner = (c.keyCorner + 1) % 4);
                button("Glass: " + opacity[c.keyOpacity], () -> c.keyOpacity = (c.keyOpacity + 1) % 3);
            }
            case 6 -> {
                TextFieldWidget name = field("Minecraft username", "", 16, s -> {});
                button("Steal skin", () -> Textures.steal(name.getText().trim()));
                button("Back to my own skin", () -> { c.skin = ""; c.slim = false; Textures.loadSaved(); });
            }
            case 7 -> {
                field("@handle or channel link", c.ytChannel, 100, s -> c.ytChannel = s);
                TextFieldWidget key = field("YouTube API key", c.ytKey, 100, s -> c.ytKey = s);
                key.setRenderTextProvider((s, i) -> Text.literal("*".repeat(s.length())).asOrderedText());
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
        addDrawableChild(new JetButton(left + 120, row, 250, 18, text, false,
                () -> { r.run(); JetClient.CFG.save(); clearAndInit(); }));
        row += 22;
    }

    private void toggle(String text, boolean on, Runnable r) { button(text + ": " + (on ? "ON" : "OFF"), r); }

    private void folder(String name) {
        button("Open " + name + " folder", () -> Util.getOperatingSystem().open(Config.DIR.resolve(name).toFile()));
    }

    private TextFieldWidget field(String hint, String value, int max, Consumer<String> change) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, left + 120, row, 250, 18, Text.literal(hint));
        f.setMaxLength(max);
        f.setText(value);
        f.setPlaceholder(Text.literal(hint));
        f.setChangedListener(change);
        addDrawableChild(f);
        row += 22;
        return f;
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
        c.fillGradient(left, top, left + 400, top + 230, 0xD0101014, 0xE0000000);
        c.fill(left, top, left + 400, top + 22, 0x18FFFFFF);
        c.fill(left + 102, top + 4, left + 103, top + 226, 0x30FFFFFF);
        c.drawBorder(left, top, 400, 230, 0x804FC3FF);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawText(textRenderer, "JET  |  " + TABS[tab], left + 120, top + 8, 0xFF4FC3FF, true);
        String status = switch (tab) {
            case 1, 2, 6 -> Textures.status;
            case 7 -> "Subscribers: " + Online.subs;
            case 8 -> Online.spotifyStatus + "  " + Online.song;
            default -> "";
        };
        c.drawText(textRenderer, textRenderer.trimToWidth(status, 270), left + 120, top + 202, 0xFFFFFFFF, false);
        c.drawText(textRenderer, textRenderer.trimToWidth(note, 270), left + 120, top + 215, 0xFFA0A8B8, false);
    }

    @Override
    public void close() {
        JetClient.CFG.save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
