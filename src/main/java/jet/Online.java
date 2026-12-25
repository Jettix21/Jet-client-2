package jet;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.Blaze3D;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

public class Online {
    public static final HttpClient HTTP = HttpClient.newHttpClient();
    public static volatile String subs = "not linked", song = "nothing playing", spotifyStatus = "";
    public static volatile boolean playing;
    private static volatile String access = "";
    private static volatile long expires;
    private static ServerSocket server;
    private static final String REDIRECT = "http://127.0.0.1:8888/callback";

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

    public static void youtube() {
        Config c = JetClient.CFG;
        if (c.ytChannel.isBlank() || c.ytKey.isBlank()) return;
        // accepts @handle, a channel link, or a UC... id
        String ch = c.ytChannel.trim().replaceAll("/+$", "");
        ch = ch.substring(ch.lastIndexOf('/') + 1);
        String who = ch.startsWith("UC") && ch.length() == 24 ? "id=" + enc(ch) : "forHandle=" + enc(ch);
        String url = "https://www.googleapis.com/youtube/v3/channels?part=statistics&" + who + "&key=" + enc(c.ytKey.trim());
        HTTP.sendAsync(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofString())
            .thenAccept(r -> {
                try {
                    JsonObject stats = JsonParser.parseString(r.body()).getAsJsonObject().getAsJsonArray("items")
                            .get(0).getAsJsonObject().getAsJsonObject("statistics");
                    subs = String.format("%,d", stats.get("subscriberCount").getAsLong());
                } catch (Exception e) { subs = "check channel / API key"; }
            });
    }

    public static synchronized void connect() {
        String id = JetClient.CFG.spotifyId.trim();
        if (id.isEmpty()) { spotifyStatus = "Paste your Client ID first"; return; }
        try {
            if (server != null) server.close();
            byte[] random = new byte[48];
            new SecureRandom().nextBytes(random);
            var b64 = Base64.getUrlEncoder().withoutPadding();
            String verifier = b64.encodeToString(random);
            String challenge = b64.encodeToString(MessageDigest.getInstance("SHA-256")
                    .digest(verifier.getBytes(StandardCharsets.US_ASCII)));
            String state = verifier.substring(0, 16);
            ServerSocket s = new ServerSocket(8888, 1, InetAddress.getByName("127.0.0.1"));
            s.setSoTimeout(120000);
            server = s;
            Thread.startVirtualThread(() -> waitForLogin(s, id, verifier, state));
            spotifyStatus = "Finish login in your browser";
            Blaze3D.openUri(URI.create("https://accounts.spotify.com/authorize?response_type=code&client_id=" + enc(id)
                    + "&redirect_uri=" + enc(REDIRECT) + "&code_challenge_method=S256&code_challenge=" + challenge
                    + "&state=" + state + "&scope=" + enc("user-read-currently-playing user-modify-playback-state")));
        } catch (Exception e) { spotifyStatus = "Could not start login: " + e.getMessage(); }
    }

    private static void waitForLogin(ServerSocket s, String id, String verifier, String state) {
        try (s; Socket sock = s.accept()) {
            String line = new BufferedReader(new InputStreamReader(sock.getInputStream())).readLine();
            sock.getOutputStream().write(("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nConnection: close\r\n\r\n"
                    + "Done! Go back to Jet Client.").getBytes(StandardCharsets.UTF_8));
            if (line == null || !line.contains("state=" + state) || !line.contains("code=")) {
                spotifyStatus = "Login cancelled";
                return;
            }
            String code = line.split("code=")[1].split("[& ]")[0];
            token("grant_type=authorization_code&code=" + code + "&redirect_uri=" + enc(REDIRECT)
                    + "&client_id=" + enc(id) + "&code_verifier=" + verifier);
        } catch (Exception e) { spotifyStatus = "Login failed or timed out"; }
    }

    private static void token(String body) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("https://accounts.spotify.com/api/token"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) { spotifyStatus = "Spotify refused (" + res.statusCode() + "), reconnect"; return; }
        JsonObject j = JsonParser.parseString(res.body()).getAsJsonObject();
        access = j.get("access_token").getAsString();
        expires = System.currentTimeMillis() + (j.get("expires_in").getAsLong() - 60) * 1000;
        if (j.has("refresh_token")) {
            JetClient.CFG.spotifyRefresh = j.get("refresh_token").getAsString();
            JetClient.CFG.save();
        }
        spotifyStatus = "Connected";
    }

    private static HttpResponse<String> api(String method, String path) throws Exception {
        if (System.currentTimeMillis() > expires) {
            token("grant_type=refresh_token&refresh_token=" + enc(JetClient.CFG.spotifyRefresh)
                    + "&client_id=" + enc(JetClient.CFG.spotifyId.trim()));
        }
        var req = HttpRequest.newBuilder(URI.create("https://api.spotify.com/v1/me/player" + path))
                .header("Authorization", "Bearer " + access)
                .method(method, HttpRequest.BodyPublishers.noBody()).build();
        return HTTP.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public static void nowPlaying() {
        if (JetClient.CFG.spotifyRefresh.isEmpty()) return;
        Thread.startVirtualThread(() -> {
            try {
                var res = api("GET", "/currently-playing");
                if (res.statusCode() != 200) { song = "nothing playing"; playing = false; return; }
                JsonObject j = JsonParser.parseString(res.body()).getAsJsonObject();
                JsonObject item = j.getAsJsonObject("item");
                playing = j.get("is_playing").getAsBoolean();
                song = item.get("name").getAsString() + " - "
                        + item.getAsJsonArray("artists").get(0).getAsJsonObject().get("name").getAsString();
            } catch (Exception e) { song = "unavailable"; }
        });
    }

    public static void control(String method, String path) {
        if (JetClient.CFG.spotifyRefresh.isEmpty()) { spotifyStatus = "Connect first"; return; }
        Thread.startVirtualThread(() -> {
            try {
                int code = api(method, path).statusCode();
                spotifyStatus = code < 300 ? "OK" : "Spotify error " + code + " (Premium + open player needed)";
                Thread.sleep(600);
                nowPlaying();
            } catch (Exception e) { spotifyStatus = "Spotify unreachable"; }
        });
    }
}
