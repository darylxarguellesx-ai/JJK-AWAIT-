package com.jjkawait.entity;

/**
 * The seven curse spirits: four grade 4 and three grade 3. All designs are original.
 * Fields: id, display name, grade, health, damage, speed, knockback resistance, xp reward,
 * hitbox width/height, render scale, model shape, spawn egg colours, spawn weight and group size.
 */
public enum CurseVariant {
    // ---- Grade 4 ----
    MIRE_CRAWLER("mire_crawler", "Mire Crawler", 4, 10, 2, 0.34, 0.0, 20, 0.9f, 0.6f, 0.8f,
        Model.SPIDER, 0x1c2a1a, 0xc83030, 16, 1, 3),
    HOLLOW_HUSK("hollow_husk", "Hollow Husk", 4, 16, 3, 0.23, 0.0, 20, 0.6f, 1.95f, 1.0f,
        Model.ZOMBIE, 0xcfc8b8, 0x262226, 18, 1, 2),
    SKITTER_GRUB("skitter_grub", "Skitter Grub", 4, 8, 2, 0.38, 0.0, 15, 0.5f, 0.4f, 1.5f,
        Model.SILVERFISH, 0xbfae50, 0x3a3018, 14, 2, 4),
    ROT_HOUND("rot_hound", "Rot Hound", 4, 14, 3, 0.30, 0.0, 25, 0.9f, 0.9f, 1.0f,
        Model.PIG, 0x601c24, 0xd2cdbe, 12, 1, 2),
    // ---- Grade 3 ----
    DREAD_STALKER("dread_stalker", "Dread Stalker", 3, 40, 6, 0.30, 0.3, 60, 0.6f, 2.9f, 1.0f,
        Model.ENDERMAN, 0x0a0810, 0xe678ff, 4, 1, 1),
    ROTMAW_BRUTE("rotmaw_brute", "Rotmaw Brute", 3, 60, 8, 0.22, 0.6, 80, 0.9f, 2.8f, 1.45f,
        Model.ZOMBIE, 0x62546a, 0x8a1020, 3, 1, 1),
    FUME_WRETCH("fume_wretch", "Fume Wretch", 3, 36, 5, 0.25, 0.2, 60, 0.8f, 2.0f, 1.3f,
        Model.CREEPER, 0x28786e, 0xf0dc3c, 4, 1, 1);

    public enum Model { SPIDER, ZOMBIE, SILVERFISH, PIG, ENDERMAN, CREEPER }

    public final String id;
    public final String displayName;
    public final int grade;
    public final double health;
    public final double damage;
    public final double speed;
    public final double knockbackResist;
    public final int xp;
    public final float width;
    public final float height;
    public final float scale;
    public final Model model;
    public final int eggPrimary;
    public final int eggSecondary;
    public final int weight;
    public final int minGroup;
    public final int maxGroup;

    CurseVariant(String id, String displayName, int grade, double health, double damage, double speed,
                 double knockbackResist, int xp, float width, float height, float scale, Model model,
                 int eggPrimary, int eggSecondary, int weight, int minGroup, int maxGroup) {
        this.id = id;
        this.displayName = displayName;
        this.grade = grade;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.knockbackResist = knockbackResist;
        this.xp = xp;
        this.width = width;
        this.height = height;
        this.scale = scale;
        this.model = model;
        this.eggPrimary = eggPrimary;
        this.eggSecondary = eggSecondary;
        this.weight = weight;
        this.minGroup = minGroup;
        this.maxGroup = maxGroup;
    }

    public static CurseVariant byId(String id) {
        for (CurseVariant v : values()) {
            if (v.id.equals(id)) {
                return v;
            }
        }
        return MIRE_CRAWLER;
    }
}
