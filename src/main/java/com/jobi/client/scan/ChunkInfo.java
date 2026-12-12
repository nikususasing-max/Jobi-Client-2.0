package com.jobi.client.scan;

import net.minecraft.world.phys.AABB;

/** What the scanner found inside one chunk. */
public final class ChunkInfo {
    public final int cx;
    public final int cz;
    public final int[] counts = new int[Kind.values().length];
    /** Number of man-made looking blocks (planks, glass, bricks, redstone parts, ...). */
    public int manmade;
    /** Subset of man-made blocks that almost never generate naturally (pistons, observers, TNT, ...). */
    public int strong;
    /** Living mobs in the chunk, excluding players and armor stands. */
    public int mobs;

    private int minY = Integer.MAX_VALUE;
    private int maxY = Integer.MIN_VALUE;

    public ChunkInfo(int cx, int cz) {
        this.cx = cx;
        this.cz = cz;
    }

    public static long keyOf(int cx, int cz) {
        return ((long) cx & 0xffffffffL) | (((long) cz & 0xffffffffL) << 32);
    }

    public long key() {
        return keyOf(cx, cz);
    }

    public void add(Kind kind, int y) {
        counts[kind.ordinal()]++;
        touchY(y);
    }

    public void addMobs(int count, int lowY, int highY) {
        mobs += count;
        touchY(lowY);
        touchY(highY);
    }

    public void touchY(int y) {
        if (y < minY) minY = y;
        if (y > maxY) maxY = y;
    }

    public int count(Kind kind) {
        return counts[kind.ordinal()];
    }

    public int total() {
        int n = 0;
        for (int c : counts) n += c;
        return n;
    }

    /** Count of storage and farm style block entities, ignoring spawners, utility blocks and signs. */
    public int baseKinds() {
        int n = 0;
        for (Kind k : Kind.values()) {
            if (k.isBaseKind()) n += counts[k.ordinal()];
        }
        return n;
    }

    /** Man-made blocks, with the hard-to-generate ones counted extra. */
    public int susScore() {
        return manmade + strong * 3;
    }

    public int centerX() {
        return cx * 16 + 8;
    }

    public int centerZ() {
        return cz * 16 + 8;
    }

    /** Chunk-wide column from the lowest to the highest block found. */
    public AABB outline() {
        int lo = minY == Integer.MAX_VALUE ? 0 : minY;
        int hi = maxY == Integer.MIN_VALUE ? lo : maxY;
        return new AABB(cx * 16.0, lo, cz * 16.0, cx * 16.0 + 16.0, hi + 1.0, cz * 16.0 + 16.0);
    }
}
