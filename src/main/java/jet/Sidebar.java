package jet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import java.util.Comparator;

/** Draws the sidebar ourselves so every color can be changed. */
public class Sidebar {
    private record Line(Component name, Component score, int scoreWidth) {}

    public static void draw(GuiGraphicsExtractor c) {
        Config cfg = JetClient.CFG;
        Minecraft mc = Minecraft.getInstance();
        if (cfg.scoreboardHidden || mc.level == null || mc.player == null) return;

        Scoreboard board = mc.level.getScoreboard();
        Objective obj = null;
        PlayerTeam team = board.getPlayersTeam(mc.player.getScoreboardName());
        if (team != null) {
            DisplaySlot slot = team.getColor().map(TeamColor::displaySlot).orElse(null);
            if (slot != null) obj = board.getDisplayObjective(slot);
        }
        if (obj == null) obj = board.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (obj == null) return;

        var tr = mc.font;
        var format = obj.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
        var lines = board.listPlayerScores(obj).stream()
                .filter(e -> !e.isHidden())
                .sorted(Comparator.comparingInt((PlayerScoreEntry e) -> e.value()).reversed()
                        .thenComparing(e -> e.owner(), String.CASE_INSENSITIVE_ORDER))
                .limit(15)
                .map(e -> {
                    Component name = PlayerTeam.formatNameForTeam(board.getPlayersTeam(e.owner()), e.ownerName());
                    Component score = cfg.sbNumbers ? e.formatValue(format) : Component.empty();
                    return new Line(name, score, tr.width(score));
                })
                .toList();

        Component title = obj.getDisplayName();
        int width = tr.width(title);
        for (Line l : lines) width = Math.max(width, tr.width(l.name()) + (l.scoreWidth() > 0 ? 8 + l.scoreWidth() : 0));
        int height = 11 + lines.size() * 9;

        float scale = cfg.sbScale / 100f;
        var m = c.pose();
        m.pushMatrix();
        m.translate(c.guiWidth() - 3 + cfg.sbX, c.guiHeight() / 2f + cfg.sbY);
        m.scale(scale, scale);
        int x = -width - 4, y = -height / 2;
        c.fill(x, y, 0, y + 11, JetClient.argb(JetClient.hex(cfg.sbTitleColor, 0), Math.min(100, cfg.sbOpacity * 3 / 2)));
        c.fill(x, y + 11, 0, y + height, JetClient.argb(JetClient.hex(cfg.sbColor, 0), cfg.sbOpacity));
        if (cfg.sbBorder) c.outline(x - 1, y - 1, width + 6, height + 2, 0xFF4FC3FF);

        int custom = JetClient.hex(cfg.sbTextColor, -1);
        text(c, title, x + 2 + (width - tr.width(title)) / 2, y + 2, custom);
        for (int i = 0; i < lines.size(); i++) {
            Line l = lines.get(i);
            int ly = y + 11 + i * 9;
            text(c, l.name(), x + 2, ly, custom);
            text(c, l.score(), -2 - l.scoreWidth(), ly, custom);
        }
        m.popMatrix();
    }

    private static void text(GuiGraphicsExtractor c, Component t, int x, int y, int custom) {
        var tr = Minecraft.getInstance().font;
        if (custom < 0) c.text(tr, t, x, y, 0xFFFFFFFF, false);
        else c.text(tr, t.getString().replaceAll("§.", ""), x, y, 0xFF000000 | custom, false);
    }
}
