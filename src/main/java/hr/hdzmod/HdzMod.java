package hr.hdzmod;

import eu.pb4.trinkets.api.TrinketDropRule;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class HdzMod implements ModInitializer {
    public static final String MOD_ID = "hdzmod";

    public static final ResourceKey<Item> CARD_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "clanska_iskaznica")
    );

    public static final Item CLANSKA_ISKAZNICA = Registry.register(
            BuiltInRegistries.ITEM,
            CARD_KEY,
            new MembershipCardItem(
                    new Item.Properties()
                            .setId(CARD_KEY)
                            .stacksTo(1)
                            .rarity(Rarity.EPIC)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            )
    );

    @Override
    public void onInitialize() {
        // Item and recipe are data-driven. Trinkets Updated reads the custom slot
        // and item tag from this mod's resources.
    }

    private static final class MembershipCardItem extends Item implements TrinketCallback {
        private MembershipCardItem(Properties properties) {
            super(properties);
        }

        @Override
        public TrinketDropRule getDropRule(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
            // Destroy the equipped card on death, even when keepInventory is enabled.
            return TrinketDropRule.DESTROY;
        }

        @Override
        public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
            // Luck I is active only while the card is equipped in its dedicated slot.
            if (!entity.level().isClientSide() && TrinketsApi.canApplyEffects(stack, slot, entity)) {
                entity.addEffect(new MobEffectInstance(MobEffects.LUCK, 60, 0, true, false, true));
            }
        }
    }
}
