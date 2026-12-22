package dev.backrooms.item;

import dev.backrooms.obj.Obj;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** 會裝東西的物品：一些口袋、磨損的布袋、布包。內容存在物品自己身上，時間也停在裡面。 */
public final class Bag {
    static boolean isBag(ItemStack s) { return s.getItem() instanceof ObjectItem o && java.util.Set.of("object_51", "object_87", "cloth_bag", "worn_bag").contains(o.def.id()); }

    public static void open(ServerPlayer p, ItemStack bag, int rows) {
        HolderLookup.Provider reg = p.registryAccess();
        CompoundTag t = Obj.tag(bag);
        int page = t.getInt("page");
        NonNullList<ItemStack> items = NonNullList.withSize(rows * 9, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(t.getCompound("p" + page), items, reg);
        SimpleContainer c = new SimpleContainer(items.toArray(new ItemStack[0])) {
            @Override
            public void setChanged() {
                super.setChanged();
                CompoundTag out = new CompoundTag();
                ContainerHelper.saveAllItems(out, getItems(), reg);
                Obj.edit(bag, x -> {
                    x.put("p" + page, out);
                    for (ItemStack i : getItems()) if (Obj.is(i, "object_44")) x.putBoolean("cashew", true);   // 沾過腰果水的包做不成磨損的布袋
                });
            }

            @Override
            public boolean stillValid(Player q) { return q.isAlive() && q.getInventory().contains(x -> x == bag); }
        };
        Obj.sound(p, SoundEvents.BUNDLE_DROP_CONTENTS, 0.7f, 1f);
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new Menu(rows, id, inv, c), bag.getHoverName()));
    }

    static void turnPage(ServerPlayer p, ItemStack bag, int pages) {
        int page = (Obj.tag(bag).getInt("page") + 1) % pages;
        Obj.edit(bag, t -> t.putInt("page", page));
        Obj.bar(p, "pocket.page", page + 1, pages);
    }

    /** 袋子不能放進袋子，開著的時候也不能把它移走。 */
    static final class Menu extends ChestMenu {
        Menu(int rows, int id, Inventory inv, net.minecraft.world.Container c) {
            super(rows == 6 ? MenuType.GENERIC_9x6 : MenuType.GENERIC_9x3, id, inv, c, rows);
        }

        @Override
        public void clicked(int slot, int button, ClickType type, Player p) {
            if (slot >= 0 && slot < slots.size() && isBag(slots.get(slot).getItem())) return;
            if (type == ClickType.SWAP && (button == 40 || button < 9) && isBag(p.getInventory().getItem(button))) return;
            super.clicked(slot, button, type, p);
        }
    }

    private Bag() {}
}
