package jet;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    public boolean fps = true, armor = true, saturation = true, keys = true;
    public boolean freelook = true, blackInventory = true;
    public boolean scoreboardHidden = false, showText = false, showSubs = false, showSong = true;
    public int sbX = 0, sbY = 0, sbScale = 100;
    public int keyAlpha = 50, hudOpacity = 55, keyCorner = 0;
    public int sbOpacity = 40;
    public String sbColor = "000000", sbTitleColor = "000000", sbTextColor = "";
    public boolean sbNumbers = true, sbBorder = false;
    public int sky = 0, time = 0, textColor = 0, textSize = 100;
    public String text = "Jet Client", skin = "", cape = "";
    public boolean slim = false;
    public String ytChannel = "", ytKey = "", spotifyId = "", spotifyRefresh = "";

    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("jetclient");

    static Config load() {
        try {
            Files.createDirectories(DIR.resolve("skins"));
            Files.createDirectories(DIR.resolve("capes"));
            Path f = DIR.resolve("config.json");
            if (Files.exists(f)) {
                Config c = new GsonBuilder().create().fromJson(Files.readString(f), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(DIR.resolve("config.json"), new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (Exception e) { e.printStackTrace(); }
    }
}
