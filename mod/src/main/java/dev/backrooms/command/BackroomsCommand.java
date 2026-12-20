package dev.backrooms.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.backrooms.BackroomsMod;
import dev.backrooms.Levels;
import dev.backrooms.Noclip;
import dev.backrooms.Sanity;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * /backrooms info                列出這一層的出口（所有人都能用）
 * /backrooms go <層|home>        傳送（測試用）
 * /backrooms noclip              立刻隨機切出
 * /backrooms sanity <0-100>      設定理智值
 * /backrooms map <層> <半徑區塊> <y>   把真正生成的地形畫成俯視圖 PNG
 * /backrooms slice <層> <長度> <z>     側面剖面圖 PNG
 */
@EventBusSubscriber(modid = BackroomsMod.MODID)
public final class BackroomsCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("backrooms")
                // 所有人都能用：再看一次這一層的出口說明
                .then(Commands.literal("info").executes(c -> {
                    var p = c.getSource().getPlayerOrException();
                    dev.backrooms.graph.ExitInfo.send(p, p.level().dimension());
                    return 1;
                }))
                .then(Commands.literal("go").requires(s -> s.hasPermission(2)).then(Commands.argument("level", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(levelNames(true), b))
                        .executes(BackroomsCommand::go)))
                .then(Commands.literal("threshold").requires(s -> s.hasPermission(2)).then(Commands.argument("level", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(levelNames(false), b))
                        .executes(c -> {
                            Levels.Info info = find(StringArgumentType.getString(c, "level"));
                            ServerLevel lvl = c.getSource().getServer().getLevel(info.key());
                            var gen = (dev.backrooms.gen.BackroomsChunkGenerator) lvl.getChunkSource().getGenerator();
                            long seed = gen.seed(lvl.getChunkSource().randomState());
                            StringBuilder sb = new StringBuilder("Thresholds:");
                            for (int mx = -1; mx <= 1; mx++) for (int mz = -1; mz <= 1; mz++) {
                                int[] s = dev.backrooms.gen.ThresholdOverlay.start(seed, mx, mz);
                                if (s != null) sb.append(" [").append(s[0]).append(", ").append(s[1] + 1).append("]");
                            }
                            c.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                            return 1;
                        })))
                .then(Commands.literal("noclip").requires(s -> s.hasPermission(2)).executes(c -> {
                    Noclip.randomJump(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("sanity").requires(s -> s.hasPermission(2)).then(Commands.argument("value", FloatArgumentType.floatArg(0, 100))
                        .executes(c -> {
                            Sanity.set(c.getSource().getPlayerOrException(), FloatArgumentType.getFloat(c, "value"));
                            return 1;
                        })))
                .then(Commands.literal("map").requires(s -> s.hasPermission(2)).then(Commands.argument("level", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(levelNames(false), b))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 64))
                                .then(Commands.argument("y", IntegerArgumentType.integer(0, 255))
                                        .executes(BackroomsCommand::map)))))
                .then(Commands.literal("slice").requires(s -> s.hasPermission(2)).then(Commands.argument("level", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(levelNames(false), b))
                        .then(Commands.argument("length", IntegerArgumentType.integer(16, 1024))
                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                        .executes(BackroomsCommand::slice))))));
    }

    private static java.util.List<String> levelNames(boolean home) {
        var list = new java.util.ArrayList<String>();
        Levels.ALL.forEach(i -> list.add(i.id()));
        if (home) list.add("home");
        return list;
    }

    private static Levels.Info find(String name) {
        for (Levels.Info i : Levels.ALL) if (i.id().equals(name)) return i;
        return null;
    }

    private static int go(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        String name = StringArgumentType.getString(c, "level");
        var player = c.getSource().getPlayerOrException();
        if (name.equals("home")) { Noclip.sendHome(player); return 1; }
        Levels.Info info = find(name);
        if (info == null) { c.getSource().sendFailure(Component.literal("Unknown level " + name)); return 0; }
        Noclip.sendTo(player, info);
        return 1;
    }

    private static int map(CommandContext<CommandSourceStack> c) {
        Levels.Info info = find(StringArgumentType.getString(c, "level"));
        if (info == null) return 0;
        ServerLevel level = c.getSource().getServer().getLevel(info.key());
        int r = IntegerArgumentType.getInteger(c, "radius");
        int y0 = IntegerArgumentType.getInteger(c, "y");
        int size = r * 32;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int cx = -r; cx < r; cx++) for (int cz = -r; cz < r; cz++) {
            ChunkAccess chunk = level.getChunk(cx, cz);
            for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
                int x = cx * 16 + lx, z = cz * 16 + lz;
                int rgb = 0;
                BlockState at = chunk.getBlockState(p.set(x, y0, z));
                if (!at.isAir()) {
                    rgb = shade(at.getMapColor(level, p).col, 1.0f);
                } else {
                    for (int y = y0 - 1; y > y0 - 80 && y >= 0; y--) {
                        BlockState s = chunk.getBlockState(p.set(x, y, z));
                        if (!s.isAir()) {
                            rgb = shade(s.getMapColor(level, p).col, 0.62f - (y0 - y) * 0.006f);
                            break;
                        }
                    }
                }
                img.setRGB(x + size / 2, z + size / 2, rgb);
            }
        }
        return write(c, img, info.id() + "_map_y" + y0);
    }

    private static int slice(CommandContext<CommandSourceStack> c) {
        Levels.Info info = find(StringArgumentType.getString(c, "level"));
        if (info == null) return 0;
        ServerLevel level = c.getSource().getServer().getLevel(info.key());
        int len = IntegerArgumentType.getInteger(c, "length");
        int z = IntegerArgumentType.getInteger(c, "z");
        int hgt = 112;
        BufferedImage img = new BufferedImage(len, hgt, BufferedImage.TYPE_INT_RGB);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < len; i++) {
            int x = i - len / 2;
            ChunkAccess chunk = level.getChunk(x >> 4, z >> 4);
            for (int y = 0; y < hgt; y++) {
                BlockState s = chunk.getBlockState(p.set(x, y, z));
                int rgb = s.isAir() ? 0x101010 : shade(s.getMapColor(level, p).col, 1f);
                img.setRGB(i, hgt - 1 - y, rgb);
            }
        }
        return write(c, img, info.id() + "_slice_z" + z);
    }

    private static int shade(int rgb, float f) {
        f = Math.max(0.15f, Math.min(1f, f));
        int r = (int) (((rgb >> 16) & 0xFF) * f), g = (int) (((rgb >> 8) & 0xFF) * f), b = (int) ((rgb & 0xFF) * f);
        return (r << 16) | (g << 8) | b;
    }

    private static int write(CommandContext<CommandSourceStack> c, BufferedImage img, String name) {
        try {
            File dir = new File("backrooms_maps");
            dir.mkdirs();
            File out = new File(dir, name + ".png");
            ImageIO.write(img, "png", out);
            c.getSource().sendSuccess(() -> Component.literal("Wrote " + out.getAbsolutePath()), false);
            return 1;
        } catch (Exception e) {
            c.getSource().sendFailure(Component.literal("Failed: " + e));
            return 0;
        }
    }

    private BackroomsCommand() {}
}
