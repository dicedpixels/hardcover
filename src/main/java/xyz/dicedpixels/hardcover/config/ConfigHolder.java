package xyz.dicedpixels.hardcover.config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;
import xyz.dicedpixels.hardcover.Hardcover;
import xyz.dicedpixels.tessel.config.Configs;
import xyz.dicedpixels.tessel.config.Configs.Result;

public final class ConfigHolder {
    public static final ClientConfig clientConfig = new ClientConfig();
    public static final ServerConfig serverConfig = new ServerConfig();
    private static final Path CONFIG_FILE = Configs.file(Hardcover.MOD_ID, Hardcover.MOD_ID);
    private static @Nullable Path serverFile;

    private ConfigHolder() {
    }

    private static void disconnect() {
        var file = serverFile;
        if (file != null) {
            // skip writing when nothing is stored and no file exists yet
            if (!serverConfig.pinnedRecipes.isEmpty() || !serverConfig.recentRecipes.isEmpty() || Files.isRegularFile(
                file)) {
                Configs.save(serverConfig, file);
            }
            Configs.reset(serverConfig, new ServerConfig());
            serverFile = null;
        }
    }

    private static String hash(String value) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest, 0, 8);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static void join(Minecraft minecraft) {
        serverFile = Configs.file(CONFIG_FILE.getParent().resolve("servers"), serverId(minecraft));
        if (Configs.load(serverConfig, serverFile, ServerConfig::new) != Result.LOADED) {
            Configs.save(serverConfig, serverFile);
        }
    }

    public static void register() {
        if (Configs.load(clientConfig, CONFIG_FILE, ClientConfig::new) != Result.LOADED) {
            Configs.save(clientConfig, CONFIG_FILE);
        }
        ClientPlayConnectionEvents.JOIN.register((_, _, client) -> join(client));
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> disconnect());
    }

    public static void save() {
        Configs.save(clientConfig, CONFIG_FILE);
    }

    public static void saveServer() {
        var file = serverFile;
        if (file != null) {
            Configs.save(serverConfig, file);
        }
    }

    private static String serverBrand(@Nullable ClientPacketListener connection) {
        return connection != null ? Objects.requireNonNullElse(connection.serverBrand(), "") : "";
    }

    // hash of host:port|brand, or the world path for singleplayer
    private static String serverId(Minecraft minecraft) {
        var server = minecraft.getCurrentServer();
        var integrated = minecraft.getSingleplayerServer();
        var connection = minecraft.getConnection();
        var id = "unknown";
        if (server != null) {
            var address = ServerAddress.parseString(server.ip);
            id = "mp-" + hash(address.getHost() + ":" + address.getPort() + "|" + serverBrand(connection));
        } else if (integrated != null) {
            id = "sp-" + hash(integrated.getWorldPath(LevelResource.ROOT).normalize().toString());
        } else if (connection != null) {
            id = "mp-" + hash(connection.getConnection().getRemoteAddress() + "|" + serverBrand(connection));
        }
        return id;
    }
}
