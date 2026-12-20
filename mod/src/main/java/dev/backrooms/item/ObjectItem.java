package dev.backrooms.item;

import dev.backrooms.Levels;
import dev.backrooms.ModEffects;
import dev.backrooms.ModEntities;
import dev.backrooms.Noclip;
import dev.backrooms.Sanity;
import dev.backrooms.graph.ExitInfo;
import dev.backrooms.graph.LevelGraph;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 後室 Wiki 的物品。行為全部由 {@link ObjectDef} 決定。 */
public class ObjectItem extends Item implements Equipable {
    public final ObjectDef def;

    public ObjectItem(ObjectDef def, Properties props) {
        super(props);
        this.def = def;
    }

    // ---------- 提示文字 ----------
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        String base = getDescriptionId();
        for (int i = 0; i < 4; i++) {
            String k = base + ".desc." + i;
            if (net.minecraft.locale.Language.getInstance().getOrDefault(k, "").isEmpty()) break;
            lines.add(Component.translatable(k).withStyle(ChatFormatting.GRAY));
        }
        if ("key".equals(def.action())) {
            String lvl = boundLevel(stack);
            lines.add(lvl == null ? Component.translatable("backrooms.obj.key.unbound").withStyle(ChatFormatting.DARK_GRAY)
                    : Component.translatable("backrooms.obj.key.bound", ExitInfo.levelName(levelKey(lvl))).withStyle(ChatFormatting.GOLD));
        }
        if (def.light()) lines.add(Component.translatable("backrooms.obj.light").withStyle(ChatFormatting.YELLOW));
    }

    // ---------- 穿戴 ----------
    @Override
    public EquipmentSlot getEquipmentSlot() {
        return switch (def.equip()) {
            case "head" -> EquipmentSlot.HEAD;
            case "chest" -> EquipmentSlot.CHEST;
            case "feet" -> EquipmentSlot.FEET;
            default -> EquipmentSlot.MAINHAND;
        };
    }

    public boolean wearable() { return !def.equip().isEmpty(); }

    /** 每秒對穿在身上的物品呼叫一次。 */
    public void wornTick(ServerPlayer p) {
        switch (def.worn()) {
            case "glow_near" -> ModEffects.glowAround(p, 20);
            case "speed" -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, false, false, true));
            case "invis_sneak" -> { if (p.isCrouching()) p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, false, false, true)); }
            default -> { }
        }
        if (def.sanity() < 0 && p.tickCount % 200 == 0) Sanity.add(p, def.sanity());
    }

    // ---------- 使用 ----------
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (wearable()) return swapWithEquipmentSlot(this, level, player, hand);
        if (def.usesItem()) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        if (def.thrown() != null) {
            if (!level.isClientSide) shoot(level, player, stack);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6f, 0.6f);
            after(player, stack);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (def.action().isEmpty() || "key".equals(def.action())) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (!act(sp, stack)) return InteractionResultHolder.fail(stack);
            apply(sp);
        }
        after(player, stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return def.usesItem() ? (def.drink() ? 32 : 24) : 0; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return def.drink() ? UseAnim.DRINK : def.eat() ? UseAnim.EAT : UseAnim.NONE; }

    @Override
    public SoundEvent getDrinkingSound() { return SoundEvents.GENERIC_DRINK; }

    @Override
    public SoundEvent getEatingSound() { return SoundEvents.GENERIC_EAT; }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer sp) {
            if (def.nutrition() > 0) sp.getFoodData().eat(def.nutrition(), def.saturation());
            act(sp, stack);
            apply(sp);
        }
        if (entity instanceof Player p) {
            boolean creative = p.getAbilities().instabuild;
            after(p, stack);
            if (def.bottle() && !creative && !def.keep()) {
                if (stack.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
                if (!p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) p.drop(new ItemStack(Items.GLASS_BOTTLE), false);
            }
        }
        return stack;
    }

    /** 冷卻與消耗。 */
    private void after(Player p, ItemStack stack) {
        if (def.cooldown() > 0) p.getCooldowns().addCooldown(this, def.cooldown() * 20);
        if (!def.keep() && !p.getAbilities().instabuild) stack.shrink(1);
    }

    /** 通用效果：理智、生命、狀態效果。 */
    private void apply(ServerPlayer p) {
        if (def.sanity() != 0 && !wearable()) Sanity.add(p, def.sanity());
        if (def.heal() > 0) p.heal(def.heal());
        for (ObjectDef.Fx fx : def.fx()) {
            Holder<MobEffect> e = effect(fx.id());
            if (e != null) p.addEffect(new MobEffectInstance(e, fx.seconds() * 20, fx.amp()));
        }
    }

    static Holder<MobEffect> effect(String id) {
        return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id.contains(":") ? id : "minecraft:" + id)).orElse(null);
    }

    private void say(ServerPlayer p, String key, Object... args) {
        p.sendSystemMessage(Component.translatable(key, args).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    private String line(RandomSource r) {
        return getDescriptionId() + ".line." + r.nextInt(Math.max(1, def.lines()));
    }

    /** 特殊用途。回傳 false 表示這次沒有作用（不消耗、不冷卻）。 */
    private boolean act(ServerPlayer p, ItemStack stack) {
        RandomSource r = p.getRandom();
        ServerLevel level = p.serverLevel();
        String a = def.action();
        if (a.startsWith("travel:")) {
            Noclip.travel(p, levelKey(a.substring(7)), Noclip.Mode.DOOR);
            return true;
        }
        switch (a) {
            case "lore" -> {
                for (int i = 0; i < 4; i++) {
                    String k = getDescriptionId() + ".desc." + i;
                    if (net.minecraft.locale.Language.getInstance().getOrDefault(k, "").isEmpty()) break;
                    say(p, k);
                }
            }
            case "vanish" -> say(p, "backrooms.obj.vanish");
            case "cure", "calm" -> {
                if (a.equals("cure")) p.removeAllEffects();
                else for (var e : List.of(MobEffects.CONFUSION, MobEffects.DARKNESS, MobEffects.BLINDNESS)) p.removeEffect(e);
            }
            case "burp" -> level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1f, 0.8f);
            case "candy" -> {
                var opts = List.of(MobEffects.MOVEMENT_SPEED, MobEffects.JUMP, MobEffects.SLOW_FALLING, MobEffects.GLOWING,
                        MobEffects.CONFUSION, MobEffects.NIGHT_VISION, MobEffects.LEVITATION, MobEffects.REGENERATION);
                var e = opts.get(r.nextInt(opts.size()));
                p.addEffect(new MobEffectInstance(e, e == MobEffects.LEVITATION ? 60 : 400, 0));
            }
            case "warp" -> {
                if (r.nextInt(20) == 0) { Noclip.randomJump(p); return true; }
                for (int i = 0; i < 16; i++) {
                    double x = p.getX() + (r.nextDouble() - 0.5) * 24, z = p.getZ() + (r.nextDouble() - 0.5) * 24;
                    if (p.randomTeleport(x, p.getY(), z, true)) break;
                }
                level.playSound(null, p.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1f, 1f);
            }
            case "blink" -> { return blink(p); }
            case "reveal" -> ExitInfo.send(p, level.dimension());
            case "music" -> {
                var disc = def.sanity() < 0 ? SoundEvents.MUSIC_DISC_11 : r.nextBoolean() ? SoundEvents.MUSIC_DISC_CAT : SoundEvents.MUSIC_DISC_MELLOHI;
                level.playSound(null, p.blockPosition(), disc.value(), SoundSource.RECORDS, 1.5f, 1f);
            }
            case "radio", "whisper", "prophecy", "memory", "book" -> {
                if (a.equals("radio")) level.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.5f, 0.5f);
                say(p, line(r));
            }
            case "ouija" -> {
                var open = LevelGraph.get(level.dimension()).all().stream().filter(LevelGraph.Exit::open).toList();
                if (open.isEmpty()) say(p, "backrooms.obj.ouija.none");
                else say(p, "backrooms.obj.ouija.points", ExitInfo.levelName(open.get(r.nextInt(open.size())).to()));
            }
            case "tcg" -> {
                var built = Levels.ALL.stream().filter(i -> Levels.isBuilt(i.key())).toList();
                var card = built.get(r.nextInt(built.size()));
                say(p, "backrooms.obj.tcg.card", ExitInfo.levelName(card.key()), Component.translatable("backrooms.obj.tcg.rarity." + r.nextInt(4)));
            }
            case "tarot" -> tarot(p, r);
            case "dice" -> dice(p, r);
            case "surprise" -> surprise(p, r);
            case "rewind" -> { return rewind(p); }
            case "anchor" -> { return anchor(p, stack); }
            case "ender" -> p.openMenu(new SimpleMenuProvider((id, inv, pl) -> ChestMenu.threeRows(id, inv, pl.getEnderChestInventory()),
                    stack.getHoverName()));
            case "random_item" -> {
                Item it = Items.AIR;
                for (int i = 0; i < 40 && (it == Items.AIR || BANNED.contains(BuiltInRegistries.ITEM.getKey(it).getPath())
                        || BuiltInRegistries.ITEM.getKey(it).getPath().endsWith("spawn_egg")); i++)
                    it = BuiltInRegistries.ITEM.getRandom(r).map(Holder::value).orElse(Items.AIR);
                if (it == Items.AIR) return false;
                ItemStack got = new ItemStack(it, Math.min(it.getDefaultMaxStackSize(), 1 + r.nextInt(4)));
                Component name = got.getHoverName().copy();
                if (!p.getInventory().add(got)) p.drop(got, false);
                say(p, "backrooms.obj.machine", name);
            }
            case "slow_near" -> {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(16), e -> e != p))
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 3));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
                level.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1f, 0.5f);
            }
            default -> { }   // "use"：只有通用效果
        }
        return true;
    }

    static final java.util.Set<String> BANNED = java.util.Set.of("command_block", "chain_command_block", "repeating_command_block",
            "command_block_minecart", "barrier", "structure_block", "structure_void", "jigsaw", "debug_stick", "light",
            "knowledge_book", "bedrock", "end_portal_frame", "reinforced_deepslate", "spawner", "trial_spawner", "vault",
            "petrified_oak_slab", "test_block", "test_instance_block");

    // ---------- 反歐幾里得裝置：穿過眼前的牆 ----------
    private boolean blink(ServerPlayer p) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        var hit = p.level().clip(new ClipContext(eye, eye.add(look.scale(4)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        Vec3 dir = new Vec3(look.x, 0, look.z).normalize();
        for (int d = 2; d <= 24; d++) {
            BlockPos at = BlockPos.containing(p.getX() + dir.x * d, p.getY(), p.getZ() + dir.z * d);
            if (p.level().getBlockState(at.below()).isSolid() && p.level().getBlockState(at).getCollisionShape(p.level(), at).isEmpty()
                    && p.level().getBlockState(at.above()).getCollisionShape(p.level(), at.above()).isEmpty()) {
                // 中間至少要隔著一面牆才算「穿過去」
                if (d > 2 || !p.level().getBlockState(BlockPos.containing(p.getX() + dir.x, p.getY(), p.getZ() + dir.z)).isAir()) {
                    p.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
                    p.level().playSound(null, at, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.4f);
                    return true;
                }
            }
        }
        return false;
    }

    // ---------- 塔羅牌 ----------
    private void tarot(ServerPlayer p, RandomSource r) {
        int card = r.nextInt(10);
        say(p, "backrooms.obj.tarot." + card);
        switch (card) {
            case 0 -> p.addEffect(new MobEffectInstance(MobEffects.LUCK, 1200, 1));            // 星星
            case 1 -> p.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));           // 死神
            case 2 -> p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1));     // 力量
            case 3 -> Sanity.add(p, -20);                                                       // 月亮
            case 4 -> { p.heal(20); Sanity.add(p, 20); }                                       // 太陽
            case 5 -> p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));        // 愚者
            case 6 -> p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 1)); // 戰車
            case 7 -> p.hurt(p.damageSources().magic(), 4);                                    // 高塔
            case 8 -> Noclip.randomJump(p);                                                     // 命運之輪
            default -> p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));   // 隱者
        }
    }

    // ---------- 命運之骰 ----------
    private void dice(ServerPlayer p, RandomSource r) {
        int face = r.nextInt(12);
        say(p, "backrooms.obj.dice", face == 11 ? "∞" : String.valueOf(face + 1));
        switch (face) {
            case 0 -> p.hurt(p.damageSources().magic(), 6);
            case 1 -> Sanity.add(p, -30);
            case 2 -> p.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1));
            case 3 -> p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0));
            case 4 -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
            case 5 -> p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
            case 6 -> Sanity.add(p, 40);
            case 7 -> { ItemStack g = new ItemStack(Items.GOLDEN_APPLE); if (!p.getInventory().add(g)) p.drop(g, false); }
            case 8 -> p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 80, 0));
            case 9 -> Noclip.randomJump(p);
            case 10 -> { p.heal(40); p.getFoodData().eat(20, 1f); }
            default -> {   // ∞：任何一層
                var built = Levels.ALL.stream().filter(i -> Levels.isBuilt(i.key())).toList();
                Noclip.travel(p, built.get(r.nextInt(built.size())).key(), Noclip.Mode.NOCLIP);
            }
        }
    }

    // ---------- 有事將要發生 ----------
    private void surprise(ServerPlayer p, RandomSource r) {
        int k = r.nextInt(5);
        say(p, "backrooms.obj.surprise." + k);
        ServerLevel level = p.serverLevel();
        switch (k) {
            case 0 -> level.explode(null, p.getX(), p.getY() + 0.5, p.getZ(), 1.2f, false, Level.ExplosionInteraction.NONE);
            case 1 -> {
                var table = level.getServer().reloadableRegistries().getLootTable(dev.backrooms.gen.Writer.SUPPLY);
                var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, p.position())
                        .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
                for (ItemStack s : table.getRandomItems(params)) if (!p.getInventory().add(s)) p.drop(s, false);
            }
            case 2 -> { for (int i = 0; i < 6; i++) { var bat = net.minecraft.world.entity.EntityType.BAT.create(level); if (bat != null) { bat.moveTo(p.getX(), p.getY() + 1, p.getZ()); level.addFreshEntity(bat); } } }
            case 3 -> Sanity.add(p, -15);
            default -> { }
        }
    }

    // ---------- 回溯：回到大約 15 秒前的位置 ----------
    record Past(ResourceKey<Level> dim, Vec3 pos) {}
    static final Map<UUID, ArrayDeque<Past>> HISTORY = new ConcurrentHashMap<>();

    /** 每 5 秒記一次位置（CommonEvents 呼叫）。 */
    public static void record(ServerPlayer p) {
        var q = HISTORY.computeIfAbsent(p.getUUID(), u -> new ArrayDeque<>());
        q.addLast(new Past(p.level().dimension(), p.position()));
        while (q.size() > 4) q.removeFirst();
    }

    private boolean rewind(ServerPlayer p) {
        var q = HISTORY.get(p.getUUID());
        if (q == null || q.isEmpty()) return false;
        Past past = q.peekFirst();
        ServerLevel to = p.server.getLevel(past.dim());
        if (to == null) return false;
        p.teleportTo(to, past.pos().x, past.pos().y, past.pos().z, p.getYRot(), p.getXRot());
        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false));
        to.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1f, 0.5f);
        q.clear();
        return true;
    }

    // ---------- 阿里阿德涅之弦 ----------
    private boolean anchor(ServerPlayer p, ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!tag.contains("anchor_dim")) {
            tag.putString("anchor_dim", p.level().dimension().location().toString());
            tag.putDouble("ax", p.getX()); tag.putDouble("ay", p.getY()); tag.putDouble("az", p.getZ());
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            say(p, "backrooms.obj.string.tied");
            return true;
        }
        ServerLevel to = p.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("anchor_dim"))));
        if (to == null) return false;
        p.teleportTo(to, tag.getDouble("ax"), tag.getDouble("ay"), tag.getDouble("az"), p.getYRot(), p.getXRot());
        tag.remove("anchor_dim");
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        say(p, "backrooms.obj.string.back");
        return true;
    }

    // ---------- 層級鑰匙：對著門用（門自己的開關會先觸發，所以從事件攔截） ----------
    public static void onRightClickBlock(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getItemStack().getItem() instanceof ObjectItem o) || !"key".equals(o.def.action())) return;
        var ctx = new UseOnContext(e.getEntity(), e.getHand(), e.getHitVec());
        InteractionResult r = o.useOn(ctx);
        if (r != InteractionResult.PASS) { e.setCanceled(true); e.setCancellationResult(r); }
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!"key".equals(def.action())) return super.useOn(ctx);
        var state = ctx.getLevel().getBlockState(ctx.getClickedPos());
        boolean door = state.getBlock() instanceof DoorBlock || state.getBlock() instanceof dev.backrooms.block.ExitDoorBlock;
        if (!door) return InteractionResult.PASS;
        if (ctx.getLevel().isClientSide || !(ctx.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        String lvl = boundLevel(ctx.getItemInHand());
        if (lvl == null) {
            var built = Levels.ALL.stream().filter(i -> Levels.isBuilt(i.key())).toList();
            lvl = built.get(p.getRandom().nextInt(built.size())).key().location().getPath();
        }
        ctx.getLevel().playSound(null, ctx.getClickedPos(), SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.8f);
        Noclip.travel(p, levelKey(lvl), Noclip.Mode.DOOR);
        return InteractionResult.CONSUME;
    }

    static String boundLevel(ItemStack stack) {
        CompoundTag t = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return t.contains("level") ? t.getString("level") : null;
    }

    static ResourceKey<Level> levelKey(String id) {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("backrooms", id));
    }

    // ---------- 投擲 ----------
    private void shoot(Level level, Player player, ItemStack stack) {
        int n = Math.max(1, def.thrown().pellets());
        for (int i = 0; i < n; i++) {
            ObjectProjectile pr = new ObjectProjectile(ModEntities.OBJECT_PROJECTILE.get(), player, level);
            pr.setItem(stack.copyWithCount(1));
            pr.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, def.thrown().dmg() >= 20 ? 3.5f : 1.6f, n > 1 ? 9f : 1f);
            level.addFreshEntity(pr);
        }
    }

    // ---------- 放不下、走不快 ----------
    @Override
    public boolean onDroppedByPlayer(ItemStack item, Player player) {
        if (def.sticky()) {
            if (!player.level().isClientSide) player.displayClientMessage(Component.translatable("backrooms.obj.sticky"), true);
            return false;
        }
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (def.heavy() && !level.isClientSide && entity instanceof LivingEntity le && le.tickCount % 40 == 0)
            le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, false, true));
    }

    /** 拿在手上的光源。 */
    public static boolean holdsLight(Player p) {
        for (InteractionHand h : InteractionHand.values())
            if (p.getItemInHand(h).getItem() instanceof ObjectItem o && o.def.light()) return true;
            else if (p.getItemInHand(h).getItem() instanceof FlashlightItem && FlashlightItem.isOn(p.getItemInHand(h))) return true;
            else if (p.getItemInHand(h).getItem() instanceof net.minecraft.world.item.BlockItem bi
                    && bi.getBlock().defaultBlockState().getLightEmission() > 0) return true; // 火把、燈籠、螢石…
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) { return "e".equals(def.rarity()); }
}
