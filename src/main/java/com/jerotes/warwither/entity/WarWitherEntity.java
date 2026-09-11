package com.jerotes.warwither.entity;

import com.jerotes.jerotes.client.sound.BossMusicPlayer;
import com.jerotes.jerotes.config.MainConfig;
import com.jerotes.jerotes.entity.Interface.BossEntity;
import com.jerotes.jerotes.entity.Interface.JerotesEntity;
import com.jerotes.jerotes.entity.Mob.HumanEntity;
import com.jerotes.jerotes.entity.Interface.SpellUseEntity;
import com.jerotes.jerotes.event.JerotesBossEvent;
import com.jerotes.jerotes.util.AttackFind;
import com.jerotes.jerotes.util.EntityAndItemFind;
import com.jerotes.jerotes.util.Main;
import com.jerotes.warwither.client.config.OtherMainConfig;
import com.jerotes.warwither.event.BossBarEvent;
import com.jerotes.warwither.init.WarWitherParticleTypes;
import com.jerotes.warwither.init.WarWitherSoundEvents;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

public class WarWitherEntity extends WitherBoss implements BossEntity, JerotesEntity, NeutralMob, SpellUseEntity {
	private final JerotesBossEvent bossEvent = new JerotesBossEvent(this, this.getUUID(), BossEvent.BossBarColor.PURPLE, true);
	private static final EntityDataAccessor<Integer> SPELL_COOLDOWN = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SPELL_TYPE = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SPELL_USE_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> RUSH_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> RUSH_USE_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> REPEATING_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> REPEATING_USE_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> WALTZ_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> WALTZ_USE_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> METEOR_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> METEOR_USE_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> BOMB_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> BOMB_USE_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> LIGHT_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> LIGHT_USE_TICK = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> LIGHT_LOCK_X = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> LIGHT_LOCK_Y = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> LIGHT_LOCK_Z = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> IS_LEGEND = SynchedEntityData.defineId(WarWitherEntity.class, EntityDataSerializers.BOOLEAN);

	private static final Predicate<LivingEntity> LIVING_ENTITY_SELECTOR = (entity) -> entity.getMobType() != MobType.UNDEAD && entity.attackable();
	public WarWitherEntity(EntityType<? extends WitherBoss> type, Level level) {
		super(type, level);
		this.xpReward = 300;
		if (OtherMainConfig.BossBaseAttributeCanUseConfig) {
			Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(OtherMainConfig.WarWitherMaxHealth);
			this.setHealth(this.getMaxHealth());
			Objects.requireNonNull(this.getAttribute(Attributes.ATTACK_DAMAGE)).setBaseValue(OtherMainConfig.WarWitherMeleeDamage);
			Objects.requireNonNull(this.getAttribute(Attributes.ARMOR)).setBaseValue(OtherMainConfig.WarWitherArmor);
			Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED)).setBaseValue(OtherMainConfig.WarWitherMovementSpeed);
			Objects.requireNonNull(this.getAttribute(Attributes.FLYING_SPEED)).setBaseValue(OtherMainConfig.WarWitherFlyingSpeed);
			Objects.requireNonNull(this.getAttribute(Attributes.ATTACK_KNOCKBACK)).setBaseValue(OtherMainConfig.WarWitherAttackKnockback);
			Objects.requireNonNull(this.getAttribute(Attributes.KNOCKBACK_RESISTANCE)).setBaseValue(OtherMainConfig.WarWitherKnockbackResistance);
		}
		if (level.isClientSide()) {
			BossBarEvent.BOSSES.add(this);
		}
	}
	//百分比
	public boolean hasPercentageDamage() {
		return MainConfig.HasPercentageDamage.contains(this.getEncodeId())
				|| OtherMainConfig.BossHasPercentageDamage || this.isLegend();
	}
	public float PercentageDamage(DamageSource damageSource) {
		if (EntityAndItemFind.MagicResistance(damageSource)) {
			return(float) OtherMainConfig.WarWitherMagicAttackPercentage;
		}
		return (float) OtherMainConfig.WarWitherAttackPercentage;
	}
	//限伤
	public boolean hasDamageCap() {
		return MainConfig.HasDamageCap.contains(this.getEncodeId()) || OtherMainConfig.BossHasDamageCap || this.isLegend();
	}
	public float DamageCap(DamageSource damageSource, Entity entity) {
		return (float) OtherMainConfig.WarWitherDamageCap;
	}
	//间隔
	public boolean hasDamageCooldownTick() {
		return MainConfig.HasDamageCooldownTick.contains(this.getEncodeId()) || OtherMainConfig.BossHasDamageCooldownTick || this.isLegend();
	}
	public float DamageCooldownTick(DamageSource damageSource, Entity entity) {
		float base = 1.0F;
		if (damageSource.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
			base *= 0.5F;
		}
		return (float)OtherMainConfig.WarWitherDamageCooldownTick * base;
	}


	@Override
	public void startSeenByPlayer(@NotNull ServerPlayer serverPlayer) {
		super.startSeenByPlayer(serverPlayer);
		this.bossEvent.addPlayer(serverPlayer);
	}
	@Override
	public void stopSeenByPlayer(@NotNull ServerPlayer serverPlayer) {
		super.stopSeenByPlayer(serverPlayer);
		this.bossEvent.removePlayer(serverPlayer);
	}
	@Override
	public void customServerAiStep() {
		super.customServerAiStep();
		if (this.getInvulnerableTicks() > 0) {
			int j1 = this.getInvulnerableTicks() - 1;
			this.bossEvent.setProgress(1.0F - (float)j1 / 220.0F);
			if (this.tickCount % 10 == 0) {
				this.heal(this.getMaxHealth() / 22);
				if (this.getInvulnerableTicks() < 180) {
					//吸收生命值
					List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0, 8.0, 8.0));
					list.removeIf(entity -> entity.getMobType() == this.getMobType());
					list.removeIf(this::isAlliedTo);
					for (LivingEntity hurt : list) {
						if (AttackFind.FindCanNotAttack(this, hurt)) continue;
						DamageSource damageSource = AttackFind.findDamageType(this, DamageTypes.WITHER, this);
						boolean bl = hurt.hurt(damageSource, this.getMaxHealth() / 22 / 10);
						if (bl) {
							int i = 0;
							if (this.level().getDifficulty() == Difficulty.NORMAL) {
								i = 10;
							} else if (this.level().getDifficulty() == Difficulty.HARD) {
								i = 40;
							}
							if (i > 0) {
								if (!hurt.level().isClientSide()) {
									hurt.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * i, 1));
								}
							}
							if (this.level() instanceof ServerLevel serverLevel) {
								for (int counts = 0; counts < this.getMaxHealth() / 22; ++counts) {
									serverLevel.sendParticles(ParticleTypes.SMOKE, hurt.getRandomX(1), hurt.getRandomY(), hurt.getRandomZ(1), 0, 0, 0, 0, 0);
									serverLevel.sendParticles(ParticleTypes.SMOKE, this.getRandomX(1), this.getRandomY(), this.getRandomZ(1), 0, 0, 0, 0, 0);
								}
							}
						}
					}
				}
			}
		}
		else {
			this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		}
	}

	public static AttributeSupplier.@NotNull Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MAX_HEALTH, 600);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 20);
		builder = builder.add(Attributes.ARMOR, 4);
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.6);
		builder = builder.add(Attributes.FLYING_SPEED, 0.6);
		builder = builder.add(Attributes.ATTACK_KNOCKBACK, 2);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);

		builder = builder.add(Attributes.FOLLOW_RANGE, 128);
		return builder;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new WitherDoNothingGoal());
		this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 40, 20.0F) {
			public boolean canUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canUse();
			}
			public boolean canContinueToUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0) {
			public boolean canUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canUse();
			}
			public boolean canContinueToUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F) {
			public boolean canUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canUse();
			}
			public boolean canContinueToUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, HumanEntity.class, 8.0F) {
			public boolean canUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canUse();
			}
			public boolean canContinueToUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this) {
			public boolean canUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canUse();
			}
			public boolean canContinueToUse() {
				if (WarWitherEntity.this.specialAction()) {
					return false;
				}
				return super.canContinueToUse();
			}
		});
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 0, false, false, LIVING_ENTITY_SELECTOR));
		this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<>(this, false));
	}
	class WitherDoNothingGoal extends Goal {
		public WitherDoNothingGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
		}
		public boolean canUse() {
			return WarWitherEntity.this.getInvulnerableTicks() > 0;
		}
	}

	public void performRangedAttack(@NotNull LivingEntity livingEntity, float f) {
		if (!specialAction()) {
			super.performRangedAttack(livingEntity, f);
		}
	}

	@Override
	protected float getSoundVolume() {
		return 5.0f;
	}
	@Override
	public boolean isPushedByFluid() {
		return false;
	}
	@Override
	public boolean isPushable() {
		return false;
	}
	public SoundEvent getBossMusic() {
		return WarWitherSoundEvents.WAR_WITHER_MUSIC;
	}
	@Override
	public void knockback(double d, double d2, double d3) {
		super.knockback(0, 0, 0);
	}
	@Override
	public void push(double d, double d2, double d3) {
		super.push(0, 0, 0);
	}
	public int getAlternativeTarget(int n) {
		if (specialAction()) {
			return 0;
		}
		return super.getAlternativeTarget(n);
	}
	@Override
	public AABB getAttackBoundingBox() {
		Entity entity = this.getVehicle();
		AABB aabb;
		if (entity != null) {
			AABB aabb1 = entity.getBoundingBox();
			AABB aabb2 = this.getBoundingBox();
			aabb = new AABB(Math.min(aabb2.minX, aabb1.minX), aabb2.minY, Math.min(aabb2.minZ, aabb1.minZ), Math.max(aabb2.maxX, aabb1.maxX), aabb2.maxY, Math.max(aabb2.maxZ, aabb1.maxZ));
		} else {
			aabb = this.getBoundingBox();
		}
		AABB aabb1 = aabb.inflate(Math.sqrt(2.04F) - (double)0.6F, 0.0D, Math.sqrt(2.04F) - (double)0.6F);
		return aabb1.inflate(0.85d, 0.85d, 0.85d);
	}
	@Override
	public boolean isWithinMeleeAttackRange(LivingEntity livingEntity) {
		return this.getAttackBoundingBox().intersects(livingEntity.getBoundingBox());
	}
	public boolean isWitherLightLocking(LivingEntity livingEntity) {
		if (this.getLightUseTick() <= 0) {
			return false;
		}
		if (this.distanceTo(livingEntity) > 128) {
			return false;
		}
		for (int x = -1; x < 2; ++x) {
			for (int y = -1; y < 2; ++y) {
				for (int z = -1; z < 2; ++z) {
					if (livingEntity.getOnPos().equals(new BlockPos(this.getLightLockX() + x, this.getLightLockY() + y, this.getLightLockZ() + z))) {
						return true;
					}
				}
			}
		}
		return false;
	}
	//粒子
	public void sendWarWitherParticles(SimpleParticleType simpleParticleType) {
		this.sendWarWitherParticles(simpleParticleType, false, 3.0f, 0.15f);
	}
	public void sendWarWitherParticles(SimpleParticleType simpleParticleType, boolean bl, float radius, float speed) {
		if (this.level() instanceof ServerLevel serverLevel) {
			Vec3 playerPos = this.position().add(0, this.getY(0.5) - this.getY(), 0);
			int particleCount = 40;

			for (int i = 0; i < particleCount; i++) {
				double angle = this.getRandom().nextDouble() * Math.PI * 2;
				double inclination = this.getRandom().nextDouble() * Math.PI;
				double offsetX = radius * Math.sin(inclination) * Math.cos(angle);
				double offsetY = radius * Math.cos(inclination);
				double offsetZ = radius * Math.sin(inclination) * Math.sin(angle);

				Vec3 particlePos;
				Vec3 velocity;

				if (bl) {
					//从内向外扩散
					particlePos = playerPos;
					Vec3 direction = new Vec3(offsetX, offsetY, offsetZ).normalize();
					velocity = direction.scale(speed);
				} else {
					//从外向内汇聚
					particlePos = playerPos.add(offsetX, offsetY, offsetZ);
					Vec3 direction = playerPos.subtract(particlePos).normalize();
					velocity = direction.scale(speed);
				}

				serverLevel.sendParticles(simpleParticleType,
						particlePos.x, particlePos.y, particlePos.z,
						0, velocity.x, velocity.y, velocity.z, 1.0f);
			}
		}
	}

	public int spellLevel = OtherMainConfig.WarWitherSpellNormalLevel;
	public float rushFindXRot;
	public float rushFindYRot;
	public boolean firstHalfHealthDone = false;
	@Override
	public int getSpellLevel() {
		return this.spellLevel;
	}
	public boolean specialAction() {
		return this.getInvulnerableTicks() > 0 ||
				getSpellUseTick() > 0 ||
				getRushUseTick() > 0 ||
				getRepeatingUseTick() > 0 ||
				getWaltzUseTick() > 0 ||
				getMeteorUseTick() > 0 ||
				getBombUseTick() > 0 ||
		getLightUseTick() > 0;
	}
	public void setSpellCooldown(int n){
		this.getEntityData().set(SPELL_COOLDOWN, n);
	}
	public int getSpellCooldown() {
		return this.getEntityData().get(SPELL_COOLDOWN);
	}
	public void setSpellType(int n){
		this.getEntityData().set(SPELL_TYPE, n);
	}
	public int getSpellType() {
		return this.getEntityData().get(SPELL_TYPE);
	}
	public void setSpellUseTick(int n){
		this.getEntityData().set(SPELL_USE_TICK, n);
	}
	public int getSpellUseTick() {
		return this.getEntityData().get(SPELL_USE_TICK);
	}
	public void setRushTick(int n){
		this.getEntityData().set(RUSH_TICK, n);
	}
	public int getRushTick() {
		return this.getEntityData().get(RUSH_TICK);
	}
	public void setRushUseTick(int n){
		this.getEntityData().set(RUSH_USE_TICK, n);
	}
	public int getRushUseTick() {
		return this.getEntityData().get(RUSH_USE_TICK);
	}
	public void setRepeatingTick(int n){
		this.getEntityData().set(REPEATING_TICK, n);
	}
	public int getRepeatingTick() {
		return this.getEntityData().get(REPEATING_TICK);
	}
	public void setRepeatingUseTick(int n){
		this.getEntityData().set(REPEATING_USE_TICK, n);
	}
	public int getRepeatingUseTick() {
		return this.getEntityData().get(REPEATING_USE_TICK);
	}
	public void setWaltzTick(int n){
		this.getEntityData().set(WALTZ_TICK, n);
	}
	public int getWaltzTick() {
		return this.getEntityData().get(WALTZ_TICK);
	}
	public void setWaltzUseTick(int n){
		this.getEntityData().set(WALTZ_USE_TICK, n);
	}
	public int getWaltzUseTick() {
		return this.getEntityData().get(WALTZ_USE_TICK);
	}
	public void setMeteorTick(int n){
		this.getEntityData().set(METEOR_TICK, n);
	}
	public int getMeteorTick() {
		return this.getEntityData().get(METEOR_TICK);
	}
	public void setMeteorUseTick(int n){
		this.getEntityData().set(METEOR_USE_TICK, n);
	}
	public int getMeteorUseTick() {
		return this.getEntityData().get(METEOR_USE_TICK);
	}
	public void setBombTick(int n){
		this.getEntityData().set(BOMB_TICK, n);
	}
	public int getBombTick() {
		return this.getEntityData().get(BOMB_TICK);
	}
	public void setBombUseTick(int n){
		this.getEntityData().set(BOMB_USE_TICK, n);
	}
	public int getBombUseTick() {
		return this.getEntityData().get(BOMB_USE_TICK);
	}
	public void setLightTick(int n){
		this.getEntityData().set(LIGHT_TICK, n);
	}
	public int getLightTick() {
		return this.getEntityData().get(LIGHT_TICK);
	}
	public void setLightUseTick(int n){
		this.getEntityData().set(LIGHT_USE_TICK, n);
	}
	public int getLightUseTick() {
		return this.getEntityData().get(LIGHT_USE_TICK);
	}
	public void setLightLockX(int n){
		this.getEntityData().set(LIGHT_LOCK_X, n);
	}
	public int getLightLockX() {
		return this.getEntityData().get(LIGHT_LOCK_X);
	}
	public void setLightLockY(int n){
		this.getEntityData().set(LIGHT_LOCK_Y, n);
	}
	public int getLightLockY() {
		return this.getEntityData().get(LIGHT_LOCK_Y);
	}
	public void setLightLockZ(int n){
		this.getEntityData().set(LIGHT_LOCK_Z, n);
	}
	public int getLightLockZ() {
		return this.getEntityData().get(LIGHT_LOCK_Z);
	}
	@Override
	public void setCustomName(@Nullable Component component) {
		super.setCustomName(component);
		this.bossEvent.setName(Objects.requireNonNull(this.getDisplayName()));
	}
	//是否传奇
	public boolean isLegend() {
		return this.getEntityData().get(IS_LEGEND);
	}
	public void setLegend(boolean bl) {
		this.getEntityData().set(IS_LEGEND, bl);
	}
	public boolean isLegendary() {
		return this.isLegend() || hasPercentageDamage() && hasDamageCap() && hasDamageCooldownTick();
	}
	@Override
	public void addAdditionalSaveData(@NotNull CompoundTag compoundTag) {
		super.addAdditionalSaveData(compoundTag);
		compoundTag.putBoolean("IsLegend", this.isLegend());
		compoundTag.putInt("SpellLevel", this.spellLevel);
		compoundTag.putBoolean("FirstHalfHealthDone", this.firstHalfHealthDone);
		compoundTag.putInt("SpellCooldown", this.getSpellCooldown());
		compoundTag.putInt("SpellType", this.getSpellType());
		compoundTag.putInt("SpellUseTick", this.getSpellUseTick());
		compoundTag.putInt("RushTick", this.getRushTick());
		compoundTag.putInt("RushUseTick", this.getRushUseTick());
		compoundTag.putInt("RepeatingTick", this.getRepeatingTick());
		compoundTag.putInt("RepeatingUseTick", this.getRepeatingUseTick());
		compoundTag.putInt("WaltzTick", this.getWaltzTick());
		compoundTag.putInt("WaltzUseTick", this.getWaltzUseTick());
		compoundTag.putInt("MeteorTick", this.getMeteorTick());
		compoundTag.putInt("MeteorUseTick", this.getMeteorUseTick());
		compoundTag.putInt("BombTick", this.getBombTick());
		compoundTag.putInt("BombUseTick", this.getBombUseTick());
		compoundTag.putInt("LightTick", this.getLightTick());
		compoundTag.putInt("LightUseTick", this.getLightUseTick());
		compoundTag.putInt("LightLockX", this.getLightLockX());
		compoundTag.putInt("LightLockY", this.getLightLockY());
		compoundTag.putInt("LightLockZ", this.getLightLockZ());
		compoundTag.putDouble("RushFindXRot", this.rushFindXRot);
		compoundTag.putDouble("RushFindYRot", this.rushFindYRot);
		this.addPersistentAngerSaveData(compoundTag);
	}
	@Override
	public void readAdditionalSaveData(@NotNull CompoundTag compoundTag) {
		super.readAdditionalSaveData(compoundTag);
		this.spellLevel = compoundTag.getInt("SpellLevel");
		this.firstHalfHealthDone = compoundTag.getBoolean("FirstHalfHealthDone");
		if (this.hasCustomName()) {
			this.bossEvent.setName(Objects.requireNonNull(this.getDisplayName()));
		}
		this.setLegend(compoundTag.getBoolean("IsLegend"));
		this.setSpellCooldown(compoundTag.getInt("SpellCooldown"));
		this.setSpellType(compoundTag.getInt("SpellType"));
		this.setSpellUseTick(compoundTag.getInt("SpellUseTick"));
		this.setRushTick(compoundTag.getInt("RushTick"));
		this.setRushUseTick(compoundTag.getInt("RushUseTick"));
		this.setRepeatingTick(compoundTag.getInt("RepeatingTick"));
		this.setRepeatingUseTick(compoundTag.getInt("RepeatingUseTick"));
		this.setWaltzTick(compoundTag.getInt("WaltzTick"));
		this.setWaltzUseTick(compoundTag.getInt("WaltzUseTick"));
		this.setMeteorTick(compoundTag.getInt("MeteorTick"));
		this.setMeteorUseTick(compoundTag.getInt("MeteorUseTick"));
		this.setBombTick(compoundTag.getInt("BombTick"));
		this.setBombUseTick(compoundTag.getInt("BombUseTick"));
		this.setLightTick(compoundTag.getInt("LightTick"));
		this.setLightUseTick(compoundTag.getInt("LightUseTick"));
		this.setLightLockX(compoundTag.getInt("LightLockX"));
		this.setLightLockY(compoundTag.getInt("LightLockY"));
		this.setLightLockZ(compoundTag.getInt("LightLockZ"));
		this.rushFindXRot = compoundTag.getFloat("RushFindXRot");
		this.rushFindYRot = compoundTag.getFloat("RushFindYRot");
		this.readPersistentAngerSaveData(this.level(), compoundTag);
		this.bossEvent.setId(this.getUUID());
	}
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.getEntityData().define(SPELL_COOLDOWN, 0);
		this.getEntityData().define(SPELL_TYPE, 0);
		this.getEntityData().define(SPELL_USE_TICK, 0);
		this.getEntityData().define(RUSH_TICK, 0);
		this.getEntityData().define(RUSH_USE_TICK, 0);
		this.getEntityData().define(REPEATING_TICK, 0);
		this.getEntityData().define(REPEATING_USE_TICK, 0);
		this.getEntityData().define(WALTZ_TICK, 0);
		this.getEntityData().define(WALTZ_USE_TICK, 0);
		this.getEntityData().define(METEOR_TICK, 0);
		this.getEntityData().define(METEOR_USE_TICK, 0);
		this.getEntityData().define(BOMB_TICK, 320);
		this.getEntityData().define(BOMB_USE_TICK, 0);
		this.getEntityData().define(LIGHT_TICK, 320);
		this.getEntityData().define(LIGHT_USE_TICK, 0);
		this.getEntityData().define(LIGHT_LOCK_X, 0);
		this.getEntityData().define(LIGHT_LOCK_Y, 0);
		this.getEntityData().define(LIGHT_LOCK_Z, 0);
		this.getEntityData().define(IS_LEGEND, false);
	}

	private float rotlerp(float p_31443_, float p_31444_, float p_31445_) {
		float f = Mth.wrapDegrees(p_31444_ - p_31443_);
		if (f > p_31445_) {
			f = p_31445_;
		}

		if (f < -p_31445_) {
			f = -p_31445_;
		}

		return p_31443_ + f;
	}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide() && getBossMusic() != null) {
			if (!isSilent() && getTarget() instanceof Player player && player.isAlive()) {
				this.level().broadcastEntityEvent(this, (byte) 67);
			} else {
				this.level().broadcastEntityEvent(this, (byte) 68);
			}
		}
	}
	public float getHeadYRot(int n) {
		if (OtherMainConfig.ReplicateVanillaWitherBehaviorWithoutInheritance) {
			if (this instanceof GetWitherEntity getWitherEntity) {
				return getWitherEntity.getYRotHeadsWarWither()[n];
			}
		}
		return super.getHeadYRot(n);
	}

	public float getHeadXRot(int n) {
		if (OtherMainConfig.ReplicateVanillaWitherBehaviorWithoutInheritance) {
			if (this instanceof GetWitherEntity getWitherEntity) {
				return getWitherEntity.getXRotHeadsWarWither()[n];
			}
		}
		return super.getHeadXRot(n);
	}
	@Override
	public void aiStep() {
		if (OtherMainConfig.ReplicateVanillaWitherBehaviorWithoutInheritance) {
			if (this instanceof GetWitherEntity getWitherEntity) {
				Vec3 vec3 = this.getDeltaMovement().multiply(1.0, 0.6, 1.0);
				if (!this.level().isClientSide && this.getAlternativeTarget(0) > 0) {
					Entity entity = this.level().getEntity(this.getAlternativeTarget(0));
					if (entity != null) {
						double d0 = vec3.y;
						if (this.getY() < entity.getY() || !this.isPowered() && this.getY() < entity.getY() + 5.0) {
							d0 = Math.max(0.0, d0);
							d0 += 0.3 - d0 * 0.6000000238418579;
						}

						vec3 = new Vec3(vec3.x, d0, vec3.z);
						Vec3 vec31 = new Vec3(entity.getX() - this.getX(), 0.0, entity.getZ() - this.getZ());
						if (vec31.horizontalDistanceSqr() > 9.0) {
							Vec3 vec32 = vec31.normalize();
							vec3 = vec3.add(vec32.x * 0.3 - vec3.x * 0.6, 0.0, vec32.z * 0.3 - vec3.z * 0.6);
						}
					}
				}

				this.setDeltaMovement(vec3);
				if (vec3.horizontalDistanceSqr() > 0.05) {
					this.setYRot((float) Mth.atan2(vec3.z, vec3.x) * 57.295776F - 90.0F);
				}
				super.aiStep();
				int j;
				for (j = 0; j < 2; ++j) {
					getWitherEntity.getYRotOHeadsWarWither()[j] = getWitherEntity.getYRotHeadsWarWither()[j];
					getWitherEntity.getXRotOHeadsWarWither()[j] = getWitherEntity.getXRotHeadsWarWither()[j];
				}
				int i1;
				for (j = 0; j < 2; ++j) {
					i1 = this.getAlternativeTarget(j + 1);
					Entity entity1 = null;
					if (i1 > 0) {
						entity1 = this.level().getEntity(i1);
					}

					if (entity1 != null) {
						double d9 = getWitherEntity.getHeadXWarWither(j + 1);
						double d1 = getWitherEntity.getHeadYWarWither(j + 1);
						double d3 = getWitherEntity.getHeadZWarWither(j + 1);
						double d4 = entity1.getX() - d9;
						double d5 = entity1.getEyeY() - d1;
						double d6 = entity1.getZ() - d3;
						double d7 = Math.sqrt(d4 * d4 + d6 * d6);
						float f = (float) (Mth.atan2(d6, d4) * 57.2957763671875) - 90.0F;
						float f1 = (float) (-(Mth.atan2(d5, d7) * 57.2957763671875));
						getWitherEntity.getXRotHeadsWarWither()[j] = this.rotlerp(getWitherEntity.getXRotHeadsWarWither()[j], f1, 40.0F);
						getWitherEntity.getYRotHeadsWarWither()[j] = this.rotlerp(getWitherEntity.getYRotHeadsWarWither()[j], f, 10.0F);
					} else {
						getWitherEntity.getYRotHeadsWarWither()[j] = this.rotlerp(getWitherEntity.getYRotHeadsWarWither()[j], this.yBodyRot, 10.0F);
					}
				}

				boolean flag = this.isPowered();

				for (i1 = 0; i1 < 3; ++i1) {
					double d8 = getWitherEntity.getHeadXWarWither(i1);
					double d10 = getWitherEntity.getHeadYWarWither(i1);
					double d2 = getWitherEntity.getHeadZWarWither(i1);
					this.level().addParticle(ParticleTypes.SMOKE, d8 + this.random.nextGaussian() * 0.30000001192092896, d10 + this.random.nextGaussian() * 0.30000001192092896, d2 + this.random.nextGaussian() * 0.30000001192092896, 0.0, 0.0, 0.0);
					if (flag && this.level().random.nextInt(4) == 0) {
						this.level().addParticle(ParticleTypes.ENTITY_EFFECT, d8 + this.random.nextGaussian() * 0.30000001192092896, d10 + this.random.nextGaussian() * 0.30000001192092896, d2 + this.random.nextGaussian() * 0.30000001192092896, 0.699999988079071, 0.699999988079071, 0.5);
					}
				}

				if (this.getInvulnerableTicks() > 0) {
					for (i1 = 0; i1 < 3; ++i1) {
						this.level().addParticle(ParticleTypes.ENTITY_EFFECT, this.getX() + this.random.nextGaussian(), this.getY() + (double) (this.random.nextFloat() * 3.3F), this.getZ() + this.random.nextGaussian(), 0.699999988079071, 0.699999988079071, 0.8999999761581421);
					}
				}
			}
		}
		else {
			super.aiStep();
		}

		this.bossEvent.update();
		if (!this.level().isClientSide()) {
			this.updatePersistentAnger((ServerLevel)this.level(), true);
		}
		//停止战斗
		if (this.getTarget() != null && (!this.getTarget().isAlive() || this.getTarget() instanceof Player player && (player.isCreative() || player.isSpectator()))) {
			this.setTarget(null);
		}
		//额外生命恢复
		if (this.random.nextInt(900) == 1 && this.isAlive()) {
			this.heal(12.0f);
		}
		//摧毁骑乘物
		Main.destroyRides(this);
		//下降
		Vec3 vec3 = this.getDeltaMovement();
		if (this.getTarget() != null && (this.getTarget().getEyeY() + 12 < this.getEyeY())) {
			this.setDeltaMovement(this.getDeltaMovement().add(0.0, -(0.30000001192092896 - vec3.y) * 0.30000001192092896, 0.0));
			this.hasImpulse = true;
		}

		//生成阶段
		if (this.getInvulnerableTicks() > 0) {
			//粒子
			if (this.getRandom().nextFloat() > 0.5f) {
				this.sendWarWitherParticles(ParticleTypes.SMOKE);
			}
			else if (this.getRandom().nextFloat() > 0.5f)  {
				this.sendWarWitherParticles(ParticleTypes.SOUL);
			}
			else {
				this.sendWarWitherParticles(ParticleTypes.ENCHANT);
			}
			//闪电
			if (this.getInvulnerableTicks() == 110) {
				LightningBolt entity;
				if (!this.level().isRaining() && !this.level().isThundering() && this.level().getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
					this.level().getLevelData().setRaining(true);
				}
				if (this.level() instanceof ServerLevel serverLevel) {
					if ((entity = EntityType.LIGHTNING_BOLT.create(serverLevel)) != null) {
						entity.moveTo(this.getPosition(0));
						serverLevel.addFreshEntity(entity);
					}
				}
			}
		}

		//技能-弹射牵引
		if (this.getHealth() <= this.getMaxHealth() / 2) {
			List<Projectile> listArrow = this.level().getEntitiesOfClass(Projectile.class, this.getBoundingBox().inflate(3.0, 3.0, 3.0));
			listArrow.removeIf(entity -> entity.getOwner() instanceof LivingEntity livingEntity && AttackFind.FindCanNotAttack(this, livingEntity));
			for (Projectile arrow : listArrow) {
				if (arrow == null) continue;
				arrow.setOwner(this);
				arrow.setDeltaMovement(arrow.getDeltaMovement().multiply(-1, -1, -1));
			}
		}

		{
			int spellLevel = this.getSpellLevel() - 1;
			if (this.level().getDifficulty() == Difficulty.NORMAL) {
				spellLevel = this.getSpellLevel();
			} else if (this.level().getDifficulty() == Difficulty.HARD) {
				spellLevel = this.getSpellLevel() + 1;
			}
			//粒子
			if (this.getSpellUseTick() > 0) {
				SimpleParticleType simpleParticleType = getSimpleParticleType();
				this.sendWarWitherParticles(simpleParticleType);
			}
			if (this.getSpellUseTick() == 0) {
				if (!this.level().isClientSide()) {
					this.setSpellType(0);
				}
			}
			if (this.getInvulnerableTicks() <= 0 && this.isAlive()) {
				//半血爆炸与召唤凋零骷髅
				if (this.getHealth() <= this.getMaxHealth() / 2.0F && !this.firstHalfHealthDone && this.isAlive()) {
					if (!this.level().isClientSide()) {
						this.setBombUseTick(80);
					}
					this.firstHalfHealthDone = true;
				}
				//凋零冲撞
				{
					//开始
					if (this.getRushTick() == 480 && this.spellNeed(0, 16, 2)) {
						if (!this.level().isClientSide()) {
							this.setRushUseTick(60);
						}
					}
					if (this.getRushUseTick() == 60) {
						if (!this.level().isClientSide()) {
							this.setRushTick(0);
							this.setSpellUseTick(40);
							this.setSpellCooldown(120);
							this.setSpellType(1);
						}
						if (!this.isSilent()) {
							this.level().playSound(null, this.getX(), this.getY(), this.getZ(), WarWitherSoundEvents.WAR_WITHER_RUSH, this.getSoundSource(), 10.0f, 1.0f);
						}
						if (this.level() instanceof ServerLevel serverLevel) {
							if (!this.isInvisible()) {
								serverLevel.sendParticles(WarWitherParticleTypes.WITHER_RUSH_DISPLAY.get(), this.getX(), this.getBoundingBox().maxY + 0.5, this.getZ(), 0, 0.0, 0.0, 0.0, 0.0);
							}
						}
					}
					if (this.getRushUseTick() > 0) {
						if (this.getRushUseTick() > 20) {
							this.rushFindXRot = this.getXRot();
							this.rushFindYRot = this.getYRot();
							if (this.getTarget() != null) {
								this.getLookControl().setLookAt(this.getTarget(), 360.0f, 360.0f);
								this.lookAt(this.getTarget(), 360.0f, 360.0f);
							}
						}
						this.RushAttack(this.getRushUseTick() <= 20);
						//破坏方块
						if (this.getRushTick() % 2 == 0) {
							if (!this.level().isClientSide()) {
								if (this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
									boolean bl = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
									AABB aABB = this.getBoundingBox().inflate(1);
									for (BlockPos blockPos : BlockPos.betweenClosed(Mth.floor(aABB.minX), Mth.floor(aABB.minY), Mth.floor(aABB.minZ), Mth.floor(aABB.maxX), Mth.floor(aABB.maxY), Mth.floor(aABB.maxZ))) {
										BlockState blockState = this.level().getBlockState(blockPos);
										float block = blockState.getDestroySpeed(this.level(), blockPos);
										if (block >= 50f || block < 0f || !blockState.canEntityDestroy(this.level(), blockPos, this)) continue;
										if (!ForgeEventFactory.onEntityDestroyBlock(this, blockPos, blockState)) continue;
										if (!ForgeHooks.canEntityDestroy(this.level(), blockPos, this)) continue;
										if (!ForgeEventFactory.onEntityDestroyBlock(this, blockPos, blockState)) continue;
										if ((blockState.is(BlockTags.REPLACEABLE_BY_TREES) || blockState.is(BlockTags.DIRT) || blockState.is(BlockTags.SCULK_REPLACEABLE) || blockState.is(BlockTags.STONE_ORE_REPLACEABLES)) && this.getRandom().nextFloat() > 0.05) {
											bl = this.level().destroyBlock(blockPos, false, this) || bl;
										} else {
											bl = this.level().destroyBlock(blockPos, true, this) || bl;
										}
									}
								}
							}
						}
						if (this.getRushUseTick() == 1) {
							this.setDeltaMovement(0, 0, 0);
						}
					}
				}
				//凋零连弩
				{
					//开始
					if (this.getRepeatingTick() == 640 && this.spellNeed(0, 16, 2)) {
						if (!this.level().isClientSide()) {
							this.setRepeatingUseTick(80);
						}
					}
					if (this.getRepeatingUseTick() == 80) {
						if (!this.level().isClientSide()) {
							this.setRepeatingTick(0);
							this.setSpellUseTick(20);
							this.setSpellCooldown(120);
							this.setSpellType(2);
						}
						if (!this.isSilent()) {
							this.level().playSound(null, this.getX(), this.getY(), this.getZ(), WarWitherSoundEvents.WAR_WITHER_REPEATING, this.getSoundSource(), 10.0f, 1.0f);
						}
						if (this.level() instanceof ServerLevel serverLevel) {
							if (!this.isInvisible()) {
								serverLevel.sendParticles(WarWitherParticleTypes.WITHER_REPEATING_CROSSBOW_DISPLAY.get(), this.getX(), this.getBoundingBox().maxY + 0.5, this.getZ(), 0, 0.0, 0.0, 0.0, 0.0);
							}
						}
					}
					if (this.getRepeatingUseTick() > 60) {
						this.rushFindXRot = this.getXRot();
						this.rushFindYRot = this.getYRot();
						this.RushAttack(false);
					}
					if (this.getRepeatingUseTick() > 0) {
						if (this.getTarget() != null) {
							this.getTarget().invulnerableTime = 0;
							this.getLookControl().setLookAt(this.getTarget(), 360.0f, 360.0f);
							this.lookAt(this.getTarget(), 360.0f, 360.0f);
						}
						this.setDeltaMovement(0, 0, 0);
					}
					//发射
					if (this.getRepeatingUseTick() <= 60 && this.getRepeatingUseTick() > 10 && this.getRepeatingUseTick() % 2 == 0) {
						if (this.getTarget() != null) {
							super.performRangedAttack(this.getTarget(), 0);
						}
					}
				}
				//凋零圆舞
				{
					//开始
					if (this.getWaltzTick() == 800 && this.spellNeed(0, 16, 2)) {
						if (!this.level().isClientSide()) {
							this.setWaltzUseTick(80);
						}
					}
					if (this.getWaltzUseTick() == 80) {
						if (!this.level().isClientSide()) {
							this.setWaltzTick(0);
							this.setSpellUseTick(40);
							this.setSpellCooldown(120);
							this.setSpellType(3);
						}
						if (!this.isSilent()) {
							this.level().playSound(null, this.getX(), this.getY(), this.getZ(), WarWitherSoundEvents.WAR_WITHER_WALTZ, this.getSoundSource(), 10.0f, 1.0f);
						}
						if (this.level() instanceof ServerLevel serverLevel) {
							if (!this.isInvisible()) {
								serverLevel.sendParticles(WarWitherParticleTypes.WITHER_WALTZ_DISPLAY.get(), this.getX(), this.getBoundingBox().maxY + 0.5, this.getZ(), 0, 0.0, 0.0, 0.0, 0.0);
							}
						}
					}
					if (this.getWaltzUseTick() > 0) {
						if (this.getTarget() != null) {
							this.getTarget().invulnerableTime = 0;
							this.getLookControl().setLookAt(this.getTarget(), 360.0f, 360.0f);
							this.lookAt(this.getTarget(), 360.0f, 360.0f);
						}
						this.setDeltaMovement(0, 0, 0);
					}
					//发射
					if (this.getWaltzUseTick() <= 60 && this.getWaltzUseTick() > 0 && this.getWaltzUseTick() % 2 == 0) {
						if (this.level() instanceof ServerLevel) {
							Vec3 playerPos = this.position().add(0, this.getY(0.5) - this.getY(), 0);
							for (int i = 0; i < spellLevel * 1.5f; i++) {
								double angle = this.getRandom().nextDouble() * Math.PI * 2;
								double inclination = this.getRandom().nextDouble() * Math.PI;
								double offsetX = 3 * Math.sin(inclination) * Math.cos(angle);
								double offsetY = 3 * Math.cos(inclination);
								double offsetZ = 3 * Math.sin(inclination) * Math.sin(angle);
								Vec3 direction = new Vec3(offsetX, offsetY, offsetZ).normalize();
								Vec3 velocity = direction.scale(0.5);
								WitherSkull witherskull = new WitherSkull(this.level(), this, velocity.x, velocity.y, velocity.z);
								witherskull.setOwner(this);
								witherskull.setDangerous(true);
								witherskull.setPosRaw(playerPos.x, playerPos.y, playerPos.z);
								this.level().addFreshEntity(witherskull);
							}
						}
					}
				}
				//凋零天助
				{
					//开始
					if (this.getMeteorTick() == 1000 && this.spellNeed(0, 32, 4)) {
						if (!this.level().isClientSide()) {
							this.setMeteorUseTick(80);
						}
					}
					if (this.getMeteorUseTick() == 80) {
						if (!this.level().isClientSide()) {
							this.setMeteorTick(0);
							this.setSpellUseTick(40);
							this.setSpellCooldown(120);
							this.setSpellType(4);
						}
						if (!this.isSilent()) {
							this.level().playSound(null, this.getX(), this.getY(), this.getZ(), WarWitherSoundEvents.WAR_WITHER_METEOR, this.getSoundSource(), 10.0f, 1.0f);
						}
						if (this.level() instanceof ServerLevel serverLevel) {
							if (!this.isInvisible()) {
								serverLevel.sendParticles(WarWitherParticleTypes.WITHER_DIVINE_ASSISTANCE_DISPLAY.get(), this.getX(), this.getBoundingBox().maxY + 0.5, this.getZ(), 0, 0.0, 0.0, 0.0, 0.0);
							}
						}
					}
					if (this.getMeteorUseTick() > 0) {
						if (this.getTarget() != null) {
							this.getTarget().invulnerableTime = 0;
							this.getLookControl().setLookAt(this.getTarget(), 360.0f, 360.0f);
							this.lookAt(this.getTarget(), 360.0f, 360.0f);
						}
						this.setDeltaMovement(0, 0, 0);
					}
					//发射
					if (this.getMeteorUseTick() <= 60 && this.getMeteorUseTick() > 0 && this.getTarget() != null && this.getMeteorUseTick() % 5 == 0) {
						Meteor(this, this.getTarget(), spellLevel * 3, spellLevel * 4, 8, 24);
					}
				}
				//凋零炸药
				{
					//开始
					if (this.getBombTick() == 480 && this.getHealth() <= this.getMaxHealth() / 2.0F && this.spellNeed(0, 12, 4)) {
						if (!this.level().isClientSide()) {
							this.setBombUseTick(80);
						}
					}
					if (this.getBombUseTick() == 80) {
						if (!this.level().isClientSide()) {
							this.setBombTick(0);
							this.setSpellUseTick(60);
							this.setSpellCooldown(120);
							this.setSpellType(5);
						}
						if (!this.isSilent()) {
							this.level().playSound(null, this.getX(), this.getY(), this.getZ(), WarWitherSoundEvents.WAR_WITHER_BOMB, this.getSoundSource(), 10.0f, 1.0f);
						}
						if (this.level() instanceof ServerLevel serverLevel) {
							if (!this.isInvisible()) {
								serverLevel.sendParticles(WarWitherParticleTypes.WITHER_DYNAMITE_DISPLAY.get(), this.getX(), this.getBoundingBox().maxY + 0.5, this.getZ(), 0, 0.0, 0.0, 0.0, 0.0);
							}
						}
					}
					if (this.getBombUseTick() > 0) {
						this.setDeltaMovement(0, 0, 0);
					}
					//爆炸
					if (this.getBombUseTick() > 5 && this.getBombUseTick() <= 10) {
						if (this.getTarget() != null) {
							this.getTarget().invulnerableTime = 0;
						}
						if (this.level() instanceof ServerLevel serverLevel) {
							serverLevel.explode(this, this.getX(), this.getEyeY(), this.getZ(), 8f, false, Level.ExplosionInteraction.MOB);
						}
					}
					List<WitherBoss> listBoss = this.level().getEntitiesOfClass(WitherBoss.class, this.getBoundingBox().inflate(64.0, 64.0, 64.0));
					listBoss.removeIf(entity -> this.getTarget() != null && this.getTarget() == entity || entity.getTarget() == this || !((this.getTeam() == null && entity.getTeam() == null) || (entity.isAlliedTo(this))));
					List<WitherSkeleton> listSkeleton = this.level().getEntitiesOfClass(WitherSkeleton.class, this.getBoundingBox().inflate(64.0, 64.0, 64.0));
					listSkeleton.removeIf(entity -> this.getTarget() != null && this.getTarget() == entity || entity.getTarget() == this || !((this.getTeam() == null && entity.getTeam() == null) || (entity.isAlliedTo(this))));
					if (this.getBombUseTick() == 5 && listSkeleton.size() < listBoss.size() * 16) {
						if (this.getTarget() != null) {
							SummonWitherSkeleton(this, this.getTarget(), this.getSpellLevel(), this.getSpellLevel() + 2, 4, 32);
						} else {
							SummonWitherSkeleton(this, null, this.getSpellLevel(), this.getSpellLevel() + 2, 4, 32);
						}
					}
				}
				//凋零光照
				{
					//开始
					if (this.getLightTick() == 640 && this.getHealth() <= this.getMaxHealth() / 2.0F && this.spellNeed(0, 32, 2)) {
						if (!this.level().isClientSide()) {
							this.setLightUseTick(80);
						}
					}
					if (this.getLightUseTick() == 80) {
						if (!this.level().isClientSide()) {
							this.setLightTick(0);
							this.setSpellUseTick(20);
							this.setSpellCooldown(120);
							this.setSpellType(6);
						}
						if (!this.isSilent()) {
							this.level().playSound(null, this.getX(), this.getY(), this.getZ(), WarWitherSoundEvents.WAR_WITHER_LIGHT, this.getSoundSource(), 10.0f, 1.0f);
						}
						if (this.level() instanceof ServerLevel serverLevel) {
							if (!this.isInvisible()) {
								serverLevel.sendParticles(WarWitherParticleTypes.WITHER_ILLUMINATION_DISPLAY.get(), this.getX(), this.getBoundingBox().maxY + 0.5, this.getZ(), 0, 0.0, 0.0, 0.0, 0.0);
							}
						}
					}
					if (this.getLightUseTick() > 0) {
						if (this.getLightUseTick() > 20) {
							if (this.getTarget() != null) {
								this.setLightLockX(this.getTarget().getOnPos().getX());
								this.setLightLockY(this.getTarget().getOnPos().getY() + 1);
								this.setLightLockZ(this.getTarget().getOnPos().getZ());
							}
							if (this.getTarget() != null) {
								this.getLookControl().setLookAt(this.getTarget(), 360.0f, 360.0f);
								this.lookAt(this.getTarget(), 360.0f, 360.0f);
							}
						}
						this.setDeltaMovement(0, 0, 0);
						float xs = this.getLightLockX() + 0.5f;
						float ys = this.getLightLockY();
						float zs = this.getLightLockZ()+ 0.5f;
						Vec3 vec31 = new Vec3(xs, ys, zs);
						if (this.getLightUseTick() <= 20) {
							this.lookAt(EntityAnchorArgument.Anchor.EYES, vec31);
						}
						if (this.level() instanceof ServerLevel serverLevel) {
							for (int i = 0; i < 60; ++i) {
								serverLevel.sendParticles(ParticleTypes.SMOKE, xs - 1.5 + (i / 20f), ys + 0.1f, zs + 1.5, 0, 0.0, 0.0, 0.0, 0.0);
								serverLevel.sendParticles(ParticleTypes.SMOKE, xs - 1.5 + (i / 20f), ys + 0.1f, zs - 1.5, 0, 0.0, 0.0, 0.0, 0.0);
								serverLevel.sendParticles(ParticleTypes.SMOKE, xs + 1.5, ys + 0.1f, zs - 1.5 + (i / 20f), 0, 0.0, 0.0, 0.0, 0.0);
								serverLevel.sendParticles(ParticleTypes.SMOKE, xs - 1.5, ys + 0.1f, zs - 1.5 + (i / 20f), 0, 0.0, 0.0, 0.0, 0.0);
							}
						}
					}
					//攻击
					if (this.getLightUseTick() == 10) {
						if (this.getTarget() != null && isWitherLightLocking(this.getTarget())) {
							if (this.level() instanceof ServerLevel serverLevel) {
								Vec3 vec31 = this.getEyePosition();
								Vec3 vec32 = this.getTarget().getEyePosition().subtract(vec31);
                                Vec3 vec33 = vec32.normalize();
								for (int i = 1; i < Mth.floor(vec32.length()) * 6 + 1; ++i) {
									Vec3 vec34 = vec31.add(vec33.scale(i / 6f));
									serverLevel.sendParticles(ParticleTypes.PORTAL, vec34.x, vec34.y, vec34.z, 1, 0.0, 0.0, 0.0, 0.0);
								}
							}
						}
					}
					if (this.getLightUseTick() == 5) {
						if (this.getTarget() != null && isWitherLightLocking(this.getTarget())) {
							LivingEntity livingEntity = this.getTarget();
							DamageSource damageSource = AttackFind.findDamageType(this, DamageTypes.WITHER, this);
							livingEntity.hurt(damageSource, spellLevel * 8);
							this.heal(spellLevel * 8);
							if (!livingEntity.level().isClientSide()) {
								livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * 12, 3));
							}
							if (this.level() instanceof ServerLevel serverLevel) {
								for (int i = 0; i < 24; ++i) {
									serverLevel.sendParticles(ParticleTypes.SMOKE, livingEntity.getRandomX(0.5), livingEntity.getRandomY(), livingEntity.getRandomZ(0.5), 0, vec3.x, vec3.y - 0.1, vec3.z, 0);
									serverLevel.sendParticles(ParticleTypes.SOUL, livingEntity.getRandomX(0.5), livingEntity.getRandomY(), livingEntity.getRandomZ(0.5), 0, vec3.x, vec3.y - 0.1, vec3.z, 0);
								}
								serverLevel.explode(this, livingEntity.getX(), livingEntity.getEyeY(), livingEntity.getZ(), 0.1f, false, Level.ExplosionInteraction.MOB);
							}
						}
					}
				}
			}
			if (!this.level().isClientSide()) {
				this.setSpellCooldown(Math.max(0, this.getSpellCooldown() - 1));
				this.setSpellUseTick(Math.max(0, this.getSpellUseTick() - 1));
				this.setRushTick(Math.min(480, this.getRushTick() + 1));
				this.setRushUseTick(Math.max(0, this.getRushUseTick() - 1));
				this.setRepeatingTick(Math.min(640, this.getRepeatingTick() + 1));
				this.setRepeatingUseTick(Math.max(0, this.getRepeatingUseTick() - 1));
				this.setWaltzTick(Math.min(800, this.getWaltzTick() + 1));
				this.setWaltzUseTick(Math.max(0, this.getWaltzUseTick() - 1));
				this.setMeteorTick(Math.min(1000, this.getMeteorTick() + 1));
				this.setMeteorUseTick(Math.max(0, this.getMeteorUseTick() - 1));
				this.setBombUseTick(Math.max(0, this.getBombUseTick() - 1));
				this.setLightUseTick(Math.max(0, this.getLightUseTick() - 1));
				if (this.getHealth() <= this.getMaxHealth() / 2.0F) {

					if (this.tickCount % 5 == 0) {
						this.setSpellCooldown(Math.max(0, this.getSpellCooldown() - 1));
						this.setRushTick(Math.min(480, this.getRushTick() + 1));
						this.setRepeatingTick(Math.min(640, this.getRepeatingTick() + 1));
						this.setWaltzTick(Math.min(800, this.getWaltzTick() + 1));
						this.setMeteorTick(Math.min(1000, this.getMeteorTick() + 1));
					}

					this.setBombTick(Math.min(480, this.getBombTick() + 1));
					this.setLightTick(Math.min(640, this.getLightTick() + 1));
				}
			}
			if (this.getTarget() != null) {
				if ((this.getTarget().getEyeY() >= this.getEyeY() && !this.getTarget().onGround())) {
					if (!this.level().isClientSide()) {
						this.setRushTick(Math.min(320, this.getRushTick() + 5));
					}
				}
			}
		}
	}

	private @NotNull SimpleParticleType getSimpleParticleType() {
		SimpleParticleType simpleParticleType = ParticleTypes.SOUL;
		if (this.getSpellType() == 1) {
			simpleParticleType = ParticleTypes.SMOKE;
		}
		if (this.getSpellType() == 2) {
			simpleParticleType = ParticleTypes.CRIT;
		}
		if (this.getSpellType() == 3) {
			simpleParticleType = ParticleTypes.CRIMSON_SPORE;
		}
		if (this.getSpellType() == 4) {
			simpleParticleType = ParticleTypes.WITCH;
		}
		if (this.getSpellType() == 5) {
			simpleParticleType = ParticleTypes.ELECTRIC_SPARK;
		}
		if (this.getSpellType() == 6) {
			simpleParticleType = ParticleTypes.REVERSE_PORTAL;
		}
		return simpleParticleType;
	}

	//前提
	public boolean spellNeed(float min, float max, int time) {
		return this.getSpellCooldown() <= 0 && !this.specialAction() && this.isAlive() && !this.isNoAi() && this.getInvulnerableTicks() <= 0 && this.getTarget() != null && this.getTarget().isAlive()
				&& this.getTarget().distanceTo(this) > min && this.getTarget().distanceTo(this) < max
				&& this.getRandom().nextInt(time * 20) == 1;
	}

	public void RushAttack(boolean bl) {
		if (this.level() instanceof ServerLevel serverLevel) {
			for (int i = 0; i < 5; ++i) {
				Vec3 vec3 = this.getDeltaMovement();
				serverLevel.sendParticles(ParticleTypes.SMOKE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0, vec3.x, vec3.y - 0.1, vec3.z, 0);
				serverLevel.sendParticles(ParticleTypes.SOUL, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0, vec3.x, vec3.y - 0.1, vec3.z, 0);
			}
		}
		this.setXRot(this.rushFindXRot);
		this.setYRot(this.rushFindYRot);
		this.setYBodyRot(this.rushFindYRot);
		this.setYHeadRot(this.rushFindYRot);
		float f = rushFindYRot;
		float f2 = rushFindXRot;
		float f3 = -Mth.sin(f * 0.017453292f) * Mth.cos(f2 * 0.017453292f);
		float f4 = -Mth.sin(f2 * 0.017453292f);
		float f5 = Mth.cos(f * 0.017453292f) * Mth.cos(f2 * 0.017453292f);
		float f6 = Mth.sqrt(f3 * f3 + f4 * f4 + f5 * f5);
		float f7 = 0.5f;
		float rushY = 0f;
		if (this.getTarget() != null) {
			rushY = (float) Math.min(0.35f, (this.getTarget().getY() - this.getY()) / 5f);
		}
		if (!bl) {
			this.setDeltaMovement(-(f3 * (f7 / f6 * 2)) * 0.15, -0.15 * rushY - f4 * (f7 / f6 * 0.15f), -(f5 * (f7 / f6 * 2)) * 0.15);
		}
		else {
			this.setDeltaMovement(f3 * (f7 / f6 * 2), 2 * rushY + f4 * (f7 / f6 * 2), f5 * (f7 / f6 * 2));
		}
		if (!this.isSilent() && this.tickCount % 10 == 0) {
			this.level().playSound(null, this, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1.0f, 1.0f);
		}
		if (bl) {
			//攻击
			if (this.getRushTick() % 5 == 0) {
				List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getAttackBoundingBox().inflate(0.75));
				for (LivingEntity attack : list) {
					if (AttackFind.FindCanNotAttack(this, attack)) continue;
					if (!this.hasLineOfSight(attack)) continue;
					AttackFind.attackBegin(this, attack);
					boolean bl2 = AttackFind.attackAfter(this, attack, this.getHealth() <= this.getMaxHealth() / 2.0F ? 1.5f : 1.0f,  this.getHealth() <= this.getMaxHealth() / 2.0F ? 2.0f : 1.0f, false, 0f);
					if (bl2) {
						int i = 0;
						if (this.level().getDifficulty() == Difficulty.NORMAL) {
							i = 10;
						} else if (this.level().getDifficulty() == Difficulty.HARD) {
							i = 40;
						}
						if (i > 0) {
							if (!attack.level().isClientSide()) {
								attack.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * i, 1));
							}
						}
					}
					if (this.distanceTo(attack) < 2) {
						//横扫效果
						Main.sweepAttack(this);
					}
				}
			}
		}
	}
	public static void SummonWitherSkeleton(LivingEntity caster, LivingEntity target, int countMin, int countMax, int summonDistance, int spellLevelDistance) {
		if (caster.level() instanceof ServerLevel serverLevel) {
			if (target != null) {
				Vec3 vec3 = caster.getEyePosition();
				Vec3 vec32 = target.getEyePosition().subtract(vec3);
				Vec3 vec33 = vec32.normalize();
				for (int i = 1; i < Mth.floor(vec32.length()) * 6 + 1; ++i) {
					Vec3 vec34 = vec3.add(vec33.scale(i / 6f));
					serverLevel.sendParticles(ParticleTypes.SMOKE, vec34.x, vec34.y, vec34.z, 1, 0.0, 0.0, 0.0, 0.0);
				}
			}
			PlayerTeam teams = (PlayerTeam) caster.getTeam();
			int count = countMin;
			if (countMin < countMax) {
				count = Main.randomReach(caster.getRandom(), countMin, countMax);
			}
			for (int i = 0; i < count; ++i) {
				BlockPos summonPos = Main.findSpawnPositionNearFillOnBlock(caster, summonDistance);
				WitherSkeleton witherSkeleton = EntityType.WITHER_SKELETON.spawn(serverLevel, BlockPos.containing(summonPos.getX(), summonPos.getY(), summonPos.getZ()), MobSpawnType.MOB_SUMMONED);
				if (witherSkeleton != null) {
					if (teams != null) {
						serverLevel.getScoreboard().addPlayerToTeam(witherSkeleton.getStringUUID(), teams);
					}
					if (target != null && target != caster) {
						witherSkeleton.setTarget(target);
					}
					serverLevel.sendParticles(ParticleTypes.SMOKE, witherSkeleton.getRandomX(0.5), witherSkeleton.getRandomY(), witherSkeleton.getRandomZ(0.5), 20, 0, 0, 0, 0);
				}
			}
			List<WitherSkeleton> list = serverLevel.getEntitiesOfClass(WitherSkeleton.class, caster.getBoundingBox().inflate(spellLevelDistance, spellLevelDistance, spellLevelDistance));
			for (WitherSkeleton witherSkeleton : list) {
				if (witherSkeleton == null) continue;
				if (witherSkeleton == caster) continue;
				if (witherSkeleton == target) continue;
				if ((caster.distanceTo(witherSkeleton)) > spellLevelDistance * 2) continue;
				if ((witherSkeleton.getTeam() != null || caster.getTeam() != null) && !caster.isAlliedTo(witherSkeleton)) continue;
				if (target != null && target != caster) {
					witherSkeleton.setTarget(target);
				}
			}
			if (target != null && target != caster) {
				serverLevel.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY() + 0.1, target.getZ(), 0, 0.0, 0.0, 0.0, 0.0);
			}
			serverLevel.gameEvent(GameEvent.ENTITY_PLACE, new BlockPos((int) caster.getX(), (int) caster.getY(), (int) caster.getZ()), GameEvent.Context.of(caster));
		}
	}
	public static void Meteor(LivingEntity caster, LivingEntity target, int countMin, int countMax, int summonDistance, int summonHeight) {
		if (caster.level() instanceof ServerLevel serverLevel) {
			int count = countMin;
			if (countMin < countMax) {
				count = Main.randomReach(caster.getRandom(), countMin, countMax);
			}
			if (target == null) {
				return;
			}
			for (int i = 0; i < count; ++i) {
				//目标位置
				BlockPos summonPos = new BlockPos(Main.findSpawnPositionNearFill(caster, summonDistance).getX(), Main.findSpawnPositionNearFill(target, summonDistance).getY() + summonHeight, Main.findSpawnPositionNearFill(caster, summonDistance).getZ()) ;
				WitherSkull witherskull = new WitherSkull(serverLevel, caster, (double) (target.getRandom().nextInt(2 * summonDistance) - summonDistance) / 80f, -0.25, (double) (target.getRandom().nextInt(2 * summonDistance) - summonDistance) / 80f);
				witherskull.setPosRaw(summonPos.getX(), summonPos.getY(), summonPos.getZ());
				witherskull.setOwner(caster);
				serverLevel.addFreshEntity(witherskull);
			}
			serverLevel.gameEvent(GameEvent.ENTITY_PLACE, new BlockPos((int) caster.getX(), (int) caster.getY(), (int) caster.getZ()), GameEvent.Context.of(caster));
		}
	}

	@Override
	public boolean isInvulnerableTo(DamageSource damageSource) {
		if (damageSource.is(DamageTypeTags.IS_FALL)
				|| damageSource.is(DamageTypes.FALLING_ANVIL)
				|| damageSource.is(DamageTypes.FALLING_BLOCK)
				|| damageSource.is(DamageTypes.FALLING_STALACTITE)
				|| damageSource.is(DamageTypes.FLY_INTO_WALL)
				|| damageSource.is(DamageTypes.CACTUS)
				|| damageSource.is(DamageTypes.SWEET_BERRY_BUSH)
				|| damageSource.is(DamageTypes.WITHER)
				|| damageSource.is(DamageTypes.WITHER_SKULL))
			return true;
		return super.isInvulnerableTo(damageSource);
	}
	public boolean hurt(DamageSource damageSource, float amount) {
		if (this.isInvulnerableTo(damageSource)) {
			return false;
		}
		if (damageSource.getEntity() != null && damageSource.getEntity() instanceof WitherBoss witherBoss && witherBoss.getTarget() != this && this.getTarget() != witherBoss && !(this.getTeam() != null && witherBoss.getTeam() != null && this.getTeam() != witherBoss.getTeam())) {
			return false;
		}
		if (!damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.getHealth() <= this.getMaxHealth() / 2 && !(EntityAndItemFind.isMeleeDamage(damageSource) && damageSource.getEntity() instanceof LivingEntity livingEntity && livingEntity.getMainHandItem().getEnchantmentLevel(Enchantments.SMITE) > 0)) {
			amount /= 1.75f;
			if (this.getBombUseTick() > 0) {
				amount /= 2f;
			}
		}
		boolean bl = super.hurt(damageSource, amount);
		if (bl) {
			if (this.getBombUseTick() > 20) {
				if (!level().isClientSide()) {
					this.setBombUseTick(20);
					this.setSpellUseTick(0);
				}
			}
		}
		//灵魂推击
		if (bl && this.getRandom().nextFloat() <= 0.4f
				&& damageSource.getEntity() instanceof LivingEntity
				&& damageSource.getEntity().distanceTo(this) <= 24) {
			for (int i = 0; i < 5; i++) {
				this.sendWarWitherParticles(ParticleTypes.SOUL, true, 6.0f, 0.4f);
			}
			List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.0, 6.0, 6.0));
			for (LivingEntity hurt : list) {
				if (AttackFind.FindCanNotAttack(this, hurt)) continue;
				double d = 0.0;
				if (hurt.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null) {
					d = Math.max(hurt.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 1.0);
				}
				double d2 = Math.max(0, 1 - d) + 0.3f;
				if (!EntityAndItemFind.isNoSpecialKnockback(hurt.getType())) {
					hurt.setDeltaMovement(hurt.getDeltaMovement().add(-(this.getX() - hurt.getX()) * 1.4 * (d2 + 0.3), -(this.getY() - hurt.getY()) * 2 * (d2 + 0.35), -(this.getZ() - hurt.getZ()) * 1.4 * (d2 + 0.3)));
				}
			}
		}
		return bl;
	}

	@Override
	public void handleEntityEvent(byte by) {
		if (by == 67) {
			BossMusicPlayer.playBossMusic(this);
		}
		else if (by == 68) {
			BossMusicPlayer.stopBossMusic(this);
		}
		else {
			super.handleEntityEvent(by);
		}
	}

	@Nullable
	public ItemEntity spawnAtLocation(ItemStack itemStack, float f) {
		if (itemStack.isEmpty()) {
			return null;
		} else if (this.level().isClientSide()) {
			return null;
		} else {
			ItemEntity itementity = new ItemEntity(this.level(), this.getX(), this.getY() + (double)f, this.getZ(), itemStack);
			itementity.setDefaultPickUpDelay();
			//生命值
			CompoundTag compoundTag0 = new CompoundTag();
			itementity.addAdditionalSaveData(compoundTag0);
			compoundTag0.putShort("Health", (short) 10000);
			itementity.readAdditionalSaveData(compoundTag0);
			itementity.setExtendedLifetime();
			if (captureDrops() != null) captureDrops().add(itementity);
			else {
				this.level().addFreshEntity(itementity);
			}
			return itementity;
		}
	}

	@Nullable
	@Override
	public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor serverLevelAccessor, @NotNull DifficultyInstance difficultyInstance, @NotNull MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag compoundTag) {
		if (OtherMainConfig.GenerateOpeningAnimationAll) {
			this.makeInvulnerable();
		}
		return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData, compoundTag);
	}
	@Override
	public void tickDeath() {
		++this.deathTime;
		if (this.deathTime == 5) {
			for (int i = 0; i < 5; i++) {
				this.sendWarWitherParticles(ParticleTypes.SOUL, true, 6.0f, 0.4f);
			}
			List<Player> list = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(6.0, 6.0, 6.0));
			for (Player hurt : list) {
				if (AttackFind.FindCanNotAttack(this, hurt)) continue;
				double d = 0.0;
				if (hurt.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null) {
					d = Math.max(hurt.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 1.0);
				}
				double d2 = Math.max(0, 1 - d) + 0.3f;
				if (!EntityAndItemFind.isNoSpecialKnockback(hurt.getType())) {
					hurt.setDeltaMovement(hurt.getDeltaMovement().add(-(this.getX() - hurt.getX()) * 0.6 * (d2 + 0.3), -(this.getY() - hurt.getY()) * 0.6 * (d2 + 0.35) + 0.2f, -(this.getZ() - hurt.getZ()) * 0.6 * (d2 + 0.3)));
				}
			}
		}
		if (this.deathTime == 35) {

			this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, this.getSoundSource(), 10.0F, 0.5F);
			if (this.level() instanceof ServerLevel serverLevel) {
				for (int i = 0; i < 12; ++i) {
					RandomSource random = RandomSource.create();
					double d = random.nextGaussian() * 0.02;
					double d2 = random.nextGaussian() * 0.02;
					double d3 = random.nextGaussian() * 0.02;
					float x = (float) this.getX((2.0 * random.nextDouble() - 1.0) * ((6.0 + random.nextDouble() * 2)));
					float y = (float) this.getY((2.0 * random.nextDouble() - 1.0) * ((6.0 + random.nextDouble() * 2)));
					float z = (float) this.getZ((2.0 * random.nextDouble() - 1.0) * ((6.0 + random.nextDouble() * 2)));
					serverLevel.sendParticles(ParticleTypes.SOUL, x, y, z, 0, d, d2, d3, 0);
					this.sendWarWitherParticles(ParticleTypes.SOUL, true, 8.0f, 0.4f);
					this.sendWarWitherParticles(ParticleTypes.SOUL, true, 16.0f, 0.7f);
				}
			}
			List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0, 8.0, 8.0));
			for (LivingEntity hurt : list) {
				if (AttackFind.FindCanNotAttack(this, hurt)) continue;
				if (!this.hasLineOfSight(hurt)) continue;
				DamageSource damageSource = AttackFind.findDamageType(this, DamageTypes.EXPLOSION, this);
				hurt.hurt(damageSource, this.getMaxHealth() / 3 / (Math.max(1, (this.distanceTo(hurt)))));
			}
		}
		if (this.deathTime >= 40 && !this.level().isClientSide() && !this.isRemoved()) {
			this.level().broadcastEntityEvent(this, (byte)60);
			this.remove(RemovalReason.KILLED);
		}
	}

	@Nullable
	private UUID persistentAngerTarget;
	private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
	private int remainingPersistentAngerTime;

	@Override
	public int getRemainingPersistentAngerTime() {
		return this.remainingPersistentAngerTime;
	}

	@Override
	public void setRemainingPersistentAngerTime(int n) {
		this.remainingPersistentAngerTime = n;
	}


	@Override
	public void startPersistentAngerTimer() {
		this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
	}

	@Nullable
	@Override
	public UUID getPersistentAngerTarget() {
		return this.persistentAngerTarget;
	}

	@Override
	public void setPersistentAngerTarget(@Nullable UUID uUID) {
		this.persistentAngerTarget = uUID;
	}
}
