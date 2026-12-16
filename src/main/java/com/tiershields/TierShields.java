package com.tiershields;

import java.util.function.UnaryOperator;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Cuatro escudos nuevos. El comportamiento de bloqueo (angulo, delay, sonidos,
 * dano al item) se COPIA del escudo vanilla en vez de reconstruirlo, asi que
 * si Mojang cambia la receta del bloqueo, nosotros cambiamos con ella.
 *
 * Referencia de durabilidad: el escudo vanilla (336) hace de "escudo de hierro",
 * porque se fabrica con un lingote de hierro y es lo mas cercano que hay.
 *   piedra     = 1/3  de hierro  (112)  -> menos que cobre
 *   cobre      = 1/2  de hierro  (168)
 *   hierro     =       base      (336)
 *   diamante   = 1.5x hierro     (504)
 *   netherita  = 2x diamante     (1008)
 */
public class TierShields implements ModInitializer {
    public static final String MOD_ID = "tiershields";

    public static final int IRON_REFERENCE = 336;
    public static final int STONE_DURABILITY     = IRON_REFERENCE / 3;                 // 112
    public static final int COPPER_DURABILITY    = IRON_REFERENCE / 2;                 // 168
    public static final int DIAMOND_DURABILITY   = IRON_REFERENCE + IRON_REFERENCE / 2; // 504
    public static final int NETHERITE_DURABILITY = DIAMOND_DURABILITY * 2;             // 1008

    public static final Item STONE_SHIELD     = register("stone_shield",     STONE_DURABILITY,     p -> p.repairable(ItemTags.STONE_TOOL_MATERIALS));
    public static final Item COPPER_SHIELD    = register("copper_shield",    COPPER_DURABILITY,    p -> p.repairable(Items.COPPER_INGOT));
    public static final Item DIAMOND_SHIELD   = register("diamond_shield",   DIAMOND_DURABILITY,   p -> p.repairable(Items.DIAMOND));
    public static final Item NETHERITE_SHIELD = register("netherite_shield", NETHERITE_DURABILITY, p -> p.repairable(Items.NETHERITE_INGOT));

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(STONE_SHIELD);
            entries.accept(COPPER_SHIELD);
            entries.accept(DIAMOND_SHIELD);
            entries.accept(NETHERITE_SHIELD);
        });
    }

    private static Item register(String name, int durability, UnaryOperator<Item.Properties> extra) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
        Item.Properties props = new Item.Properties().setId(key).durability(durability);
        copyFromVanillaShield(props, DataComponents.BLOCKS_ATTACKS);
        copyFromVanillaShield(props, DataComponents.EQUIPPABLE);
        copyFromVanillaShield(props, DataComponents.BREAK_SOUND);
        props = extra.apply(props);
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(props));
    }

    private static <T> void copyFromVanillaShield(Item.Properties props, DataComponentType<T> type) {
        T value = Items.SHIELD.components().get(type);
        if (value != null) {
            props.component(type, value);
        }
    }
}
