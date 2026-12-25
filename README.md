# Jet Client (Fabric, Minecraft 1.21.1)

## Build
Upload everything (including the hidden `.github` folder) to a GitHub repo.
Actions tab > Build Jet Client > download the `jet-client` artifact and unzip it.

## Install
Install Fabric Loader for 1.21.1, then put these in `mods`:
Fabric API (1.21.1) and `jet-client-1.1.0.jar` (not the `-sources` one).

## Controls
Right Shift: Jet menu. Hold Left Alt: 360 look.

## YouTube subscriber count
1. console.cloud.google.com > new project > enable "YouTube Data API v3".
2. Credentials > Create API key.
3. Jet menu > Subscribers: paste your @handle and the key.
YouTube rounds public counts (e.g. 12,300).

## Spotify
1. developer.spotify.com/dashboard > Create app, choose Web API.
2. Redirect URI, exactly: http://127.0.0.1:8888/callback
3. Jet menu > Music: paste the Client ID, press Connect.
Spotify Premium is needed.

Never share `config/jetclient/config.json`: it holds your API key and Spotify login.
