package com.gorp.mg.init;

import com.gorp.mg.blocks.BlockItemBase;
import com.gorp.mg.blocks.gat.GAT;
import com.gorp.mg.blocks.gat.GATContainer;
import com.gorp.mg.blocks.gat.GATTile;
import com.gorp.mg.blocks.spellTable.SpellTable;
import com.gorp.mg.blocks.spellTable.SpellTableContianer;
import com.gorp.mg.entity.projectiles.MagicProjectile;
import com.gorp.mg.item.*;
import com.gorp.mg.item.modules.GoldPlating;
import com.gorp.mg.item.modules.HowliteGem;
import com.gorp.mg.item.modules.LeatherBrace;
import com.gorp.mg.item.modules.StoneBase;
import com.gorp.mg.blocks.spellTable.SpellTableTile;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class RegistryHandler {

    public static final DeferredRegister<Item> ITEMS = new DeferredRegister<>(ForgeRegistries.ITEMS, ModularGauntlets.MOD_ID);
    public static final DeferredRegister<Block> BLOCKS = new DeferredRegister<>(ForgeRegistries.BLOCKS, ModularGauntlets.MOD_ID);
    public static final DeferredRegister<TileEntityType<?>> TILES = new DeferredRegister<>(ForgeRegistries.TILE_ENTITIES, ModularGauntlets.MOD_ID);
    public static final DeferredRegister<ContainerType<?>> CONTAINERS = new DeferredRegister<>(ForgeRegistries.CONTAINERS, ModularGauntlets.MOD_ID);
    public static final DeferredRegister<IRecipeSerializer<?>> RECIPES = new DeferredRegister<>(ForgeRegistries.RECIPE_SERIALIZERS, ModularGauntlets.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = new DeferredRegister<>(ForgeRegistries.ENTITIES, ModularGauntlets.MOD_ID);


    public static void init() {
        ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
        BLOCKS.register(FMLJavaModLoadingContext.get().getModEventBus());
        TILES.register(FMLJavaModLoadingContext.get().getModEventBus());
        CONTAINERS.register(FMLJavaModLoadingContext.get().getModEventBus());
        ENTITIES.register(FMLJavaModLoadingContext.get().getModEventBus());
    }

    @SubscribeEvent
    public static void registerContainers(RegistryEvent.Register<ContainerType<?>> evt) {
        IForgeRegistry<ContainerType<?>> r = evt.getRegistry();

        register(r, Registry.ITEM.getKey(GAT_BLOCK_ITEM.get()), GAT_BLOCK_CONTAINER.get());
    }

    public static <V extends IForgeRegistryEntry<V>> void register(IForgeRegistry<V> reg, ResourceLocation name, IForgeRegistryEntry<V> thing) {
        reg.register(thing.setRegistryName(name));
    }

    // Items
    public static final RegistryObject<Item> GAUNTLET = ITEMS.register("gauntlet", Gauntlet::new);

    public static final RegistryObject<Item> LEATHERBRACE = ITEMS.register("leather_brace", LeatherBrace::new);
    public static final RegistryObject<Item> STONEBASE = ITEMS.register("stone_base", StoneBase::new);
    public static final RegistryObject<Item> HOWLITEGEM = ITEMS.register("howlite_gem", HowliteGem::new);
    public static final RegistryObject<Item> GOLDPLATING = ITEMS.register("gold_plating", GoldPlating::new);
    public static final RegistryObject<Item> SPELLPEARL = ITEMS.register("spell_pearl", Pearl::new);



    // Blocks, Block Items, Containers, and Tile Entities
    public static final RegistryObject<Block> GAT_BLOCK = BLOCKS.register("gat", GAT::new);
    public static final RegistryObject<Item> GAT_BLOCK_ITEM = ITEMS.register("gat", () -> new BlockItemBase(GAT_BLOCK.get()));
    public static final RegistryObject<TileEntityType<GATTile>> GAT_TILE = TILES.register("gat_tile", () -> TileEntityType.Builder.create(GATTile::new, GAT_BLOCK.get()).build(null));
    public static final RegistryObject<ContainerType<GATContainer>> GAT_BLOCK_CONTAINER = CONTAINERS.register("gat", () -> IForgeContainerType.create(GATContainer::new));

    public static final RegistryObject<Block> SPELL_TABLE = BLOCKS.register("spell_table", SpellTable::new);
    public static final RegistryObject<Item> SPELL_TABLE_ITEM = ITEMS.register("spell_table", () -> new BlockItemBase(SPELL_TABLE.get()));
    public static final RegistryObject<TileEntityType<SpellTableTile>> SPELL_TABLE_TILE = TILES.register("spell_table_tile", () -> TileEntityType.Builder.create(SpellTableTile::new, SPELL_TABLE.get()).build(null));
    public static final RegistryObject<ContainerType<SpellTableContianer>> SPELL_TABLE_CONTAINER = CONTAINERS.register("spell_table", () -> IForgeContainerType.create(SpellTableContianer::new));


    // Entities
    public static final RegistryObject<EntityType<MagicProjectile>> MAGICPROJECTILE = ENTITIES.register("magic_projectile", () -> EntityType.Builder.<MagicProjectile>create(MagicProjectile::new, EntityClassification.MISC)
            .setTrackingRange(64)
            .setShouldReceiveVelocityUpdates(true)
            .build(""));

}

