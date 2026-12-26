package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;

/** 前廳：無限的住宅街，每一棟都一樣。離你醒來的那棟越遠，房子忘掉的東西越多：先是門，再來是窗。 */
public final class FrontLayout implements Layout {
    public static final int LOT_X = 32, LOT_Z = 48, G = 40;
    public static final int TABLE_X = 10, TABLE_Z = 30, BED_X = 22, BED_Z = 30;
    private static final int X0 = 6, X1 = 26, Z0 = 18, Z1 = 34, PART = 16;

    private static BlockState s(Block b) { return b.defaultBlockState(); }
    private static BlockState stair(Block b, Direction d) { return s(b).setValue(StairBlock.FACING, d); }
    private static BlockState pane(boolean alongX) {
        return s(Blocks.GLASS_PANE).setValue(alongX ? CrossCollisionBlock.EAST : CrossCollisionBlock.NORTH, true).setValue(alongX ? CrossCollisionBlock.WEST : CrossCollisionBlock.SOUTH, true);
    }

    @Override
    public void column(Writer w, int wx, int wz, long seed) {
        int x = fm(wx, LOT_X), z = fm(wz, LOT_Z), lx = fd(wx, LOT_X), lz = fd(wz, LOT_Z);
        int far = Math.abs(fm(lx + 2, 4) - 2) + Math.abs(lz);
        w.fill(wx, G - 6, G - 1, wz, s(Blocks.DIRT));
        if (z < 8) {                                                        // 馬路
            w.set(wx, G, wz, z == 0 || z == 7 ? s(Blocks.SMOOTH_STONE) : z == 4 && x % 8 < 4 ? s(Blocks.WHITE_CONCRETE) : s(Blocks.GRAY_CONCRETE));
            return;
        }
        boolean path = x >= 11 && x <= 12 && z >= 8 && z < Z0;
        w.set(wx, G, wz, z == 8 || z == 47 || path ? s(Blocks.SMOOTH_STONE) : s(Blocks.GRASS_BLOCK));
        if (z == 8 && x == 1) { w.fill(wx, G + 1, G + 4, wz, s(Blocks.DARK_OAK_FENCE)); w.set(wx, G + 5, wz, s(Blocks.LANTERN)); }
        if (z == 10 && !path || z == 44) w.set(wx, G + 1, wz, s(Blocks.BIRCH_FENCE).setValue(CrossCollisionBlock.WEST, x != 13 || z == 44).setValue(CrossCollisionBlock.EAST, x != 10 || z == 44));
        if (z > 10 && z < 44 && x == 31) w.set(wx, G + 1, wz, s(Blocks.BIRCH_FENCE).setValue(CrossCollisionBlock.NORTH, true).setValue(CrossCollisionBlock.SOUTH, true));
        if (x == 14 && z == 9) { w.set(wx, G + 1, wz, s(Blocks.OAK_FENCE)); w.set(wx, G + 2, wz, s(Blocks.LIGHT_GRAY_WOOL)); }           // 信箱
        tree(w, wx, wz, x - 25, z - 13);
        tree(w, wx, wz, x - 6, z - 40);
        house(w, wx, wz, x, z, far);
    }

    private static void tree(Writer w, int wx, int wz, int dx, int dz) {
        int d = dx * dx + dz * dz;
        if (d > 7) return;
        for (int y = 5; y <= 8; y++) if (d + (y - 6) * (y - 6) * 1.6 < 7.5) w.set(wx, G + y, wz, s(Blocks.OAK_LEAVES).setValue(LeavesBlock.PERSISTENT, true));
        if (d == 0) w.fill(wx, G + 1, G + 6, wz, s(Blocks.OAK_LOG));
    }

    private static void house(Writer w, int wx, int wz, int x, int z, int far) {
        if (x < X0 - 1 || x > X1 + 1 || z < Z0 - 1 || z > Z1 + 1) return;
        int up = Math.min(z - Z0 + 1, Z1 + 1 - z), roof = G + 6 + up;                                  // 屋頂：沿 z 兩邊往中間升
        boolean mid = z == (Z0 + Z1) / 2;
        w.set(wx, roof, wz, mid ? s(Blocks.DEEPSLATE_TILES) : stair(Blocks.DEEPSLATE_TILE_STAIRS, z < (Z0 + Z1) / 2 ? Direction.SOUTH : Direction.NORTH));
        if (x == X0 - 1 && z >= 30 && z <= 32) { w.fill(wx, G + 1, G + 17, wz, s(Blocks.BRICKS)); return; }                          // 煙囪：門後面就是它
        if (x < X0 || x > X1 || z < Z0 || z > Z1) return;
        boolean wx0 = x == X0 || x == X1, wz0 = z == Z0 || z == Z1, corner = wx0 && wz0;
        w.set(wx, G, wz, s(Blocks.OAK_PLANKS));
        w.set(wx, G + 6, wz, s(Blocks.BIRCH_PLANKS));
        if (wx0) w.fill(wx, G + 7, roof - 1, wz, s(Blocks.BIRCH_PLANKS));                              // 山牆
        if (wx0 || wz0) {
            w.fill(wx, G + 1, G + 5, wz, corner ? s(Blocks.QUARTZ_PILLAR) : s(Blocks.BIRCH_PLANKS));
            boolean win = wz0 && (x >= 19 && x <= 22 || x == 14 || x == 8 && z == Z1) || wx0 && z >= 22 && z <= 24;
            if (win && Math.abs(far) < 4) w.fill(wx, G + 2, G + 3, wz, pane(wz0));
            if (z == Z0 && (x == 11 || x == 12) && far < 2) w.fill(wx, G + 1, G + 3, wz, s(Blocks.AIR));
            if (x == X0 && z == 31) { w.set(wx, G + 1, wz, s(ModBlocks.WOODEN_DOOR.get())); w.set(wx, G + 2, wz, s(ModBlocks.WOODEN_DOOR.get())); }     // 地下室
            return;
        }
        if (x == PART) { if (z < 25 || z > 26) w.fill(wx, G + 1, G + 5, wz, s(Blocks.WHITE_TERRACOTTA)); else w.fill(wx, G + 4, G + 5, wz, s(Blocks.WHITE_TERRACOTTA)); return; }
        if (z == 26 && (x == 11 || x == 21)) w.set(wx, G + 5, wz, s(Blocks.LANTERN).setValue(LanternBlock.HANGING, true));
        BlockState top = s(Blocks.SPRUCE_SLAB).setValue(SlabBlock.TYPE, SlabType.TOP);
        if (x >= 10 && x <= 11 && z >= 29 && z <= 31) { w.set(wx, G + 1, wz, top); if (x == 11 && z == 29) w.set(wx, G + 2, wz, s(Blocks.FLOWER_POT)); }
        if (z == 30 && x == 12) w.set(wx, G + 1, wz, stair(Blocks.SPRUCE_STAIRS, Direction.EAST));      // 一個人的椅子
        if (z == 21 && x == 8) w.set(wx, G + 1, wz, stair(Blocks.SPRUCE_STAIRS, Direction.EAST));       // 這一張面對牆壁
        if (x >= 13 && x <= 15 && z == 20) w.set(wx, G + 1, wz, s(Blocks.BOOKSHELF));
        if (z == 30 && (x == 24 || x == 25)) w.set(wx, G + 1, wz, s(Blocks.WHITE_BED).setValue(HorizontalDirectionalBlock.FACING, Direction.EAST).setValue(BedBlock.PART, x == 25 ? BedPart.HEAD : BedPart.FOOT));
        if (x == 25 && z == 28) { w.set(wx, G + 1, wz, top); w.set(wx, G + 2, wz, s(Blocks.POTTED_WHITE_TULIP)); }
        if (x >= 18 && x <= 23 && z >= 22 && z <= 27) w.set(wx, G + 1, wz, s(Blocks.LIGHT_BLUE_CARPET));
        if (x >= 24 && z == 19) w.fill(wx, G + 1, G + 3, wz, s(Blocks.STRIPPED_SPRUCE_WOOD));            // 衣櫃，打不開
    }
}
