package spearswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class SpearSwap implements ClientModInitializer {
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("spearswap", "main"));
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.spearswap.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("Spear Swap: " + (enabled ? "ON" : "OFF")), true);
                }
            }
        });
    }

    public static void afterStab() {
        Minecraft client = Minecraft.getInstance();
        Player me = client.player;
        if (!enabled || me == null || client.level == null || !aimingAtPlayer(client, me)) return;

        Inventory inventory = me.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            if (inventory.getItem(slot).is(Items.MACE)) {
                inventory.setSelectedSlot(slot);
                return;
            }
        }
    }

    // Is a player within spear jab reach (2 to 4.5 blocks) on the crosshair, with no wall between?
    private static boolean aimingAtPlayer(Minecraft client, Player me) {
        Vec3 eye = me.getEyePosition();
        Vec3 end = eye.add(me.getLookAngle().scale(4.5));
        HitResult wall = client.level.clip(new ClipContext(
                eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, me));
        double wallDistance = wall.getLocation().distanceTo(eye);

        for (Player other : client.level.players()) {
            if (other == me || other.isSpectator() || !other.isAlive()) continue;
            var hit = other.getBoundingBox().inflate(0.125).clip(eye, end);
            if (hit.isEmpty()) continue;
            double distance = hit.get().distanceTo(eye);
            if (distance >= 2.0 && distance <= wallDistance) return true;
        }
        return false;
    }
}
