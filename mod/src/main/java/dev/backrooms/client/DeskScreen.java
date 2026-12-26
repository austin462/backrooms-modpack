package dev.backrooms.client;

import dev.backrooms.net.BuildPayload;
import dev.backrooms.net.DeskPayload;
import dev.backrooms.obj.Obj;
import dev.backrooms.story.Story;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** 研究桌：四張圖紙。每一張都寫明還缺什麼——沒讀到的頁、研究的數量、材料。 */
public final class DeskScreen extends Screen {
    private static final int W = 300, ROW = 44, TOP = 34, H = TOP + ROW * 4 + 8;
    private static final int LINE = 0xFF9FC4DC, TEXT = 0xFFE4F0F8, DIM = 0xFF7FA0B8, GOOD = 0xFF9BE08A, BAD = 0xFFFFA08A;
    private DeskPayload d;
    private int x0, y0;

    private DeskScreen(DeskPayload d) { super(Component.translatable("block.backrooms.research_desk")); this.d = d; }

    public static void show(DeskPayload d) {
        if (Minecraft.getInstance().screen instanceof DeskScreen s) s.d = d; else Minecraft.getInstance().setScreen(new DeskScreen(d));
    }

    @Override protected void init() { x0 = (width - W) / 2; y0 = Math.max(4, (height - H) / 2); }
    @Override public boolean isPauseScreen() { return false; }

    private int have(Story.Need n) { return minecraft.player.getInventory().countItem(Obj.item(n.item())); }

    private boolean ready(Story.Device v) {
        if (d.pages() < v.page() || d.studied() < v.studied()) return false;
        if (minecraft.player.getAbilities().instabuild) return true;
        for (var n : v.needs()) if (have(n) < n.n()) return false;
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, 0, width, height, 0x90000000, 0xC0000000);
        g.fill(x0 - 4, y0 - 4, x0 + W + 4, y0 + H + 4, 0xFF3A2A1C);
        g.fill(x0, y0, x0 + W, y0 + H, 0xFF1E3E5A);                                  // 藍圖紙
        for (int x = 10; x < W; x += 10) g.fill(x0 + x, y0, x0 + x + 1, y0 + H, 0x10FFFFFF);
        for (int y = 10; y < H; y += 10) g.fill(x0, y0 + y, x0 + W, y0 + y + 1, 0x10FFFFFF);
    }

    private Component t(String k, Object... a) { return Component.translatable("backrooms.story.desk." + k, a); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        g.drawString(font, title.copy().withStyle(ChatFormatting.BOLD), x0 + 10, y0 + 7, TEXT, false);
        Component n = t("studied", d.studied());
        g.drawString(font, n, x0 + W - 10 - font.width(n), y0 + 7, GOOD, false);
        g.drawString(font, t("how"), x0 + 10, y0 + 19, DIM, false);
        ItemStack tip = ItemStack.EMPTY;
        for (int i = 0; i < Story.DEVICES.size(); i++) {
            var v = Story.DEVICES.get(i);
            int y = y0 + TOP + i * ROW;
            g.fill(x0 + 8, y - 2, x0 + W - 8, y - 1, 0x509FC4DC);
            if (d.pages() < v.page()) {                                              // 還沒讀到：說清楚要讀哪一頁
                g.drawString(font, "?", x0 + 18, y + 14, DIM, false);
                g.drawString(font, t("locked", v.page()), x0 + 38, y + 14, DIM, false);
                continue;
            }
            ItemStack out = Obj.stack(v.id(), 1);
            g.renderItem(out, x0 + 13, y + 10);
            g.drawString(font, out.getHoverName(), x0 + 38, y + 3, TEXT, false);
            if (over(mx, my, x0 + 13, y + 10, 16, 16)) tip = out;
            Component st = t("need", Math.min(d.studied(), v.studied()), v.studied());
            g.drawString(font, st, x0 + 38, y + 14, d.studied() >= v.studied() ? GOOD : BAD, false);
            int x = x0 + 38;
            for (var m : v.needs()) {
                ItemStack s = Obj.stack(m.item(), 1);
                g.renderItem(s, x, y + 23);
                String c = have(m) + "/" + m.n();
                g.drawString(font, c, x + 18, y + 28, have(m) >= m.n() ? GOOD : BAD, false);
                if (over(mx, my, x, y + 23, 16, 16)) tip = s;
                x += 50;
            }
            boolean ok = ready(v), over = ok && over(mx, my, x0 + W - 62, y + 12, 50, 18);
            g.fill(x0 + W - 62, y + 12, x0 + W - 12, y + 30, ok ? (over ? 0xFFB8DCF0 : LINE) : 0xFF35536B);
            Component b = t("build");
            g.drawString(font, b, x0 + W - 37 - font.width(b) / 2, y + 17, ok ? 0xFF14283A : DIM, false);
        }
        if (!tip.isEmpty()) g.renderTooltip(font, tip, mx, my);
    }

    private static boolean over(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        for (int i = 0; i < Story.DEVICES.size(); i++) if (over(mx, my, x0 + W - 62, y0 + TOP + i * ROW + 12, 50, 18) && ready(Story.DEVICES.get(i))) { PacketDistributor.sendToServer(new BuildPayload(i)); return true; }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft.options.keyInventory.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
