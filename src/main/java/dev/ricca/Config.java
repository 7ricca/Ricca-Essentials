package dev.ricca;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import java.nio.file.*;
import java.util.*;

public class Config {
    public float totemScale = 1f, dropScale = 1f;
    public boolean dropProtection = true;
    public Set<String> protectedItems = new TreeSet<>();
    public int theme = 0, killEffect = 1;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ricca-essentials.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) { }
        return new Config();
    }

    public void save() {
        try { Files.writeString(FILE, new Gson().toJson(this)); } catch (Exception e) { e.printStackTrace(); }
    }

    public static String id(ItemStack s) { return Registries.ITEM.getId(s.getItem()).toString(); }

    public static boolean isProtected(ItemStack s) {
        return INSTANCE.dropProtection && !s.isEmpty() && INSTANCE.protectedItems.contains(id(s));
    }
}
