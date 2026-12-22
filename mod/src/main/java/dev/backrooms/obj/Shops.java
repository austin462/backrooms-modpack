package dev.backrooms.obj;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dev.backrooms.ModEffects;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/** 攤位與商人。貨品寫在 backrooms_shops.json（來源：tools/objects_def.py 的 SHOPS）。杏仁水是後室的貨幣。 */
public final class Shops {
    /** a、b：付出；out：得到；v：款式（-1 = 隨機）；day：每天限購幾次（0 = 不限） */
    public record Offer(String a, int an, String b, int bn, String out, int n, int v, int day) {}
    public record Shop(boolean foreign, List<Offer> offers) {}

    public static final Map<String, Shop> ALL = load();

    private static Map<String, Shop> load() {
        var in = Shops.class.getResourceAsStream("/backrooms_shops.json");
        return in == null ? Map.of() : new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<Map<String, Shop>>() {}.getType());
    }

    public static boolean open(ServerPlayer p, String id) {
        Shop shop = ALL.get(id);
        if (shop == null) return false;
        if (shop.foreign && !p.hasEffect(ModEffects.BABEL)) { Obj.say(p, "shop.foreign." + p.getRandom().nextInt(3)); return true; }
        new Stand(p, id, shop).openTradingScreen(p, Component.translatable("backrooms.shop." + id), 0);
        return true;
    }

    private static String dayKey(String id, int i) { return "shop_" + id + "_" + i; }

    /** 今天還能買幾次。 */
    private static int left(ServerPlayer p, String id, int i, Offer o) {
        if (o.day == 0) return 9999;
        long day = Obj.now(p.level()) / Obj.DAY;
        var d = Obj.pd(p);
        return d.getLong(dayKey(id, i) + "_d") == day ? Math.max(0, o.day - d.getInt(dayKey(id, i))) : o.day;
    }

    private static final class Stand implements Merchant {
        private final ServerPlayer p;
        private final String id;
        private final MerchantOffers offers = new MerchantOffers();
        private Player trading;

        Stand(ServerPlayer p, String id, Shop shop) {
            this.p = p;
            this.id = id;
            this.trading = p;   // 沒有登記的話，選單下一刻就會被關掉
            var persuasion = p.getEffect(ModEffects.PERSUASION);
            for (int i = 0; i < shop.offers.size(); i++) {
                Offer o = shop.offers.get(i);
                MerchantOffer m = new MerchantOffer(new ItemCost(Obj.item(o.a), o.an), o.b == null ? Optional.empty() : Optional.of(new ItemCost(Obj.item(o.b), o.bn)),
                        Obj.stack(o.out, o.n, o.v), left(p, id, i, o), 0, 0);
                if (o.out.equals("object_2")) Obj.edit(m.getResult(), t -> t.putString("level", dev.backrooms.Levels.ALL.get(p.getRandom().nextInt(dev.backrooms.Levels.ALL.size())).id()));   // 不能挑
                if (persuasion != null) m.setSpecialPriceDiff(-Math.max(1, o.an * (persuasion.getAmplifier() + 1) / 4));   // 銀舌頭：說服對方便宜一點
                offers.add(m);
            }
        }

        @Override public void setTradingPlayer(Player x) { trading = x; }
        @Override public Player getTradingPlayer() { return trading; }
        @Override public MerchantOffers getOffers() { return offers; }
        @Override public void overrideOffers(MerchantOffers o) {}
        @Override public void notifyTradeUpdated(ItemStack s) {}
        @Override public int getVillagerXp() { return 0; }
        @Override public void overrideXp(int x) {}
        @Override public boolean showProgressBar() { return false; }
        @Override public SoundEvent getNotifyTradeSound() { return SoundEvents.ITEM_PICKUP; }
        @Override public boolean isClientSide() { return false; }

        @Override
        public void notifyTrade(MerchantOffer m) {
            m.increaseUses();
            int i = offers.indexOf(m);
            Offer o = i < 0 ? null : ALL.get(id).offers.get(i);
            if (o == null || o.day == 0) return;
            var d = Obj.pd(p);
            long day = Obj.now(p.level()) / Obj.DAY;
            int n = d.getLong(dayKey(id, i) + "_d") == day ? d.getInt(dayKey(id, i)) : 0;
            d.putLong(dayKey(id, i) + "_d", day);
            d.putInt(dayKey(id, i), n + 1);
        }
    }

    private Shops() {}
}
