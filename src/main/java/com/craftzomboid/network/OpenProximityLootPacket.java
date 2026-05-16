package com.craftzomboid.network;

import com.craftzomboid.survival.proximity.ProximityLootMenu;
import com.craftzomboid.survival.proximity.ProximityLootScanner;
import com.craftzomboid.survival.proximity.ProximityLootScanner.Result;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * C2S "scan around me and open the combined loot menu". Trip via keybind.
 * Server scans, builds the menu, and uses NetworkHooks.openScreen to send
 * the row count through the menu open data buffer so the client constructs
 * a matching-sized placeholder menu.
 */
public final class OpenProximityLootPacket {

    public OpenProximityLootPacket() {}
    public void encode(FriendlyByteBuf buf) {}
    public static OpenProximityLootPacket decode(FriendlyByteBuf buf) { return new OpenProximityLootPacket(); }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer sp = c.getSender();
            if (sp == null) return;
            Result scan = ProximityLootScanner.scan(sp.level(), sp.blockPosition());
            if (scan.isEmpty()) {
                sp.displayClientMessage(Component.translatable("screen.craftzomboid.proximity_loot.empty"), true);
                return;
            }
            NetworkHooks.openScreen(sp, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("screen.craftzomboid.proximity_loot.title");
                }
                @Nullable
                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
                    return new ProximityLootMenu(id, inv, scan.combined);
                }
            }, buf -> buf.writeVarInt(scan.totalSlots));
        });
        c.setPacketHandled(true);
    }
}
