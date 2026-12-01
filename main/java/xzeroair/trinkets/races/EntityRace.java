package xzeroair.trinkets.races;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
import xzeroair.trinkets.Registries;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.init.EntityRaces;
import xzeroair.trinkets.races.dragon.RaceDragon;
import xzeroair.trinkets.races.dragon.RaceDragonDefaultInformation;
import xzeroair.trinkets.races.dwarf.RaceDwarf;
import xzeroair.trinkets.races.dwarf.RaceDwarfDefaultInformation;
import xzeroair.trinkets.races.elf.RaceElf;
import xzeroair.trinkets.races.elf.RaceElfDefaultInformation;
import xzeroair.trinkets.races.faelis.RaceFaelis;
import xzeroair.trinkets.races.faelis.RaceFaelisDefaultInformation;
import xzeroair.trinkets.races.fairy.RaceFairy;
import xzeroair.trinkets.races.fairy.RaceFairyDefaultInformation;
import xzeroair.trinkets.races.goblin.RaceGoblin;
import xzeroair.trinkets.races.goblin.RaceGoblinDefaultInformation;
import xzeroair.trinkets.races.human.RaceHuman;
import xzeroair.trinkets.races.human.RaceHumanDefaultInformation;
import xzeroair.trinkets.races.slime.RaceSlime;
import xzeroair.trinkets.races.slime.RaceSlimeDefaultInformation;
import xzeroair.trinkets.races.taurus.RaceTaurus;
import xzeroair.trinkets.races.taurus.RaceTaurusDefaultInformation;
import xzeroair.trinkets.races.titan.RaceTitan;
import xzeroair.trinkets.races.titan.RaceTitanDefaultInformation;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.helpers.TranslationHelper;
import xzeroair.trinkets.util.interfaces.IDescriptionInterface;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class EntityRace extends IForgeRegistryEntry.Impl<EntityRace> implements IDescriptionInterface {

    public static final ForgeRegistry<EntityRace> Registry = Registries.getRaceRegistry();


    protected final UUID uuid;
    protected final String name;
    protected int primaryColor = 3289650;
    protected int secondaryColor = 16777215;

    protected int raceHeight = 100;
    protected int raceWidth = 100;
    protected boolean canFly = false;
    protected RaceHandlerFactory raceHandlerFactory = (entity, properties, raceCache) -> new EmptyHandler(entity, properties);
    protected Supplier<RaceDefaultInformationWrapper> raceInformation = RaceDefaultInformationWrapper::new;

    private EntityRace(String name, String uuid, int color1, int color2, boolean internal) {
        this(name, uuid, color1, color2);
        this.setRegistryName(name);
    }

    public EntityRace(String name, String uuid, int color1, int color2) {
        this.name = name;
        this.uuid = UUID.fromString(uuid);
        this.primaryColor = color1;
        this.secondaryColor = color2;
    }

    public int getID() {
        return Registry.getID(this);
    }

    public static int getIdFromRace(EntityRace race) {
        return race == null ? 0 : Registry.getID(race);
    }

    public static EntityRace getRaceById(int id) {
        return Registry.getValue(id);
    }

    public static EntityRace getByUUID(UUID uuid) {
        for (EntityRace race : Registry.getValuesCollection()) {
            if (race.getUUID().compareTo(uuid) == 0) {
                return race;
            }
        }
        return EntityRaces.none;
    }

    /**
     * Tries to get a race by its name (e.g. human) or a String representation of
     * a numerical ID. If both fail, null is returned.
     */
    @Nullable
    public static EntityRace getByNameOrId(String id) {
        final EntityRace race = Registry.getValue(new ResourceLocation(id.toLowerCase()));

        if (race == null) {
            try {
                return getRaceById(Integer.parseInt(id));
            } catch (final NumberFormatException ignored) {
            }
        }

        return race;
    }


    public String getName() {
        return this.name;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public int getRaceHeight() {
        return this.raceHeight;
    }

    public String getTranslationKey() {
        return ConstantsLang.RACE + "." + this.getName().toLowerCase();
    }

    @Override
    public String getDisplayName() {
        return I18n.translateToLocal(this.getTranslationKey().toLowerCase() + ".name").trim();
    }

    @Override
    public void getDescription(List<String> tooltips, int rendMod, int rendID) {
        String translationKey = this.getTranslationKey();
        final TranslationHelper helper = TranslationHelper.INSTANCE;
        for (int i = 1; i <= 10; i++) {
            final String string = helper.getLangTranslation(translationKey + ".tooltip" + i);
            if (!helper.isStringEmpty(string)) {
                tooltips.add(string);
            }
        }
    }

    public EntityRace setRaceHeight(int raceHeight) {
        this.raceHeight = raceHeight;
        return this;
    }

    public int getRaceWidth() {
        return this.raceWidth;
    }

    public EntityRace setRaceWidth(int raceWidth) {
        this.raceWidth = raceWidth;
        return this;
    }

    public EntityRace setRaceSize(int sizeV) {
        return this.setRaceHeight(sizeV).setRaceWidth(sizeV);
    }

    public boolean canFly() {
        return this.canFly;
    }

    public EntityRace setCanFly(boolean canFly) {
        this.canFly = canFly;
        return this;
    }

    public int getPrimaryColor() {
        return this.primaryColor;
    }

    public int getSecondaryColor() {
        return this.secondaryColor;
    }

    /** Sets the constructor used for new handlers; null restores the default. Existing handlers are not replaced. */
    public EntityRace setRaceHandlerFactory(RaceHandlerFactory factory) {
        this.raceHandlerFactory = factory != null ? factory : (entity, properties, raceCache) -> new EmptyHandler(entity, properties);
        return this;
    }

    public EntityRacePropertiesHandler getRaceHandler(@Nullable EntityLivingBase e, @Nullable EntityProperties properties) {
        return this.getRaceHandler(e, properties, new RaceCache(this));
    }

    public EntityRacePropertiesHandler getRaceHandler(@Nullable EntityLivingBase e, @Nullable EntityProperties properties, RaceCache raceCache) {
        if (raceCache == null) {
            return this.getRaceHandler(e, properties);
        }
        return this.raceHandlerFactory.create(e, properties, raceCache);
    }

    /** Sets the information queried lazily; null restores generic defaults. */
    public EntityRace setRaceInformation(Supplier<RaceDefaultInformationWrapper> information) {
        this.raceInformation = information != null ? information : RaceDefaultInformationWrapper::new;
        return this;
    }

    public RaceDefaultInformationWrapper getRaceInformation() {
        return this.raceInformation.get();
    }

    public boolean isNone() {
        return this.name.compareTo("None") == 0;
    }


    //@formatter:off
	public static void registerRaces() {
		registerRace((new EntityRace("None"		, "00000000-0000-0000-0000-000000000000", 11107684, 16374701, true)).setRaceSize(100));
		registerRace((new EntityRace("Human"		, "c82ec7c3-2a9d-4a08-b0dd-7ce086c6771b", 11107684, 16374701, true)).setRaceHandlerFactory(RaceHuman::new).setRaceInformation(() -> RaceHumanDefaultInformation.INSTANCE).setRaceSize(100).setRaceHeight(TrinketsConfig.SERVER.RACES.HUMAN.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.HUMAN.SIZE.width));
		registerRace((new EntityRace("Fairy"		, "e5869fac-0949-41f2-889b-4e6b8ca6d2e7", 12514535, 962222, true)).setRaceHandlerFactory(RaceFairy::new).setRaceInformation(() -> RaceFairyDefaultInformation.INSTANCE).setRaceSize(25).setRaceHeight(TrinketsConfig.SERVER.RACES.FAIRY.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.FAIRY.SIZE.width).setCanFly(true));
		registerRace((new EntityRace("Dwarf"		, "917b555b-944a-4e44-afb6-ca638c6d91e5", 10832170, 7039851, true)).setRaceHandlerFactory(RaceDwarf::new).setRaceInformation(() -> RaceDwarfDefaultInformation.INSTANCE).setRaceSize(75).setRaceHeight(TrinketsConfig.SERVER.RACES.DWARF.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.DWARF.SIZE.width));
		registerRace((new EntityRace("Titan"		, "a3bc433b-7bb7-4bd9-a88c-5fd120d04d59", 10066329, 3223595, true)).setRaceHandlerFactory(RaceTitan::new).setRaceInformation(() -> RaceTitanDefaultInformation.INSTANCE).setRaceSize(300).setRaceHeight(TrinketsConfig.SERVER.RACES.TITAN.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.TITAN.SIZE.width));
		registerRace((new EntityRace("Elf"		, "25f92404-35f3-453b-ad48-9b788b2e12fc", 16374701, 11107684, true)).setRaceHandlerFactory(RaceElf::new).setRaceInformation(() -> RaceElfDefaultInformation.INSTANCE).setRaceSize(100).setRaceHeight(TrinketsConfig.SERVER.RACES.ELF.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.ELF.SIZE.width));
		registerRace((new EntityRace("Goblin"		, "d917999a-0399-4c39-bfc5-79784dfff6ed", 6588004, 3096367, true)).setRaceHandlerFactory(RaceGoblin::new).setRaceInformation(() -> RaceGoblinDefaultInformation.INSTANCE).setRaceSize(50).setRaceHeight(TrinketsConfig.SERVER.RACES.GOBLIN.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.GOBLIN.SIZE.width));
		registerRace((new EntityRace("Faelis"		, "cdccefa8-6a67-4394-b70d-c737953887a2", 16571252, 4465933, true)).setRaceHandlerFactory(RaceFaelis::new).setRaceInformation(() -> RaceFaelisDefaultInformation.INSTANCE).setRaceSize(85).setRaceHeight(TrinketsConfig.SERVER.RACES.FAELIS.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.FAELIS.SIZE.width));
		registerRace((new EntityRace("Dragon"		, "3b75821e-6ec6-4dfe-9612-b7a988a7b30b", 3289650, 9509561, true)).setRaceHandlerFactory(RaceDragon::new).setRaceInformation(() -> RaceDragonDefaultInformation.INSTANCE).setRaceSize(120).setRaceHeight(TrinketsConfig.SERVER.RACES.DRAGON.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.DRAGON.SIZE.width).setCanFly(true));
		registerRace((new EntityRace("Slime"		, "5db9c85c-f830-44c7-b02f-8368ee5eca8a", 5349437, 5349437, true)).setRaceHandlerFactory(RaceSlime::new).setRaceInformation(() -> RaceSlimeDefaultInformation.INSTANCE).setRaceSize(100).setRaceHeight(TrinketsConfig.SERVER.RACES.SLIME.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.SLIME.SIZE.width));
		registerRace((new EntityRace("Taurus"		, "07f0d6c2-4177-412e-8de5-07c401209e44", 1315860, 4271658, true)).setRaceHandlerFactory(RaceTaurus::new).setRaceInformation(() -> RaceTaurusDefaultInformation.INSTANCE).setRaceSize(120).setRaceHeight(TrinketsConfig.SERVER.RACES.TAURUS.SIZE.height).setRaceWidth(TrinketsConfig.SERVER.RACES.TAURUS.SIZE.width));
	}
    //@formatter:on

    protected static void registerRace(EntityRace race) {
        Registry.register(race);
    }

    @FunctionalInterface
    public interface RaceHandlerFactory {

        /** Creates a fresh handler, including for item queries without a live entity. */
        EntityRacePropertiesHandler create(@Nullable EntityLivingBase entity, @Nullable EntityProperties properties, RaceCache raceCache);
    }
}
