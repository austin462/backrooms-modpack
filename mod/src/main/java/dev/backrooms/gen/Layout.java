package dev.backrooms.gen;

/** 一個層級的生成演算法。逐「柱」(x,z) 生成，所以天生無限、跨區塊無縫。 */
public interface Layout {
    int FLOOR = 32;

    void column(Writer w, int x, int z, long seed);

    default void generate(Writer w, int chunkX, int chunkZ, long seed) {
        int bx = chunkX << 4, bz = chunkZ << 4;
        for (int lx = 0; lx < 16; lx++)
            for (int lz = 0; lz < 16; lz++)
                column(w, bx + lx, bz + lz, seed);
    }
}
