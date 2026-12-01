package xzeroair.trinkets.capabilities.race;

import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.util.damage.DamageModifierPool;
import xzeroair.trinkets.util.damage.DamageRulePool;
import xzeroair.trinkets.util.helpers.EntityHelper;

/** Caches one entity's server-side damage rules; equipment changes invalidate it through callers. */
public class DamageRuleCache {

    protected final EntityProperties properties;
    protected DamageRulePool pool;
    protected int configRevision = -1;
    protected EntityRacePropertiesHandler raceHandler;

    public DamageRuleCache(EntityProperties properties) {
        this.properties = properties;
    }

    public void invalidate() {
        if (!EntityHelper.isServerWorld(this.properties.getEntity())) {
            return;
        }
        this.pool = null;
        this.raceHandler = null;
    }

    /** Non-server queries return an empty pool; client presentation uses collectPresentationRules instead. */
    public DamageRulePool getPool() {
        if (!EntityHelper.isServerWorld(this.properties.getEntity())) {
            return DamageModifierPool.collect(this.properties);
        }
        EntityRacePropertiesHandler raceHandler = this.properties.getRaceHandler();
        if (this.pool == null || this.raceHandler != raceHandler || this.configRevision != DamageModifierPool.revision) {
            this.pool = DamageModifierPool.collect(this.properties);
            this.raceHandler = raceHandler;
            this.configRevision = DamageModifierPool.revision;
        }
        return this.pool;
    }
}
