package jet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class JetClient implements ClientModInitializer {
    public static Config CFG;
    public static boolean looking;
    public static float lookYaw, lookPitch;
    private static Perspective previous;
    private static KeyBinding menuKey, lookKey;
    private static int ticks;
    public static final int[] COLORS = {0xFFFFFFFF, 0xFF4FC3FF, 0xFFB388FF, 0xFFFF5C7A, 0xFF5CFF9D, 0xFFFFD54F, 0};
    public static final String[] COLOR_NAMES = {"White", "Blue", "Purple", "Red", "Green", "Gold", "Rainbow"};
    public static final long[] TIMES = {0, 1000, 6000, 12500, 18000};

    @Override
    public void onInitializeClient() {
        CFG = Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.jetclient.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.jetclient"));
        lookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.jetclient.freelook",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "category.jetclient"));
        ClientTickEvents.END_CLIENT_TICK.register(JetClient::tick);
        HudRenderCallback.EVENT.register((ctx, counter) -> hud(ctx));
    }

    private static void tick(MinecraftClient mc) {
        if (mc.currentScreen instanceof TitleScreen) mc.setScreen(new JetTitleScreen());
        if (ticks == 0) {
            Textures.loadSaved();
            Online.youtube();
        }
        ticks++;
        if (ticks % 1200 == 0) Online.youtube();
        if (ticks % 100 == 0) Online.nowPlaying();
        while (menuKey.wasPressed()) mc.setScreen(new JetMenu(null));

        boolean want = CFG.freelook && lookKey.isPressed() && mc.player != null && mc.currentScreen == null;
        if (want && !looking) {
            previous = mc.options.getPerspective();
            lookYaw = mc.player.getYaw();
            lookPitch = mc.player.getPitch();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (!want && looking) {
            mc.options.setPerspective(previous);
        }
        looking = want;

        if (CFG.time > 0 && mc.world != null) mc.world.setTimeOfDay(TIMES[CFG.time]);
    }

    public static int color(int index) {
        if (index != 6) return COLORS[index];
        float hue = (System.currentTimeMillis() % 4000) / 4000f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.7f, 1f);
    }

    private static void box(DrawContext c, int x, int y, String s) {
        var tr = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + tr.getWidth(s) + 8, y + 13, 0x90000000);
        c.drawText(tr, s, x + 4, y + 3, 0xFFFFFFFF, true);
    }

    private static void key(DrawContext c, int x, int y, int w, String label, boolean down) {
        int alpha = new int[]{0x40, 0x80, 0xC0}[CFG.keyOpacity];
        c.fill(x, y, x + w, y + 20, down ? 0xC0FFFFFF : alpha << 24);
        c.fill(x, y, x + w, y + 1, 0x60FFFFFF);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label, x + w / 2, y + 6,
                down ? 0xFF4FC3FF : 0xFFFFFFFF);
    }

    private static void hud(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        int y = 4;
        if (CFG.fps) { box(c, 4, y, "FPS " + mc.getCurrentFps()); y += 15; }
        if (CFG.saturation) {
            box(c, 4, y, String.format("Food %d  Sat %.1f", mc.player.getHungerManager().getFoodLevel(),
                    mc.player.getHungerManager().getSaturationLevel()));
            y += 15;
        }
        if (CFG.showSubs) { box(c, 4, y, "Subs " + Online.subs); y += 15; }
        if (CFG.showSong && !CFG.spotifyRefresh.isEmpty()) { box(c, 4, y, "\u266B " + Online.song); y += 15; }
        if (CFG.armor) {
            for (int i = 3; i >= 0; i--) {
                ItemStack s = mc.player.getInventory().armor.get(i);
                if (s.isEmpty()) continue;
                c.drawItem(s, 4, y);
                if (s.isDamageable()) box(c, 22, y + 2, String.valueOf(s.getMaxDamage() - s.getDamage()));
                y += 18;
            }
        }
        if (CFG.showText) {
            var m = c.getMatrices();
            float scale = CFG.textSize / 100f;
            m.push();
            m.translate(w / 2f, 4, 0);
            m.scale(scale, scale, 1);
            c.drawCenteredTextWithShadow(mc.textRenderer, CFG.text, 0, 0, color(CFG.textColor));
            m.pop();
        }
        if (CFG.keys) {
            int x = CFG.keyCorner % 2 == 0 ? w - 70 : 4;
            int ky = CFG.keyCorner < 2 ? h - 96 : 40;
            var o = mc.options;
            key(c, x + 22, ky, 20, "W", o.forwardKey.isPressed());
            key(c, x, ky + 22, 20, "A", o.leftKey.isPressed());
            key(c, x + 22, ky + 22, 20, "S", o.backKey.isPressed());
            key(c, x + 44, ky + 22, 20, "D", o.rightKey.isPressed());
            key(c, x, ky + 44, 31, "LMB", o.attackKey.isPressed());
            key(c, x + 33, ky + 44, 31, "RMB", o.useKey.isPressed());
            key(c, x, ky + 66, 64, "SPACE", o.jumpKey.isPressed());
        }
    }
}
