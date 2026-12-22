package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 4「廢棄辦公室」，照 Wiki 的照片：清空的辦公樓層——一整片深灰地毯，幾乎什麼都沒有，遠處的牆上有一排窗戶。
 * - 辦公樓層：12 格高，每 48 格才可能有一道牆，很多牆根本不在；窗戶大多塗黑（沒塗黑的是陷阱）
 * - 巨構：將近一半的 256x256 大區中間是中庭，96 格寬、88 格高，七層一模一樣的空陽台
 */
public class Level4Layout extends RoomsLayout {
    static final int FLOOR_H = 12;
    final BlockState blackWindow = Blocks.BLACK_STAINED_GLASS.defaultBlockState();
    final BlockState clearWindow = Blocks.GLASS.defaultBlockState();

    public Level4Layout() {
        super("level_4", 48, FLOOR_H, ModBlocks.OFFICE_CARPET.get().defaultBlockState(), ModBlocks.st(ModBlocks.DRYWALL),
                ModBlocks.CEILING_TILE.get().defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
        openChance = 0.4; missingChance = 0.45; lightStep = 8; lightChance = 0.8; doorChance = 0.35; chestChance = 0.12;
        atriumChance = 0.45; storeys = 6; railing = Blocks.WHITE_STAINED_GLASS.defaultBlockState();
    }

    @Override
    protected BlockState wallAt(int x, int y, int z, long seed, long segment) {
        if (y == F + 1) return ModBlocks.st(ModBlocks.STAINED_DRYWALL);
        int a = fm(x + z, 8);
        if ((segment & 7) < 5 && y >= F + 4 && y <= F + 8 && a >= 3 && a <= 5)
            return u(seed, fd(x + z, 8), segment, 61) < 0.02 ? clearWindow : blackWindow;
        return wall;
    }

    @Override
    protected void decorate(Writer w, int x, int z, int ox, int oz, int cx, int cz, long seed) {
        if (ox == cell - 2 && oz == 2) {
            double r = u(seed, cx, cz, 62);
            if (r < 0.22) w.set(x, F + 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3)); // 噴水池（杏仁水）
            else if (r < 0.34) { w.set(x, F + 1, z, Blocks.IRON_BLOCK.defaultBlockState()); w.set(x, F + 2, z, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState()); } // 飲水機
            else if (r < 0.44) { w.set(x, F + 1, z, Blocks.RED_CONCRETE.defaultBlockState()); w.set(x, F + 2, z, Blocks.GLASS.defaultBlockState()); w.set(x, F + 3, z, Blocks.RED_CONCRETE.defaultBlockState()); } // 自動販賣機
        } else if (ox == 24 && oz == 24 && u(seed, cx, cz, 65) < 0.08) {
            // 整層樓的正中間，孤零零一張椅子
            w.set(x, F + 1, z, Blocks.OAK_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING,
                    Direction.from2DDataValue(ri(seed, cx, cz, 66, 4))));
        }
    }
}
