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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * /backrooms info                翻開手冊（所有人都能用）
 * /backrooms go <層|home>        傳送（測試用）
 * /backrooms noclip              立刻隨機切出
 * /backrooms hunt           馬上試著生一隻這一層的敵對實體
 * /backrooms slip <秒>          現實裡已經過了幾秒（300 起可能掉進後室，900 一定）
 * /backrooms intro              重播開場、重新提醒翻手冊（測試用）
 * /backrooms sanity <0-100>      設定理智值
 * /backrooms map <層> <半徑區塊> <y>   把真正生成的地形畫成俯視圖 PNG
 * /backrooms slice <層> <長度> <z>     側面剖面圖 PNG
 * /backrooms story next|status|reset|will|gaze|cut   主線測試：往下推一步／現在的目標／重來／直接進場／馬上注視／拔一條根
 * /backrooms zone <區域>        Level 0：找最近的拱廊／柱廳／洞區／停電區／紅房間／馬尼拉房間
 * /backrooms thin               最近的薄牆在哪（測試用）
 * /backrooms check <層> <半徑>    檢查生成結果：頭上沒有屋頂的位置、會漏的水
 */
@EventBusSubscriber(modid = BackroomsMod.MODID)
public final class BackroomsCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("backrooms")
                // 所有人都能用：翻開手冊
                .then(Commands.literal("info").executes(c -> {
                    var p = c.getSource().getPlayerOrException();
                    dev.backrooms.Handbook.open(p);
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
                .then(Commands.literal("halls").requires(s -> s.hasPermission(2)).then(Commands.argument("level", StringArgumentType.word())
                        .then(Commands.argument("radius", IntegerArgumentType.integer(16, 2000)).executes(c -> halls(c.getSource(),
                                StringArgumentType.getString(c, "level"), IntegerArgumentType.getInteger(c, "radius"))))))
                .then(Commands.literal("story").requires(s -> s.hasPermission(2)).then(Commands.argument("do", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.List.of("next", "status", "reset", "will", "gaze", "cut", "front"), b))
                        .executes(c -> {
                            Component out = dev.backrooms.story.Story.command(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "do"));
                            c.getSource().sendSuccess(() -> out, false);
                            return 1;
                        })))
                .then(Commands.literal("mirage").executes(c -> {
                    boolean ok = dev.backrooms.Lobby.mirageNow(c.getSource().getPlayerOrException());
                    c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("mirage: " + ok), false);
                    return ok ? 1 : 0;
                }))
                .then(Commands.literal("dread").requires(s -> s.hasPermission(2)).then(Commands.argument("event", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(dev.backrooms.Dread.Event.values()).map(e -> e.name().toLowerCase(java.util.Locale.ROOT)), b))
                        .executes(c -> {
                            boolean ok = dev.backrooms.Dread.fire(c.getSource().getPlayerOrException(),
                                    dev.backrooms.Dread.Event.valueOf(StringArgumentType.getString(c, "event").toUpperCase(java.util.Locale.ROOT)));
                            c.getSource().sendSuccess(() -> Component.literal("dread: " + ok), false);
                            return ok ? 1 : 0;
                        })))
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
                // Level 0：找最近的某種區域（halls/arches/pillars/holes/blackout/red/manila/stairs）
                .then(Commands.literal("zone").requires(s -> s.hasPermission(2)).then(Commands.argument("zone", StringArgumentType.word()).executes(c -> {
                    var want = dev.backrooms.gen.Level0Layout.Zone.valueOf(StringArgumentType.getString(c, "zone").toUpperCase(java.util.Locale.ROOT));
                    ServerLevel lvl = c.getSource().getServer().getLevel(Levels.LEVEL_0.key());
                    var gen = (dev.backrooms.gen.BackroomsChunkGenerator) lvl.getChunkSource().getGenerator();
                    long seed = gen.seed(lvl.getChunkSource().randomState());
                    for (int r = 0; r < 4096; r += 8) for (int a = -r; a <= r; a += 8) for (int k = 0; k < 4; k++) {
                        int x = k == 0 ? a : k == 1 ? a : k == 2 ? r : -r, z = k == 0 ? r : k == 1 ? -r : a;
                        int m = want.name().equals("MANILA") ? 0 : 24; // 要深入區域裡面，不要剛好在邊界
                        if (dev.backrooms.gen.Level0Layout.zone(seed, x, z) == want && dev.backrooms.gen.Level0Layout.zone(seed, x + m, z + m) == want
                                && dev.backrooms.gen.Level0Layout.zone(seed, x - m, z - m) == want) {
                            c.getSource().sendSuccess(() -> Component.literal(want + " " + x + " " + z), false);
                            return 1;
                        }
                    }
                    return 0;
                })))
                // 測試用：每一層隨機抽很多區塊來生成，抓少見的例外（不會改到世界）
                .then(Commands.literal("gentest").requires(s -> s.hasPermission(2)).then(Commands.argument("chunks", IntegerArgumentType.integer(1, 2000)).executes(c -> {
                    String r = dev.backrooms.gen.BackroomsChunkGenerator.genTest(IntegerArgumentType.getInteger(c, "chunks"));
                    c.getSource().sendSuccess(() -> Component.literal(r), false);
                    return 1;
                })))
                // 測試用：這一層的每種出口在附近各長了幾個、最近的在哪
                .then(Commands.literal("census").requires(s -> s.hasPermission(2)).then(Commands.argument("level", StringArgumentType.word())
                        .then(Commands.argument("radius", IntegerArgumentType.integer(16, 2000)).executes(c -> {
                            String id = StringArgumentType.getString(c, "level");
                            ServerLevel lvl = c.getSource().getServer().getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, dev.backrooms.BackroomsMod.id(id)));
                            var gen = (dev.backrooms.gen.BackroomsChunkGenerator) lvl.getChunkSource().getGenerator();
                            long seed = gen.seed(lvl.getChunkSource().randomState());
                            int r = IntegerArgumentType.getInteger(c, "radius");
                            // 站在那一層裡 → 以自己為中心
                            boolean here = c.getSource().getEntity() != null && c.getSource().getLevel() == lvl;
                            int ox = here ? (int) c.getSource().getPosition().x : 0, oz = here ? (int) c.getSource().getPosition().z : 0;
                            var want = new java.util.TreeMap<String, java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState>>();
                            for (var e : dev.backrooms.graph.LevelGraph.get(id).doors()) {
                                var b = dev.backrooms.ModBlocks.DOORS_BY_STYLE.getOrDefault(e.style(), dev.backrooms.ModBlocks.EXIT_DOOR).get();
                                want.put("door " + e.style(), s -> s.is(b));
                            }
                            for (var e : dev.backrooms.graph.LevelGraph.get(id).special()) {
                                String[] a = e.trigger().split(":");
                                if (a.length > 1 && java.util.List.of("in", "on", "touch", "near", "use", "walk", "kneel").contains(a[0])) want.put(a[0] + " " + a[1],
                                        s -> dev.backrooms.SpecialExits.is(s, a[1]) && (!a[0].equals("use") || !(s.getBlock() instanceof dev.backrooms.block.ArcadeBlock) || s.getValue(dev.backrooms.block.ArcadeBlock.LIT)));
                                if (a[0].equals("label")) want.put("label", s -> s.is(dev.backrooms.ModBlocks.more("door_digit").getBlock()));
                            }
                            var count = new java.util.TreeMap<String, long[]>();
                            for (String k : want.keySet()) count.put(k, new long[] {0, Long.MAX_VALUE, 0, 0, 0});
                            var w = new dev.backrooms.gen.Writer((x, y, z, s) -> {
                                if (s.isAir()) return;
                                want.forEach((k, t) -> { if (t.test(s)) { long[] n = count.get(k); n[0]++; long dd = (long) (x - ox) * (x - ox) + (long) (z - oz) * (z - oz); if (dd < n[1]) { n[1] = dd; n[2] = x; n[3] = y; n[4] = z; } } });
                            }, 0, 320);
                            for (int x = ox - r; x < ox + r; x++) for (int z = oz - r; z < oz + r; z++) gen.layoutFor().column(w, x, z, seed);
                            String leak = r <= 200 && dev.backrooms.Levels.of(lvl.dimension()).indoor() ? leaks(gen, seed, ox, oz, r) : "";
                            StringBuilder sb = new StringBuilder(id).append(leak);
                            count.forEach((k, n) -> sb.append(" | ").append(k).append(" x").append(n[0]).append(n[0] == 0 ? "" : " @" + n[2] + "," + n[3] + "," + n[4]));
                            c.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                            return 1;
                        }))))
                // 測試用：告訴你最近的薄牆在哪
                .then(Commands.literal("skip").requires(s -> s.hasPermission(2)).then(Commands.argument("seconds", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 3600)).executes(c -> {
                    dev.backrooms.Matrix.skip(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "seconds"));
                    return 1;
                })))
                .then(Commands.literal("stay").requires(s -> s.hasPermission(2)).then(Commands.argument("seconds", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 36000)).executes(c -> {
                    dev.backrooms.Stages.skip(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "seconds"));
                    return 1;
                })))
                .then(Commands.literal("hunt").requires(s -> s.hasPermission(2)).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    var hunted = dev.backrooms.entity.EntitySpawner.spawn(p, p.serverLevel(), true);
                    c.getSource().sendSuccess(() -> Component.literal(hunted == null ? "none" : "e_" + hunted.n()), false);
                    return hunted == null ? 0 : hunted.n();
                }))
                .then(Commands.literal("slip").requires(s -> s.hasPermission(2)).then(Commands.argument("seconds", IntegerArgumentType.integer(0)).executes(c -> {
                    dev.backrooms.Slip.set(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "seconds"));
                    return 1;
                })))
                .then(Commands.literal("intro").requires(s -> s.hasPermission(2)).executes(c -> { dev.backrooms.Handbook.replay(c.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("home").requires(s -> s.hasPermission(2)).executes(c -> { dev.backrooms.Home.visit(c.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("boss").requires(s -> s.hasPermission(2)).then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer()).executes(c -> {
                    var p = c.getSource().getPlayerOrException();
                    int n = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n");
                    if (!dev.backrooms.entity.Bosses.IDS.contains(n)) { c.getSource().sendFailure(Component.literal("bosses: " + dev.backrooms.entity.Bosses.IDS)); return 0; }
                    if (n == 299) {                                  // 牠哪裡都不去：把人送到漩渦外圈
                        var l = p.serverLevel();
                        double[] w = dev.backrooms.gen.Rot.whirl(((dev.backrooms.gen.BackroomsChunkGenerator) l.getChunkSource().getGenerator()).seed(l.getChunkSource().randomState()), p.getBlockX(), p.getBlockZ());
                        p.teleportTo(w[0] + 55, 33, w[1]);
                        return 1;
                    }
                    boolean ok = n == 9007 || n == 9107 ? dev.backrooms.entity.Bosses.spawn(p, n, p.position().add(16, -4, 0), true) != null
                            : dev.backrooms.entity.Bosses.near(p, n, 8, 16, n == 900 || n == 9077);
                    c.getSource().sendSuccess(() -> Component.literal("boss: " + ok), false);
                    return ok ? 1 : 0;
                })))
                .then(Commands.literal("find").requires(s -> s.hasPermission(2)).then(Commands.argument("block", StringArgumentType.word()).executes(c -> {
                    var p = c.getSource().getPlayerOrException();
                    var id = StringArgumentType.getString(c, "block");
                    var at = net.minecraft.core.BlockPos.findClosestMatch(p.blockPosition(), 64, 24, q -> p.level().isLoaded(q)
                            && net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(p.level().getBlockState(q).getBlock()).getPath().equals(id));
                    c.getSource().sendSuccess(() -> Component.literal("find: " + at.map(net.minecraft.core.BlockPos::toShortString).orElse("none")), false);
                    return at.isPresent() ? 1 : 0;
                })))
                .then(Commands.literal("thin").requires(s -> s.hasPermission(2)).executes(c -> {
                    BlockPos b = dev.backrooms.ThinWalls.nearest(c.getSource().getPlayerOrException());
                    c.getSource().sendSuccess(() -> Component.literal(b == null ? "none" : "thin " + b.toShortString()), false);
                    return b == null ? 0 : 1;
                }))
                .then(Commands.literal("objects").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("use").then(Commands.argument("id", StringArgumentType.word()).executes(BackroomsCommand::useObject)))
                        .then(Commands.argument("level", StringArgumentType.word()).then(Commands.argument("chunks", IntegerArgumentType.integer(1, 24)).executes(BackroomsCommand::objects))))
                .then(Commands.literal("roofs").requires(s -> s.hasPermission(2)).then(Commands.argument("from", IntegerArgumentType.integer(0, 999))
                        .then(Commands.argument("to", IntegerArgumentType.integer(0, 999)).executes(c -> {
                            StringBuilder sb = new StringBuilder("open:");
                            for (int n = IntegerArgumentType.getInteger(c, "from"); n <= IntegerArgumentType.getInteger(c, "to"); n++) {
                                ServerLevel lvl = c.getSource().getServer().getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, dev.backrooms.BackroomsMod.id("level_" + n)));
                                if (lvl == null || !dev.backrooms.Levels.of(lvl.dimension()).indoor()) continue;
                                long t0 = System.nanoTime();
                                boolean r = dev.backrooms.Bounds.roofed(lvl);
                                long ms = (System.nanoTime() - t0) / 1000000;
                                if (!r) sb.append(' ').append(n);
                                if (ms > 400) sb.append('(').append(n).append(' ').append(ms).append("ms)");
                            }
                            String out = sb.toString();
                            c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(out), false);
                            return 1;
                        }))))
                .then(Commands.literal("check").requires(s -> s.hasPermission(2)).then(Commands.argument("level", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(levelNames(false), b))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(8, 512)).executes(BackroomsCommand::check))))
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

    /** 不產生區塊，直接問生成器：每一柱能站人的地方頭上有沒有屋頂；每一格水的旁邊和底下有沒有漏洞。 */
    /** 測試用：這一層附近放了哪些物品與設施，各幾個、第一個在哪裡。 */
    private static int objects(CommandContext<CommandSourceStack> c) {
        Levels.Info info = find(StringArgumentType.getString(c, "level"));
        if (info == null) return 0;
        ServerLevel level = c.getSource().getServer().getLevel(info.key());
        int n = IntegerArgumentType.getInteger(c, "chunks");
        java.util.TreeMap<String, Integer> count = new java.util.TreeMap<>();
        java.util.Map<String, String> where = new java.util.HashMap<>();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int cx = 0; cx < n; cx++) for (int cz = 0; cz < n; cz++) {
            var ch = level.getChunk(cx, cz);
            for (int i = 0; i < ch.getSectionsCount(); i++) {
                var sec = ch.getSection(i);
                if (sec.hasOnlyAir() || !sec.maybeHas(b -> named(b) != null)) continue;
                for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                    String k = named(sec.getBlockState(x, y, z));
                    if (k == null) continue;
                    m.set(cx * 16 + x, ch.getSectionYFromSectionIndex(i) * 16 + y, cz * 16 + z);
                    if (ch.getBlockEntity(m) instanceof dev.backrooms.block.LooseItemBlock.Entity e) k = "item:" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.item.getItem()).getPath();
                    count.merge(k, 1, Integer::sum);
                    where.putIfAbsent(k, m.getX() + " " + m.getY() + " " + m.getZ());
                }
            }
        }
        StringBuilder b = new StringBuilder(info.id()).append(" ").append(n * n).append(" chunks:");
        count.forEach((k, v) -> b.append(" ").append(k).append("=").append(v).append("@").append(where.get(k)).append(";"));
        c.getSource().sendSuccess(() -> Component.literal(b.toString()), false);
        return 1;
    }

    private static String named(BlockState b) {
        String k = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath();
        return b.getBlock() instanceof dev.backrooms.block.PropBlock || b.getBlock() instanceof dev.backrooms.block.LooseItemBlock || k.equals("object_50") || k.equals("jade_ore") || k.equals("sage_ore") ? k : null;
    }

    /** 測試用：把這件物品的每一種用法都跑一遍（id = all 是全部）。 */
    private static int useObject(CommandContext<CommandSourceStack> c) {
        ServerPlayer p = c.getSource().getPlayer();
        if (p == null) return 0;
        String id = StringArgumentType.getString(c, "id");
        StringBuilder b = new StringBuilder();
        int n = 0;
        for (var d : dev.backrooms.item.ObjectDef.ALL.values()) {
            if (!id.equals("all") && !id.equals(d.id())) continue;
            for (int v = 0; v < Math.max(1, d.vars()); v++) {
                n++;
                try { dev.backrooms.item.ObjectUse.test(p, d, v); }
                catch (Throwable t) { b.append(" ").append(d.id()).append("/").append(v).append(": ").append(t).append(" at ").append(t.getStackTrace()[0]).append(";"); BackroomsMod.LOGGER.error("object test " + d.id(), t); }
            }
        }
        int total = n;
        c.getSource().sendSuccess(() -> Component.literal("tested " + total + (b.isEmpty() ? " ok" : " FAIL:" + b)), false);
        return 1;
    }

    private static int check(CommandContext<CommandSourceStack> c) {
        Levels.Info info = find(StringArgumentType.getString(c, "level"));
        if (info == null) return 0;
        ServerLevel level = c.getSource().getServer().getLevel(info.key());
        var gen = (dev.backrooms.gen.BackroomsChunkGenerator) level.getChunkSource().getGenerator();
        var rs = level.getChunkSource().randomState();
        int r = IntegerArgumentType.getInteger(c, "radius"), n = r * 2;
        BlockState[][][] g = new BlockState[n][n][];
        for (int x = 0; x < n; x++) for (int z = 0; z < n; z++) g[x][z] = gen.probe(rs, x - r, z - r);
        String firstDoor = "";
        int doors = 0, open = 0, leak = 0, void_ = 0, inside = 0, wet = 0;
        String openAt = "", leakAt = "", voidAt = "";
        for (int x = 1; x < n - 1; x++) for (int z = 1; z < n - 1; z++) {
            BlockState[] col = g[x][z];
            int top = 255;
            while (top >= 0 && col[top] == null) top--;
            if (top < 0) { void_++; voidAt = (x - r) + "," + (z - r); continue; }
            for (int y = 1; y < 256; y++) {
                if (col[y] != null && col[y].getBlock() instanceof dev.backrooms.block.ExitDoorBlock && (col[y - 1] == null || !(col[y - 1].getBlock() instanceof dev.backrooms.block.ExitDoorBlock))) { if (doors++ == 0) firstDoor = "[" + (x - r) + "," + y + "," + (z - r) + "]"; }
                if (col[y] == null || !col[y].is(net.minecraft.world.level.block.Blocks.WATER)) continue;
                wet++;
                if (col[y - 1] == null || g[x + 1][z][y] == null || g[x - 1][z][y] == null || g[x][z + 1][y] == null || g[x][z - 1][y] == null) {
                    leak++; leakAt = (x - r) + "," + y + "," + (z - r);
                }
            }
        }
        if (info.indoor()) {
            // 從房間裡沿著空氣一路擴散：如果走得到「結構外面」，就是屋頂有洞，或是裡面被誤判成外面
            int[] q = new int[n * n * 256];
            boolean[] seen = new boolean[q.length];
            int head = 0, tail = 0, F = dev.backrooms.gen.Layout.FLOOR;
            for (int x0 = 0; x0 < n && tail == 0; x0++) for (int z0 = 0; z0 < n && tail == 0; z0++) {
                int x = (x0 + r) % n, z = (z0 + r) % n;      // 從正中間找起點，才不會卡在邊緣切一半的房間裡
                if (x < 1 || z < 1 || x >= n - 1 || z >= n - 1) continue;
                if (g[x][z][F] != null && g[x][z][F + 1] == null && g[x][z][F + 2] == null
                        && dev.backrooms.Bounds.top(level, x - r, z - r) > F + 2) { q[tail++] = (x * n + z) * 256 + F + 1; seen[q[0]] = true; }
            }
            while (head < tail) {
                inside++;
                int i = q[head++], y = i & 255, xz = i >> 8, x = xz / n, z = xz % n;
                if (x < 1 || z < 1 || x >= n - 1 || z >= n - 1 || y < 1 || y > 250) continue;
                int near = 0;
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                    for (int k = 255; k > near; k--) if (g[x + dx][z + dz][k] != null) { near = k; break; }
                if (y > near) { open++; openAt = (x - r) + "," + y + "," + (z - r); continue; }
                int[] nb = {i + 1, i - 1, i + 256, i - 256, i + n * 256, i - n * 256};
                for (int j : nb) {
                    if (seen[j]) continue;
                    BlockState b = g[(j >> 8) / n][(j >> 8) % n][j & 255];
                    if (b != null && (b.getBlock() instanceof dev.backrooms.block.ExitDoorBlock || b.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO))) continue;
                    seen[j] = true;
                    q[tail++] = j;
                }
            }
        }
        String msg = info.id() + ": open-top " + open + " [" + openAt + "], leaking water " + leak + " [" + leakAt + "], empty columns " + void_ + " [" + voidAt + "] (scanned " + inside + " interior, " + wet + " water), exits " + doors + " " + firstDoor;
        c.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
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

    /** 量空間有多大：每隔幾格取一柱，看站得住的地板上方有幾格空氣；列出最高的三個地方。 */
    private static int halls(net.minecraft.commands.CommandSourceStack src, String id, int radius) {
        var lvl = src.getServer().getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, BackroomsMod.id(id)));
        if (lvl == null || !(lvl.getChunkSource().getGenerator() instanceof dev.backrooms.gen.BackroomsChunkGenerator gen)) return 0;
        var rs = lvl.getChunkSource().randomState();
        int step = Math.max(3, radius / 40) | 1, floors = 0, low = 0, tall = 0, huge = 0;
        java.util.List<int[]> spots = new java.util.ArrayList<>();
        for (int x = -radius; x <= radius; x += step) for (int z = -radius; z <= radius; z += step) {
            var col = gen.probe(rs, x, z);
            for (int y = 1; y < 250; y++) {
                if (col[y - 1] == null || !col[y - 1].isSolid() || col[y] != null && col[y].blocksMotion()) continue;
                int h = 0;
                while (y + h < 256 && (col[y + h] == null || !col[y + h].blocksMotion())) h++;
                if (y + h >= 256 || h < 2) { y += h; continue; }
                floors++;
                if (h < 6) low++;
                if (h >= 10) tall++;
                if (h >= 30) huge++;
                spots.add(new int[] {h, x, y, z});
                y += h;
            }
        }
        spots.sort((a, b) -> b[0] - a[0]);
        StringBuilder sb = new StringBuilder(id + ": <6 " + low * 100 / Math.max(1, floors) + "%  >=10 " + tall * 100 / Math.max(1, floors) + "%  >=30 " + huge * 100 / Math.max(1, floors) + "%  top");
        java.util.List<int[]> top = new java.util.ArrayList<>();
        for (int[] s : spots) {
            if (top.stream().anyMatch(t -> Math.abs(t[1] - s[1]) + Math.abs(t[3] - s[3]) < 90)) continue;
            top.add(s);
            sb.append(" [").append(s[0]).append(" @ ").append(s[1]).append(' ').append(s[2]).append(' ').append(s[3]).append(']');
            if (top.size() == 3) break;
        }
        src.sendSuccess(() -> Component.literal(sb.toString()), false);
        return tall * 100 / Math.max(1, floors);
    }

    /** 室內層沒有屋頂的走道：走過去會被當成「結構外面」而直接切出，應該是 0。 */
    private static String leaks(dev.backrooms.gen.BackroomsChunkGenerator gen, long seed, int ox, int oz, int r) {
        int n = 2 * r; var cols = new java.util.BitSet[n][n]; int[][] top = new int[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            var b = new java.util.BitSet(256); cols[i][j] = b;
            gen.layoutFor().column(new dev.backrooms.gen.Writer((x, y, z, s) -> b.set(y, !s.isAir()), 0, 256), ox - r + i, oz - r + j, seed);
            top[i][j] = b.length() - 1;
        }
        int bad = 0; String at = "";
        for (int i = 2; i < n - 2; i++) for (int j = 2; j < n - 2; j++) {
            int t = -1; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) t = Math.max(t, top[i + a][j + b]);
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int a = i + 2 * d[0], b = j + 2 * d[1]; var c = cols[a][b];
                if (t >= 0 && top[a][b] > t + 3 && c.get(t) && !c.get(t + 1) && !c.get(t + 2)) { if (bad++ == 0) at = " @" + (ox - r + i) + "," + (t + 1) + "," + (oz - r + j); break; }
            }
        }
        return bad == 0 ? "" : " !! 沒有屋頂 x" + bad + at;
    }
}
