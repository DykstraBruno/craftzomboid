package com.craftzomboid.network;

import com.craftzomboid.needs.BodyPart;
import com.craftzomboid.needs.Wound;
import com.craftzomboid.registry.ModCapabilities;
import com.craftzomboid.survival.medical.MedicalItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * C2S: player asked to treat a specific wound using a specific inventory slot.
 * The server resolves the slot to an ItemStack, validates it is a MedicalItem
 * appropriate to the wound, applies the treatment, consumes one count (or
 * one durability point for tools), and lets the next dirty-sync push the
 * updated wound list back.
 */
public final class TreatBodyPartPacket {

    private final BodyPart part;
    private final int woundIndex;
    private final int slot;

    public TreatBodyPartPacket(BodyPart part, int woundIndex, int slot) {
        this.part = part;
        this.woundIndex = woundIndex;
        this.slot = slot;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeByte(part.ordinal());
        buf.writeVarInt(woundIndex);
        buf.writeVarInt(slot);
    }

    public static TreatBodyPartPacket decode(FriendlyByteBuf buf) {
        BodyPart p = BodyPart.values()[buf.readByte() & 0xFF];
        int idx = buf.readVarInt();
        int slot = buf.readVarInt();
        return new TreatBodyPartPacket(p, idx, slot);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer sp = c.getSender();
            if (sp == null) return;
            ItemStack stack = sp.getInventory().getItem(slot);
            if (!(stack.getItem() instanceof MedicalItem med)) return;

            sp.getCapability(ModCapabilities.BODY_HEALTH).ifPresent(body -> {
                Wound wound = body.getWound(part, woundIndex);
                if (wound == null) return;
                if (!med.isApplicable(wound)) return;

                med.apply(wound);
                consumeOne(sp, stack);
                body.markDirty();
            });
        });
        c.setPacketHandled(true);
    }

    private static void consumeOne(ServerPlayer sp, ItemStack stack) {
        if (stack.isDamageableItem()) {
            stack.hurtAndBreak(1, sp, p -> p.broadcastBreakEvent(sp.getUsedItemHand()));
        } else {
            stack.shrink(1);
        }
    }
}
