package dev.backrooms.client;

import dev.backrooms.net.LogPayload;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.fml.ModList;

/** 翻開的手冊：右邊五張頁籤，下面兩張便條通往 FTB 任務。不會暫停遊戲。 */
public final class LogScreen extends Screen {
    private static final int W = 268, H = 196, INK = 0xFF2B2118, PAPER = 0xFFE6DAB4;
    private static final ResourceLocation WALL = ResourceLocation.fromNamespaceAndPath("backrooms", "textures/block/yellow_wallpaper.png");
    private static int page;      // 記得上次翻到哪一頁
    private final LogPayload log;
    private List<FormattedCharSequence> lines = List.of();
    private int x0, y0, scroll;

    private LogScreen(LogPayload log) { super(Component.translatable("item.backrooms.field_log")); this.log = log; }

    public static void show(LogPayload log) {
        if (log.level() < 0) page = Math.min(page, 1);
        Minecraft.getInstance().setScreen(new LogScreen(log));
    }

    @Override protected void init() { x0 = (width - W - 40) / 2; y0 = (height - H) / 2; turn(page); }
    @Override public boolean isPauseScreen() { return false; }

    private void turn(int to) {
        page = Math.min(to, log.pages().size() - 1);
        scroll = 0;
        lines = new ArrayList<>();
        for (Component c : log.pages().get(page)) {
            if (c.getString().isEmpty()) { lines.add(FormattedCharSequence.EMPTY); continue; }
            lines.addAll(wrap(c, W - 46));
        }
    }

    private static final String NO_START = "，。、；：？！）」』】%,.;:?!)";

    /** 中文沒有空格，原版的換行會把整句推到下一行；這裡逐字換行，標點不放在行首。 */
    private List<FormattedCharSequence> wrap(Component c, int width) { return wrap(font, c, width); }

    static List<FormattedCharSequence> wrap(net.minecraft.client.gui.Font font, Component c, int width) {
        List<FormattedCharSequence> out = new ArrayList<>(), row = new ArrayList<>();
        int[] w = {0}, space = {-1};
        c.visit((style, text) -> {
            text.codePoints().forEach(ch -> {
                if (ch == '\n') { out.add(FormattedCharSequence.composite(List.copyOf(row))); row.clear(); w[0] = 0; space[0] = -1; return; }
                FormattedCharSequence one = FormattedCharSequence.codepoint(ch, style);
                int cw = font.width(one);
                if (w[0] + cw > width && NO_START.indexOf(ch) < 0) {
                    if (ch < 0x2E80 && ch != ' ' && space[0] > 0) {      // 英文：從上一個空格斷
                        List<FormattedCharSequence> tail = new ArrayList<>(row.subList(space[0], row.size()));
                        out.add(FormattedCharSequence.composite(List.copyOf(row.subList(0, space[0]))));
                        row.clear(); row.addAll(tail);
                    } else { out.add(FormattedCharSequence.composite(List.copyOf(row))); row.clear(); }
                    w[0] = row.stream().mapToInt(font::width).sum();
                    space[0] = -1;
                    if (ch == ' ') return;
                }
                row.add(one); w[0] += cw;
                if (ch == ' ' || ch >= 0x2E80) space[0] = row.size();
            });
            return java.util.Optional.empty();
        }, net.minecraft.network.chat.Style.EMPTY);
        if (!row.isEmpty()) out.add(FormattedCharSequence.composite(List.copyOf(row)));
        return out;
    }

    private int rows() { return (H - 34) / 11; }
    private int max() { return Math.max(0, lines.size() - rows()); }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, 0, width, height, 0x90000000, 0xD0000000);
        // 封皮：用壁紙包的書套
        g.fill(x0 - 7, y0 - 7, x0 + W + 7, y0 + H + 7, 0xFF15110A);
        g.setColor(0.62f, 0.56f, 0.42f, 1);
        g.blit(WALL, x0 - 6, y0 - 6, 0, 0, W + 12, H + 12, 32, 32);
        g.setColor(1, 1, 1, 1);
        g.fill(x0 + 2, y0 + 3, x0 + W + 2, y0 + H + 2, 0x70000000);
        g.fill(x0, y0, x0 + W, y0 + H, PAPER);
        for (int i = 0; i < 14; i++) g.fill(x0 + i, y0, x0 + i + 1, y0 + H, (0x48 - i * 5) << 24 | 0x3A2A10);        // 書溝
        for (int y = y0 + 24; y < y0 + H - 8; y += 11) g.fill(x0 + 16, y, x0 + W - 10, y + 1, 0x18503C14);          // 橫線
        g.fill(x0 + 26, y0, x0 + 27, y0 + H, 0x30B03020);
        for (int i = 0; i < log.pages().size(); i++) {
            boolean on = i == page, over = tab(mx, my) == i;
            int ty = y0 + 12 + i * 21, tw = on ? 46 : over ? 43 : 40;
            g.fill(x0 + W, ty, x0 + W + tw, ty + 19, 0xFF15110A);
            g.fill(x0 + W, ty + 1, x0 + W + tw - 1, ty + 18, on ? PAPER : over ? 0xFFD8C888 : 0xFFB8A565);
            Component t = Component.translatable("backrooms.log.tab." + i);
            g.drawString(font, t, x0 + W + (tw - font.width(t)) / 2, ty + 5, INK, false);
        }
        if (ftb()) for (int i = 0; i < 2; i++) if (i == 0 || log.level() >= 0) {
            int ty = y0 + 124 + i * 34; boolean over = note(mx, my) == i;
            g.fill(x0 + W + 4, ty, x0 + W + 52, ty + 28, 0xFF15110A);
            g.fill(x0 + W + 5, ty + 1, x0 + W + 51, ty + 27, over ? 0xFFF6F0D8 : i == 0 ? 0xFFC9D3C0 : 0xFFD6C6B8);
            g.fill(x0 + W + 20, ty - 3, x0 + W + 36, ty + 3, 0x90E8E0A0);                                             // 膠帶
            Component t = Component.translatable("backrooms.log.note." + i);
            g.drawString(font, t, x0 + W + 28 - font.width(t) / 2, ty + 11, INK, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        for (int i = 0; i < rows() && i + scroll < lines.size(); i++) g.drawString(font, lines.get(i + scroll), x0 + 32, y0 + 15 + i * 11, INK, false);
        if (scroll < max()) g.drawString(font, "▼", x0 + W - 16, y0 + H - 14, 0xFF8A3020, false);
        if (scroll > 0) g.drawString(font, "▲", x0 + W - 16, y0 + 6, 0xFF8A3020, false);
    }

    private int tab(double mx, double my) {
        for (int i = 0; i < log.pages().size(); i++) if (mx >= x0 + W && mx < x0 + W + 46 && my >= y0 + 12 + i * 21 && my < y0 + 31 + i * 21) return i;
        return -1;
    }

    private int note(double mx, double my) {
        for (int i = 0; i < 2; i++) if (mx >= x0 + W + 4 && mx < x0 + W + 52 && my >= y0 + 124 + i * 34 && my < y0 + 152 + i * 34) return i;
        return -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int t = tab(mx, my), n = note(mx, my);
        if (t >= 0) { turn(t); minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1)); return true; }
        if (n == 0 && ftb()) { quests(id("quest:st:welcome")); return true; }
        if (n == 1 && ftb() && log.level() >= 0) { quests(id("quest:ar:" + log.level())); return true; }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        scroll = Math.clamp(scroll - (int) Math.signum(dy) * 2, 0, max());
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft.options.keyInventory.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    private static boolean ftb() { return ModList.get().isLoaded("ftbquests"); }

    /** 和 tools/gen_quests.py 的 qid() 一樣。 */
    private static long id(String name) {
        try {
            byte[] h = java.security.MessageDigest.getInstance("SHA-1").digest(name.getBytes(StandardCharsets.UTF_8));
            return java.nio.ByteBuffer.wrap(h).getLong() & Long.MAX_VALUE;
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    /** FTB Quests 是選用的，所以用反射叫它。 */
    private void quests(long id) {
        try {
            Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile").getMethod("openBookToQuestObject", long.class).invoke(null, id);
        } catch (ReflectiveOperationException e) {
            dev.backrooms.BackroomsMod.LOGGER.warn("Could not open the quest book", e);
        }
    }
}
