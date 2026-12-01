package xzeroair.trinkets.util.helpers;

import com.google.common.base.Predicate;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.Pair;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.Reference;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Shared targeting, segment intersection and optional beam traversal. Gameplay effects belong to callers. */
public final class RayTraceHelper {

    private static final double STEP_EPSILON = 0.0001D;
    private static final Predicate<Entity> DEFAULT_ENTITY_PREDICATE = TargetingPredicates.targetable();

    private RayTraceHelper() {
    }

    public static RayTraceResult rayTrace(EntityLivingBase entity, boolean useLiquids) {
        double distance = 5.0D;
        if (entity instanceof EntityPlayer) {
            distance = entity.getEntityAttribute(EntityPlayer.REACH_DISTANCE).getAttributeValue();
        }
        return rayTrace(entity.world, entity, distance, useLiquids, !useLiquids);
    }

    public static RayTraceResult rayTrace(World world, EntityLivingBase entity, boolean useLiquids) {
        double distance = 5.0D;
        if (entity instanceof EntityPlayer) {
            distance = entity.getEntityAttribute(EntityPlayer.REACH_DISTANCE).getAttributeValue();
        }
        return rayTrace(world, entity, distance, useLiquids, !useLiquids);
    }

    public static RayTraceResult rayTrace(EntityLivingBase entity, double distance) {
        return rayTrace(entity.world, entity, distance, false, true);
    }

    public static RayTraceResult rayTrace(EntityLivingBase entity, double distance, boolean useLiquids) {
        return rayTrace(entity.world, entity, distance, useLiquids, !useLiquids);
    }

    public static RayTraceResult rayTrace(World world, EntityLivingBase entity, double distance, boolean useLiquids) {
        return rayTrace(world, entity, distance, useLiquids, !useLiquids);
    }

    public static RayTraceResult rayTrace(World world, @Nonnull EntityLivingBase entity, double distance, boolean useLiquids, boolean ignoreBlockWithoutBoundingBox) {
        final Vec3d start = entity.getPositionEyes(1F);
        final Vec3d lookVec = entity.getLookVec();
        final Vec3d end = start.add(lookVec.x * distance, lookVec.y * distance, lookVec.z * distance);
        return getRaytraceResult(world, entity, start, end, distance, useLiquids, ignoreBlockWithoutBoundingBox, null);
    }

    @Nullable
    public static RayTraceResult getRaytraceResult(@Nonnull World world, @Nullable Entity entity, Vec3d start, Vec3d end, double distance, boolean useLiquids, boolean ignoreBlockWithoutBoundingBox, @Nullable Predicate<Entity> predicate) {
        final RayTraceResult blockHit = world.rayTraceBlocks(start, end, useLiquids, ignoreBlockWithoutBoundingBox, false);
        final Vec3d entityEnd = blockHit == null ? end : blockHit.hitVec;
        final double limit = blockHit == null ? distance : Math.min(distance, start.distanceTo(blockHit.hitVec));
        final EntityHit entityHit = findClosestEntityHit(world, entity, start, entityEnd, predicate, Collections.emptySet(), 0D);
        return entityHit != null && entityHit.getDistance() < limit ? entityHit.getHit() : blockHit;
    }

    public static void rayTraceEntity(@Nonnull Beam beam, Function<Entity, Boolean> consumer) {
        final List<EntityHit> hits = findEntityHits(beam.getWorld(), beam.getEntity(), beam.getStart(), beam.getEnd(), null);
        boolean found = false;
        for (final EntityHit hit : hits) {
            if (hit.getDistance() < beam.getDist()) {
                consumer.apply(hit.getEntity());
                found = true;
            }
        }
        if (!found) {
            consumer.apply(null);
        }
    }

    public static void drawLightning(@Nonnull Vec3d start, @Nonnull Vec3d end, World world, float intensity) {
        final int color = 2515356;
        Trinkets.proxy.renderEffect(Reference.EFFECT_LIGHTNING, world, start.x, start.y, start.z, end.x, end.y, end.z, color, 0.9F, intensity);
        Trinkets.proxy.renderEffect(Reference.EFFECT_LIGHTNING_ORB, world, start.x, start.y, start.z, end.x, end.y, end.z, color, 0.9F, intensity);
    }

    public static class Beam {

        private final World world;
        private final EntityLivingBase player;
        private final double maxDist;
        private Vec3d start;
        private Vec3d lookVec;
        private Vec3d end;
        private double dist;
        private final double accuracy;
        private final Random rand = new Random();

        public Beam(World world, EntityLivingBase player, double maxDist, double accuracy) {
            this.world = world;
            this.player = player;
            this.maxDist = maxDist;
            this.accuracy = accuracy / 2;
            this.calculate();
        }

        public Beam(World world, EntityLivingBase source, Vec3d start, Vec3d lookVec, double maxDist) {
            this.world = world;
            this.player = source;
            this.maxDist = maxDist;
            this.accuracy = 0.0D;
            this.calculate(start, lookVec);
        }

        private void calculate() {
            final float yaw = this.player.rotationYaw;
            final float pitch = this.player.rotationPitch;
            final float rayYaw = (yaw + (float) (((2 * this.accuracy) * this.rand.nextDouble()) - this.accuracy)) % 360;
            final float rayPitch = pitch + (float) (((2 * this.accuracy) * this.rand.nextDouble()) - this.accuracy);
            this.calculate(this.player.getPositionEyes(1F), Vec3d.fromPitchYaw(rayPitch, rayYaw));
        }

        private void calculate(Vec3d start, Vec3d lookVec) {
            this.start = start;
            this.lookVec = lookVec.normalize();
            this.end = this.start.add(this.lookVec.scale(this.maxDist));
            final RayTraceResult result = this.world.rayTraceBlocks(this.start, this.end, false, true, false);
            this.dist = result == null ? this.maxDist : this.start.distanceTo(result.hitVec);
            if (result != null) {
                this.end = result.hitVec;
            }
        }

        public Vec3d getStart() {
            return this.start;
        }

        public Vec3d getLookVec() {
            return this.lookVec;
        }

        public Vec3d getEnd() {
            return this.end;
        }

        public double getDist() {
            return this.dist;
        }

        public World getWorld() {
            return this.world;
        }

        public EntityLivingBase getEntity() {
            return this.player;
        }

        public double getMaxDist() {
            return this.maxDist;
        }
    }

    /**
     * Raytraces all entity hits in path order and lets the caller accumulate a value.
     */
    public static <R> R raytraceEntities(World world, @Nullable Entity source, Vec3d start, Vec3d end, Predicate<Entity> predicate, R initialValue, BiFunction<EntityHit, R, R> handler) {
        R result = initialValue;
        for (final EntityHit hit : findEntityHits(world, source, start, end, predicate)) {
            result = handler.apply(hit, result);
        }
        return result;
    }

    /**
     * Traces a beam with a caller-controlled remaining-energy budget. Callbacks own the gameplay
     * effect and energy consumed by each collision. The helper only owns collision order, path
     * segments, scattering, and stop conditions.
     */
    public static <R> BeamTraceResult<R> traceBeam(RaytraceSettings settings, double energy, Predicate<Entity> entityPredicate, R initialValue, BeamHitHandler<BlockHit, R> blockHandler, BeamHitHandler<EntityHit, R> entityHandler) {
        final List<TraceSegment> segments = new ArrayList<>();
        final Set<Entity> hitEntities = new HashSet<>();
        final Random random = new Random();
        Vec3d position = settings.getStart();
        Vec3d direction = settings.getDirection();
        double travelled = 0.0D;
        BlockPos passedBlock = null;
        R value = initialValue;

        while ((energy > 0.0D) && (travelled < settings.getDistance())) {
            final double remainingDistance = settings.getDistance() - travelled;
            final Vec3d end = position.add(direction.scale(remainingDistance));
            final BlockHit blockHit = findNextBlock(settings, position, end, travelled, passedBlock);
            final double blockDistance = blockHit == null ? remainingDistance : position.distanceTo(blockHit.getHit().hitVec);
            final Vec3d entityEnd = position.add(direction.scale(blockDistance));
            final EntityHit entityHit = findClosestEntityHit(settings.getWorld(), settings.getSource(), position, entityEnd, entityPredicate, hitEntities, travelled);

            if (entityHit != null) {
                final BeamHitResult<R> step = entityHandler.apply(entityHit, energy, value);
                if (step == null) {
                    break;
                }
                value = step.getValue();
                segments.add(new TraceSegment(position, entityHit.getHit().hitVec, direction, energy, step.getEnergy(), null, entityHit));
                travelled += position.distanceTo(entityHit.getHit().hitVec);
                position = entityHit.getHit().hitVec;
                energy = step.getEnergy();
                hitEntities.add(entityHit.getEntity());
                if (!step.shouldContinue() || energy <= 0D) {
                    break;
                }
                final double advance = Math.min(STEP_EPSILON, Math.max(0D, settings.getDistance() - travelled));
                position = position.add(direction.scale(advance));
                travelled += advance;
                continue;
            }

            if (blockHit == null) {
                segments.add(new TraceSegment(position, end, direction, energy, energy, null, null));
                travelled += remainingDistance;
                break;
            }

            final boolean transparent = settings.isTransparent(blockHit.getState());
            final boolean passThrough = settings.shouldPassThroughTransparentBlocks() && transparent;
            final BeamHitResult<R> step = blockHandler.apply(blockHit, energy, value);
            if (step == null) {
                break;
            }
            value = step.getValue();
            segments.add(new TraceSegment(position, blockHit.getHit().hitVec, direction, energy, step.getEnergy(), blockHit, null));
            travelled += blockDistance;
            position = blockHit.getHit().hitVec;
            energy = step.getEnergy();
            if (!step.shouldContinue() || !passThrough || energy <= 0D) {
                break;
            }
            final double advance = Math.min(STEP_EPSILON, Math.max(0D, settings.getDistance() - travelled));
            position = position.add(direction.scale(advance));
            travelled += advance;
            passedBlock = blockHit.getPos();
            if (settings.shouldScatterFluids() && blockHit.getState().getMaterial().isLiquid()) {
                direction = settings.getFluidScatter().apply(direction, blockHit, random).normalize();
            }
            if (settings.getTransparentInaccuracy() > 0.0D) {
                direction = addInaccuracy(direction, settings.getTransparentInaccuracy(), random);
            }
        }
        return new BeamTraceResult<>(value, energy, travelled, segments);
    }

    /**
     * Raytraces block hits in path order. The return value and block behavior belong entirely to the
     * supplied callback.
     */
    public static <R> R raytraceBlocks(RaytraceSettings settings, R initialValue, BiFunction<BlockHit, R, BlockTraceStep<R>> handler) {
        R value = initialValue;
        final Vec3d direction = settings.getDirection();
        Vec3d position = settings.getStart();
        double travelled = 0D;
        BlockPos passedBlock = null;
        while (travelled < settings.getDistance()) {
            final double remaining = settings.getDistance() - travelled;
            final Vec3d end = position.add(direction.scale(remaining));
            final BlockHit hit = findNextBlock(settings, position, end, travelled, passedBlock);
            if (hit == null) {
                break;
            }
            final BlockTraceStep<R> step = handler.apply(hit, value);
            if (step == null) {
                break;
            }
            value = step.getValue();
            if (!step.shouldContinue() || !settings.shouldPassThroughTransparentBlocks() || !settings.isTransparent(hit.getState())) {
                break;
            }
            passedBlock = hit.getPos();
            final double hitDistance = position.distanceTo(hit.getHit().hitVec);
            final double advance = Math.min(STEP_EPSILON, Math.max(0D, remaining - hitDistance));
            travelled += hitDistance + advance;
            position = hit.getHit().hitVec.add(direction.scale(advance));
        }
        return value;
    }


    public static List<BlockHit> findBlocks(RaytraceSettings settings) {
        return raytraceBlocks(settings, new ArrayList<>(), (hit, hits) -> {
            hits.add(hit);
            return new BlockTraceStep<>(hits, true);
        });
    }

    public static List<EntityHit> findEntityHits(World world, @Nullable Entity source, Vec3d start, Vec3d end, @Nullable Predicate<Entity> predicate) {
        return findEntityHits(world, source, start, end, predicate, Collections.emptySet(), 0.0D);
    }

    private static List<EntityHit> findEntityHits(World world, @Nullable Entity source, Vec3d start, Vec3d end, @Nullable Predicate<Entity> predicate, Set<Entity> excluding, double distanceOffset) {
        final AxisAlignedBB bounds = new AxisAlignedBB(start.x, start.y, start.z, end.x, end.y, end.z).grow(1.0D);
        final Predicate<Entity> effectivePredicate = entity -> !excluding.contains(entity) && (predicate == null ? DEFAULT_ENTITY_PREDICATE.apply(entity) : predicate.apply(entity));
        final List<Entity> candidates = world.getEntitiesInAABBexcluding(source, bounds, effectivePredicate);
        final List<EntityHit> hits = new ArrayList<>();
        for (final Entity entity : candidates) {
            final EntityHit hit = intersectEntity(entity, start, end, distanceOffset);
            if (hit != null) {
                hits.add(hit);
            }
        }
        hits.sort(Comparator.comparingDouble(EntityHit::getDistance));
        return hits;
    }

    public static List<Pair<Entity, Double>> findEntityDistances(World world, @Nullable Entity source, Vec3d start, Vec3d end, @Nullable Predicate<Entity> predicate) {
        final List<Pair<Entity, Double>> entities = new ArrayList<>();
        for (final EntityHit hit : findEntityHits(world, source, start, end, predicate)) {
            entities.add(Pair.of(hit.getEntity(), hit.getDistance()));
        }
        return entities;
    }

    @Nullable
    public static EntityHit findClosestEntityHit(World world, @Nullable Entity source, Vec3d start, Vec3d end, @Nullable Predicate<Entity> predicate, Set<Entity> excluding, double distanceOffset) {
        final AxisAlignedBB bounds = new AxisAlignedBB(start.x, start.y, start.z, end.x, end.y, end.z).grow(1.0D);
        final Predicate<Entity> effectivePredicate = entity -> !excluding.contains(entity) && (predicate == null ? DEFAULT_ENTITY_PREDICATE.apply(entity) : predicate.apply(entity));
        EntityHit nearest = null;
        for (final Entity entity : world.getEntitiesInAABBexcluding(source, bounds, effectivePredicate)) {
            final EntityHit hit = intersectEntity(entity, start, end, distanceOffset);
            if (hit != null && (nearest == null || hit.getDistance() < nearest.getDistance())) {
                nearest = hit;
            }
        }
        return nearest;
    }

    @Nullable
    private static EntityHit intersectEntity(Entity entity, Vec3d start, Vec3d end, double distanceOffset) {
        final AxisAlignedBB box = entity.getEntityBoundingBox().grow(entity.getCollisionBorderSize());
        if (box.contains(start)) {
            return new EntityHit(entity, new RayTraceResult(entity, start), distanceOffset);
        }
        final RayTraceResult hit = box.calculateIntercept(start, end);
        return hit == null ? null : new EntityHit(entity, new RayTraceResult(entity, hit.hitVec), distanceOffset + start.distanceTo(hit.hitVec));
    }

    @Nullable
    private static BlockHit findNextBlock(RaytraceSettings settings, Vec3d start, Vec3d end, double distanceOffset, @Nullable BlockPos passedBlock) {
        Vec3d cursor = start;
        final Vec3d direction = end.subtract(start).normalize();
        final double distance = start.distanceTo(end);
        while (start.distanceTo(cursor) <= distance) {
            final RayTraceResult hit = settings.getWorld()
                    .rayTraceBlocks(cursor, end, settings.shouldUseLiquids(), settings.shouldIgnoreBlocksWithoutBoundingBox(), false);
            if (hit == null || hit.typeOfHit != Type.BLOCK) {
                return null;
            }
            final BlockPos pos = hit.getBlockPos();
            if (!pos.equals(passedBlock)) {
                return new BlockHit(pos, settings.getWorld()
                        .getBlockState(pos), hit, distanceOffset + start.distanceTo(hit.hitVec));
            }
            // Passing a block should not charge its entry and exit surfaces separately.
            // Only the block query advances; entity queries still cover the full segment.
            double exitDistance = Double.POSITIVE_INFINITY;
            if (direction.x != 0D) {
                exitDistance = Math.min(exitDistance, ((direction.x > 0D ? pos.getX() + 1D : pos.getX()) - cursor.x) / direction.x);
            }
            if (direction.y != 0D) {
                exitDistance = Math.min(exitDistance, ((direction.y > 0D ? pos.getY() + 1D : pos.getY()) - cursor.y) / direction.y);
            }
            if (direction.z != 0D) {
                exitDistance = Math.min(exitDistance, ((direction.z > 0D ? pos.getZ() + 1D : pos.getZ()) - cursor.z) / direction.z);
            }
            if (!Double.isFinite(exitDistance)) {
                return null;
            }
            cursor = cursor.add(direction.scale(Math.max(0D, exitDistance) + STEP_EPSILON));
        }
        return null;
    }

    private static Vec3d addInaccuracy(Vec3d direction, double degrees, Random random) {
        final double yaw = Math.toRadians((((random.nextDouble() * 2.0D) - 1.0D) * degrees));
        final double pitch = Math.toRadians((((random.nextDouble() * 2.0D) - 1.0D) * degrees));
        final double cosYaw = Math.cos(yaw);
        final double sinYaw = Math.sin(yaw);
        final double cosPitch = Math.cos(pitch);
        final double sinPitch = Math.sin(pitch);
        final double x = (direction.x * cosYaw) - (direction.z * sinYaw);
        final double z = (direction.x * sinYaw) + (direction.z * cosYaw);
        return new Vec3d(x, (direction.y * cosPitch) - (z * sinPitch), (direction.y * sinPitch) + (z * cosPitch)).normalize();
    }

    public interface BeamHitHandler<T, R> {

        BeamHitResult<R> apply(T hit, double energy, R value);
    }

    public interface FluidScatter {

        Vec3d apply(Vec3d direction, BlockHit hit, Random random);
    }

    public static class BlockTraceStep<R> {

        private final R value;
        private final boolean continueTrace;

        public BlockTraceStep(R value, boolean continueTrace) {
            this.value = value;
            this.continueTrace = continueTrace;
        }

        public R getValue() {
            return this.value;
        }

        public boolean shouldContinue() {
            return this.continueTrace;
        }
    }

    public static class BeamHitResult<R> extends BlockTraceStep<R> {

        private final double energy;

        public BeamHitResult(R value, double energy, boolean continueTrace) {
            super(value, continueTrace);
            this.energy = energy;
        }

        public double getEnergy() {
            return this.energy;
        }
    }

    public static class RaytraceSettings {

        private final World world;
        private final Entity source;
        private final Vec3d start;
        private final Vec3d direction;
        private final double distance;
        private boolean useLiquids;
        private boolean ignoreBlocksWithoutBoundingBox = true;
        private boolean passThroughTransparentBlocks;
        private Predicate<IBlockState> transparentPredicate = state -> false;
        private double transparentInaccuracy;
        private boolean scatterFluids;
        private FluidScatter fluidScatter = (direction, hit, random) -> direction;

        public RaytraceSettings(World world, @Nullable Entity source, Vec3d start, Vec3d direction, double distance) {
            this.world = world;
            this.source = source;
            this.start = start;
            this.direction = direction.normalize();
            this.distance = distance;
        }

        public World getWorld() {
            return this.world;
        }

        @Nullable
        public Entity getSource() {
            return this.source;
        }

        public Vec3d getStart() {
            return this.start;
        }

        public Vec3d getDirection() {
            return this.direction;
        }

        public double getDistance() {
            return this.distance;
        }

        public boolean shouldUseLiquids() {
            return this.useLiquids;
        }

        public RaytraceSettings setUseLiquids(boolean useLiquids) {
            this.useLiquids = useLiquids;
            return this;
        }

        public boolean shouldIgnoreBlocksWithoutBoundingBox() {
            return this.ignoreBlocksWithoutBoundingBox;
        }

        public RaytraceSettings setIgnoreBlocksWithoutBoundingBox(boolean ignoreBlocksWithoutBoundingBox) {
            this.ignoreBlocksWithoutBoundingBox = ignoreBlocksWithoutBoundingBox;
            return this;
        }

        public boolean shouldPassThroughTransparentBlocks() {
            return this.passThroughTransparentBlocks;
        }

        public RaytraceSettings setPassThroughTransparentBlocks(boolean passThroughTransparentBlocks) {
            this.passThroughTransparentBlocks = passThroughTransparentBlocks;
            return this;
        }

        public RaytraceSettings setTransparentPredicate(Predicate<IBlockState> transparentPredicate) {
            this.transparentPredicate = transparentPredicate == null ? state -> false : transparentPredicate;
            return this;
        }

        public boolean isTransparent(IBlockState state) {
            return this.transparentPredicate.apply(state);
        }

        public double getTransparentInaccuracy() {
            return this.transparentInaccuracy;
        }

        public RaytraceSettings setTransparentInaccuracy(double transparentInaccuracy) {
            this.transparentInaccuracy = Math.max(0.0D, transparentInaccuracy);
            return this;
        }

        public boolean shouldScatterFluids() {
            return this.scatterFluids;
        }

        public RaytraceSettings setScatterFluids(boolean scatterFluids) {
            this.scatterFluids = scatterFluids;
            return this;
        }

        public FluidScatter getFluidScatter() {
            return this.fluidScatter;
        }

        public RaytraceSettings setFluidScatter(FluidScatter fluidScatter) {
            this.fluidScatter = fluidScatter == null ? (direction, hit, random) -> direction : fluidScatter;
            return this;
        }
    }

    public static class BlockHit {

        private final BlockPos pos;
        private final IBlockState state;
        private final RayTraceResult hit;
        private final double distance;

        public BlockHit(BlockPos pos, IBlockState state, RayTraceResult hit, double distance) {
            this.pos = pos;
            this.state = state;
            this.hit = hit;
            this.distance = distance;
        }

        public BlockPos getPos() {
            return this.pos;
        }

        public IBlockState getState() {
            return this.state;
        }

        public RayTraceResult getHit() {
            return this.hit;
        }

        public double getDistance() {
            return this.distance;
        }
    }

    public static class EntityHit {

        private final Entity entity;
        private final RayTraceResult hit;
        private final double distance;

        public EntityHit(Entity entity, RayTraceResult hit, double distance) {
            this.entity = entity;
            this.hit = hit;
            this.distance = distance;
        }

        public Entity getEntity() {
            return this.entity;
        }

        public RayTraceResult getHit() {
            return this.hit;
        }

        public double getDistance() {
            return this.distance;
        }
    }

    public static class TraceSegment {

        private final Vec3d start;
        private final Vec3d end;
        private final Vec3d direction;
        private final double energyBefore;
        private final double energyAfter;
        private final BlockHit blockHit;
        private final EntityHit entityHit;

        public TraceSegment(Vec3d start, Vec3d end, Vec3d direction, double energyBefore, double energyAfter, @Nullable BlockHit blockHit, @Nullable EntityHit entityHit) {
            this.start = start;
            this.end = end;
            this.direction = direction;
            this.energyBefore = energyBefore;
            this.energyAfter = energyAfter;
            this.blockHit = blockHit;
            this.entityHit = entityHit;
        }

        public Vec3d getStart() {
            return this.start;
        }

        public Vec3d getEnd() {
            return this.end;
        }

        public Vec3d getDirection() {
            return this.direction;
        }

        public double getEnergyBefore() {
            return this.energyBefore;
        }

        public double getEnergyAfter() {
            return this.energyAfter;
        }

        @Nullable
        public BlockHit getBlockHit() {
            return this.blockHit;
        }

        @Nullable
        public EntityHit getEntityHit() {
            return this.entityHit;
        }
    }

    public static class BeamTraceResult<R> {

        private final R value;
        private final double remainingEnergy;
        private final double travelledDistance;
        private final List<TraceSegment> segments;

        public BeamTraceResult(R value, double remainingEnergy, double travelledDistance, List<TraceSegment> segments) {
            this.value = value;
            this.remainingEnergy = remainingEnergy;
            this.travelledDistance = travelledDistance;
            this.segments = Collections.unmodifiableList(new ArrayList<>(segments));
        }

        public R getValue() {
            return this.value;
        }

        public double getRemainingEnergy() {
            return this.remainingEnergy;
        }

        public double getTravelledDistance() {
            return this.travelledDistance;
        }

        public List<TraceSegment> getSegments() {
            return this.segments;
        }
    }
}
