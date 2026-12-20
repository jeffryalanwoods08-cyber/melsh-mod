package com.melsh.mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class MelshEntity extends Monster {
    private static final EntityDataAccessor<Boolean> CLIMBING =
            SynchedEntityData.defineId(MelshEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CEILING_CLEARANCE =
            SynchedEntityData.defineId(MelshEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SLEEP_MODE =
            SynchedEntityData.defineId(MelshEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PEEKING_WINDOW =
            SynchedEntityData.defineId(MelshEntity.class, EntityDataSerializers.BOOLEAN);

    private int knockCooldown = 0;
    private int mimicCooldown = 0;
    private int feedingTicks = 0;
    private BlockPos feedingPos = null;

    public MelshEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CLIMBING, false);
        this.entityData.define(CEILING_CLEARANCE, 4);
        this.entityData.define(SLEEP_MODE, 0);
        this.entityData.define(PEEKING_WINDOW, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MelshAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(2, new MelshStalkAndHouseGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 32.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // Приоритет 1: убивать конкурентов (других монстров) рядом с игроком
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                target -> !(target instanceof MelshEntity) && this.level().getNearestPlayer(this, 24.0D) != null));
        // Приоритет 2: зачистка деревни (жители, големы, скот), если игрок рядом с деревней
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                target -> (target instanceof AbstractVillager || target instanceof IronGolem || target instanceof Animal)
                        && isPlayerNearVillage()));
        // Приоритет 3: охота на игрока при выполнении условий (ночь в поле или день в Тёмном лесу/Джунглях)
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                target -> target instanceof Player player && canHuntPlayer(player)));
    }

    private boolean isPlayerNearVillage() {
        Player player = this.level().getNearestPlayer(this, 32.0D);
        if (player == null) return false;
        List<AbstractVillager> villagers = this.level().getEntitiesOfClass(AbstractVillager.class, player.getBoundingBox().inflate(24.0D));
        return !villagers.isEmpty();
    }

    public boolean canHuntPlayer(Player player) {
        if (player.isCreative() || player.isSpectator()) return false;
        if (isInsideSafeHouse(player.blockPosition())) return false;

        Holder<Biome> biome = this.level().getBiome(player.blockPosition());
        boolean isDarkOrJungle = biome.is(Biomes.DARK_FOREST)
                || biome.is(Biomes.JUNGLE)
                || biome.is(Biomes.SPARSE_JUNGLE)
                || biome.is(Biomes.BAMBOO_JUNGLE);

        if (isDarkOrJungle) return true;
        return this.level().isNight() && this.level().canSeeSky(player.blockPosition());
    }

    public boolean isInsideSafeHouse(BlockPos pos) {
        if (this.level().canSeeSky(pos)) return false;
        boolean hasDoor = false;
        boolean hasFurniture = false;
        for (BlockPos check : BlockPos.betweenClosed(pos.offset(-6, -2, -6), pos.offset(6, 3, 6))) {
            BlockState state = this.level().getBlockState(check);
            if (state.getBlock() instanceof DoorBlock) hasDoor = true;
            if (state.getBlock() instanceof BedBlock || state.is(Blocks.CRAFTING_TABLE)) hasFurniture = true;
            if (hasDoor && hasFurniture) return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.setClimbing(this.horizontalCollision);
            updateCeilingClearance();
            handleDaytimeSleep();
            handleFeedingBehavior();
        }
    }

    private void updateCeilingClearance() {
        BlockPos base = this.blockPosition();
        int clearance = 4;
        for (int h = 1; h <= 3; h++) {
            if (!this.level().getBlockState(base.above(h)).getCollisionShape(this.level(), base.above(h)).isEmpty()) {
                clearance = h;
                break;
            }
        }
        if (this.getCeilingClearance() != clearance) {
            this.entityData.set(CEILING_CLEARANCE, clearance);
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        int sleep = this.getSleepMode();
        if (sleep > 0) return EntityDimensions.scalable(0.9F, 0.8F);
        int clearance = this.getCeilingClearance();
        return EntityDimensions.scalable(0.85F, Math.max(0.9F, (float) clearance - 0.1F));
    }

    private void handleDaytimeSleep() {
        if (this.feedingTicks > 0 || this.getTarget() != null) {
            this.setSleepMode(0);
            return;
        }

        if (this.level().isDay()) {
            if (this.getSleepMode() > 0) {
                this.getNavigation().stop();
                // Если игрок подошёл вплотную во время сна — просыпается и атакует!
                Player near = this.level().getNearestPlayer(this, 2.5D);
                if (near != null && !near.isCreative()) {
                    this.setSleepMode(0);
                    this.setTarget(near);
                    this.playSound(SoundEvents.WARDEN_ROAR, 1.5F, 0.7F);
                }
                return;
            }

            BlockPos pos = this.blockPosition();
            if (!this.level().canSeeSky(pos)) {
                for (BlockPos check : BlockPos.betweenClosed(pos.offset(-5, -1, -5), pos.offset(5, 2, 5))) {
                    BlockState state = this.level().getBlockState(check);
                    if (state.getBlock() instanceof BedBlock) {
                        this.teleportTo(check.getX() + 0.5, check.getY() + 0.5, check.getZ() + 0.5);
                        this.setSleepMode(1);
                        return;
                    }
                    if (state.is(BlockTags.WOOL_CARPETS)) {
                        this.teleportTo(check.getX() + 0.5, check.getY() + 0.1, check.getZ() + 0.5);
                        this.setSleepMode(2);
                        return;
                    }
                }
            }
        } else if (this.getSleepMode() > 0) {
            this.setSleepMode(0);
        }
    }

    private void handleFeedingBehavior() {
        if (this.feedingTicks > 0 && this.feedingPos != null) {
            this.feedingTicks--;
            this.getNavigation().stop();
            this.getLookControl().setLookAt(feedingPos.getX(), feedingPos.getY(), feedingPos.getZ());
            if (this.feedingTicks % 15 == 0) {
                this.playSound(SoundEvents.GENERIC_EAT, 1.2F, 0.6F);
            }
            Player returning = this.level().getNearestPlayer(this, 6.0D);
            if (returning != null && !returning.isCreative()) {
                this.feedingTicks = 0;
            }
        }
    }

    @Override
    public boolean killedEntity(net.minecraft.server.level.ServerLevel level, LivingEntity victim) {
        if (victim instanceof Player) {
            this.feedingTicks = 1200; // Поедает добычу до 60 секунд после убийства игрока
            this.feedingPos = victim.blockPosition();
            this.setTarget(null);
        }
        return super.killedEntity(level, victim);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getSleepMode() > 0) {
            this.setSleepMode(0);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }

    public boolean isClimbing() {
        return this.entityData.get(CLIMBING);
    }

    public void setClimbing(boolean climbing) {
        this.entityData.set(CLIMBING, climbing);
    }

    public int getCeilingClearance() {
        return this.entityData.get(CEILING_CLEARANCE);
    }

    public int getSleepMode() {
        return this.entityData.get(SLEEP_MODE);
    }

    public void setSleepMode(int mode) {
        this.entityData.set(SLEEP_MODE, mode);
        this.refreshDimensions();
    }

    public boolean isPeekingWindow() {
        return this.entityData.get(PEEKING_WINDOW);
    }

    public void setPeekingWindow(boolean peeking) {
        this.entityData.set(PEEKING_WINDOW, peeking);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getSleepMode() > 0 ? SoundEvents.FOX_SLEEP : SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (this.isClimbing()) {
            this.playSound(SoundEvents.SPIDER_STEP, 0.8F, 0.6F);
        } else {
            this.playSound(SoundEvents.WARDEN_STEP, 0.7F, 0.8F);
        }
    }

    static class MelshAttackGoal extends MeleeAttackGoal {
        private final MelshEntity melsh;

        public MelshAttackGoal(MelshEntity melsh, double speed, boolean followEvenIfNotSeen) {
            super(melsh, speed, followEvenIfNotSeen);
            this.melsh = melsh;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.melsh.getTarget();
            if (target instanceof Player player && this.melsh.isInsideSafeHouse(player.blockPosition())) {
                this.melsh.setTarget(null);
                return false;
            }
            return super.canContinueToUse();
        }
    }

    static class MelshStalkAndHouseGoal extends Goal {
        private final MelshEntity melsh;

        public MelshStalkAndHouseGoal(MelshEntity melsh) {
            this.melsh = melsh;
        }

        @Override
        public boolean canUse() {
            return this.melsh.getTarget() == null
                    && this.melsh.getSleepMode() == 0
                    && this.melsh.feedingTicks == 0
                    && this.melsh.level().getNearestPlayer(this.melsh, 36.0D) != null;
        }

        @Override
        public void tick() {
            Player player = this.melsh.level().getNearestPlayer(this.melsh, 36.0D);
            if (player == null) return;

            this.melsh.getLookControl().setLookAt(player, 30.0F, 30.0F);
            BlockPos pPos = player.blockPosition();

            // Если игрок в доме — стук в дверь, взгляд в окно с крыши и приманка звуками
            if (this.melsh.isInsideSafeHouse(pPos)) {
                double dist = this.melsh.distanceTo(player);
                if (dist > 4.0D && dist < 12.0D) {
                    this.melsh.getNavigation().moveTo(player, 1.0D);
                }

                if (this.melsh.knockCooldown > 0) this.melsh.knockCooldown--;
                if (this.melsh.mimicCooldown > 0) this.melsh.mimicCooldown--;

                // Стук в дверь, если стоит рядом с дверью
                BlockPos mPos = this.melsh.blockPosition();
                for (BlockPos check : BlockPos.betweenClosed(mPos.offset(-2, -1, -2), mPos.offset(2, 2, 2))) {
                    if (this.melsh.level().getBlockState(check).getBlock() instanceof DoorBlock && this.melsh.knockCooldown == 0) {
                        this.melsh.playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.2F, 0.7F);
                        this.melsh.knockCooldown = 160;
                        break;
                    }
                }

                // Проверка, смотрит ли с крыши через стекло
                boolean nearGlass = false;
                for (BlockPos check : BlockPos.betweenClosed(mPos.offset(-2, -2, -2), mPos.offset(2, 1, 2))) {
                    BlockState st = this.melsh.level().getBlockState(check);
                    if (st.is(Blocks.GLASS) || st.is(Blocks.GLASS_PANE)) {
                        nearGlass = true;
                        break;
                    }
                }
                this.melsh.setPeekingWindow(nearGlass && this.melsh.getY() >= player.getY() + 1.5D);

                // Ловушка «Приманка»: имитирует звуки мирных мобов
                if (this.melsh.mimicCooldown == 0 && dist > 8.0D) {
                    SoundEvent[] lures = {SoundEvents.SHEEP_AMBIENT, SoundEvents.COW_AMBIENT, SoundEvents.VILLAGER_AMBIENT, SoundEvents.CHICKEN_AMBIENT};
                    SoundEvent chosen = lures[this.melsh.random.nextInt(lures.length)];
                    this.melsh.playSound(chosen, 1.1F, 0.75F);
                    this.melsh.mimicCooldown = 240;
                }
            } else {
                this.melsh.setPeekingWindow(false);
                if (this.melsh.distanceTo(player) > 14.0D) {
                    this.melsh.getNavigation().moveTo(player, 0.95D);
                }
            }
        }
    }
}
