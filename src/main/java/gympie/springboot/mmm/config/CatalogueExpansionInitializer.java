package gympie.springboot.mmm.config;

import gympie.springboot.mmm.entity.Herb;
import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.UseCase;
import gympie.springboot.mmm.repository.HerbRepository;
import gympie.springboot.mmm.repository.UseCaseRepository;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.util.UriUtils;

/** Adds source-linked catalogue samples without replacing community contributions. */
@Configuration
public class CatalogueExpansionInitializer {

    private static final String NCCIH = "https://www.nccih.nih.gov/health/herbsataglance";
    private static final String KEW = "https://powo.science.kew.org/";
    private static final String USDA = "https://phytochem.nal.usda.gov/";
    private static final String TROPICAL = "https://tropical.theferns.info/";
    private static final String ELEMENTAL = "https://www.elementalplanet.org/herbs-a-z";
    private static final String CAUTION = "Read the linked source and product-specific safety information; this catalogue record is not a dosage or treatment recommendation.";
    private static final String COMMONS_CREDIT = "Wikimedia Commons contributor · image located through Wikidata";

    /*
     * These file names come from Wikidata's image property and resolve through Commons'
     * stable Special:FilePath redirect. Keeping them here gives the catalogue a real
     * image and a traceable file page without depending on an uncredited photo service.
     */
    private static final Map<String, PlantImage> NEW_HERB_IMAGES = Map.ofEntries(
            Map.entry("Calendula officinalis", commonsImage("Calendula officinalis - Köhler–s Medizinal-Pflanzen-024.jpg", COMMONS_CREDIT)),
            Map.entry("Achillea millefolium", commonsImage("Achillea millefolium vallee-de-grace-amiens 80 22062007 1.jpg", COMMONS_CREDIT)),
            Map.entry("Urtica dioica", commonsImage("Brennnessel 1.JPG", COMMONS_CREDIT)),
            Map.entry("Taraxacum officinale", commonsImage("Maskros 2.jpg", COMMONS_CREDIT)),
            Map.entry("Salvia officinalis", commonsImage("Salvia officinalis L. 3355742911.jpg", COMMONS_CREDIT)),
            Map.entry("Thymus vulgaris", commonsImage("Thymian (Thymus vulgaris), Nationalpark Hohe Tauern.jpg", COMMONS_CREDIT)),
            Map.entry("Salvia rosmarinus", commonsImage("P1090247(4x3)-Rosmarinus officinalis (41960388224).jpg", COMMONS_CREDIT)),
            Map.entry("Althaea officinalis", commonsImage("Althea officinalis flor.jpg", COMMONS_CREDIT)),
            Map.entry("Ulmus rubra", commonsImage("Mature Ulmus rubra in graveyard.jpg", COMMONS_CREDIT)),
            Map.entry("Hydrastis canadensis", commonsImage("Hydrastis canadensis - Köhler–s Medizinal-Pflanzen-209.jpg", COMMONS_CREDIT)),
            Map.entry("Panax quinquefolius", commonsImage("Panax quinquefolius.jpg", COMMONS_CREDIT)),
            Map.entry("Passiflora incarnata", commonsImage("Gc2 passiflora incarnata.jpg", COMMONS_CREDIT)),
            Map.entry("Actaea racemosa", commonsImage("Cimicifuga racemosa 001.jpg", COMMONS_CREDIT)),
            Map.entry("Serenoa repens", commonsImage("SawPalmetto.jpg", COMMONS_CREDIT)),
            Map.entry("Oenothera biennis", commonsImage("Oenothera biennis 20050825 962.jpg", COMMONS_CREDIT)),
            Map.entry("Trifolium pratense", commonsImage("Trifolium pratense - Keila2.jpg", COMMONS_CREDIT)),
            Map.entry("Tanacetum parthenium", commonsImage("Feverfew.jpg", COMMONS_CREDIT)),
            Map.entry("Arnica montana", commonsImage("00 2245 Echte Arnika (Arnica montana).jpg", COMMONS_CREDIT)),
            Map.entry("Centella asiatica", commonsImage("Starr 020803-0094 Centella asiatica.jpg", COMMONS_CREDIT)),
            Map.entry("Hamamelis virginiana", commonsImage("Hamamelis virginiana FlowersLeaves BotGardBln0906.JPG", COMMONS_CREDIT)),
            Map.entry("Hypericum perforatum", commonsImage("Hypericum perforatum i01.jpg", COMMONS_CREDIT)),
            Map.entry("Withania somnifera", commonsImage("Withania somnifera 1DS-II 3-7489.jpg", COMMONS_CREDIT)),
            Map.entry("Piper methysticum", commonsImage("Starr 040318-0058 Piper methysticum.jpg", COMMONS_CREDIT)),
            Map.entry("Turnera diffusa", commonsImage("Tunera diffusa.jpg", COMMONS_CREDIT)),
            Map.entry("Schisandra chinensis", commonsImage("Schisandra sinensis.jpg", COMMONS_CREDIT)),
            Map.entry("Crataegus monogyna", commonsImage("Crataegus monogyna - Common hawthorn.jpg", COMMONS_CREDIT)),
            Map.entry("Plantago major", commonsImage("Grote weegbree bloeiwijze Plantago major subsp. major.jpg", COMMONS_CREDIT)),
            Map.entry("Petroselinum crispum", commonsImage("Petroselinum crispum 003.JPG", COMMONS_CREDIT)),
            Map.entry("Foeniculum vulgare", commonsImage("Fennel (Foeniculum vulgare) - Parc Natural de s'Albufera, Spain 2022-04-18 (02).jpg", COMMONS_CREDIT)),
            Map.entry("Origanum vulgare", commonsImage("Origanum vulgare inflorescence - Keila.jpg", COMMONS_CREDIT)),
            Map.entry("Laurus nobilis", commonsImage("Laurier.jpg", COMMONS_CREDIT)),
            Map.entry("Rosa damascena", commonsImage("Rosa damascena5.jpg", COMMONS_CREDIT)),
            Map.entry("Cinnamomum verum", commonsImage("Cinnamomum verum1.jpg", COMMONS_CREDIT)),
            Map.entry("Syzygium aromaticum", commonsImage("Cengkih.jpg", COMMONS_CREDIT)),
            Map.entry("Elettaria cardamomum", commonsImage("ElettariaCardamomum.jpg", COMMONS_CREDIT)),
            Map.entry("Carum carvi", commonsImage("Carum carvi - Köhler–s Medizinal-Pflanzen-172.jpg", COMMONS_CREDIT)),
            Map.entry("Crocus sativus", commonsImage("Saffran crocus sativus moist.jpg", COMMONS_CREDIT)),
            Map.entry("Digitalis purpurea", commonsImage("Digitalis purpurea 220605.jpg", COMMONS_CREDIT)),
            Map.entry("Atropa belladonna", commonsImage("Atropa belladonna RF.jpg", COMMONS_CREDIT)),
            Map.entry("Aconitum napellus", commonsImage("Aconitum napellus 230705.jpg", COMMONS_CREDIT))
    );

    @Bean
    @Order(2)
    CommandLineRunner expandCatalogue(HerbRepository herbs, UseCaseRepository useCases,
                                      PlatformTransactionManager transactionManager) {
        return arguments -> new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            herbs.findAll().stream().filter(herb -> !herb.hasCategory()).forEach(herb -> herb.setCategory(HerbCategory.REMEDIAL));
            herbs.flush();

            UseCase calming = requiredUseCase(useCases, "Calming routine");
            UseCase digestive = requiredUseCase(useCases, "Digestive comfort");
            UseCase skin = requiredUseCase(useCases, "Skin care");
            UseCase immune = requiredUseCase(useCases, "Immune-system context");
            UseCase circulatory = requiredUseCase(useCases, "Circulatory-system context");
            UseCase liver = requiredUseCase(useCases, "Liver context");
            UseCase movement = requiredUseCase(useCases, "Movement comfort");

            refreshExistingRecord(herbs, "Chamomile", HerbCategory.COMMON, commonsImage("Matricaria_chamomilla.jpg", "C. A. M. Lindman · public domain via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Ginger", HerbCategory.COMMON, commonsImage("Ginger_Root_(Zingiber_officinale).jpg", "Rubel Das · CC0 1.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Lavender", HerbCategory.COMMON, commonsImage("20150822Lavandula_angustifolia.jpg", "AnRo0002 · CC0 1.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Echinacea", HerbCategory.REMEDIAL, commonsImage("Echinacea_purpurea_plant.jpg", "Lena Jaginyan · CC BY 4.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Garlic", HerbCategory.COMMON, commonsImage("Garlic_(Allium_sativum).jpg", "Rubel Das · CC0 1.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Peppermint", HerbCategory.COMMON, commonsImage("Mentha-piperita.JPG", "Wikimedia Commons contributor · GFDL via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Turmeric", HerbCategory.REMEDIAL, commonsImage("Turmeric_plant.jpg", "Rajaramraok · public domain via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Milk thistle", HerbCategory.REMEDIAL, commonsImage("Silybum_marianum.jpg", "Luis nunes alberto · CC BY-SA 3.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Valerian", HerbCategory.REMEDIAL, commonsImage("Valeriana_officinalis_(8393932029).jpg", "Radio Tonreg · CC BY 2.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Comfrey", HerbCategory.POISONOUS, commonsImage("Symphytum_officinale_127798495.jpg", "carabus123 · CC BY 4.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Roselle", HerbCategory.REMEDIAL, commonsImage("Flower_Hibiscus_Sabdariffa.jpg", "B. Simpson · CC BY 3.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Moringa", HerbCategory.REMEDIAL, commonsImage("Moringa_oleifera.jpg", "Krish Dulal · CC BY-SA 3.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Aloe vera", HerbCategory.REMEDIAL, commonsImage("Aloe_vera_Plant.jpg", "Adbh266 · CC BY-SA 4.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Lemon balm", HerbCategory.COMMON, commonsImage("Melissa_officinalis_298706407.jpg", "Alex Abair · CC BY 4.0 via Wikimedia Commons"));
            refreshExistingRecord(herbs, "Holy basil", HerbCategory.REMEDIAL, commonsImage("Ocimum_tenuiflorum_5725.jpg", "Vengolis · CC BY-SA 4.0 via Wikimedia Commons"));

            ensureHerb(herbs, "Calendula", "Calendula officinalis", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A flowering herb recorded in botanical and herbal reference collections.", CAUTION, ELEMENTAL, Set.of(skin));
            ensureHerb(herbs, "Yarrow", "Achillea millefolium", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A widespread flowering herb whose traditional-use record should be read with its source context.", CAUTION, USDA, Set.of(skin, movement));
            ensureHerb(herbs, "Stinging nettle", "Urtica dioica", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A familiar herb documented in ethnobotanical and botanical collections.", CAUTION, USDA, Set.of(movement));
            ensureHerb(herbs, "Dandelion", "Taraxacum officinale", PlantType.HERB, HerbCategory.COMMON,
                    "A common flowering plant with a broad traditional-use record.", CAUTION, USDA, Set.of(digestive));
            ensureHerb(herbs, "Sage", "Salvia officinalis", PlantType.SHRUB, HerbCategory.COMMON,
                    "An aromatic shrub used as a culinary and traditional herb in many regions.", CAUTION, ELEMENTAL, Set.of(digestive));
            ensureHerb(herbs, "Thyme", "Thymus vulgaris", PlantType.SHRUB, HerbCategory.COMMON,
                    "A small aromatic shrub listed in botanical and herb reference collections.", CAUTION, ELEMENTAL, Set.of(immune));
            ensureHerb(herbs, "Rosemary", "Salvia rosmarinus", PlantType.SHRUB, HerbCategory.COMMON,
                    "An aromatic evergreen shrub, also known by the synonym Rosmarinus officinalis.", CAUTION, KEW, Set.of(circulatory));
            ensureHerb(herbs, "Marshmallow", "Althaea officinalis", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A flowering herb documented in historical and contemporary materia medica references.", CAUTION, USDA, Set.of(digestive, skin));
            ensureHerb(herbs, "Slippery elm", "Ulmus rubra", PlantType.TREE, HerbCategory.REMEDIAL,
                    "A North American tree represented in botanical and ethnobotanical records.", CAUTION, USDA, Set.of(digestive));
            ensureHerb(herbs, "Goldenseal", "Hydrastis canadensis", PlantType.HERB, HerbCategory.RARE,
                    "A North American woodland herb placed in the catalogue's rare-and-uncommon browsing group.", CAUTION, KEW, Set.of(immune));
            ensureHerb(herbs, "American ginseng", "Panax quinquefolius", PlantType.HERB, HerbCategory.RARE,
                    "A woodland plant placed in the catalogue's rare-and-uncommon browsing group.", CAUTION, KEW, Set.of(immune));
            ensureHerb(herbs, "Passionflower", "Passiflora incarnata", PlantType.VINE, HerbCategory.REMEDIAL,
                    "A climbing flowering plant included in traditional-use reference contexts.", CAUTION, NCCIH, Set.of(calming));
            ensureHerb(herbs, "Black cohosh", "Actaea racemosa", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A North American perennial represented in NCCIH's herb-reference collection.", CAUTION, NCCIH, Set.of(movement));
            ensureHerb(herbs, "Saw palmetto", "Serenoa repens", PlantType.SHRUB, HerbCategory.REMEDIAL,
                    "A small palm-like shrub included in evidence and safety reference contexts.", CAUTION, NCCIH, Set.of(circulatory));
            ensureHerb(herbs, "Evening primrose", "Oenothera biennis", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A flowering plant with a recorded history in herbal and botanical resources.", CAUTION, NCCIH, Set.of(skin));
            ensureHerb(herbs, "Red clover", "Trifolium pratense", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A clover species represented in herb-reference collections.", CAUTION, NCCIH, Set.of(circulatory));
            ensureHerb(herbs, "Feverfew", "Tanacetum parthenium", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A flowering herb included in NCCIH's reference collection.", CAUTION, NCCIH, Set.of(calming));
            ensureHerb(herbs, "Arnica", "Arnica montana", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A mountain flowering plant recorded in traditional topical-use contexts.", "Arnica products can carry significant safety concerns; avoid self-treatment and read the linked source.", NCCIH, Set.of(skin, movement));
            ensureHerb(herbs, "Gotu kola", "Centella asiatica", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A low-growing plant documented by tropical and ethnobotanical reference sources.", CAUTION, TROPICAL, Set.of(skin));
            ensureHerb(herbs, "Witch hazel", "Hamamelis virginiana", PlantType.SHRUB, HerbCategory.REMEDIAL,
                    "A deciduous shrub with a documented traditional topical-use record.", CAUTION, USDA, Set.of(skin));
            ensureHerb(herbs, "St. John's wort", "Hypericum perforatum", PlantType.HERB, HerbCategory.REMEDIAL,
                    "A flowering herb with a dedicated safety and evidence context in NCCIH resources.", "This plant can interact with many medicines. Read the linked source and ask a pharmacist or clinician before using products.", NCCIH, Set.of(calming));
            ensureHerb(herbs, "Ashwagandha", "Withania somnifera", PlantType.SHRUB, HerbCategory.REMEDIAL,
                    "A shrub documented in traditional medicine systems and contemporary reference collections.", CAUTION, NCCIH, Set.of(calming));
            ensureHerb(herbs, "Kava", "Piper methysticum", PlantType.SHRUB, HerbCategory.REMEDIAL,
                    "A Pacific plant represented in evidence and safety reference contexts.", "Kava products can pose serious safety risks, including liver injury. Read the linked source before considering any product.", NCCIH, Set.of(calming, liver));
            ensureHerb(herbs, "Damiana", "Turnera diffusa", PlantType.SHRUB, HerbCategory.REMEDIAL,
                    "A shrub noted in ethnobotanical reference contexts.", CAUTION, USDA, Set.of(calming));
            ensureHerb(herbs, "Schisandra", "Schisandra chinensis", PlantType.VINE, HerbCategory.REMEDIAL,
                    "A woody vine documented in botanical and traditional-use references.", CAUTION, KEW, Set.of(liver));
            ensureHerb(herbs, "Hawthorn", "Crataegus monogyna", PlantType.SHRUB, HerbCategory.REMEDIAL,
                    "A thorny shrub or small tree represented in evidence and traditional-use references.", CAUTION, NCCIH, Set.of(circulatory));
            ensureHerb(herbs, "Broadleaf plantain", "Plantago major", PlantType.HERB, HerbCategory.COMMON,
                    "A common herb recorded in botanical and ethnobotanical collections.", CAUTION, USDA, Set.of(skin));
            ensureHerb(herbs, "Parsley", "Petroselinum crispum", PlantType.HERB, HerbCategory.COMMON,
                    "A familiar culinary herb that also appears in ethnobotanical records.", CAUTION, USDA, Set.of(digestive));
            ensureHerb(herbs, "Fennel", "Foeniculum vulgare", PlantType.HERB, HerbCategory.COMMON,
                    "An aromatic flowering herb represented in culinary and traditional-use references.", CAUTION, NCCIH, Set.of(digestive));
            ensureHerb(herbs, "Oregano", "Origanum vulgare", PlantType.HERB, HerbCategory.COMMON,
                    "An aromatic herb widely recorded in botanical and culinary reference collections.", CAUTION, KEW, Set.of(digestive));
            ensureHerb(herbs, "Bay laurel", "Laurus nobilis", PlantType.TREE, HerbCategory.COMMON,
                    "An evergreen Mediterranean tree with a long culinary and ethnobotanical record.", CAUTION, KEW, Set.of(digestive));
            ensureHerb(herbs, "Rose", "Rosa damascena", PlantType.SHRUB, HerbCategory.COMMON,
                    "A fragrant shrub represented in botanical and topical-care reference contexts.", CAUTION, KEW, Set.of(skin));
            ensureHerb(herbs, "Cinnamon", "Cinnamomum verum", PlantType.TREE, HerbCategory.COMMON,
                    "A tropical evergreen tree whose bark is widely used as a spice.", CAUTION, TROPICAL, Set.of(digestive));
            ensureHerb(herbs, "Clove", "Syzygium aromaticum", PlantType.TREE, HerbCategory.COMMON,
                    "An evergreen tropical tree known for its aromatic flower buds.", CAUTION, TROPICAL, Set.of(digestive));
            ensureHerb(herbs, "Cardamom", "Elettaria cardamomum", PlantType.HERB, HerbCategory.COMMON,
                    "A tropical flowering plant represented in food and ethnobotanical reference collections.", CAUTION, TROPICAL, Set.of(digestive));
            ensureHerb(herbs, "Caraway", "Carum carvi", PlantType.HERB, HerbCategory.COMMON,
                    "An aromatic flowering herb documented in culinary and ethnobotanical records.", CAUTION, USDA, Set.of(digestive));
            ensureHerb(herbs, "Saffron crocus", "Crocus sativus", PlantType.HERB, HerbCategory.RARE,
                    "A cultivated crocus placed in the catalogue's rare-and-uncommon browsing group.", CAUTION, KEW, Set.of(calming));
            ensureHerb(herbs, "Foxglove", "Digitalis purpurea", PlantType.HERB, HerbCategory.POISONOUS,
                    "A toxic flowering plant included for identification and safety awareness, not home use.", "Poisonous: do not ingest or prepare. Seek urgent poison-control or emergency guidance after a suspected exposure.", KEW, Set.of(movement));
            ensureHerb(herbs, "Deadly nightshade", "Atropa belladonna", PlantType.HERB, HerbCategory.POISONOUS,
                    "A toxic plant included for identification and safety awareness, not home use.", "Poisonous: do not ingest or prepare. Seek urgent poison-control or emergency guidance after a suspected exposure.", KEW, Set.of(calming));
            ensureHerb(herbs, "Monkshood", "Aconitum napellus", PlantType.HERB, HerbCategory.POISONOUS,
                    "A highly toxic flowering plant included for identification and safety awareness, not home use.", "Poisonous: do not ingest or prepare. Seek urgent poison-control or emergency guidance after a suspected exposure.", KEW, Set.of(movement));
        });
    }

    private static UseCase requiredUseCase(UseCaseRepository repository, String name) {
        return repository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new IllegalStateException("Missing initial catalogue use case: " + name));
    }

    private static void refreshExistingRecord(HerbRepository repository, String name, HerbCategory category, PlantImage image) {
        repository.findByCommonNameIgnoreCase(name).ifPresent(herb -> {
            herb.setCategory(category);
            if (image != null) {
                herb.updateImageAttribution(image.url(), image.credit(), image.creditUrl());
            }
            repository.save(herb);
        });
    }

    private static void ensureHerb(HerbRepository repository, String commonName, String scientificName, PlantType type,
                                   HerbCategory category, String description, String safety, String source,
                                   Set<UseCase> useCases) {
        Herb herb = repository.findByCommonNameIgnoreCase(commonName)
                .orElseGet(() -> new Herb(commonName, scientificName, type, category, description, safety,
                        null, null, null, source));
        herb.update(commonName, scientificName, type, category, description, safety,
                herb.getImageUrl(), herb.getImageCredit(), herb.getImageCreditUrl(), source);
        PlantImage image = NEW_HERB_IMAGES.get(scientificName);
        if (image != null && (herb.getImageUrl() == null || herb.getImageUrl().isBlank())) {
            herb.updateImageAttribution(image.url(), image.credit(), image.creditUrl());
        }
        herb.replaceUseCases(useCases);
        repository.save(herb);
    }

    private static PlantImage commonsImage(String fileName, String credit) {
        String encoded = UriUtils.encodePathSegment(fileName, StandardCharsets.UTF_8);
        return new PlantImage("https://commons.wikimedia.org/wiki/Special:FilePath/" + encoded + "?width=960",
                credit, "https://commons.wikimedia.org/wiki/File:" + encoded);
    }

    private record PlantImage(String url, String credit, String creditUrl) {
    }
}
