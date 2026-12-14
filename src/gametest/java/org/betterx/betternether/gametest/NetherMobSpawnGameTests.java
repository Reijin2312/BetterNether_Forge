package org.betterx.betternether.gametest;

import org.betterx.betternether.registry.NetherEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder("betternether")
@PrefixGameTestTemplate(false)
public final class NetherMobSpawnGameTests {
    @GameTest(template = "altar_01")
    public static void hydrogenJellyfishRespectTheLocalSpawnCap(GameTestHelper helper) {
        var level = helper.getLevel();
        var type = NetherEntities.HYDROGEN_JELLYFISH.type();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        List<Entity> spawned = new ArrayList<>();
        try {
            for (int i = 0; i < 24; i++) {
                helper.assertTrue(SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, pos, level.getRandom()),
                        "A natural spawn below the local cap should be allowed");
                var jellyfish = type.create(level);
                helper.assertTrue(jellyfish != null, "Could not create a hydrogen jellyfish");
                jellyfish.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                helper.assertTrue(level.addFreshEntity(jellyfish), "Could not add a hydrogen jellyfish");
                spawned.add(jellyfish);
            }
            helper.assertTrue(!SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, pos, level.getRandom()),
                    "Natural spawning must stop at 24 nearby hydrogen jellyfish");
            spawned.remove(spawned.size() - 1).discard();
            helper.assertTrue(SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, pos, level.getRandom()),
                    "Natural spawning should resume once the count falls below the cap");
        } finally {
            spawned.forEach(Entity::discard);
        }
        helper.succeed();
    }
}
