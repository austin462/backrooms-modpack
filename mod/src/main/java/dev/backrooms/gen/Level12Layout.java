package dev.backrooms.gen;

import dev.backrooms.ModBlocks;

import static dev.backrooms.gen.G.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 12「矩陣」（依 Wiki 描述）：
 * - 主房間：一個小小的、明亮的白色房間，只有一張桌子、一把椅子，和一扇鎖著的門
 * - 房間的角落通往外面「無限的白色深淵」（亮度由維度類型 bright 提供，沒有可見的光源）
 * - 外面散落著各種隨機、老舊、被打壞的家具：燈具、椅子、桌子、抽屜……有些已經陷進地板一半
 * - 離桌椅越遠，情況就越糟：家具越來越多、越來越亂
 * - 外面也有跟主房間一樣的門
 */
public class Level12Layout implements Layout {
    static final int F = FLOOR, REGION = 160, ROOM = 9, CEIL = F + 140;
    static final String ID = "level_12";
    final BlockState white = ModBlocks.st(ModBlocks.VOID_WHITE);
    final BlockState air = Blocks.AIR.defaultBlockState();

    private static final int C0 = (REGION - ROOM) / 2;

    public static boolean inRoom(int x, int z) {
        int lx = fm(x, REGION) - C0, lz = fm(z, REGION) - C0;
        return lx >= 0 && lz >= 0 && lx < ROOM && lz < ROOM;
    }

    /** 這一帶主房間的那扇門。 */
    public static net.minecraft.core.BlockPos roomDoor(int x, int z) {
        return new net.minecraft.core.BlockPos(fd(x, REGION) * REGION + C0 + ROOM / 2, F + 1, fd(z, REGION) * REGION + C0);
    }

    /** 你總是在主房間裡醒來。 */
    @Override
    public net.minecraft.core.BlockPos spawn(int x, int z, long seed) { return roomDoor(x, z).offset(2, 0, 3); }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION), lz = fm(z, REGION);
        int c0 = (REGION - ROOM) / 2, c1 = c0 + ROOM - 1;   // 主房間
        w.set(x, F - 1, z, white);
        w.set(x, F, z, white);
        w.set(x, CEIL, z, white);
        w.set(x, CEIL + 1, z, white);

        if (lx >= c0 && lx <= c1 && lz >= c0 && lz <= c1) { room(w, x, z, lx - c0, lz - c0, seed); return; }

        // 白色深淵：離主房間越遠，家具越多、越亂
        int dx = Math.max(Math.abs(lx - (c0 + 4)) - 4, 0), dz = Math.max(Math.abs(lz - (c0 + 4)) - 4, 0);
        double dist = Math.sqrt(dx * dx + dz * dz);
        double density = dist < 24 ? 0 : Math.min(0.03, (dist - 24) * 0.0005);
        double r = u(seed, x, z, 1);
        if (r >= density) return;
        boolean sunk = u(seed, x, z, 2) < 0.35;   // 陷進地板一半
        int y = sunk ? F : F + 1;
        Direction d = Direction.from2DDataValue(ri(seed, x, z, 3, 4));
        switch (ri(seed, x, z, 4, 9)) {
            case 0 -> w.set(x, y, z, ModBlocks.more("seat_wood").setValue(dev.backrooms.block.SeatBlock.FACING, d));       // 椅子
            case 1 -> w.set(x, y, z, ModBlocks.more("table_wood")); // 桌子
            case 2 -> w.set(x, y, z, Blocks.BARREL.defaultBlockState());                                          // 抽屜
            case 3 -> w.set(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));   // 燈具
            case 4 -> w.set(x, y, z, Blocks.BOOKSHELF.defaultBlockState());
            case 5 -> w.set(x, y, z, Blocks.STRIPPED_OAK_LOG.defaultBlockState());
            case 6 -> w.set(x, y, z, Blocks.SPRUCE_TRAPDOOR.defaultBlockState());
            case 7 -> w.set(x, y, z, Blocks.CHISELED_BOOKSHELF.defaultBlockState());
            default -> {
                // 跟主房間一樣的門，孤零零地立在白色裡
                BlockState door = Exits.styled(ID, "wooden");
                if (door != null && !sunk && dist > 6) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, white); }
            }
        }
    }

    /** 主房間：9x9，四個角落是開的。 */
    void room(Writer w, int x, int z, int ox, int oz, long seed) {
        boolean edge = ox == 0 || oz == 0 || ox == ROOM - 1 || oz == ROOM - 1;
        boolean corner = (ox <= 1 || ox >= ROOM - 2) && (oz <= 1 || oz >= ROOM - 2);
        w.set(x, F + 5, z, white);
        if (edge && !corner) {
            if (oz == 0 && ox == ROOM / 2) {            // 那扇鎖著的門
                BlockState door = Exits.styled(ID, "wooden");
                w.fill(x, F + 1, F + 2, z, door != null ? door : white);
                w.fill(x, F + 3, F + 4, z, white);
                return;
            }
            w.fill(x, F + 1, F + 4, z, white);
            return;
        }
        if (edge) { w.fill(x, F + 3, F + 4, z, white); return; }   // 角落的開口
        if (ox == 4 && oz == 4) w.set(x, F + 1, z, ModBlocks.more("table_wood"));
        if (ox == 4 && oz == 5) w.set(x, F + 1, z, ModBlocks.more("seat_wood").setValue(dev.backrooms.block.SeatBlock.FACING, Direction.NORTH));
    }
}
