package dev.backrooms.item;

import dev.backrooms.Levels;
import dev.backrooms.obj.Obj;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** Object 57 深紅地圖：顯示目前層級的平面圖與你的位置。走出圖外或換層，它會重畫。某些層級無法運作。 */
public class CrimsonMapItem extends MapItem {
    /** 代碼之家、失靈之現實、時間齒輪：地圖不聽使喚。 */
    private static final Set<String> BROKEN = Set.of("level_6", "level_16", "level_78", "level_404", "level_502");

    public CrimsonMapItem(Properties p) { super(p); }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> lines, TooltipFlag f) {
        for (int i = 0; i < 5; i++) {
            String k = getDescriptionId() + ".desc." + i;
            if (net.minecraft.locale.Language.getInstance().getOrDefault(k, "").isEmpty()) break;
            lines.add(Component.translatable(k).withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable("backrooms.o.see_book").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public void inventoryTick(ItemStack s, Level l, Entity e, int slot, boolean selected) {
        if (l.isClientSide || !(e instanceof ServerPlayer p)) return;
        boolean held = selected || p.getOffhandItem() == s;
        if (held && Levels.isBackrooms(l.dimension())) {
            if (BROKEN.contains(l.dimension().location().getPath())) { if (p.tickCount % 200 == 0) Obj.say(p, "map.broken"); return; }
            MapItemSavedData d = getSavedData(s, l);
            if (d == null || d.dimension != l.dimension() || Math.abs(p.getX() - d.centerX) > 60 || Math.abs(p.getZ() - d.centerZ) > 60) {
                ItemStack fresh = MapItem.create(l, p.getBlockX(), p.getBlockZ(), (byte) 0, true, false);
                s.set(DataComponents.MAP_ID, fresh.get(DataComponents.MAP_ID));
            }
        }
        super.inventoryTick(s, l, e, slot, selected);
    }

    /** 深紅底色；腳邊那一層高度的牆畫成深色線，走得到的地方畫成淺色。 */
    @Override
    public void update(Level level, Entity e, MapItemSavedData d) {
        if (level.dimension() != d.dimension || !(e instanceof ServerPlayer p) || !(level instanceof ServerLevel l)) return;
        int col = p.tickCount % 32;
        int y = p.getBlockY();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int px = col; px < 128; px += 32) for (int pz = 0; pz < 128; pz++) {
            int x = d.centerX - 64 + px, z = d.centerZ - 64 + pz;
            if (Math.abs(x - p.getX()) > 56 || Math.abs(z - p.getZ()) > 56 || !l.hasChunk(x >> 4, z >> 4)) continue;
            boolean wall = l.getBlockState(m.set(x, y + 1, z)).isSolid(), floor = l.getBlockState(m.set(x, y - 1, z)).isSolid() || l.getBlockState(m.set(x, y - 2, z)).isSolid();
            boolean liquid = !l.getFluidState(m.set(x, y - 1, z)).isEmpty() || !l.getFluidState(m.set(x, y, z)).isEmpty();
            byte c = wall ? MapColor.COLOR_BLACK.getPackedId(MapColor.Brightness.LOW) : liquid ? MapColor.WATER.getPackedId(MapColor.Brightness.NORMAL)
                    : floor ? MapColor.TERRACOTTA_WHITE.getPackedId(MapColor.Brightness.HIGH) : MapColor.CRIMSON_HYPHAE.getPackedId(MapColor.Brightness.LOW);
            d.updateColor(px, pz, c);
        }
    }
}
