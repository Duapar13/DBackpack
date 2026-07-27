package com.duapar.dbackpack.storage;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * (Dé)sérialise un tableau d'ItemStack (le contenu complet d'un sac) en une
 * chaîne Base64, pour le stocker aussi bien dans un fichier YAML que dans
 * une colonne texte MySQL - même principe que DAuction/DArena
 * ItemSerialization, étendu à un tableau entier en un seul bloc.
 */
public final class ItemArraySerialization {

    private ItemArraySerialization() {
    }

    public static String serialize(ItemStack[] items) {
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream objectStream = new BukkitObjectOutputStream(byteStream)) {
            objectStream.writeInt(items.length);
            for (ItemStack item : items) {
                objectStream.writeObject(item);
            }
            objectStream.flush();
            return Base64.getEncoder().encodeToString(byteStream.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de sérialiser le contenu du sac", e);
        }
    }

    public static ItemStack[] deserialize(String base64, int expectedSize) {
        if (base64 == null || base64.isEmpty()) {
            return new ItemStack[expectedSize];
        }
        byte[] bytes = Base64.getDecoder().decode(base64);
        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(bytes);
             BukkitObjectInputStream objectStream = new BukkitObjectInputStream(byteStream)) {
            int length = objectStream.readInt();
            ItemStack[] result = new ItemStack[expectedSize];
            for (int i = 0; i < length; i++) {
                ItemStack item = (ItemStack) objectStream.readObject();
                if (i < expectedSize) {
                    result[i] = item;
                }
            }
            return result;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Impossible de désérialiser le contenu du sac", e);
        }
    }
}
