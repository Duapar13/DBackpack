package com.duapar.dbackpack.storage;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import java.util.logging.Level;

public class MySQLBackpackStorage implements BackpackStorage {

    private final JavaPlugin plugin;
    private final String url;
    private final String username;
    private final String password;
    private final int size;

    private Connection connection;

    public MySQLBackpackStorage(JavaPlugin plugin, String host, int port, String database,
                                 String username, String password, boolean useSSL, int size) {
        this.plugin = plugin;
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=" + useSSL + "&allowPublicKeyRetrieval=true&autoReconnect=true";
        this.username = username;
        this.password = password;
        this.size = size;
    }

    @Override
    public void init() throws Exception {
        Class.forName(com.mysql.cj.jdbc.Driver.class.getName());
        connect();
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS dbackpack_contents (" +
                    "player_uuid VARCHAR(36) PRIMARY KEY," +
                    "contents LONGTEXT NOT NULL)");
        }
    }

    private void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, username, password);
        }
    }

    @Override
    public ItemStack[] load(UUID playerId) throws SQLException {
        connect();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT contents FROM dbackpack_contents WHERE player_uuid = ?")) {
            ps.setString(1, playerId.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ItemArraySerialization.deserialize(rs.getString("contents"), size);
                }
            }
        }
        return new ItemStack[size];
    }

    @Override
    public void save(UUID playerId, ItemStack[] contents) {
        String serialized = ItemArraySerialization.serialize(contents);
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                connect();
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO dbackpack_contents (player_uuid, contents) VALUES (?, ?) " +
                                "ON DUPLICATE KEY UPDATE contents = VALUES(contents)")) {
                    ps.setString(1, playerId.toString());
                    ps.setString(2, serialized);
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Erreur MySQL lors de la sauvegarde du sac de " + playerId, e);
            }
        });
    }

    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Erreur lors de la fermeture de la connexion MySQL", e);
        }
    }
}
