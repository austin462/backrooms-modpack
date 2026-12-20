package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 4「廢棄辦公室」（依 Wiki 描述）：
 * - 空置的辦公大樓，幾乎沒有家具；有些房間有窗戶，但大多被完全塗黑（沒塗黑的窗戶被認為是陷阱）
 * - 散落著飲水機、自動販賣機和裝著杏仁水的噴水池；燈光充足、相對安全
 * - 巨構：約 18% 的 96x96 區域是辦公大樓的中庭：40 格高、四層環狀陽台、空中走廊、梯子
 */
public class Level4Layout extends RoomsLayout {
    static final int REGION = 96, A0 = 16, A1 = 79, TOP = F + 41;
    final BlockState blackWindow = Blocks.BLACK_STAINED_GLASS.defaultBlockState();
    final BlockState clearWindow = Blocks.GLASS.defaultBlockState();
    final BlockState lobbyFloor = Blocks.SMOOTH_QUARTZ.defaultBlockState();
    final BlockState railing = Blocks.WHITE_STAINED_GLASS.defaultBlockState();
    final BlockState carpet = ModBlocks.OFFICE_CARPET.get().defaultBlockState();
    final BlockState tile = ModBlocks.CEILING_TILE.get().defaultBlockState();
    final BlockState lamp = ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState();

    public Level4Layout() {
        super("level_4", 14, 4, ModBlocks.OFFICE_CARPET.get().defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(),
                ModBlocks.CEILING_TILE.get().defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
        openChance = 0.6; missingChance = 0.3; lightStep = 4; lightChance = 0.9; doorChance = 0.08; chestChance = 0.02;
    }

    boolean atrium(long seed, int x, int z) {
        int lx = fm(x, REGION), lz = fm(z, REGION);
        return u(seed, fd(x, REGION), fd(z, REGION), 60) < 0.18 && lx >= A0 && lx <= A1 && lz >= A0 && lz <= A1;
    }

    @Override
    protected BlockState wallAt(int x, int y, int z, long seed, long segment) {
        if (y == F + 1) return Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
        // 窗戶：大多被塗黑；極少數是透明的（陷阱）
        if ((segment & 7) < 3 && (y == F + 2 || y == F + 3) && fm(x + z, 3) != 0)
            return u(seed, x, z, 61) < 0.03 ? clearWindow : blackWindow;
        return wall;
    }

    @Override
    protected void decorate(Writer w, int x, int z, int ox, int oz, int cx, int cz, long seed) {
        if (ox == cell - 2 && oz == 2) {
            double r = u(seed, cx, cz, 62);
            if (r < 0.05) w.set(x, F + 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3)); // 噴水池（杏仁水）
            else if (r < 0.08) { w.set(x, F + 1, z, Blocks.IRON_BLOCK.defaultBlockState()); w.set(x, F + 2, z, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState()); } // 飲水機
            else if (r < 0.10) { w.set(x, F + 1, z, Blocks.RED_CONCRETE.defaultBlockState()); w.set(x, F + 2, z, Blocks.GLASS.defaultBlockState()); w.set(x, F + 3, z, Blocks.RED_CONCRETE.defaultBlockState()); } // 自動販賣機
        }
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        if (atrium(seed, x, z)) { atriumColumn(w, x, z, seed); return; }
        super.column(w, x, z, seed);
        boolean ring = atrium(seed, x + 1, z) || atrium(seed, x - 1, z) || atrium(seed, x, z + 1) || atrium(seed, x, z - 1);
        if (ring) w.fill(x, F + height + 1, TOP, z, wall);
    }

    void atriumColumn(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION) - A0, lz = fm(z, REGION) - A0;   // 0..63
        int dx = Math.min(lx, 63 - lx), dz = Math.min(lz, 63 - lz), d = Math.min(dx, dz);
        w.set(x, F - 1, z, wall);
        w.set(x, F, z, lobbyFloor);
        w.set(x, TOP, z, fm(lx, 4) == 2 && fm(lz, 4) == 2 ? lamp : tile);
        w.set(x, TOP + 1, z, wall);

        // 牆邊的梯子（每邊兩支），貫穿所有陽台
        boolean ladderSpot = d == 0 && (fm(dx == 0 ? lz : lx, 32) == 12);
        if (ladderSpot) {
            Direction face = lx == 0 ? Direction.EAST : lx == 63 ? Direction.WEST : lz == 0 ? Direction.SOUTH : Direction.NORTH;
            w.fill(x, F + 1, F + 33, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, face));
            return;
        }
        // 四層環狀陽台
        if (d < 6) {
            for (int y = F + 8; y <= F + 32; y += 8) {
                w.set(x, y, z, d == 2 && fm(lx + lz, 4) == 0 ? lamp : carpet);
                if (d == 5) w.set(x, y + 1, z, railing);
            }
            return;
        }
        // 空中走廊（F+16），十字交叉
        boolean bx = lz >= 30 && lz <= 33, bz = lx >= 30 && lx <= 33;
        if (bx || bz) {
            w.set(x, F + 16, z, carpet);
            if ((bx && !bz && (lz == 30 || lz == 33)) || (bz && !bx && (lx == 30 || lx == 33))) w.set(x, F + 17, z, railing);
        }
        // 柱子（2x2），中段有燈
        if (fm(lx, 16) <= 1 && fm(lz, 16) <= 1 && !(bx || bz)) {
            for (int y = F + 1; y < TOP; y++) w.set(x, y, z, fm(y - F, 8) == 6 ? lamp : wall);
            return;
        }
        // 大廳裡的電梯（出口）
        if (d == 6 && fm(dx == 6 ? lz : lx, 24) == 7 && u(seed, x, z, 63) < 0.5) {
            BlockState door = Exits.door(id, h(seed, x, z, 64));
            if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
        }
    }
}
