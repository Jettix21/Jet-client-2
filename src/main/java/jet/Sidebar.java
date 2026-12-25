package jet;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.*;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.Text;
import java.util.Comparator;

/** Draws the sidebar ourselves so every color can be changed. */
public class Sidebar {
    private record Line(Text name, Text score, int scoreWidth) {}

    public static void draw(DrawContext c) {
        Config cfg = JetClient.CFG;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (cfg.scoreboardHidden || mc.world == null || mc.player == null) return;

        Scoreboard board = mc.world.getScoreboard();
        ScoreboardObjective obj = null;
        Team team = board.getScoreHolderTeam(mc.player.getNameForScoreboard());
        if (team != null) {
            ScoreboardDisplaySlot slot = ScoreboardDisplaySlot.fromFormatting(team.getColor());
            if (slot != null) obj = board.getObjectiveForSlot(slot);
        }
        if (obj == null) obj = board.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        if (obj == null) return;

        var tr = mc.textRenderer;
        var format = obj.getNumberFormatOr(StyledNumberFormat.RED);
        var lines = board.getScoreboardEntries(obj).stream()
                .filter(e -> !e.hidden())
                .sorted(Comparator.comparingInt((ScoreboardEntry e) -> e.value()).reversed()
                        .thenComparing(e -> e.owner(), String.CASE_INSENSITIVE_ORDER))
                .limit(15)
                .map(e -> {
                    Text name = Team.decorateName(board.getScoreHolderTeam(e.owner()), e.name());
                    Text score = cfg.sbNumbers ? e.formatted(format) : Text.empty();
                    return new Line(name, score, tr.getWidth(score));
                })
                .toList();

        Text title = obj.getDisplayName();
        int width = tr.getWidth(title);
        for (Line l : lines) width = Math.max(width, tr.getWidth(l.name()) + (l.scoreWidth() > 0 ? 8 + l.scoreWidth() : 0));
        int height = 11 + lines.size() * 9;

        float scale = cfg.sbScale / 100f;
        var m = c.getMatrices();
        m.push();
        m.translate(c.getScaledWindowWidth() - 3 + cfg.sbX, c.getScaledWindowHeight() / 2f + cfg.sbY, 0);
        m.scale(scale, scale, 1);
        int x = -width - 4, y = -height / 2;
        c.fill(x, y, 0, y + 11, JetClient.argb(JetClient.hex(cfg.sbTitleColor, 0), Math.min(100, cfg.sbOpacity * 3 / 2)));
        c.fill(x, y + 11, 0, y + height, JetClient.argb(JetClient.hex(cfg.sbColor, 0), cfg.sbOpacity));
        if (cfg.sbBorder) c.drawBorder(x - 1, y - 1, width + 6, height + 2, 0xFF4FC3FF);

        int custom = JetClient.hex(cfg.sbTextColor, -1);
        text(c, title, x + 2 + (width - tr.getWidth(title)) / 2, y + 2, custom);
        for (int i = 0; i < lines.size(); i++) {
            Line l = lines.get(i);
            int ly = y + 11 + i * 9;
            text(c, l.name(), x + 2, ly, custom);
            text(c, l.score(), -2 - l.scoreWidth(), ly, custom);
        }
        m.pop();
    }

    private static void text(DrawContext c, Text t, int x, int y, int custom) {
        var tr = MinecraftClient.getInstance().textRenderer;
        if (custom < 0) c.drawText(tr, t, x, y, 0xFFFFFFFF, false);
        else c.drawText(tr, t.getString().replaceAll("§.", ""), x, y, 0xFF000000 | custom, false);
    }
}
