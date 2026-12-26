package com.example.data.world

import com.example.data.model.*

data class ClubSeed(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val short: String,
    val rep: Int,
    val primary: Long,
    val secondary: Long,
    val pattern: KitPattern,
    val stadium: String,
    val city: String,
    val capacity: Int,
    val derbyId: String? = null,
    val stars: List<Triple<String, Position, Int>> = emptyList()
)

data class LeagueSeed(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val country: String,
    val continent: Continent,
    val tier: Int,
    val rep: Int,
    val foreignLimit: Int,
    val prizeFirst: Long,
    val promo: Int,
    val releg: Int,
    val promoTo: String? = null,
    val relegTo: String? = null,
    val cupAr: String,
    val cupEn: String,
    val superAr: String,
    val superEn: String,
    val climate: ClimateProfile,
    val mostTitlesClub: String,
    val topScorerHistory: String,
    val clubs: List<ClubSeed>
)

object WorldCatalog {
    val leagues: List<LeagueSeed> = listOf(
        // ==================== EGYPT (TIERS 1, 2, 3) ====================
        LeagueSeed(
            id = "egy_1", nameAr = "الدوري المصري الممتاز", nameEn = "Egyptian Premier League",
            country = "Egypt", continent = Continent.AFRICA, tier = 1, rep = 68, foreignLimit = 5,
            prizeFirst = 2_500_000L, promo = 0, releg = 3, relegTo = "egy_2",
            cupAr = "كأس مصر", cupEn = "Egypt Cup", superAr = "كأس السوبر المصري", superEn = "Egyptian Super Cup",
            climate = ClimateProfile.HOT, mostTitlesClub = "Al Ahly (44)", topScorerHistory = "Hassan El-Shazly (173)",
            clubs = listOf(
                ClubSeed("eg_ahly", "الأهلي", "Al Ahly SC", "AHL", 80, 0xFFD81B24, 0xFFFFFFFF, KitPattern.SOLID, "Cairo International Stadium", "Cairo", 75000, "eg_zamalek",
                    listOf(Triple("Mohamed El Shenawy", Position.GK, 79), Triple("Marwan Attia", Position.CDM, 78), Triple("Emam Ashour", Position.CM, 81), Triple("Ahmed Sayed Zizo", Position.RW, 81), Triple("Wessam Abou Ali", Position.ST, 80))),
                ClubSeed("eg_zamalek", "الزمالك", "Zamalek SC", "ZAM", 77, 0xFFFFFFFF, 0xFFD81B24, KitPattern.HOOPS, "Cairo International Stadium", "Giza", 75000, "eg_ahly",
                    listOf(Triple("Hossam Abdelmaguid", Position.CB, 77), Triple("Mahmoud Hamdi El-Wensh", Position.CB, 76), Triple("Ahmed Fattouh", Position.LB, 76), Triple("Mohamed Shehata", Position.CM, 76), Triple("Abdallah El Said", Position.CAM, 76))),
                ClubSeed("eg_pyramids", "بيراميدز", "Pyramids FC", "PYR", 76, 0xFF1A56DB, 0xFFFFFFFF, KitPattern.SOLID, "30 June Stadium", "Cairo", 30000, null,
                    listOf(Triple("Ahmed El Shenawy", Position.GK, 76), Triple("Mohamed Chibi", Position.RB, 76), Triple("Walid El Karti", Position.CM, 76), Triple("Nasser Maher", Position.CAM, 76), Triple("Fiston Mayele", Position.ST, 79))),
                ClubSeed("eg_ismaily", "الإسماعيلي", "Ismaily SC", "ISM", 65, 0xFFFACC15, 0xFF1D4ED8, KitPattern.SOLID, "Ismailia Stadium", "Ismailia", 18500, "eg_masry"),
                ClubSeed("eg_masry", "المصري البورسعيدي", "Al Masry SC", "MAS", 68, 0xFF15803D, 0xFFFFFFFF, KitPattern.SOLID, "Suez Canal Stadium", "Port Said", 22000, "eg_ismaily"),
                ClubSeed("eg_ittihad_alex", "الاتحاد السكندري", "Al Ittihad Alex", "ITH", 65, 0xFF166534, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Alexandria Stadium", "Alexandria", 20000, "eg_smouha"),
                ClubSeed("eg_smouha", "سموحة", "Smouha SC", "SMO", 64, 0xFF0284C7, 0xFFFFFFFF, KitPattern.SOLID, "Alexandria Stadium", "Alexandria", 20000, "eg_ittihad_alex"),
                ClubSeed("eg_enppi", "إنبي", "ENPPI SC", "ENP", 63, 0xFF1E3A8A, 0xFF38BDF8, KitPattern.SOLID, "Petrosport Stadium", "Cairo", 16000),
                ClubSeed("eg_ceramica", "سيراميكا كليوباترا", "Ceramica Cleopatra", "CER", 66, 0xFF991B1B, 0xFFD97706, KitPattern.SOLID, "Arab Contractors Stadium", "Cairo", 35000),
                ClubSeed("eg_modern", "مودرن سبورت", "Modern Sport", "MOD", 64, 0xFFBE123C, 0xFF111827, KitPattern.SOLID, "Al Salam Stadium", "Cairo", 30000),
                ClubSeed("eg_zed", "زد إف سي", "ZED FC", "ZED", 64, 0xFF10B981, 0xFF0F172A, KitPattern.SOLID, "Cairo International Stadium", "Giza", 25000),
                ClubSeed("eg_bank", "البنك الأهلي", "National Bank of Egypt", "NBE", 62, 0xFF14532D, 0xFFF59E0B, KitPattern.SOLID, "Cairo International Stadium", "Cairo", 20000)
            )
        ),
        LeagueSeed(
            id = "egy_2", nameAr = "دوري المحترفين المصري (الدرجة الثانية)", nameEn = "Egyptian Second Division A",
            country = "Egypt", continent = Continent.AFRICA, tier = 2, rep = 46, foreignLimit = 3,
            prizeFirst = 450_000L, promo = 3, releg = 3, promoTo = "egy_1", relegTo = "egy_3",
            cupAr = "كأس مصر", cupEn = "Egypt Cup", superAr = "كأس الرابطة", superEn = "League Cup",
            climate = ClimateProfile.HOT, mostTitlesClub = "Ghazl El Mahalla", topScorerHistory = "Mostafa Taha",
            clubs = listOf(
                ClubSeed("eg2_mahalla", "غزل المحلة", "Ghazl El Mahalla", "GHZ", 52, 0xFF0284C7, 0xFFFFFFFF, KitPattern.SOLID, "El Mahalla Stadium", "El Mahalla", 29000),
                ClubSeed("eg2_wadi", "وادي دجلة", "Wadi Degla", "WAD", 50, 0xFFFACC15, 0xFF111827, KitPattern.VERTICAL_STRIPES, "Al Salam Stadium", "Cairo", 22000),
                ClubSeed("eg2_qanater", "القناة", "El Qanah FC", "QAN", 48, 0xFF0369A1, 0xFFFFFFFF, KitPattern.SOLID, "Suez Canal Old", "Ismailia", 10000),
                ClubSeed("eg2_petrojet", "بتروجيت", "Petrojet FC", "PET", 51, 0xFF1D4ED8, 0xFFEF4444, KitPattern.SOLID, "Suez Stadium", "Suez", 27000),
                ClubSeed("eg2_harras", "حرس الحدود", "Haras El Hodoud", "HAR", 50, 0xFFDC2626, 0xFF1E293B, KitPattern.HALVES, "El Max Stadium", "Alexandria", 22000),
                ClubSeed("eg2_tanta", "طنطا", "Tanta SC", "TAN", 47, 0xFFCA8A04, 0xFF1E293B, KitPattern.SOLID, "Tanta Stadium", "Tanta", 15000),
                ClubSeed("eg2_proxy", "بروكسي", "Proxy SC", "PRX", 45, 0xFF7C3AED, 0xFFFFFFFF, KitPattern.SOLID, "Beheira Ground", "Beheira", 8000),
                ClubSeed("eg2_la_vienna", "لافيينا", "La Viena FC", "LAV", 46, 0xFF0F766E, 0xFFFFFFFF, KitPattern.SOLID, "Assiut Sport Park", "Beni Suef", 7500)
            )
        ),
        LeagueSeed(
            id = "egy_3", nameAr = "دوري القسم الثالث المصري (الدرجة الثالثة)", nameEn = "Egyptian Third Division",
            country = "Egypt", continent = Continent.AFRICA, tier = 3, rep = 28, foreignLimit = 2,
            prizeFirst = 120_000L, promo = 3, releg = 0, promoTo = "egy_2", relegTo = null,
            cupAr = "كأس مصر", cupEn = "Egypt Cup", superAr = "كأس المناطق", superEn = "Regional Cup",
            climate = ClimateProfile.HOT, mostTitlesClub = "Tersana SC", topScorerHistory = "Hassan El-Shazly",
            clubs = listOf(
                ClubSeed("eg3_tersana", "الترسانة", "Tersana SC", "TER", 33, 0xFF0284C7, 0xFFFFFFFF, KitPattern.SOLID, "Mit Okba Ground", "Giza", 12000),
                ClubSeed("eg3_aswan", "أسوان", "Aswan SC", "ASW", 32, 0xFF2563EB, 0xFFFFFFFF, KitPattern.SOLID, "Aswan Stadium", "Aswan", 11000),
                ClubSeed("eg3_mansoura", "المنصورة", "El Mansoura SC", "MNS", 31, 0xFFF97316, 0xFF111827, KitPattern.SOLID, "Mansoura Stadium", "Mansoura", 18000),
                ClubSeed("eg3_suez", "منتخب السويس", "Suez Montakhab", "SUZ", 29, 0xFF1D4ED8, 0xFFFACC15, KitPattern.VERTICAL_STRIPES, "Suez Old Ground", "Suez", 9000),
                ClubSeed("eg3_minya", "المنيا", "El Minya FC", "MIN", 27, 0xFF15803D, 0xFFFFFFFF, KitPattern.SOLID, "Minya Municipal", "Minya", 8000),
                ClubSeed("eg3_damanhour", "ألعاب دمنهور", "Alaab Damanhour", "DAM", 26, 0xFF1E40AF, 0xFFFFFFFF, KitPattern.SOLID, "Damanhour Ground", "Damanhour", 7000),
                ClubSeed("eg3_fayoum", "الفيوم", "Fayoum FC", "FAY", 25, 0xFFDC2626, 0xFFFFFFFF, KitPattern.SOLID, "Fayoum Oasis Field", "Fayoum", 6500),
                ClubSeed("eg3_benisuef", "بني سويف", "Beni Suef SC", "BNS", 24, 0xFF0D9488, 0xFFFFFFFF, KitPattern.SOLID, "Beni Suef Park", "Beni Suef", 6000)
            )
        ),

        // ==================== SAUDI ARABIA (TIERS 1, 2, 3) ====================
        LeagueSeed(
            id = "ksa_1", nameAr = "دوري روشن السعودي", nameEn = "Saudi Pro League",
            country = "Saudi Arabia", continent = Continent.ASIA, tier = 1, rep = 82, foreignLimit = 10,
            prizeFirst = 14_000_000L, promo = 0, releg = 3, relegTo = "ksa_2",
            cupAr = "كأس خادم الحرمين الشريفين", cupEn = "King's Cup", superAr = "كأس السوبر السعودي", superEn = "Saudi Super Cup",
            climate = ClimateProfile.HOT, mostTitlesClub = "Al Hilal (19)", topScorerHistory = "Majed Abdullah (189)",
            clubs = listOf(
                ClubSeed("sa_hilal", "الهلال", "Al Hilal SFC", "HIL", 85, 0xFF0055B8, 0xFFFFFFFF, KitPattern.SOLID, "Kingdom Arena", "Riyadh", 30000, "sa_nassr",
                    listOf(Triple("Yassine Bounou", Position.GK, 85), Triple("Theo Hernandez", Position.LB, 86), Triple("Ruben Neves", Position.CDM, 85), Triple("Sergej Milinkovic-Savic", Position.CM, 85), Triple("Ollie Watkins", Position.ST, 85))),
                ClubSeed("sa_nassr", "النصر", "Al Nassr FC", "NAS", 84, 0xFFFACC15, 0xFF1E3A8A, KitPattern.SOLID, "Al-Awwal Park", "Riyadh", 25000, "sa_hilal",
                    listOf(Triple("Mohamed Simakan", Position.CB, 82), Triple("Inigo Martinez", Position.CB, 82), Triple("Kingsley Coman", Position.RW, 83), Triple("Sadio Mane", Position.LW, 82), Triple("Cristiano Ronaldo", Position.ST, 85))),
                ClubSeed("sa_ittihad", "الاتحاد", "Al Ittihad Club", "ITT", 83, 0xFFFACC15, 0xFF111827, KitPattern.VERTICAL_STRIPES, "King Abdullah Sports City", "Jeddah", 62000, "sa_ahli",
                    listOf(Triple("Predrag Rajkovic", Position.GK, 80), Triple("Richard Rios", Position.CM, 81), Triple("Houssem Aouar", Position.CAM, 80), Triple("Steven Bergwijn", Position.LW, 80))),
                ClubSeed("sa_ahli", "الأهلي السعودي", "Al Ahli Saudi", "AHL", 82, 0xFF047857, 0xFFFFFFFF, KitPattern.SOLID, "Prince Abdullah Al-Faisal", "Jeddah", 27000, "sa_ittihad",
                    listOf(Triple("Edouard Mendy", Position.GK, 81), Triple("Roger Ibanez", Position.CB, 81), Triple("Francisco Trincao", Position.RW, 83), Triple("Galeno", Position.LW, 81), Triple("Ivan Toney", Position.ST, 83))),
                ClubSeed("sa_qadsiah", "القادسية", "Al Qadsiah", "QAD", 76, 0xFFDC2626, 0xFFFACC15, KitPattern.SOLID, "Prince Saud bin Jalawi", "Khobar", 15000),
                ClubSeed("sa_shabab", "الشباب", "Al Shabab FC", "SHA", 75, 0xFF111827, 0xFFFFFFFF, KitPattern.SOLID, "Al Shabab Club Stadium", "Riyadh", 15000),
                ClubSeed("sa_ettifaq", "الاتفاق", "Al Ettifaq", "ETT", 73, 0xFF15803D, 0xFFDC2626, KitPattern.HALVES, "EGO Stadium", "Dammam", 15000),
                ClubSeed("sa_taawoun", "التعاون", "Al Taawoun", "TAA", 72, 0xFFFACC15, 0xFF1D4ED8, KitPattern.SOLID, "King Abdullah Sport City", "Buraidah", 25000),
                ClubSeed("sa_fateh", "الفتح", "Al Fateh SC", "FAT", 70, 0xFF16A34A, 0xFFFFFFFF, KitPattern.SOLID, "Al Fateh Stadium", "Al-Hasa", 12000),
                ClubSeed("sa_damac", "ضمك", "Damac FC", "DAM", 69, 0xFFCA8A04, 0xFF991B1B, KitPattern.SOLID, "Prince Sultan bin Abdulaziz", "Abha", 20000)
            )
        ),
        LeagueSeed(
            id = "ksa_2", nameAr = "دوري يلو السعودي (الدرجة الأولى)", nameEn = "Saudi First Division (Yelo)",
            country = "Saudi Arabia", continent = Continent.ASIA, tier = 2, rep = 48, foreignLimit = 7,
            prizeFirst = 1_500_000L, promo = 3, releg = 3, promoTo = "ksa_1", relegTo = "ksa_3",
            cupAr = "كأس الملك", cupEn = "King's Cup", superAr = "كأس التحدي", superEn = "Division Cup",
            climate = ClimateProfile.HOT, mostTitlesClub = "Al Qadsiah", topScorerHistory = "Nasser Al-Shamrani",
            clubs = listOf(
                ClubSeed("sa2_neom", "نيوم", "NEOM SC", "NEO", 58, 0xFF0F766E, 0xFFFACC15, KitPattern.SOLID, "Tabuk Arena", "Tabuk", 15000),
                ClubSeed("sa2_abha", "أبها", "Abha Club", "ABH", 54, 0xFF0284C7, 0xFFDC2626, KitPattern.VERTICAL_STRIPES, "Abha Stadium", "Abha", 20000),
                ClubSeed("sa2_hazem", "الحزم", "Al Hazem", "HAZ", 53, 0xFFFACC15, 0xFF1D4ED8, KitPattern.SOLID, "Al Hazem Park", "Ar Rass", 8000),
                ClubSeed("sa2_tai", "الطائي", "Al Tai", "TAI", 52, 0xFF6B7280, 0xFFFFFFFF, KitPattern.SOLID, "Prince Abdulaziz Ground", "Hail", 12000),
                ClubSeed("sa2_faisaly", "الفيصلي", "Al Faisaly FC", "FAI", 54, 0xFF7F1D1D, 0xFFFFFFFF, KitPattern.SOLID, "Al Majma'ah Sport City", "Harmah", 7000),
                ClubSeed("sa2_batin", "الباطن", "Al Batin FC", "BAT", 51, 0xFF0EA5E9, 0xFF111827, KitPattern.SOLID, "Al Batin Ground", "Hafar Al-Batin", 6000)
            )
        ),
        LeagueSeed(
            id = "ksa_3", nameAr = "دوري الدرجة الثانية السعودي", nameEn = "Saudi Second Division",
            country = "Saudi Arabia", continent = Continent.ASIA, tier = 3, rep = 29, foreignLimit = 4,
            prizeFirst = 300_000L, promo = 3, releg = 0, promoTo = "ksa_2", relegTo = null,
            cupAr = "كأس الملك", cupEn = "King's Cup", superAr = "بطولة المناطق", superEn = "Regional Trophy",
            climate = ClimateProfile.HOT, mostTitlesClub = "Al Najma", topScorerHistory = "Regional Stars",
            clubs = listOf(
                ClubSeed("sa3_najran", "نجران", "Najran SC", "NAJ", 32, 0xFF16A34A, 0xFFFFFFFF, KitPattern.SOLID, "Najran Field", "Najran", 6000),
                ClubSeed("sa3_safa", "الصفا", "Al Safa Club", "SAF", 30, 0xFFFACC15, 0xFF047857, KitPattern.SOLID, "Safwa Ground", "Qatif", 5000),
                ClubSeed("sa3_taraji", "الترجي", "Al Taraji", "TAR", 29, 0xFF1D4ED8, 0xFFFFFFFF, KitPattern.SOLID, "Qatif Municipal", "Qatif", 5000),
                ClubSeed("sa3_ansar", "الأنصار", "Al Ansar", "ANS", 31, 0xFF15803D, 0xFFFFFFFF, KitPattern.SOLID, "Madinah Ground", "Medina", 8000),
                ClubSeed("sa3_arar", "عرعر", "Arar FC", "ARA", 26, 0xFF991B1B, 0xFFFFFFFF, KitPattern.SOLID, "Northern Borders Field", "Arar", 4500),
                ClubSeed("sa3_washm", "الوشم", "Al Washm", "WAS", 27, 0xFF0369A1, 0xFFFFFFFF, KitPattern.SOLID, "Shaqra Ground", "Shaqra", 4000)
            )
        ),

        // ==================== ENGLAND (TIERS 1, 2, 3) ====================
        LeagueSeed(
            id = "eng_1", nameAr = "الدوري الإنجليزي الممتاز", nameEn = "English Premier League",
            country = "England", continent = Continent.EUROPE, tier = 1, rep = 95, foreignLimit = 17,
            prizeFirst = 45_000_000L, promo = 0, releg = 3, relegTo = "eng_2",
            cupAr = "كأس الاتحاد الإنجليزي", cupEn = "FA Cup", superAr = "الدرع الخيرية", superEn = "Community Shield",
            climate = ClimateProfile.RAINY, mostTitlesClub = "Man United (20)", topScorerHistory = "Alan Shearer (260)",
            clubs = listOf(
                ClubSeed("en_liv", "ليفربول", "Liverpool FC", "LIV", 92, 0xFFC8102E, 0xFFFFFFFF, KitPattern.SOLID, "Anfield", "Liverpool", 61276, "en_mci",
                    listOf(Triple("Alisson Becker", Position.GK, 88), Triple("Virgil van Dijk", Position.CB, 88), Triple("Alexis Mac Allister", Position.CM, 87), Triple("Florian Wirtz", Position.CAM, 90), Triple("Alexander Isak", Position.ST, 89))),
                ClubSeed("en_mci", "مانشستر سيتي", "Manchester City", "MCI", 93, 0xFF6CABDD, 0xFFFFFFFF, KitPattern.SOLID, "Etihad Stadium", "Manchester", 53400, "en_liv",
                    listOf(Triple("Gianluigi Donnarumma", Position.GK, 89), Triple("Ruben Dias", Position.CB, 88), Triple("Josko Gvardiol", Position.LB, 86), Triple("Phil Foden", Position.RW, 89), Triple("Erling Haaland", Position.ST, 92))),
                ClubSeed("en_ars", "أرسنال", "Arsenal FC", "ARS", 90, 0xFFEF0107, 0xFFFFFFFF, KitPattern.SOLID, "Emirates Stadium", "London", 60704, "en_tot",
                    listOf(Triple("William Saliba", Position.CB, 89), Triple("Gabriel Magalhaes", Position.CB, 87), Triple("Declan Rice", Position.CDM, 88), Triple("Martin Odegaard", Position.CAM, 89), Triple("Bukayo Saka", Position.RW, 89))),
                ClubSeed("en_che", "تشيلسي", "Chelsea FC", "CHE", 86, 0xFF034694, 0xFFFFFFFF, KitPattern.SOLID, "Stamford Bridge", "London", 40341, "en_ars",
                    listOf(Triple("Emiliano Martinez", Position.GK, 87), Triple("Reece James", Position.RB, 85), Triple("Moises Caicedo", Position.CDM, 86), Triple("Cole Palmer", Position.CAM, 89))),
                ClubSeed("en_mun", "مانشستر يونايتد", "Manchester United", "MUN", 86, 0xFFDA291C, 0xFF111827, KitPattern.SOLID, "Old Trafford", "Manchester", 74310, "en_mci",
                    listOf(Triple("Matthijs de Ligt", Position.CB, 84), Triple("Bruno Fernandes", Position.CAM, 87), Triple("Bryan Mbeumo", Position.RW, 84), Triple("Matheus Cunha", Position.CAM, 84))),
                ClubSeed("en_tot", "توتنهام", "Tottenham Hotspur", "TOT", 84, 0xFFFFFFFF, 0xFF132257, KitPattern.SOLID, "Tottenham Hotspur Stadium", "London", 62850, "en_ars",
                    listOf(Triple("Guglielmo Vicario", Position.GK, 84), Triple("James Maddison", Position.CAM, 85), Triple("Dejan Kulusevski", Position.RW, 85), Triple("Mohammed Kudus", Position.RW, 85), Triple("Omar Marmoush", Position.ST, 86))),
                ClubSeed("en_new", "نيوكاسل يونايتد", "Newcastle United", "NEW", 84, 0xFF111827, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "St James' Park", "Newcastle", 52305, null,
                    listOf(Triple("Nick Pope", Position.GK, 82), Triple("Sandro Tonali", Position.CDM, 85), Triple("Joelinton", Position.CM, 83), Triple("Harvey Barnes", Position.LW, 83))),
                ClubSeed("en_avl", "أستون فيلا", "Aston Villa", "AVL", 83, 0xFF670E36, 0xFF95BFE5, KitPattern.SOLID, "Villa Park", "Birmingham", 42657, null,
                    listOf(Triple("Zion Suzuki", Position.GK, 81), Triple("Pau Torres", Position.CB, 83), Triple("Youri Tielemans", Position.CM, 84), Triple("Nicolas Jackson", Position.ST, 83))),
                ClubSeed("en_bha", "برايتون", "Brighton & Hove Albion", "BHA", 80, 0xFF0057B8, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Amex Stadium", "Brighton", 31800),
                ClubSeed("en_whu", "وست هام", "West Ham United", "WHU", 79, 0xFF7A263A, 0xFF1BB1E7, KitPattern.SOLID, "London Stadium", "London", 62500)
            )
        ),
        LeagueSeed(
            id = "eng_2", nameAr = "دوري البطولة الإنجليزية (تشامبيونشيب)", nameEn = "EFL Championship",
            country = "England", continent = Continent.EUROPE, tier = 2, rep = 71, foreignLimit = 17,
            prizeFirst = 8_000_000L, promo = 3, releg = 3, promoTo = "eng_1", relegTo = "eng_3",
            cupAr = "كأس الاتحاد", cupEn = "FA Cup", superAr = "كأس الرابطة", superEn = "Carabao Cup",
            climate = ClimateProfile.RAINY, mostTitlesClub = "Leicester City", topScorerHistory = "Aleksandar Mitrovic",
            clubs = listOf(
                ClubSeed("en2_leeds", "ليدز يونايتد", "Leeds United", "LEE", 72, 0xFFFFFFFF, 0xFFFACC15, KitPattern.SOLID, "Elland Road", "Leeds", 37608),
                ClubSeed("en2_burnley", "بيرنلي", "Burnley FC", "BUR", 71, 0xFF6C1D45, 0xFF99D6EA, KitPattern.SOLID, "Turf Moor", "Burnley", 21944),
                ClubSeed("en2_sunderland", "سندرلاند", "Sunderland AFC", "SUN", 70, 0xFFDC2626, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Stadium of Light", "Sunderland", 49000),
                ClubSeed("en2_sheff", "شيفيلد يونايتد", "Sheffield United", "SHU", 70, 0xFFEE2737, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Bramall Lane", "Sheffield", 32050),
                ClubSeed("en2_boro", "ميدلزبره", "Middlesbrough", "MID", 68, 0xFFDC2626, 0xFFFFFFFF, KitPattern.SOLID, "Riverside Stadium", "Middlesbrough", 34742),
                ClubSeed("en2_norwich", "نورويتش سيتي", "Norwich City", "NOR", 68, 0xFFFACC15, 0xFF15803D, KitPattern.SOLID, "Carrow Road", "Norwich", 27359)
            )
        ),
        LeagueSeed(
            id = "eng_3", nameAr = "الدوري الإنجليزي الدرجة الثالثة (League Two)", nameEn = "EFL League Two",
            country = "England", continent = Continent.EUROPE, tier = 3, rep = 33, foreignLimit = 10,
            prizeFirst = 600_000L, promo = 3, releg = 0, promoTo = "eng_2", relegTo = null,
            cupAr = "كأس الاتحاد", cupEn = "FA Cup", superAr = "كأس التحدي", superEn = "EFL Trophy",
            climate = ClimateProfile.RAINY, mostTitlesClub = "Swindon Town", topScorerHistory = "Paul Mullin",
            clubs = listOf(
                ClubSeed("en3_morecambe", "موركامب", "Morecambe FC", "MOR", 30, 0xFFDC2626, 0xFF111827, KitPattern.SOLID, "Mazuma Stadium", "Morecambe", 6476),
                ClubSeed("en3_accrington", "أكرينغتون", "Accrington Stanley", "ACC", 31, 0xFFB91C1C, 0xFFFFFFFF, KitPattern.SOLID, "Crown Ground", "Accrington", 5450),
                ClubSeed("en3_harrogate", "هاروغيت تاون", "Harrogate Town", "HAR", 30, 0xFFFACC15, 0xFF111827, KitPattern.SOLID, "Wetherby Road", "Harrogate", 5000),
                ClubSeed("en3_barrow", "بارو", "Barrow AFC", "BAR", 32, 0xFF1D4ED8, 0xFFFFFFFF, KitPattern.SOLID, "Holker Street", "Barrow", 6500),
                ClubSeed("en3_newport", "نيوبورت كاونتي", "Newport County", "NEW", 29, 0xFFF59E0B, 0xFF111827, KitPattern.SOLID, "Rodney Parade", "Newport", 7850),
                ClubSeed("en3_carlisle", "كارلايل يونايتد", "Carlisle United", "CAR", 31, 0xFF2563EB, 0xFFFFFFFF, KitPattern.SOLID, "Brunton Park", "Carlisle", 17949)
            )
        ),

        // ==================== SPAIN (TIERS 1, 2, 3) ====================
        LeagueSeed(
            id = "esp_1", nameAr = "الدوري الإسباني (الليغا)", nameEn = "La Liga EA Sports",
            country = "Spain", continent = Continent.EUROPE, tier = 1, rep = 93, foreignLimit = 5,
            prizeFirst = 38_000_000L, promo = 0, releg = 3, relegTo = "esp_2",
            cupAr = "كأس ملك إسبانيا", cupEn = "Copa del Rey", superAr = "كأس السوبر الإسباني", superEn = "Supercopa de España",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Real Madrid (36)", topScorerHistory = "Lionel Messi (474)",
            clubs = listOf(
                ClubSeed("es_rma", "ريال مدريد", "Real Madrid", "RMA", 95, 0xFFFFFFFF, 0xFFF5B82E, KitPattern.SOLID, "Santiago Bernabeu", "Madrid", 85000, "es_fcb",
                    listOf(Triple("Thibaut Courtois", Position.GK, 89), Triple("Federico Valverde", Position.CM, 89), Triple("Jude Bellingham", Position.CAM, 91), Triple("Vinicius Junior", Position.LW, 91), Triple("Kylian Mbappe", Position.ST, 93))),
                ClubSeed("es_fcb", "برشلونة", "FC Barcelona", "BAR", 92, 0xFF004D98, 0xFFA50044, KitPattern.VERTICAL_STRIPES, "Spotify Camp Nou", "Barcelona", 99354, "es_rma",
                    listOf(Triple("Jules Kounde", Position.RB, 86), Triple("Rodri", Position.CDM, 90), Triple("Pedri", Position.CM, 89), Triple("Lamine Yamal", Position.RW, 90), Triple("Raphinha", Position.LW, 88))),
                ClubSeed("es_atm", "أتلتيكو مدريد", "Atletico Madrid", "ATM", 87, 0xFFCB3524, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Metropolitano", "Madrid", 70460, "es_rma",
                    listOf(Triple("Jan Oblak", Position.GK, 87), Triple("Cristian Romero", Position.CB, 86), Triple("Alex Grimaldo", Position.LB, 86), Triple("Alex Baena", Position.CAM, 85), Triple("Julian Alvarez", Position.ST, 88))),
                ClubSeed("es_ath", "أتلتيك بلباو", "Athletic Club", "ATH", 82, 0xFFEE2523, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "San Mames", "Bilbao", 53289, null,
                    listOf(Triple("Unai Simon", Position.GK, 85), Triple("Dani Vivian", Position.CB, 83), Triple("Oihan Sancet", Position.CAM, 83), Triple("Nico Williams", Position.LW, 87))),
                ClubSeed("es_rso", "ريال سوسيداد", "Real Sociedad", "RSO", 81, 0xFF0067B1, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Reale Arena", "San Sebastian", 39500),
                ClubSeed("es_vil", "فياريال", "Villarreal CF", "VIL", 80, 0xFFFACC15, 0xFF1D4ED8, KitPattern.SOLID, "La Ceramica", "Villarreal", 23000),
                ClubSeed("es_bet", "ريال بيتيس", "Real Betis", "BET", 79, 0xFF0BB363, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Benito Villamarin", "Seville", 60721, "es_sev"),
                ClubSeed("es_sev", "إشبيلية", "Sevilla FC", "SEV", 79, 0xFFFFFFFF, 0xFFD91E2A, KitPattern.SOLID, "Ramon Sanchez-Pizjuan", "Seville", 43883, "es_bet")
            )
        ),
        LeagueSeed(
            id = "esp_2", nameAr = "الدرجة الثانية الإسبانية", nameEn = "La Liga Hypermotion",
            country = "Spain", continent = Continent.EUROPE, tier = 2, rep = 64, foreignLimit = 3,
            prizeFirst = 4_000_000L, promo = 3, releg = 3, promoTo = "esp_1", relegTo = "esp_3",
            cupAr = "كأس ملك إسبانيا", cupEn = "Copa del Rey", superAr = "كأس الدرجة", superEn = "Segunda Cup",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Real Murcia", topScorerHistory = "Ruben Castro",
            clubs = listOf(
                ClubSeed("es2_lev", "ليفانتي", "Levante UD", "LEV", 65, 0xFF1D4ED8, 0xFF991B1B, KitPattern.VERTICAL_STRIPES, "Ciutat de Valencia", "Valencia", 26354),
                ClubSeed("es2_zar", "ريال سرقسطة", "Real Zaragoza", "ZAR", 64, 0xFFFFFFFF, 0xFF2563EB, KitPattern.SOLID, "La Romareda", "Zaragoza", 33608),
                ClubSeed("es2_mal", "مالاجا", "Malaga CF", "MAL", 63, 0xFF38BDF8, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "La Rosaleda", "Malaga", 30044),
                ClubSeed("es2_elc", "إلتشي", "Elche CF", "ELC", 64, 0xFFFFFFFF, 0xFF15803D, KitPattern.HOOPS, "Martinez Valero", "Elche", 31388)
            )
        ),
        LeagueSeed(
            id = "esp_3", nameAr = "الدرجة الثالثة الإسبانية", nameEn = "Primera Federación",
            country = "Spain", continent = Continent.EUROPE, tier = 3, rep = 31, foreignLimit = 2,
            prizeFirst = 400_000L, promo = 2, releg = 0, promoTo = "esp_2", relegTo = null,
            cupAr = "كأس الملك", cupEn = "Copa del Rey", superAr = "كأس الاتحاد", superEn = "RFEF Cup",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Racing Ferrol", topScorerHistory = "Regional Stars",
            clubs = listOf(
                ClubSeed("es3_herc", "هيركوليس", "Hércules CF", "HER", 32, 0xFF0284C7, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Rico Perez", "Alicante", 29500),
                ClubSeed("es3_alco", "ألكويانو", "CD Alcoyano", "ALC", 29, 0xFF1D4ED8, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "El Collao", "Alcoy", 4850),
                ClubSeed("es3_merida", "ميريدا", "AD Mérida", "MER", 28, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, "Romano Stadium", "Merida", 14600),
                ClubSeed("es3_segov", "سيجوفيانا", "Gimnástica Segoviana", "SEG", 26, 0xFF2563EB, 0xFFDC2626, KitPattern.SOLID, "La Albuera", "Segovia", 6000)
            )
        ),

        // ==================== ITALY, GERMANY, FRANCE (TIER 1 & LOWER) ====================
        LeagueSeed(
            id = "ita_1", nameAr = "الدوري الإيطالي (سيري آ)", nameEn = "Serie A",
            country = "Italy", continent = Continent.EUROPE, tier = 1, rep = 90, foreignLimit = 10,
            prizeFirst = 30_000_000L, promo = 0, releg = 3, relegTo = "ita_2",
            cupAr = "كأس إيطاليا", cupEn = "Coppa Italia", superAr = "السوبر الإيطالي", superEn = "Supercoppa Italiana",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Juventus (36)", topScorerHistory = "Silvio Piola (274)",
            clubs = listOf(
                ClubSeed("it_int", "إنتر ميلان", "Inter Milan", "INT", 90, 0xFF010E80, 0xFF111827, KitPattern.VERTICAL_STRIPES, "San Siro", "Milan", 75817, "it_mil",
                    listOf(Triple("Alessandro Bastoni", Position.CB, 88), Triple("Federico Dimarco", Position.LB, 86), Triple("Nicolo Barella", Position.CM, 88), Triple("Hakan Calhanoglu", Position.CDM, 86), Triple("Lautaro Martinez", Position.ST, 89))),
                ClubSeed("it_mil", "إيه سي ميلان", "AC Milan", "MIL", 87, 0xFFFB090B, 0xFF111827, KitPattern.VERTICAL_STRIPES, "San Siro", "Milan", 75817, "it_int",
                    listOf(Triple("Mike Maignan", Position.GK, 87), Triple("Tijjani Reijnders", Position.CM, 86), Triple("Christian Pulisic", Position.RW, 85), Triple("Luka Modric", Position.CM, 83), Triple("Adrien Rabiot", Position.CM, 83))),
                ClubSeed("it_juv", "يوفنتوس", "Juventus FC", "JUV", 87, 0xFFFFFFFF, 0xFF111827, KitPattern.VERTICAL_STRIPES, "Allianz Stadium", "Turin", 41507, "it_int",
                    listOf(Triple("Bremer", Position.CB, 86), Triple("Kenan Yildiz", Position.CAM, 84), Triple("Dusan Vlahovic", Position.ST, 84))),
                ClubSeed("it_nap", "نابولي", "SSC Napoli", "NAP", 85, 0xFF12A0D7, 0xFFFFFFFF, KitPattern.SOLID, "Diego Maradona Stadium", "Naples", 54726, null,
                    listOf(Triple("Kevin De Bruyne", Position.CAM, 86), Triple("Scott McTominay", Position.CM, 85), Triple("Stanislav Lobotka", Position.CDM, 84))),
                ClubSeed("it_rom", "روما", "AS Roma", "ROM", 82, 0xFF8E1F2F, 0xFFF0BC42, KitPattern.SOLID, "Stadio Olimpico", "Rome", 70634, "it_laz",
                    listOf(Triple("Mile Svilar", Position.GK, 82), Triple("Manu Kone", Position.CM, 83), Triple("Paulo Dybala", Position.CAM, 85), Triple("Artem Dovbyk", Position.ST, 83))),
                ClubSeed("it_laz", "لاتسيو", "SS Lazio", "LAZ", 81, 0xFF87D8F7, 0xFFFFFFFF, KitPattern.SOLID, "Stadio Olimpico", "Rome", 70634, "it_rom")
            )
        ),
        LeagueSeed(
            id = "ita_2", nameAr = "الدرجة الثانية الإيطالية", nameEn = "Serie B",
            country = "Italy", continent = Continent.EUROPE, tier = 2, rep = 60, foreignLimit = 5,
            prizeFirst = 3_500_000L, promo = 2, releg = 2, promoTo = "ita_1", relegTo = "ita_3",
            cupAr = "كأس إيطاليا", cupEn = "Coppa Italia", superAr = "سوبر سيري ب", superEn = "Supercoppa Serie B",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Genoa", topScorerHistory = "Massimo Coda",
            clubs = listOf(
                ClubSeed("it2_pal", "باليرمو", "Palermo FC", "PAL", 62, 0xFFF472B6, 0xFF111827, KitPattern.SOLID, "Renzo Barbera", "Palermo", 36365),
                ClubSeed("it2_sam", "سامبدوريا", "UC Sampdoria", "SAM", 63, 0xFF1D4ED8, 0xFFFFFFFF, KitPattern.HOOPS, "Luigi Ferraris", "Genoa", 36599),
                ClubSeed("it2_pis", "بيزا", "Pisa SC", "PIS", 61, 0xFF1E3A8A, 0xFF111827, KitPattern.VERTICAL_STRIPES, "Arena Garibaldi", "Pisa", 14000),
                ClubSeed("it2_bar", "باري", "SSC Bari", "BAR", 60, 0xFFFFFFFF, 0xFFDC2626, KitPattern.SOLID, "San Nicola", "Bari", 58270)
            )
        ),
        LeagueSeed(
            id = "ita_3", nameAr = "الدرجة الثالثة الإيطالية (سيري سي)", nameEn = "Serie C",
            country = "Italy", continent = Continent.EUROPE, tier = 3, rep = 28, foreignLimit = 3,
            prizeFirst = 350_000L, promo = 2, releg = 0, promoTo = "ita_2", relegTo = null,
            cupAr = "كأس إيطاليا", cupEn = "Coppa Italia", superAr = "كأس سيري سي", superEn = "Coppa Serie C",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Catania", topScorerHistory = "Regional Stars",
            clubs = listOf(
                ClubSeed("it3_pro", "برو فيرتشيلي", "Pro Vercelli", "PRV", 29, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, "Silvio Piola", "Vercelli", 5500),
                ClubSeed("it3_foggia", "فوجيا", "Calcio Foggia", "FOG", 31, 0xFFDC2626, 0xFF111827, KitPattern.VERTICAL_STRIPES, "Pino Zaccheria", "Foggia", 25085),
                ClubSeed("it3_pont", "بونتيديرا", "US Pontedera", "PON", 25, 0xFF991B1B, 0xFFFFFFFF, KitPattern.SOLID, "Ettore Mannucci", "Pontedera", 5000),
                ClubSeed("it3_gub", "غوبيو", "AS Gubbio", "GUB", 27, 0xFF1D4ED8, 0xFFDC2626, KitPattern.HALVES, "Pietro Barbetti", "Gubbio", 5300)
            )
        ),

        LeagueSeed(
            id = "ger_1", nameAr = "الدوري الألماني (بوندسليغا)", nameEn = "Bundesliga",
            country = "Germany", continent = Continent.EUROPE, tier = 1, rep = 90, foreignLimit = 15,
            prizeFirst = 34_000_000L, promo = 0, releg = 2, relegTo = "ger_2",
            cupAr = "كأس ألمانيا", cupEn = "DFB-Pokal", superAr = "كأس السوبر الألماني", superEn = "DFL-Supercup",
            climate = ClimateProfile.SNOWY, mostTitlesClub = "Bayern Munich (33)", topScorerHistory = "Gerd Muller (365)",
            clubs = listOf(
                ClubSeed("de_bay", "بايرن ميونخ", "Bayern Munich", "BAY", 92, 0xFFDC052D, 0xFFFFFFFF, KitPattern.SOLID, "Allianz Arena", "Munich", 75024, "de_bvb",
                    listOf(Triple("Manuel Neuer", Position.GK, 85), Triple("Joshua Kimmich", Position.CDM, 88), Triple("Michael Olise", Position.RW, 87), Triple("Jamal Musiala", Position.CAM, 90), Triple("Harry Kane", Position.ST, 91))),
                ClubSeed("de_bvb", "بوروسيا دورتموند", "Borussia Dortmund", "BVB", 86, 0xFFFDE100, 0xFF111827, KitPattern.SOLID, "Signal Iduna Park", "Dortmund", 81365, "de_bay",
                    listOf(Triple("Gregor Kobel", Position.GK, 87), Triple("Nico Schlotterbeck", Position.CB, 85), Triple("Serhou Guirassy", Position.ST, 86))),
                ClubSeed("de_lev", "باير ليفركوزن", "Bayer Leverkusen", "LEV", 88, 0xFFE32221, 0xFF111827, KitPattern.SOLID, "BayArena", "Leverkusen", 30210, null,
                    listOf(Triple("Edmond Tapsoba", Position.CB, 83), Triple("Malik Tillman", Position.CAM, 83), Triple("Moussa Diaby", Position.RW, 84), Triple("Patrik Schick", Position.ST, 83))),
                ClubSeed("de_rbl", "لايبزيغ", "RB Leipzig", "RBL", 84, 0xFFFFFFFF, 0xFFDD0741, KitPattern.SOLID, "Red Bull Arena", "Leipzig", 47069),
                ClubSeed("de_stu", "شتوتغارت", "VfB Stuttgart", "STU", 81, 0xFFFFFFFF, 0xFFE32219, KitPattern.HOOPS, "MHPArena", "Stuttgart", 60058),
                ClubSeed("de_fra", "آينتراخت فرانكفورت", "Eintracht Frankfurt", "SGE", 81, 0xFFE1000F, 0xFF111827, KitPattern.VERTICAL_STRIPES, "Deutsche Bank Park", "Frankfurt", 58000, null,
                    listOf(Triple("Hugo Larsson", Position.CM, 81), Triple("Kevin Trapp", Position.GK, 79))),
            )
        ),
        LeagueSeed(
            id = "ger_2", nameAr = "الدرجة الثانية الألمانية (2. بوندسليغا)", nameEn = "2. Bundesliga",
            country = "Germany", continent = Continent.EUROPE, tier = 2, rep = 63, foreignLimit = 10,
            prizeFirst = 4_200_000L, promo = 2, releg = 2, promoTo = "ger_1", relegTo = "ger_3",
            cupAr = "كأس ألمانيا", cupEn = "DFB-Pokal", superAr = "كأس الدرجة", superEn = "2.Liga Cup",
            climate = ClimateProfile.SNOWY, mostTitlesClub = "1. FC Nürnberg", topScorerHistory = "Simon Terodde",
            clubs = listOf(
                ClubSeed("de2_hsv", "هامبورغ", "Hamburger SV", "HSV", 65, 0xFF1D4ED8, 0xFFFFFFFF, KitPattern.SOLID, "Volksparkstadion", "Hamburg", 57000),
                ClubSeed("de2_sch", "شالكه 04", "FC Schalke 04", "S04", 64, 0xFF004B9D, 0xFFFFFFFF, KitPattern.SOLID, "Veltins-Arena", "Gelsenkirchen", 62271),
                ClubSeed("de2_kol", "كولن", "1. FC Köln", "KOE", 65, 0xFFFFFFFF, 0xFFDC2626, KitPattern.SOLID, "RheinEnergieStadion", "Cologne", 50000),
                ClubSeed("de2_her", "هيرتا برلين", "Hertha BSC", "BSC", 63, 0xFF005CA9, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Olympiastadion", "Berlin", 74475)
            )
        ),
        LeagueSeed(
            id = "ger_3", nameAr = "الدرجة الثالثة الألمانية (3. Liga)", nameEn = "3. Liga",
            country = "Germany", continent = Continent.EUROPE, tier = 3, rep = 30, foreignLimit = 5,
            prizeFirst = 450_000L, promo = 2, releg = 0, promoTo = "ger_2", relegTo = null,
            cupAr = "كأس ألمانيا", cupEn = "DFB-Pokal", superAr = "كأس الولايات", superEn = "Landespokal",
            climate = ClimateProfile.SNOWY, mostTitlesClub = "VfL Osnabrück", topScorerHistory = "Regional Stars",
            clubs = listOf(
                ClubSeed("de3_verl", "فيرل", "SC Verl", "VER", 27, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, "Sportclub Arena", "Verl", 5207),
                ClubSeed("de3_havel", "هافيلزه", "TSV Havelse", "HAV", 25, 0xFFDC2626, 0xFFFFFFFF, KitPattern.SOLID, "Wilhelm-Langrehr", "Garbsen", 3500),
                ClubSeed("de3_saar", "ساربروكن", "1. FC Saarbrücken", "FCS", 32, 0xFF1D4ED8, 0xFF111827, KitPattern.VERTICAL_STRIPES, "Ludwigspark", "Saarbrucken", 16000),
                ClubSeed("de3_uhach", "أونترهاخينغ", "SpVgg Unterhaching", "UHA", 28, 0xFFDC2626, 0xFF1D4ED8, KitPattern.SOLID, "Sportpark", "Munich", 15053)
            )
        ),

        LeagueSeed(
            id = "fra_1", nameAr = "الدوري الفرنسي (ليغ 1)", nameEn = "Ligue 1 McDonald's",
            country = "France", continent = Continent.EUROPE, tier = 1, rep = 86, foreignLimit = 10,
            prizeFirst = 26_000_000L, promo = 0, releg = 2, relegTo = "fra_2",
            cupAr = "كأس فرنسا", cupEn = "Coupe de France", superAr = "كأس الأبطال الفرنسي", superEn = "Trophée des Champions",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "PSG (12)", topScorerHistory = "Delio Onnis (299)",
            clubs = listOf(
                ClubSeed("fr_psg", "باريس سان جيرمان", "Paris Saint-Germain", "PSG", 91, 0xFF004170, 0xFFDA291C, KitPattern.SOLID, "Parc des Princes", "Paris", 47929, "fr_om",
                    listOf(Triple("Achraf Hakimi", Position.RB, 88), Triple("Vitinha", Position.CM, 88), Triple("Ousmane Dembele", Position.RW, 88), Triple("Khvicha Kvaratskhelia", Position.LW, 87))),
                ClubSeed("fr_om", "أولمبيك مارسيليا", "Olympique Marseille", "OM", 82, 0xFFFFFFFF, 0xFF2FAEE0, KitPattern.SOLID, "Orange Velodrome", "Marseille", 67394, "fr_psg"),
                ClubSeed("fr_ol", "أولمبيك ليون", "Olympique Lyonnais", "OL", 81, 0xFFFFFFFF, 0xFF1D4ED8, KitPattern.DIAGONAL_SASH, "Groupama Stadium", "Lyon", 59186),
                ClubSeed("fr_asm", "موناكو", "AS Monaco", "ASM", 83, 0xFFE51937, 0xFFFFFFFF, KitPattern.DIAGONAL_SASH, "Stade Louis II", "Monaco", 18523),
                ClubSeed("fr_lil", "ليل", "LOSC Lille", "LIL", 81, 0xFFE01E26, 0xFF1E3A8A, KitPattern.SOLID, "Pierre-Mauroy", "Lille", 50186),
                ClubSeed("fr_nic", "نيس", "OGC Nice", "NIC", 79, 0xFFCC0000, 0xFF111827, KitPattern.VERTICAL_STRIPES, "Allianz Riviera", "Nice", 36178)
            )
        ),
        LeagueSeed(
            id = "fra_2", nameAr = "الدرجة الثانية الفرنسية (ليغ 2)", nameEn = "Ligue 2",
            country = "France", continent = Continent.EUROPE, tier = 2, rep = 56, foreignLimit = 6,
            prizeFirst = 2_800_000L, promo = 2, releg = 2, promoTo = "fra_1", relegTo = "fra_3",
            cupAr = "كأس فرنسا", cupEn = "Coupe de France", superAr = "كأس الدوري", superEn = "Ligue 2 Trophy",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Le Havre", topScorerHistory = "Alexandre Mendy",
            clubs = listOf(
                ClubSeed("fr2_pfc", "باريس إف سي", "Paris FC", "PFC", 60, 0xFF1E3A8A, 0xFFFFFFFF, KitPattern.SOLID, "Stade Charlety", "Paris", 19151),
                ClubSeed("fr2_lor", "لوريان", "FC Lorient", "LOR", 60, 0xFFF97316, 0xFF111827, KitPattern.SOLID, "Stade du Moustoir", "Lorient", 18500),
                ClubSeed("fr2_metz", "ميتز", "FC Metz", "MET", 61, 0xFF7F1D1D, 0xFFFFFFFF, KitPattern.SOLID, "Saint-Symphorien", "Metz", 28786),
                ClubSeed("fr2_cae", "كان", "SM Caen", "CAE", 57, 0xFF1D4ED8, 0xFFDC2626, KitPattern.VERTICAL_STRIPES, "Michel d'Ornano", "Caen", 20300)
            )
        ),
        LeagueSeed(
            id = "fra_3", nameAr = "الدرجة الثالثة الفرنسية (ناسيونال)", nameEn = "Championnat National",
            country = "France", continent = Continent.EUROPE, tier = 3, rep = 28, foreignLimit = 3,
            prizeFirst = 300_000L, promo = 2, releg = 0, promoTo = "fra_2", relegTo = null,
            cupAr = "كأس فرنسا", cupEn = "Coupe de France", superAr = "كأس الهواة", superEn = "National Cup",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Red Star", topScorerHistory = "Regional Stars",
            clubs = listOf(
                ClubSeed("fr3_orl", "أورليانز", "US Orléans", "ORL", 28, 0xFFFACC15, 0xFFDC2626, KitPattern.SOLID, "Stade de la Source", "Orleans", 7500),
                ClubSeed("fr3_bou", "بولون", "US Boulogne", "BOU", 27, 0xFFDC2626, 0xFF111827, KitPattern.VERTICAL_STRIPES, "Liberation", "Boulogne", 15000),
                ClubSeed("fr3_cha", "شاتورو", "LB Châteauroux", "CHA", 29, 0xFF1D4ED8, 0xFFDC2626, KitPattern.VERTICAL_STRIPES, "Gaston Petit", "Chateauroux", 17173),
                ClubSeed("fr3_flev", "فلوري ميروجيس", "FC Fleury 91", "FLE", 25, 0xFFDC2626, 0xFF111827, KitPattern.SOLID, "Robert Bobin", "Fleury", 4500)
            )
        ),

        // ==================== BRAZIL, ARGENTINA, TURKEY, NETHERLANDS, PORTUGAL ====================
        LeagueSeed(
            id = "bra_1", nameAr = "الدوري البرازيلي الممتاز", nameEn = "Brasileirão Série A",
            country = "Brazil", continent = Continent.SOUTH_AMERICA, tier = 1, rep = 83, foreignLimit = 9,
            prizeFirst = 10_000_000L, promo = 0, releg = 2, relegTo = "bra_2",
            cupAr = "كأس البرازيل", cupEn = "Copa do Brasil", superAr = "سوبر البرازيل", superEn = "Supercopa do Brasil",
            climate = ClimateProfile.HUMID, mostTitlesClub = "Palmeiras (12)", topScorerHistory = "Roberto Dinamite (190)",
            clubs = listOf(
                ClubSeed("br_fla", "فلامنغو", "CR Flamengo", "FLA", 83, 0xFFC8102E, 0xFF111827, KitPattern.HOOPS, "Maracana", "Rio de Janeiro", 78838, "br_pal"),
                ClubSeed("br_pal", "بالميراس", "SE Palmeiras", "PAL", 83, 0xFF006437, 0xFFFFFFFF, KitPattern.SOLID, "Allianz Parque", "Sao Paulo", 43713, "br_fla"),
                ClubSeed("br_bot", "بوتافوغو", "Botafogo FR", "BOT", 80, 0xFF111827, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Nilton Santos", "Rio de Janeiro", 44661),
                ClubSeed("br_cam", "أتلتيكو مينيرو", "Atlético Mineiro", "CAM", 79, 0xFF111827, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Arena MRV", "Belo Horizonte", 46000),
                ClubSeed("br_spfc", "ساو باولو", "São Paulo FC", "SAO", 79, 0xFFFFFFFF, 0xFFDC2626, KitPattern.HOOPS, "Morumbis", "Sao Paulo", 66795),
                ClubSeed("br_cor", "كورينثيانز", "SC Corinthians", "COR", 78, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, "Neo Quimica Arena", "Sao Paulo", 49205)
            )
        ),
        LeagueSeed(
            id = "bra_2", nameAr = "الدوري البرازيلي الدرجة الثانية", nameEn = "Brasileirão Série B",
            country = "Brazil", continent = Continent.SOUTH_AMERICA, tier = 2, rep = 58, foreignLimit = 7,
            prizeFirst = 1_500_000L, promo = 2, releg = 0, promoTo = "bra_1", relegTo = null,
            cupAr = "كأس البرازيل", cupEn = "Copa do Brasil", superAr = "كأس سيري بي", superEn = "Série B Trophy",
            climate = ClimateProfile.HUMID, mostTitlesClub = "Coritiba", topScorerHistory = "Zé Carlos",
            clubs = listOf(
                ClubSeed("br2_san", "سانتوس", "Santos FC", "SAN", 70, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, "Vila Belmiro", "Santos", 16068, null, listOf(Triple("Neymar Jr", Position.CAM, 85))),
                ClubSeed("br2_rem", "ريمو", "Clube do Remo", "REM", 32, 0xFF1E3A8A, 0xFFFFFFFF, KitPattern.SOLID, "Baenão", "Belem", 13792),
                ClubSeed("br2_pay", "بايساندو", "Paysandu SC", "PAY", 31, 0xFF38BDF8, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Curuzu", "Belem", 16200),
                ClubSeed("br2_abc", "إيه بي سي", "ABC FC", "ABC", 28, 0xFF111827, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Frasqueirão", "Natal", 15082)
            )
        ),
        LeagueSeed(
            id = "arg_1", nameAr = "الدوري الأرجنتيني الممتاز", nameEn = "Liga Profesional Argentina",
            country = "Argentina", continent = Continent.SOUTH_AMERICA, tier = 1, rep = 80, foreignLimit = 6,
            prizeFirst = 7_500_000L, promo = 0, releg = 2, relegTo = "arg_2",
            cupAr = "كأس الأرجنتين", cupEn = "Copa Argentina", superAr = "السوبر الأرجنتيني", superEn = "Supercopa Argentina",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "River Plate (38)", topScorerHistory = "Arsenio Erico (295)",
            clubs = listOf(
                ClubSeed("ar_riv", "ريفر بليت", "River Plate", "RIV", 82, 0xFFFFFFFF, 0xFFDC2626, KitPattern.DIAGONAL_SASH, "Estadio Monumental", "Buenos Aires", 84567, "ar_boc"),
                ClubSeed("ar_boc", "بوكا جونيورز", "Boca Juniors", "BOC", 82, 0xFF003B7B, 0xFFF5B82E, KitPattern.HOOPS, "La Bombonera", "Buenos Aires", 57200, "ar_riv"),
                ClubSeed("ar_rac", "راسينغ كلوب", "Racing Club", "RAC", 77, 0xFF38BDF8, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "El Cilindro", "Avellaneda", 55880),
                ClubSeed("ar_ind", "إنديبندينتي", "Independiente", "IND", 75, 0xFFDC2626, 0xFFFFFFFF, KitPattern.SOLID, "Libertadores de America", "Avellaneda", 42069)
            )
        ),
        LeagueSeed(
            id = "arg_2", nameAr = "الدرجة الثانية الأرجنتينية", nameEn = "Primera Nacional",
            country = "Argentina", continent = Continent.SOUTH_AMERICA, tier = 2, rep = 42, foreignLimit = 4,
            prizeFirst = 600_000L, promo = 2, releg = 0, promoTo = "arg_1", relegTo = null,
            cupAr = "كأس الأرجنتين", cupEn = "Copa Argentina", superAr = "كأس بروميرا", superEn = "Nacional Cup",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Banfield", topScorerHistory = "Regional Stars",
            clubs = listOf(
                ClubSeed("ar2_qui", "كيلمس", "Quilmes AC", "QUI", 44, 0xFFFFFFFF, 0xFF1E3A8A, KitPattern.SOLID, "Centenario", "Quilmes", 30200),
                ClubSeed("ar2_fen", "فينيكس", "CA Fénix", "FEN", 27, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, "Carlos Barraza", "Pilar", 5000),
                ClubSeed("ar2_doc", "دوك سود", "Sportivo Dock Sud", "DOC", 28, 0xFF0284C7, 0xFFFACC15, KitPattern.SOLID, "De los Inmigrantes", "Avellaneda", 8500),
                ClubSeed("ar2_col", "كوليجياليس", "CA Colegiales", "COL", 29, 0xFF1D4ED8, 0xFFFACC15, KitPattern.VERTICAL_STRIPES, "Libertarios Unidos", "Munro", 6500)
            )
        ),
        LeagueSeed(
            id = "tur_1", nameAr = "الدوري التركي الممتاز", nameEn = "Süper Lig",
            country = "Turkey", continent = Continent.EUROPE, tier = 1, rep = 79, foreignLimit = 12,
            prizeFirst = 11_000_000L, promo = 0, releg = 1, relegTo = "ned_1",
            cupAr = "كأس تركيا", cupEn = "Turkish Cup", superAr = "السوبر التركي", superEn = "Turkish Super Cup",
            climate = ClimateProfile.SNOWY, mostTitlesClub = "Galatasaray (24)", topScorerHistory = "Hakan Sukur (249)",
            clubs = listOf(
                ClubSeed("tr_gal", "غلطة سراي", "Galatasaray SK", "GAL", 83, 0xFFA90432, 0xFFFDB912, KitPattern.HALVES, "RAMS Park", "Istanbul", 52280, "tr_fen",
                    listOf(Triple("Victor Osimhen", Position.ST, 89), Triple("Rafael Leao", Position.LW, 86), Triple("Leroy Sane", Position.RW, 83), Triple("Mauro Icardi", Position.ST, 83))),
                ClubSeed("tr_fen", "فنربخشة", "Fenerbahçe SK", "FEN", 82, 0xFF002D72, 0xFFFDE000, KitPattern.VERTICAL_STRIPES, "Sukru Saracoglu", "Istanbul", 47834, "tr_gal"),
                ClubSeed("tr_bes", "بشكتاش", "Beşiktaş JK", "BES", 78, 0xFF111827, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Tupras Stadium", "Istanbul", 42590),
                ClubSeed("tr_tra", "طرابزون سبور", "Trabzonspor", "TRA", 76, 0xFF800020, 0xFF38BDF8, KitPattern.VERTICAL_STRIPES, "Papara Park", "Trabzon", 40782, null,
                    listOf(Triple("Mohamed Salah", Position.RW, 88), Triple("Fabinho", Position.CDM, 81), Triple("Simon Banza", Position.ST, 79)))
            )
        ),
        LeagueSeed(
            id = "ned_1", nameAr = "الدوري الهولندي الممتاز", nameEn = "Eredivisie",
            country = "Netherlands", continent = Continent.EUROPE, tier = 1, rep = 79, foreignLimit = 15,
            prizeFirst = 12_000_000L, promo = 0, releg = 1, relegTo = "por_1",
            cupAr = "كأس هولندا", cupEn = "KNVB Cup", superAr = "درع يوهان كرويف", superEn = "Johan Cruyff Shield",
            climate = ClimateProfile.RAINY, mostTitlesClub = "Ajax (36)", topScorerHistory = "Willy van der Kuijlen (311)",
            clubs = listOf(
                ClubSeed("nl_ajx", "أياكس أمستردام", "AFC Ajax", "AJA", 81, 0xFFFFFFFF, 0xFFD2122E, KitPattern.VERTICAL_STRIPES, "Johan Cruyff Arena", "Amsterdam", 55865, "nl_fey"),
                ClubSeed("nl_psv", "آيندهوفن", "PSV Eindhoven", "PSV", 82, 0xFFED1C24, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Philips Stadion", "Eindhoven", 35119),
                ClubSeed("nl_fey", "فينورد", "Feyenoord", "FEY", 80, 0xFFDC2626, 0xFFFFFFFF, KitPattern.HALVES, "De Kuip", "Rotterdam", 51117, "nl_ajx"),
                ClubSeed("nl_az", "ألكمار", "AZ Alkmaar", "AZ", 76, 0xFFDB0029, 0xFFFFFFFF, KitPattern.SOLID, "AFAS Stadion", "Alkmaar", 19478)
            )
        ),
        LeagueSeed(
            id = "por_1", nameAr = "الدوري البرتغالي الممتاز", nameEn = "Liga Portugal",
            country = "Portugal", continent = Continent.EUROPE, tier = 1, rep = 82, foreignLimit = 15,
            prizeFirst = 15_000_000L, promo = 0, releg = 1, relegTo = null,
            cupAr = "كأس البرتغال", cupEn = "Taça de Portugal", superAr = "سوبر البرتغال", superEn = "Supertaça",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Benfica (38)", topScorerHistory = "Fernando Peyroteo (332)",
            clubs = listOf(
                ClubSeed("pt_ben", "بنفيكا", "SL Benfica", "BEN", 84, 0xFFE30613, 0xFFFFFFFF, KitPattern.SOLID, "Estadio da Luz", "Lisbon", 64642, "pt_scp"),
                ClubSeed("pt_por", "بورتو", "FC Porto", "POR", 84, 0xFF00428C, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Estadio do Dragao", "Porto", 50033, "pt_ben"),
                ClubSeed("pt_scp", "سبورتينغ لشبونة", "Sporting CP", "SCP", 85, 0xFF008057, 0xFFFFFFFF, KitPattern.HOOPS, "Jose Alvalade", "Lisbon", 50095, "pt_ben",
                    listOf(Triple("Zeno Debast", Position.CB, 81), Triple("Fotis Ioannidis", Position.ST, 80), Triple("Luis Suarez (COL)", Position.ST, 80))),
                ClubSeed("pt_bra", "سبورتينغ براغا", "SC Braga", "BRA", 77, 0xFFDC2626, 0xFFFFFFFF, KitPattern.SOLID, "Municipal de Braga", "Braga", 30286)
            )
        ),

        // ==================== OTHER AFRICA, ASIA & AMERICAS ====================
        LeagueSeed(
            id = "afr_pro", nameAr = "دوري أندية النخبة الأفريقية (المغرب وتونس وجنوب أفريقيا)", nameEn = "Pan-African Pro League",
            country = "Africa", continent = Continent.AFRICA, tier = 1, rep = 72, foreignLimit = 5,
            prizeFirst = 4_000_000L, promo = 0, releg = 2, relegTo = "egy_2",
            cupAr = "كأس السوبر الأفريقي", cupEn = "African Super Cup", superAr = "كأس الكونفدرالية", superEn = "CAF Confederation",
            climate = ClimateProfile.HOT, mostTitlesClub = "Espérance / Wydad", topScorerHistory = "Trésor Mputu",
            clubs = listOf(
                ClubSeed("af_wyd", "الوداد المغربي", "Wydad AC", "WAC", 76, 0xFFDC2626, 0xFFFFFFFF, KitPattern.SOLID, "Stade Mohammed V", "Casablanca", 45000, "af_raj"),
                ClubSeed("af_raj", "الرجاء المغربي", "Raja CA", "RCA", 76, 0xFF15803D, 0xFFFFFFFF, KitPattern.SOLID, "Stade Mohammed V", "Casablanca", 45000, "af_wyd"),
                ClubSeed("af_est", "الترجي التونسي", "Espérance de Tunis", "EST", 77, 0xFFFACC15, 0xFFDC2626, KitPattern.VERTICAL_STRIPES, "Hammadi Agrebi", "Tunis", 60000),
                ClubSeed("af_sun", "صن داونز", "Mamelodi Sundowns", "SUN", 78, 0xFFFACC15, 0xFF15803D, KitPattern.SOLID, "Loftus Versfeld", "Pretoria", 51762),
                ClubSeed("af_mca", "مولودية الجزائر", "MC Alger", "MCA", 72, 0xFF16A34A, 0xFFDC2626, KitPattern.VERTICAL_STRIPES, "5 July 1962 Stadium", "Algiers", 64000),
                ClubSeed("af_ber", "نهضة بركان", "RS Berkane", "RSB", 73, 0xFFF97316, 0xFF111827, KitPattern.SOLID, "Municipal Berkane", "Berkane", 15000)
            )
        ),
        LeagueSeed(
            id = "asia_pro", nameAr = "دوري النخبة الآسيوي (الإمارات وقطر واليابان وكوريا)", nameEn = "Asian Elite League (UAE/QAT/JPN/KOR)",
            country = "Asia", continent = Continent.ASIA, tier = 1, rep = 75, foreignLimit = 7,
            prizeFirst = 6_500_000L, promo = 0, releg = 2, relegTo = "ksa_2",
            cupAr = "كأس آسيا للأندية", cupEn = "Asian Club Cup", superAr = "سوبر آسيا", superEn = "Asian Super Cup",
            climate = ClimateProfile.HUMID, mostTitlesClub = "Al Ain / Urawa", topScorerHistory = "Dejan Damjanovic",
            clubs = listOf(
                ClubSeed("as_ain", "العين الإماراتي", "Al Ain FC", "AIN", 76, 0xFF6D28D9, 0xFFFFFFFF, KitPattern.SOLID, "Hazza bin Zayed", "Al Ain", 25000),
                ClubSeed("as_sad", "السد القطري", "Al Sadd SC", "SAD", 76, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, "Jassim bin Hamad", "Doha", 15000),
                ClubSeed("as_kob", "فيسيل كوبي", "Vissel Kobe", "KOB", 75, 0xFF7F1D1D, 0xFFFFFFFF, KitPattern.SOLID, "Noevir Stadium", "Kobe", 30132),
                ClubSeed("as_uls", "أولسان هيونداي", "Ulsan HD", "ULS", 75, 0xFF1D4ED8, 0xFFFACC15, KitPattern.VERTICAL_STRIPES, "Munsu Cup Stadium", "Ulsan", 44102)
            )
        ),
        LeagueSeed(
            id = "nam_1", nameAr = "الدوري الأمريكي والمكسيكي (MLS & Liga MX)", nameEn = "North American Super League (MLS/MX)",
            country = "USA", continent = Continent.NORTH_AMERICA, tier = 1, rep = 77, foreignLimit = 8,
            prizeFirst = 9_000_000L, promo = 0, releg = 0, relegTo = null,
            cupAr = "كأس أمريكا الشمالية", cupEn = "Leagues Cup", superAr = "كأس الأبطال", superEn = "CONCACAF Super Cup",
            climate = ClimateProfile.TEMPERATE, mostTitlesClub = "Club América / LA Galaxy", topScorerHistory = "Chris Wondolowski",
            clubs = listOf(
                ClubSeed("na_mia", "إنتر ميامي", "Inter Miami CF", "MIA", 79, 0xFFF472B6, 0xFF111827, KitPattern.SOLID, "Chase Stadium", "Miami", 21550, "na_lafc",
                    listOf(Triple("Lionel Messi", Position.CAM, 88), Triple("Rodrigo De Paul", Position.CM, 83), Triple("Luis Suarez", Position.ST, 80))),
                ClubSeed("na_lafc", "لوس أنجلوس إف سي", "LAFC", "LAF", 77, 0xFF111827, 0xFFF5B82E, KitPattern.SOLID, "BMO Stadium", "Los Angeles", 22000, "na_mia"),
                ClubSeed("na_ame", "كلوب أمريكا", "Club América", "AME", 78, 0xFFFACC15, 0xFF1E3A8A, KitPattern.SOLID, "Estadio Azteca", "Mexico City", 87523),
                ClubSeed("na_mon", "مونتيري", "CF Monterrey", "MTY", 77, 0xFF1E3A8A, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES, "Estadio BBVA", "Monterrey", 53500)
            )
        )
    )

    // 48 National Teams for World Cup 2026 & 2030 + Continental Cups!
    val nationalTeamSeeds: List<Triple<String, Pair<String, String>, Pair<Continent, Int>>> = listOf(
        Triple("nt_arg", "الأرجنتين" to "Argentina", Continent.SOUTH_AMERICA to 91),
        Triple("nt_fra", "فرنسا" to "France", Continent.EUROPE to 91),
        Triple("nt_esp", "إسبانيا" to "Spain", Continent.EUROPE to 90),
        Triple("nt_eng", "إنجلترا" to "England", Continent.EUROPE to 89),
        Triple("nt_bra", "البرازيل" to "Brazil", Continent.SOUTH_AMERICA to 89),
        Triple("nt_por", "البرتغال" to "Portugal", Continent.EUROPE to 88),
        Triple("nt_ned", "هولندا" to "Netherlands", Continent.EUROPE to 87),
        Triple("nt_ger", "ألمانيا" to "Germany", Continent.EUROPE to 88),
        Triple("nt_ita", "إيطاليا" to "Italy", Continent.EUROPE to 86),
        Triple("nt_bel", "بلجيكا" to "Belgium", Continent.EUROPE to 84),
        Triple("nt_cro", "كرواتيا" to "Croatia", Continent.EUROPE to 84),
        Triple("nt_col", "كولومبيا" to "Colombia", Continent.SOUTH_AMERICA to 84),
        Triple("nt_uru", "أوروغواي" to "Uruguay", Continent.SOUTH_AMERICA to 84),
        Triple("nt_mar", "المغرب" to "Morocco", Continent.AFRICA to 83),
        Triple("nt_egy", "مصر" to "Egypt", Continent.AFRICA to 80),
        Triple("nt_sen", "السنغال" to "Senegal", Continent.AFRICA to 82),
        Triple("nt_nga", "نيجيريا" to "Nigeria", Continent.AFRICA to 80),
        Triple("nt_alg", "الجزائر" to "Algeria", Continent.AFRICA to 79),
        Triple("nt_tun", "تونس" to "Tunisia", Continent.AFRICA to 77),
        Triple("nt_civ", "كوت ديفوار" to "Ivory Coast", Continent.AFRICA to 80),
        Triple("nt_cmr", "الكاميرون" to "Cameroon", Continent.AFRICA to 78),
        Triple("nt_rsa", "جنوب أفريقيا" to "South Africa", Continent.AFRICA to 76),
        Triple("nt_ksa", "السعودية" to "Saudi Arabia", Continent.ASIA to 77),
        Triple("nt_jpn", "اليابان" to "Japan", Continent.ASIA to 82),
        Triple("nt_kor", "كوريا الجنوبية" to "South Korea", Continent.ASIA to 81),
        Triple("nt_irn", "إيران" to "Iran", Continent.ASIA to 79),
        Triple("nt_aus", "أستراليا" to "Australia", Continent.ASIA to 78),
        Triple("nt_qat", "قطر" to "Qatar", Continent.ASIA to 75),
        Triple("nt_uae", "الإمارات" to "UAE", Continent.ASIA to 74),
        Triple("nt_irq", "العراق" to "Iraq", Continent.ASIA to 76),
        Triple("nt_jor", "الأردن" to "Jordan", Continent.ASIA to 75),
        Triple("nt_usa", "أمريكا" to "USA", Continent.NORTH_AMERICA to 81),
        Triple("nt_mex", "المكسيك" to "Mexico", Continent.NORTH_AMERICA to 80),
        Triple("nt_can", "كندا" to "Canada", Continent.NORTH_AMERICA to 78),
        Triple("nt_tur", "تركيا" to "Turkey", Continent.EUROPE to 82),
        Triple("nt_sui", "سويسرا" to "Switzerland", Continent.EUROPE to 82),
        Triple("nt_aut", "النمسا" to "Austria", Continent.EUROPE to 81),
        Triple("nt_den", "الدنمارك" to "Denmark", Continent.EUROPE to 81),
        Triple("nt_pol", "بولندا" to "Poland", Continent.EUROPE to 79),
        Triple("nt_ukr", "أوكرانيا" to "Ukraine", Continent.EUROPE to 80),
        Triple("nt_ser", "صربيا" to "Serbia", Continent.EUROPE to 79),
        Triple("nt_swe", "السويد" to "Sweden", Continent.EUROPE to 79),
        Triple("nt_nor", "النرويج" to "Norway", Continent.EUROPE to 81),
        Triple("nt_chi", "تشيلي" to "Chile", Continent.SOUTH_AMERICA to 77),
        Triple("nt_ecu", "الإكوادور" to "Ecuador", Continent.SOUTH_AMERICA to 79),
        Triple("nt_par", "باراغواي" to "Paraguay", Continent.SOUTH_AMERICA to 76),
        Triple("nt_gha", "غانا" to "Ghana", Continent.AFRICA to 77),
        Triple("nt_mli", "مالي" to "Mali", Continent.AFRICA to 77)
    )
}
