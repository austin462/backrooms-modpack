package dev.backrooms.client;

import dev.backrooms.net.PagePayload;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** 一張撕下來的紙。右邊是撕破的邊，按 E 或 Esc 收起來。 */
public final class PageScreen extends Screen {
    private static final int W = 200, INK = 0xFF2B2118;
    private final PagePayload page;
    private List<FormattedCharSequence> lines = List.of();
    private int x0, y0, h;

    private PageScreen(PagePayload p) { super(Component.translatable("item.backrooms.torn_page")); page = p; }

    public static void show(PagePayload p) { Minecraft.getInstance().setScreen(new PageScreen(p)); }

    @Override
    protected void init() {
        lines = LogScreen.wrap(font, page.text(), W - 36);
        h = Math.min(height - 16, Math.max(120, lines.size() * 11 + 34));
        x0 = (width - W) / 2; y0 = (height - h) / 2;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, 0, width, height, 0x90000000, 0xC0000000);
        g.fill(x0 + 3, y0 + 4, x0 + W, y0 + h + 4, 0x60000000);
        for (int y = 0; y < h; y++) {
            int torn = (int) (Math.abs(Math.sin(y * 0.37 + page.n()) * 3 + Math.sin(y * 1.13) * 2));
            g.fill(x0, y0 + y, x0 + W - torn, y0 + y + 1, y % 11 == 4 && y > 14 ? 0xFFCDBF94 : 0xFFE2D5AE);
        }
        g.fill(x0 + 13, y0, x0 + 14, y0 + h, 0x40B03020);
        g.fillGradient(x0, y0 + h - 30, x0 + W - 6, y0 + h, 0x00605030, 0x40605030);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        for (int i = 0; i < lines.size() && i * 11 < h - 28; i++) g.drawString(font, lines.get(i), x0 + 20, y0 + 17 + i * 11, INK, false);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft.options.keyInventory.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
