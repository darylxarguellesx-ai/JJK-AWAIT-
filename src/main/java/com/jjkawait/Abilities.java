package com.jjkawait;

import com.jjkawait.entity.CurseEntity;
import com.jjkawait.net.Net;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Boundless Sorcerer: Boundless Veil (blocks damage, deflects shots) + Sixfold Sight (sense curses).
 * Vessel Fighter: Strength I fists + Umbral Strike (stand still, punch inside the perfect window).
 */
public final class Abilities {
    private static final int CYCLE = 30;
    private static final int WINDOW_START = 22;
    private static final int FLASH_COST = 10;
    private static final int VEIL_HIT_COST = 3;
    private static final int VEIL_DRAIN = 2;

    private Abilities() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Abilities::tick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(Abilities::allowDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(Abilities::afterDeath);
        AttackEntityCallback.EVENT.register(Abilities::onAttack);
    }

    // ------------------------------------------------------------------ ticking

    private static void tick(MinecraftServer server) {
        int t = server.getTicks();
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            PlayerData d = PlayerStore.get(p);
            if (d.origin == 0 || !p.isAlive()) {
                d.veil = false;
                continue;
            }
            if (d.origin == 2) {
                tickFocus(p, d);
            } else if (d.veil) {
                tickVeil(p, t);
            }
            if (t % 20 == 0) {
                tickSecond(p, d);
            }
        }
        if (t % 6000 == 0) {
            PlayerStore.save();
        }
    }

    private static void tickFocus(ServerPlayerEntity p, PlayerData d) {
        Vec3d pos = p.getPos();
        boolean still = d.hasLast && p.isOnGround() && pos.squaredDistanceTo(d.lx, d.ly, d.lz) < 0.0009;
        d.lx = pos.x;
        d.ly = pos.y;
        d.lz = pos.z;
        d.hasLast = true;
        d.stillTicks = still ? d.stillTicks + 1 : 0;

        int f;
        if (d.stillTicks < 4) {
            f = 0;
        } else {
            int phase = d.stillTicks % CYCLE;
            if (phase >= WINDOW_START && d.stillTicks >= WINDOW_START) {
                f = 100;
            } else {
                f = Math.max(1, Math.min(99, phase * 99 / WINDOW_START));
            }
        }
        int previous = d.focus;
        d.focus = f;

        if (f == 100 && previous != 100) {
            ServerWorld w = p.getServerWorld();
            w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0, p.getZ(), 10, 0.4, 0.5, 0.4, 0.2);
            w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 0.6f, 0.6f);
        }

        boolean send = f != d.sentFocus
            && (f == 100 || d.sentFocus == 100 || f == 0 || Math.abs(f - d.sentFocus) >= 8);
        if (send) {
            d.sentFocus = f;
            Net.sync(p);
        }
    }

    private static void tickVeil(ServerPlayerEntity p, int t) {
        ServerWorld w = p.getServerWorld();
        if (t % 2 == 0) {
            Vec3d center = p.getPos().add(0.0, 1.0, 0.0);
            for (ProjectileEntity pr : w.getEntitiesByClass(ProjectileEntity.class, p.getBoundingBox().expand(3.0), e -> true)) {
                if (pr.getOwner() == p) {
                    continue;
                }
                Vec3d away = pr.getPos().subtract(center).normalize().multiply(0.7);
                pr.setVelocity(away);
                w.spawnParticles(ParticleTypes.END_ROD, pr.getX(), pr.getY(), pr.getZ(), 3, 0.05, 0.05, 0.05, 0.02);
            }
        }
        if (t % 8 == 0) {
            for (int i = 0; i < 8; i++) {
                double a = (Math.PI * 2.0 / 8.0) * i + t * 0.1;
                w.spawnParticles(ParticleTypes.END_ROD, p.getX() + Math.cos(a) * 1.3, p.getY() + 1.0,
                    p.getZ() + Math.sin(a) * 1.3, 1, 0.0, 0.1, 0.0, 0.0);
            }
        }
    }

    private static void tickSecond(ServerPlayerEntity p, PlayerData d) {
        int max = Progress.maxEnergy(d.level);
        ServerWorld w = p.getServerWorld();

        if (d.veil) {
            d.energy -= VEIL_DRAIN;
            if (d.energy <= 0) {
                d.energy = 0;
                d.veil = false;
                p.sendMessage(Text.literal("The Boundless Veil collapsed - out of curse energy.").formatted(Formatting.RED), true);
            }
        } else {
            int regen = 2 + d.level / 4;
            if (d.origin == 1) {
                regen *= 2;
            }
            d.energy = Math.min(max, d.energy + regen);
        }

        if (d.origin == 2) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 60, 0, true, false, false));
        } else if (d.origin == 1) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 280, 0, true, false, false));
            for (CurseEntity c : w.getEntitiesByClass(CurseEntity.class, p.getBoundingBox().expand(32.0), e -> e.isAlive())) {
                c.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0, false, false, false));
            }
        }
        Net.sync(p);
    }

    // ------------------------------------------------------------------ veil

    public static void toggleVeil(ServerPlayerEntity p, PlayerData d) {
        if (d.origin == 0) {
            p.sendMessage(Text.literal("Choose a path with the Origin Tome first.").formatted(Formatting.GRAY), true);
            return;
        }
        if (d.origin == 2) {
            p.sendMessage(Text.literal("Stand still. When the ring flashes, punch.").formatted(Formatting.DARK_RED), true);
            return;
        }
        ServerWorld w = p.getServerWorld();
        if (!d.veil) {
            if (d.energy < 10) {
                p.sendMessage(Text.literal("Not enough curse energy.").formatted(Formatting.GRAY), true);
                return;
            }
            d.veil = true;
            w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.6f);
            p.sendMessage(Text.literal("Boundless Veil: ON").formatted(Formatting.AQUA), true);
        } else {
            d.veil = false;
            w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.6f);
            p.sendMessage(Text.literal("Boundless Veil: OFF").formatted(Formatting.GRAY), true);
        }
        Net.sync(p);
    }

    private static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (!(entity instanceof ServerPlayerEntity p)) {
            return true;
        }
        PlayerData d = PlayerStore.get(p);
        if (d.origin != 1 || !d.veil) {
            return true;
        }
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        if (d.energy < VEIL_HIT_COST) {
            d.veil = false;
            p.sendMessage(Text.literal("The Boundless Veil collapsed - out of curse energy.").formatted(Formatting.RED), true);
            Net.sync(p);
            return true;
        }
        d.energy -= VEIL_HIT_COST;
        ServerWorld w = p.getServerWorld();
        w.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 12, 0.4, 0.6, 0.4, 0.05);
        w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.8f, 1.2f);
        Net.sync(p);
        return false;
    }

    // ------------------------------------------------------------------ leveling

    private static void afterDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof CurseEntity curse)) {
            return;
        }
        if (!(source.getAttacker() instanceof ServerPlayerEntity p)) {
            return;
        }
        PlayerData d = PlayerStore.get(p);
        if (d.origin == 0) {
            p.sendMessage(Text.literal("Choose a path with the Origin Tome to grow stronger.").formatted(Formatting.GRAY), true);
            return;
        }
        int xp = curse.getVariant().xp;
        Progress.addXp(p, d, xp);
        d.energy = Math.min(Progress.maxEnergy(d.level), d.energy + 10);
        p.sendMessage(Text.literal("+" + xp + " XP - " + curse.getVariant().displayName + " exorcised")
            .formatted(Formatting.DARK_PURPLE), true);
        Net.sync(p);
    }

    // ------------------------------------------------------------------ umbral strike

    private static ActionResult onAttack(PlayerEntity player, World world, Hand hand, Entity entity, EntityHitResult hit) {
        if (world.isClient || hand != Hand.MAIN_HAND
            || !(player instanceof ServerPlayerEntity p) || !(entity instanceof LivingEntity target)) {
            return ActionResult.PASS;
        }
        PlayerData d = PlayerStore.get(p);
        if (d.origin != 2 || d.focus < 100) {
            return ActionResult.PASS;
        }
        if (p.getAttackCooldownProgress(0.5f) < 0.9f) {
            return ActionResult.PASS;
        }
        if (d.energy < FLASH_COST) {
            p.sendMessage(Text.literal("Not enough curse energy for an Umbral Strike.").formatted(Formatting.GRAY), true);
            return ActionResult.PASS;
        }

        float base = (float) p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        float damage = base * 2.5f + 3.0f + d.level * 0.5f;
        d.energy -= FLASH_COST;
        d.stillTicks = 0;
        d.focus = 0;
        d.sentFocus = 0;

        target.damage(world.getDamageSources().playerAttack(p), damage);
        float yaw = p.getYaw() * 0.017453292f;
        target.takeKnockback(1.1, MathHelper.sin(yaw), -MathHelper.cos(yaw));

        ServerWorld w = p.getServerWorld();
        w.spawnParticles(ParticleTypes.SQUID_INK, target.getX(), target.getBodyY(0.5), target.getZ(), 30, 0.4, 0.5, 0.4, 0.15);
        w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getBodyY(0.5), target.getZ(), 40, 0.5, 0.6, 0.5, 0.4);
        w.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.8f, 1.5f);
        p.swingHand(Hand.MAIN_HAND, true);
        p.resetLastAttackedTicks();
        p.sendMessage(Text.literal("UMBRAL STRIKE!").formatted(Formatting.DARK_RED, Formatting.BOLD), true);
        Net.sync(p);
        return ActionResult.SUCCESS;
    }
}
