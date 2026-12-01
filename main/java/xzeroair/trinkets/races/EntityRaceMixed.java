package xzeroair.trinkets.races;

public class EntityRaceMixed extends EntityRace {

    EntityRace primary;
    EntityRace sub;

    public EntityRaceMixed(String name, String uuid) {
        super(name, uuid, 0, 0);
        // TODO: Provide access to each component race's colors.
    }

    public EntityRace getPrimary() {
        return primary;
    }

    public EntityRaceMixed setPrimary(EntityRace primary) {
        this.primary = primary;
        return this;
    }

    public EntityRace getSub() {
        return sub;
    }

    public EntityRaceMixed setSub(EntityRace sub) {
        this.sub = sub;
        return this;
    }


}
