package dev.ricca;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class Ricca implements ClientModInitializer {
    public static final String[] EFFECTS = {"Aus", "Flammen", "Seelenfeuer", "Herzen", "Sterne", "Totem"};
    private final Map<LivingEntity, Integer> targets = new HashMap<>();

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("ricca", "main"));
        // RIGHT_BRACKET ist auf der deutschen Tastatur die "+"-Taste
        KeyBinding open = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.ricca.open", GLFW.GLFW_KEY_RIGHT_BRACKET, category));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity living) targets.put(living, 100);
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new MenuScreen());
            if (client.world == null) { targets.clear(); return; }
            Iterator<Map.Entry<LivingEntity, Integer>> it = targets.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<LivingEntity, Integer> e = it.next();
                if (e.getKey().isDead()) {
                    play(client.world, e.getKey());
                    it.remove();
                } else if (e.setValue(e.getValue() - 1) <= 1 || e.getKey().isRemoved()) {
                    it.remove();
                }
            }
        });
    }

    private static void play(ClientWorld world, LivingEntity target) {
        int i = Config.INSTANCE.killEffect;
        if (i <= 0 || i >= EFFECTS.length) return;
        SimpleParticleType[] types = {null, ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME,
                ParticleTypes.HEART, ParticleTypes.END_ROD, ParticleTypes.TOTEM_OF_UNDYING};
        for (int n = 0; n < 80; n++) {
            world.addParticleClient(types[i], target.getX(), target.getY() + 1, target.getZ(),
                    (Math.random() - 0.5) * 0.5, Math.random() * 0.4, (Math.random() - 0.5) * 0.5);
        }
        world.playSoundClient(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6f, 1.4f);
    }
}
