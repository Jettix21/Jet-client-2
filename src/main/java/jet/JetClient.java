package jet;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class JetClient implements ClientModInitializer {
    public static Config CFG;
    public static boolean looking;
    public static float lookYaw, lookPitch;
    private static CameraType previous;
    public static Object overworldClock;
    private static KeyMapping menuKey, lookKey;
    private static int ticks;
    public static final int[] COLORS = {0xFFFFFFFF, 0xFF4FC3FF, 0xFFB388FF, 0xFFFF5C7A, 0xFF5CFF9D, 0xFFFFD54F, 0};
    public static final String[] COLOR_NAMES = {"White", "Blue", "Purple", "Red", "Green", "Gold", "Rainbow"};
    public static final long[] TIMES = {0, 1000, 6000, 12500, 18000};

    @Override
    public void onInitializeClient() {
        CFG = Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("jetclient", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.jetclient.menu",
                InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));
        lookKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.jetclient.freelook",
                InputConstants.Type.KEYBOARD, InputConstants.KEY_LALT, category));
        ClientTickEvents.END_CLIENT_TICK.register(JetClient::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("jetclient", "hud"), (ctx, delta) -> hud(ctx));
    }

    private static void tick(Minecraft mc) {
        if (mc.gui.screen() instanceof TitleScreen) mc.gui.setScreen(new JetTitleScreen());
        if (ticks == 0) {
            Textures.loadSaved();
            Online.youtube();
        }
        ticks++;
        if (ticks % 1200 == 0) Online.youtube();
        if (ticks % 100 == 0) Online.nowPlaying();
        while (menuKey.consumeClick()) mc.gui.setScreen(new JetMenu(null));

        boolean want = CFG.freelook && lookKey.isDown() && mc.player != null && mc.gui.screen() == null;
        if (want && !looking) {
            previous = mc.options.getCameraType();
            lookYaw = mc.player.getYRot();
            lookPitch = mc.player.getXRot();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!want && looking) {
            mc.options.setCameraType(previous);
        }
        looking = want;

        overworldClock = mc.level == null ? null
                : mc.level.clockManager().getInstance(mc.level.registryAccess().getOrThrow(WorldClocks.OVERWORLD));
    }

    public static int color(int index) {
        if (index != 6) return COLORS[index];
        float hue = (System.currentTimeMillis() % 4000) / 4000f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.7f, 1f);
    }

    public static int argb(int rgb, int percent) {
        return Math.max(0, Math.min(100, percent)) * 255 / 100 << 24 | rgb;
    }

    public static int hex(String s, int fallback) {
        String h = s.trim().replace("#", "");
        return h.matches("[0-9a-fA-F]{6}") ? Integer.parseInt(h, 16) : fallback;
    }

    /** Rounded, glossy rectangle. */
    public static void glass(GuiGraphicsExtractor c, int x, int y, int w, int h, int fill, int edge) {
        int[] in = {3, 2, 1};
        for (int i = 0; i < 3; i++) {
            c.fill(x + in[i], y + i, x + w - in[i], y + i + 1, edge);
            c.fill(x + in[i], y + h - 1 - i, x + w - in[i], y + h - i, fill);
        }
        c.fill(x, y + 3, x + w, y + h - 3, fill);
        c.fill(x, y + 3, x + 1, y + h - 3, edge);
        c.fill(x + w - 1, y + 3, x + w, y + h - 3, edge);
        c.fillGradient(x + 2, y + 2, x + w - 2, y + h / 2, 0x28FFFFFF, 0x08FFFFFF);
    }

    private static void box(GuiGraphicsExtractor c, int x, int y, String s) {
        var tr = Minecraft.getInstance().font;
        c.fill(x, y, x + tr.width(s) + 8, y + 13, argb(0, CFG.hudOpacity));
        c.text(tr, s, x + 4, y + 3, 0xFFFFFFFF, true);
    }

    private static void key(GuiGraphicsExtractor c, int x, int y, int w, String label, boolean down) {
        c.fill(x, y, x + w, y + 20, down ? 0xC0FFFFFF : argb(0, CFG.keyAlpha));
        c.fill(x, y, x + w, y + 1, argb(0xFFFFFF, CFG.keyAlpha / 2));
        c.centeredText(Minecraft.getInstance().font, label, x + w / 2, y + 6,
                down ? 0xFF4FC3FF : 0xFFFFFFFF);
    }

    private static void hud(GuiGraphicsExtractor c) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        int w = c.guiWidth(), h = c.guiHeight();
        int y = 4;
        if (CFG.fps) { box(c, 4, y, "FPS " + mc.getFps()); y += 15; }
        if (CFG.saturation) {
            box(c, 4, y, String.format("Food %d  Sat %.1f", mc.player.getFoodData().getFoodLevel(),
                    mc.player.getFoodData().getSaturationLevel()));
            y += 15;
        }
        if (CFG.showSubs) { box(c, 4, y, "Subs " + Online.subs); y += 15; }
        if (CFG.showSong && !CFG.spotifyRefresh.isEmpty()) { box(c, 4, y, "\u266B " + Online.song); y += 15; }
        if (CFG.armor) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack s = mc.player.getItemBySlot(slot);
                if (s.isEmpty()) continue;
                c.item(s, 4, y);
                if (s.isDamageableItem()) box(c, 22, y + 2, String.valueOf(s.getMaxDamage() - s.getDamageValue()));
                y += 18;
            }
        }
        if (CFG.showText) {
            var m = c.pose();
            float scale = CFG.textSize / 100f;
            m.pushMatrix();
            m.translate(w / 2f, 4);
            m.scale(scale, scale);
            c.centeredText(mc.font, CFG.text, 0, 0, color(CFG.textColor));
            m.popMatrix();
        }
        if (CFG.keys) {
            int x = CFG.keyCorner % 2 == 0 ? w - 70 : 4;
            int ky = CFG.keyCorner < 2 ? h - 96 : 40;
            var o = mc.options;
            key(c, x + 22, ky, 20, "W", o.keyUp.isDown());
            key(c, x, ky + 22, 20, "A", o.keyLeft.isDown());
            key(c, x + 22, ky + 22, 20, "S", o.keyDown.isDown());
            key(c, x + 44, ky + 22, 20, "D", o.keyRight.isDown());
            key(c, x, ky + 44, 31, "LMB", o.keyAttack.isDown());
            key(c, x + 33, ky + 44, 31, "RMB", o.keyUse.isDown());
            key(c, x, ky + 66, 64, "SPACE", o.keyJump.isDown());
        }
    }
}
