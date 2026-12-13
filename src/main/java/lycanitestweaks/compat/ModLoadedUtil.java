package lycanitestweaks.compat;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.common.versioning.VersionRange;

import java.util.List;

public abstract class ModLoadedUtil {

    // Only used in Mixins
    public static final String BLOODMOON_MODID = "bloodmoon";
    public static final String CHAMPIONS_MODID = "champions";
    public static final String CLAIMIT_MODID = "claimitapi";
    public static final String COLLISIONDAMAGE_MODID = "collisiondamage";
    public static final String FIRSTAID_MODID = "firstaid";
    public static final String INCONTROL_MODID = "incontrol";
    public static final String INFERNALMOBS_MODID = "infernalmobs";
    public static final String SHIELDBREAK_MODID = "shieldbreak";
    public static final String SWITCHBOW_MODID = "switchbow";

    // Mixins and LoadedContainer
    public static final String BATTLETOWERS_MODID = "battletowers";
    public static final String BAUBLES_MODID = "baubles";
    public static final String DDD_MODID = "distinctdamagedescriptions";
    public static final String EAGLEMIXINS_MODID = "eaglemixins";
    public static final String EBW_MODID = "ebwizardry";
    public static final String ICEANDFIRE_MODID = "iceandfire";
    public static final String POTIONCORE_MODID = "potioncore";
    public static final String QUALITYTOOLS_MODID = "qualitytools";
    public static final String REACHFIX_MODID = "reachfix";
    public static final String RLCOMBAT_MODID = "bettercombatmod";
    public static final String RLTWEAKER_MODID = "rltweaker";
    public static final String SME_MODID = "somanyenchantments";
    public static final String SRP_MODID = "srparasites";

    public static LoadedContainer battleTowers = new LoadedContainer(BATTLETOWERS_MODID);
    public static LoadedContainer baubles = new LoadedContainer(BAUBLES_MODID);
    public static LoadedContainer ddd = new LoadedContainer(DDD_MODID);
    public static LoadedContainer eagleMixins = new LoadedContainer(EAGLEMIXINS_MODID);
    public static LoadedContainer ebWizardry = new LoadedContainer(EBW_MODID);
    public static LoadedContainer iceandfire = new LoadedContainer(ICEANDFIRE_MODID);
    public static LoadedContainer potionCore = new LoadedContainer(POTIONCORE_MODID);
    public static LoadedContainer qualityTools = new LoadedContainer(QUALITYTOOLS_MODID);
    public static LoadedContainer reachFix = new LoadedContainer(REACHFIX_MODID);
    public static LoadedContainer rlCombat = new LoadedContainer(RLCOMBAT_MODID);
    public static LoadedContainer rltweaker = new LoadedContainer(RLTWEAKER_MODID);
    public static LoadedContainer sme = new LoadedContainer(SME_MODID);
    public static LoadedContainer srp = new LoadedContainer(SRP_MODID);

    // Nischhelm style
    public static boolean versionInRange(LoadedContainer container, String version) {
        if (!container.isLoaded()) return false;
        VersionRange range;
        try {
            range = VersionRange.createFromVersionSpec(version);
        } catch (Exception e) {
            return false;
        }
        return range.containsVersion(container.getVersion());
    }

    public static class LoadedContainer{
        private Boolean isLoaded = null;
        private DefaultArtifactVersion version;
        private final String key;
        private String name;
        public List<String> authorList;
        private LoadedContainer(String key){
            this.key = key;
        }
        public boolean isLoaded(){
            if(this.isLoaded == null) isLoaded = Loader.isModLoaded(key);
            return isLoaded;
        }
        public DefaultArtifactVersion getVersion(){
            if(version == null) version = new DefaultArtifactVersion(Loader.instance().getIndexedModList().get(key).getVersion());
            return version;
        }
        public String getName(){
            if(name == null) name = Loader.instance().getIndexedModList().get(key).getName();
            return name;
        }
        public boolean containsAuthor(String author) {
            if(authorList == null) authorList = Loader.instance().getIndexedModList().get(key).getMetadata().authorList;
            return authorList.contains(author);
        }
    }
}
