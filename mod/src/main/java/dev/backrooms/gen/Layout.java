package dev.backrooms.gen;

/** 一個層級的生成演算法。逐「柱」(x,z) 生成，所以天生無限、跨區塊無縫。 */
public interface Layout {
    int FLOOR = 32;
    java.util.Set<String> WARNED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    void column(Writer w, int x, int z, long seed);

    /** 落腳點（大概的高度就好，會自動往上下找地板）。null = 用一般的方法找。 */
    default net.minecraft.core.BlockPos spawn(int x, int z, long seed) { return null; }

    default void generate(Writer w, int chunkX, int chunkZ, long seed) {
        int bx = chunkX << 4, bz = chunkZ << 4;
        for (int lx = 0; lx < 16; lx++)
            for (int lz = 0; lz < 16; lz++)
                try {
                    column(w, bx + lx, bz + lz, seed);
                } catch (RuntimeException e) {   // 一柱出錯就跳過，不要讓整個區塊永遠生不出來
                    if (WARNED.add(getClass().getName())) com.mojang.logging.LogUtils.getLogger().error("[backrooms] {} 在 {}, {} 生成失敗", getClass().getSimpleName(), bx + lx, bz + lz, e);
                }
    }
}
