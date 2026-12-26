package org.betterx.betternether.gametest;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.TieredItem;
import net.minecraft.tags.TagKey;
import org.betterx.bclib.config.Configs;
import org.betterx.bclib.config.WoodenContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.Container;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import org.betterx.betternether.blocks.BlockLucisMushroom;
import org.betterx.betternether.blocks.BNRenderLayer;
import org.betterx.bclib.api.v2.generator.BiomePicker;
import org.betterx.bclib.api.v2.levelgen.biomes.BCLBiome;
import org.betterx.bclib.api.v2.levelgen.biomes.BiomeAPI;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.betterx.betternether.config.FarmersDelightConfig;
import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.betternether.registry.NetherGameRules;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

public final class BetterNetherGameTests implements FabricGameTest {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void farmersDelightCabinetsAndKnivesLoadInGame(GameTestHelper helper) {
        var level = helper.getLevel();
        var cabinetId = ResourceLocation.tryParse("betternether:stalagnate_cabinet");
        var knifeId = ResourceLocation.tryParse("betternether:cincinnasite_knife");
        boolean installed = (FarmersDelightConfig.isEnabled() && FabricLoader.getInstance().isModLoaded("farmersdelight"));
        var cabinet = BuiltInRegistries.BLOCK.getOptional(cabinetId);
        var knife = BuiltInRegistries.ITEM.getOptional(knifeId);
        helper.assertTrue(cabinet.isPresent() == installed && knife.isPresent() == installed,
                "Farmer's Delight entries must follow the installed mod");
        for (var itemId : java.util.List.of(cabinetId, knifeId)) {
            var recipeId = itemId.withPath("compat/farmersdelight/" + itemId.getPath());
            helper.assertTrue(level.getServer().getRecipeManager().byKey(recipeId).isPresent() == installed,
                    "Wrong availability of " + recipeId);
        }
        if (installed) {
            var pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, cabinet.orElseThrow());
            helper.assertTrue(level.getBlockState(helper.absolutePos(pos)).is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE),
                    "The Farmer's Delight cabinet must be mineable with an axe");
            var blockEntity = level.getBlockEntity(helper.absolutePos(pos));
            helper.assertTrue(blockEntity instanceof Container && blockEntity.getType().isValid(level.getBlockState(helper.absolutePos(pos))),
                    "The Farmer's Delight cabinet block entity must support the new block");
            var storage = (Container) blockEntity;
            storage.setItem(0, new ItemStack(net.minecraft.world.item.Items.STICK, 3));
            helper.assertTrue(storage.getItem(0).getCount() == 3, "Cabinet must store its inventory");
            var stack = new ItemStack(knife.orElseThrow());
            var knives = TagKey.create(Registries.ITEM, ResourceLocation.tryParse("c:tools/knives"));
            helper.assertTrue(stack.is(knives) && stack.isDamageableItem(), "The knife must support durability and cutting recipes");
        }
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void vanillaBackportSpearsAreOptional(GameTestHelper helper) {
        var level = helper.getLevel();
        var id = ResourceLocation.tryParse("betternether:cincinnasite_spear");
        boolean installed = FabricLoader.getInstance().isModLoaded("vanillabackport");
        var spear = BuiltInRegistries.ITEM.getOptional(id);
        var recipeId = ResourceLocation.tryParse("betternether:compat/vanillabackport/cincinnasite_spear");
        var recipe = level.getRecipeManager().byKey(recipeId);
        helper.assertTrue(spear.isPresent() == installed, "Spear must be registered only with Vanilla Backport");
        helper.assertTrue(recipe.isPresent() == installed, "Spear recipe must load only with Vanilla Backport");
        if (installed) {
            var stack = new ItemStack(spear.orElseThrow());
            var spearTag = TagKey.create(Registries.ITEM, ResourceLocation.tryParse("minecraft:spears"));
            helper.assertTrue(stack.is(spearTag) && stack.getItem() instanceof TieredItem,
                    "The new item must be a tiered spear");
            var stockSpear = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse("minecraft:iron_spear"));
            helper.assertTrue(stockSpear.isPresent() && stack.getUseAnimation() == new ItemStack(stockSpear.orElseThrow()).getUseAnimation(),
                    "The new item must use the same charging animation as Vanilla Backport's iron spear");
            var result = recipe.orElseThrow().getResultItem(level.registryAccess());
            helper.assertTrue(result.is(stack.getItem()), "The recipe must produce the new spear");
        }
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void giantTreeRulesHaveUpstreamDefaults(GameTestHelper helper) {
        helper.assertTrue(helper.getLevel().getGameRules().getBoolean(NetherGameRules.GROW_LARGE_WILLOWS),
                "Large willows should be enabled by default");
        helper.assertTrue(!helper.getLevel().getGameRules().getBoolean(NetherGameRules.GROW_LARGE_ANCHOR_TREES),
                "Large anchor trees should be disabled by default");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void netherRedstoneRequiresIronLevelTool(GameTestHelper helper) {
        BlockState state = NetherBlocks.NETHER_REDSTONE_ORE.defaultBlockState();
        helper.assertTrue(new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(state),
                "Iron pickaxe is not accepted for Nether Redstone Ore");
        helper.assertTrue(!new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(state),
                "Stone pickaxe incorrectly mines Nether Redstone Ore");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void woodenContentConfigurationAppliesToLoadedRecipes(GameTestHelper helper) {
        var config = Configs.MAIN_CONFIG;
        var recipes = helper.getLevel().getServer().getRecipeManager();
        var checks = java.util.Map.of(
                "stalagnate_chair", config.woodenFurniture(),
                "stalagnate_chest", config.woodenUtilityBlocks(),
                "warped_chest", config.woodenUtilityBlocks() && config.vanillaWoodenUtilityBlocks(),
                "stalagnate_planks", true
        );
        checks.forEach((name, enabled) -> {
            var id = ResourceLocation.tryParse("betternether:" + name);
            var item = BuiltInRegistries.ITEM.getOptional(id).orElseThrow();
            helper.assertTrue(item instanceof BlockItem, "Saved block item was unregistered: " + id);
            helper.assertTrue(WoodenContent.visibleInCreative(item) == enabled, "Wrong creative visibility: " + id);
            helper.assertTrue(recipes.byKey(id).isPresent() == enabled,
                    "Wrong availability in the live recipe manager: " + id);
        });
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    public void woodenChestsTransferItemsThroughHoppers(GameTestHelper helper) {
        var chest = BuiltInRegistries.BLOCK.stream()
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).toString().equals("betternether:stalagnate_chest"))
                .findFirst().orElseThrow(() -> new AssertionError("Missing stalagnate_chest"));
        var hopperPos = new BlockPos(1, 1, 1);
        var sourcePos = hopperPos.above();
        var destinationPos = hopperPos.below();
        helper.setBlock(destinationPos, chest);
        helper.setBlock(hopperPos, Blocks.HOPPER);
        helper.setBlock(sourcePos, chest);
        var level = helper.getLevel();
        var source = level.getBlockEntity(helper.absolutePos(sourcePos));
        var destination = level.getBlockEntity(helper.absolutePos(destinationPos));
        helper.assertTrue(source instanceof Container && destination instanceof Container,
                "Both wooden chests must have a container block entity");
        var input = (Container) source;
        var output = (Container) destination;
        input.setItem(0, new ItemStack(Items.STICK, 3));
        helper.succeedWhen(() -> {
            helper.assertTrue(input.isEmpty(), "Hopper did not extract all items from the wooden chest");
            var stack = output.getItem(0);
            helper.assertTrue(stack.is(Items.STICK) && stack.getCount() == 3,
                    "Hopper did not insert exactly three sticks into the wooden chest");
            var pos = helper.absolutePos(destinationPos);
            var restored = BlockEntity.loadStatic(pos, level.getBlockState(pos),
                    destination.saveWithFullMetadata());
            helper.assertTrue(restored instanceof Container, "Saved wooden chest did not load as a container");
            var savedStack = ((Container) restored).getItem(0);
            helper.assertTrue(savedStack.is(Items.STICK) && savedStack.getCount() == 3,
                    "Wooden chest lost its inventory after saving and loading");
        });
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    public void wartedFlyingPigDropsWartOnce(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        var type = org.betterx.betternether.registry.NetherEntities.FLYING_PIG.type();
        var pig = helper.spawn(type, pos);
        pig.setWarted(true);
        pig.setNoAi(true);
        pig.hurt(helper.getLevel().damageSources().generic(), 1000);
        helper.succeedWhen(() -> {
            var area = new net.minecraft.world.phys.AABB(helper.absolutePos(pos)).inflate(3);
            var wartStacks = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    area, item -> item.getItem().is(Items.NETHER_WART));
            helper.assertTrue(wartStacks.size() == 1, "Expected one wart item entity, got " + wartStacks.size());
            int wartCount = wartStacks.get(0).getItem().getCount();
            helper.assertTrue(wartCount > 0 && wartCount <= 3, "Expected 1–3 nether wart, got " + wartCount);
        });
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    public void dimensionUsesMultipleModBiomes(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        helper.assertTrue(level != null, "Missing Nether dimension");
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var sampler = level.getChunkSource().randomState().sampler();
        var observed = new java.util.TreeSet<net.minecraft.resources.ResourceLocation>();
        for (int quartX = -512; quartX <= 512; quartX += 32) {
            for (int quartZ = -512; quartZ <= 512; quartZ += 32) {
                source.getNoiseBiome(quartX, 16, quartZ, sampler).unwrapKey().map(net.minecraft.resources.ResourceKey::location)
                        .filter(id -> id.getNamespace().equals("betternether")).ifPresent(observed::add);
            }
        }
        helper.assertTrue(observed.size() >= 3, "Expected distinct BetterNether biomes from the active generator, got " + observed);
        org.slf4j.LoggerFactory.getLogger(BetterNetherGameTests.class).info("Active Nether biome resolver selected {} mod biomes", observed.size());
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    public void packagedRecipesAndLootTablesLoad(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var recipes = net.minecraft.resources.FileToIdConverter.json("recipes");
        var recipeIds = recipes.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betternether"))
                .map(recipes::fileToId)
                .filter(id -> (FarmersDelightConfig.isEnabled() && FabricLoader.getInstance().isModLoaded("farmersdelight")) || !id.getPath().startsWith("compat/farmersdelight/"))
                .filter(id -> FabricLoader.getInstance().isModLoaded("vanillabackport") || !id.getPath().startsWith("compat/vanillabackport/"))
                .filter(WoodenContent::generatedRecipeEnabled)
                .sorted()
                .toList();
        var lootTables = net.minecraft.resources.FileToIdConverter.json("loot_tables");
        var lootIds = lootTables.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betternether"))
                .map(lootTables::fileToId)
                .filter(id -> (FarmersDelightConfig.isEnabled() && FabricLoader.getInstance().isModLoaded("farmersdelight")) || !id.getPath().endsWith("_cabinet"))
                .sorted()
                .toList();
        if (recipeIds.isEmpty() || lootIds.isEmpty()) {
            throw new AssertionError("Expected the mod's recipes and loot tables in the active data packs");
        }
        var loadedLoot = server.getLootData().getKeys(net.minecraft.world.level.storage.loot.LootDataType.TABLE);
        var missingRecipes = recipeIds.stream().filter(id -> server.getRecipeManager().byKey(id).isEmpty()).toList();
        var missingLoot = lootIds.stream().filter(id -> !loadedLoot.contains(id)).toList();
        if (!missingRecipes.isEmpty() || !missingLoot.isEmpty()) {
            throw new AssertionError("Packaged data failed to load. Recipes: " + missingRecipes + ", loot tables: " + missingLoot);
        }
        org.slf4j.LoggerFactory.getLogger(BetterNetherGameTests.class).info("Loaded all {} mod recipes and {} loot tables", recipeIds.size(), lootIds.size());
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void onlyBedHeadsAreVillagerHomes(GameTestHelper helper) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (boolean occupied : new boolean[]{false, true}) {
                var bed = Blocks.RED_BED.defaultBlockState()
                        .setValue(BedBlock.FACING, direction)
                        .setValue(BedBlock.OCCUPIED, occupied);
                var head = bed.setValue(BedBlock.PART, BedPart.HEAD);
                var foot = bed.setValue(BedBlock.PART, BedPart.FOOT);
                helper.assertTrue(PoiTypes.forState(head).filter(type -> type.is(PoiTypes.HOME)).isPresent(),
                        "Villagers must be able to claim the head of the bed");
                helper.assertTrue(PoiTypes.forState(foot).filter(type -> type.is(PoiTypes.HOME)).isEmpty(),
                        "Villagers must never claim the foot of the bed");
            }
        }
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void biomePickerSelectsNewBiomeWithoutAnExplicitRebuild(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var picker = new BiomePicker(registry);
        var random = new WorldgenRandom(new LegacyRandomSource(42L));
        helper.assertTrue(picker.getBiome(random).key.equals(Biomes.THE_VOID),
                "An empty picker should use the existing void biome");
        picker.addBiome(new BCLBiome(Biomes.NETHER_WASTES.location(), BiomeAPI.BiomeType.NETHER));
        helper.assertTrue(picker.getBiome(random).key.equals(Biomes.NETHER_WASTES),
                "The first lookup must use the newly added valid biome");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void boneMealIsAcceptedByNetherrackMoss(GameTestHelper helper) {
        var pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, NetherBlocks.NETHERRACK_MOSS);
        helper.setBlock(pos.above(), Blocks.AIR);
        var stack = new ItemStack(Items.BONE_MEAL);
        helper.assertTrue(BoneMealItem.growCrop(stack, helper.getLevel(), helper.absolutePos(pos)),
                "Netherrack Moss must accept bone meal on the server");
        helper.assertTrue(stack.isEmpty(), "Applying bone meal must consume one item");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void lucisMushroomUsesCutout(GameTestHelper helper) {
        var mushroom = (BlockLucisMushroom) NetherBlocks.LUCIS_MUSHROOM;
        helper.assertTrue(mushroom.getRenderLayer() == BNRenderLayer.CUTOUT,
                "Transparent Lucis Mushroom textures must use the cutout layer");
        helper.assertTrue(!mushroom.defaultBlockState().canOcclude(), "Lucis Mushroom must not cull supporting faces");
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void biomeConfigKeepsDisabledBiomes(GameTestHelper helper) {
        try {
            org.betterx.betternether.config.BiomeConfigMigrationTest.run();
        } catch (java.io.IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
        helper.succeed();
    }
}
