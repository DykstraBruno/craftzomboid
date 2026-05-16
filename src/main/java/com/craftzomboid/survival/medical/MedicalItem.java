package com.craftzomboid.survival.medical;

import com.craftzomboid.needs.Wound;
import com.craftzomboid.registry.ModEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Marker base for items applicable through BodyDiagramScreen. Holds the
 * treatment kind so the server-side TreatBodyPartPacket handler can pick
 * the right Wound mutation without instanceof chains.
 */
public class MedicalItem extends Item {

    private final TreatmentKind kind;

    public MedicalItem(Properties props, TreatmentKind kind) {
        super(props);
        this.kind = kind;
    }

    public TreatmentKind getKind() {
        return kind;
    }

    /** Whether this item can usefully treat the given wound right now. */
    public boolean isApplicable(Wound wound) {
        return switch (kind) {
            case BANDAGE             -> !wound.isBandaged();
            case STERILIZED_BANDAGE  -> !wound.isBandaged() || !wound.isCleaned();
            case DISINFECTANT        -> !wound.isCleaned();
            case SPLINT              -> wound.getType().isImmobilizing() && !wound.isSplinted();
            case PAINKILLERS         -> true;
            case SUTURE              -> wound.getSeverity() > 0.2f;
        };
    }

    /** Apply the treatment effect onto the wound in place. */
    public void apply(Wound wound) {
        switch (kind) {
            case BANDAGE -> wound.setBandaged(true);
            case STERILIZED_BANDAGE -> { wound.setBandaged(true); wound.setCleaned(true); }
            case DISINFECTANT -> wound.setCleaned(true);
            case SPLINT -> wound.setSplinted(true);
            case PAINKILLERS -> { /* potion effect applied externally */ }
            case SUTURE -> wound.setSeverity(Math.max(0f, wound.getSeverity() - 0.4f));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (kind == TreatmentKind.PAINKILLERS) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide()) {
                player.addEffect(new MobEffectInstance(ModEffects.PAINKILLER.get(), 60 * 20, 0));
            }
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    public enum TreatmentKind {
        BANDAGE,
        STERILIZED_BANDAGE,
        DISINFECTANT,
        SPLINT,
        PAINKILLERS,
        SUTURE
    }
}
