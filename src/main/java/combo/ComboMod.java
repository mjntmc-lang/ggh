package combo;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Items;

public class ComboMod implements ClientModInitializer {
    public static volatile boolean singleplayer, stunSlam, lunge;

    private static ServerPlayer attacker;
    private static LivingEntity target;
    private static int wait;

    @Override
    public void onInitializeClient() {
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.combo.menu", InputConstants.KEY_G,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("combo", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.gui.setScreen(new ComboScreen());
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            singleplayer = false;
            target = null;
            attacker = null;
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (singleplayer && stunSlam && target == null
                    && player instanceof ServerPlayer sp
                    && entity instanceof LivingEntity living
                    && sp.getMainHandItem().getItem() instanceof AxeItem
                    && (living.isBlocking() || sp.fallDistance > 1.5)) {
                attacker = sp;
                target = living;
                wait = 1; // swap at the end of this tick, mace hits 1 tick later
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // Off as soon as the world is opened to LAN.
            singleplayer = !server.isDedicatedServer() && !server.isPublished();
            if (target == null || --wait > 0) return;
            if (singleplayer && target.isAlive() && attacker.distanceTo(target) < 4.5F) {
                if (attacker.getMainHandItem().getItem() == Items.MACE) {
                    target.invulnerableTime = 0;
                    attacker.attack(target);
                } else if (selectMace()) {
                    wait = 1; // hit next tick, once the mace's stats apply
                    return;
                }
            }
            target = null;
            attacker = null;
        });
    }

    private static boolean selectMace() {
        var inventory = attacker.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            if (inventory.getItem(slot).getItem() != Items.MACE) continue;
            inventory.setSelectedSlot(slot);
            attacker.connection.send(new ClientboundSetHeldSlotPacket(slot));
            return true;
        }
        return false;
    }
}
