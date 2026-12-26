package com.example.data.world

import com.example.data.model.*
import kotlin.math.max
import kotlin.random.Random

object WorldGenerator {

    private val firstNamesByContinent = mapOf(
        Continent.AFRICA to listOf("Mohamed", "Ahmed", "Mostafa", "Karim", "Youssef", "Omar", "Tarek", "Amr", "Ziad", "Ibrahim", "Sadio", "Hakim", "Achraf", "Riyad", "Victor", "Percy", "Mahmoud", "Ramadan"),
        Continent.EUROPE to listOf("Lucas", "Oliver", "Mateo", "Hugo", "Luka", "Julian", "Marco", "Federico", "Nico", "Florian", "Harry", "Declan", "Antoine", "Viktor", "Joao", "Dusan", "Arda", "Semih"),
        Continent.ASIA to listOf("Salem", "Firas", "Salman", "Nasser", "Sultan", "Abdulrahman", "Takefusa", "Kaoru", "Min-jae", "Heung-min", "Ali", "Akram", "Omar", "Mubarak", "Saeed"),
        Continent.SOUTH_AMERICA to listOf("Gabriel", "Vinicius", "Rodrygo", "Enzo", "Julian", "Lautaro", "Matheus", "Esteban", "Lucas", "Pedro", "Thiago", "Bruno", "Endrick", "Franco"),
        Continent.NORTH_AMERICA to listOf("Christian", "Gio", "Weston", "Santiago", "Diego", "Hirving", "Alphonso", "Jonathan", "Tyler", "Malik", "Ricardo", "Cesar")
    )

    private val lastNamesByContinent = mapOf(
        Continent.AFRICA to listOf("El-Said", "Hassan", "Gaber", "Fathi", "Zaki", "Morsy", "Ashour", "Soliman", "Hamed", "Diallo", "Traore", "Benali", "Mabrouk", "Kone", "Onyeka", "Mansour"),
        Continent.EUROPE to listOf("Silva", "Martinez", "Weber", "Moretti", "Dupont", "Walker", "Bauer", "Rossi", "Fernandez", "Keller", "Novak", "Yilmaz", "Bakker", "Costa", "Lindqvist", "Bianchi"),
        Continent.ASIA to listOf("Al-Dawsari", "Al-Shehri", "Al-Ghannam", "Al-Muwallad", "Al-Buraikan", "Tanaka", "Mitoma", "Kubo", "Kim", "Lee", "Al-Qahtani", "Afif", "Al-Harbi"),
        Continent.SOUTH_AMERICA to listOf("Oliveira", "Santos", "Alvarez", "Gomez", "Ferreira", "Ribeiro", "Pereira", "Acosta", "Molina", "Cardozo", "Romero", "Souza", "Barbosa"),
        Continent.NORTH_AMERICA to listOf("Pulisic", "Reyna", "McKennie", "Gimenez", "Lozano", "Davies", "David", "Adams", "Vega", "Alvarez", "Pepi")
    )

    private val squadTemplate = listOf(
        Position.GK, Position.GK,
        Position.CB, Position.CB, Position.CB, Position.LB, Position.RB,
        Position.CDM, Position.CM, Position.CM, Position.CAM,
        Position.LW, Position.RW, Position.ST, Position.ST,
        Position.CB, Position.CM, Position.ST
    )

    fun createNewCareerWorld(
        slotId: Int,
        managerName: String,
        nationality: String,
        appearance: ManagerAppearance,
        gameMode: GameMode,
        customClubName: String = "FC Phoenix",
        customClubCity: String = "Cairo",
        customPrimaryHex: Long = 0xFF00D26A,
        customSecondaryHex: Long = 0xFFF5B82E,
        customPattern: KitPattern = KitPattern.VERTICAL_STRIPES,
        philosophy: ManagerPhilosophy = ManagerPhilosophy.BALANCED,
        seed: Long = System.currentTimeMillis()
    ): CareerSaveState {
        val rng = Random(seed)
        val leagues = mutableListOf<League>()
        val clubs = mutableListOf<Club>()
        val players = mutableListOf<Player>()

        var playerCounter = 1
        val usedPlayerNames = mutableSetOf<String>()

        for (lSeed in WorldCatalog.leagues.filter { it.tier == 1 }) {
            val clubIds = lSeed.clubs.map { it.id }.toMutableList()
            for (cSeed in lSeed.clubs) {
                val baseBudget = when {
                    cSeed.rep >= 85 -> 65_000_000L + rng.nextLong(40_000_000L)
                    cSeed.rep >= 75 -> 18_000_000L + rng.nextLong(15_000_000L)
                    cSeed.rep >= 60 -> 3_500_000L + rng.nextLong(3_000_000L)
                    cSeed.rep >= 40 -> 450_000L + rng.nextLong(350_000L)
                    else -> 75_000L + rng.nextLong(95_000L) // Weak Tier 3 club budget!
                }
                val wageBudget = max(12_000L, baseBudget / 12)
                val boardGoal = when {
                    cSeed.rep >= 85 -> "الفوز بالدوري والمنافسة على اللقب القاري" to "Win the League Title & Continental Glory"
                    cSeed.rep >= 70 -> "إنهاء الموسم في المربع الذهبي" to "Finish inside the Top 4"
                    lSeed.tier > 1 && cSeed.rep >= 48 -> "المنافسة على الصعود للدرجة الأعلى" to "Push for Promotion"
                    else -> "تجنب الهبوط وبناء فريق مستقر" to "Avoid Relegation & Build Stability"
                }

                val club = Club(
                    id = cSeed.id,
                    nameAr = cSeed.nameAr,
                    nameEn = cSeed.nameEn,
                    shortName = cSeed.short,
                    leagueId = lSeed.id,
                    country = lSeed.country,
                    continent = lSeed.continent,
                    primaryColorHex = cSeed.primary,
                    secondaryColorHex = cSeed.secondary,
                    kitPattern = cSeed.pattern,
                    stadiumName = cSeed.stadium,
                    stadiumCity = cSeed.city,
                    stadiumCapacity = cSeed.capacity,
                    reputation = cSeed.rep,
                    transferBudget = baseBudget,
                    wageBudget = wageBudget,
                    cashBalance = baseBudget + wageBudget * 3,
                    boardExpectationAr = boardGoal.first,
                    boardExpectationEn = boardGoal.second,
                    sponsorName = if (cSeed.rep >= 75) "Global Airways" else if (cSeed.rep >= 45) "Metro Telecom" else "Local Bakery & Motors",
                    sponsorIncomePerSeason = max(45_000L, cSeed.rep.toLong() * cSeed.rep * 80L),
                    derbyRivalId = cSeed.derbyId,
                    aiManagerName = "${firstNamesByContinent[lSeed.continent]!!.random(rng)} ${lastNamesByContinent[lSeed.continent]!!.random(rng)}",
                    aiManagerStyle = AiManagerStyle.entries.random(rng),
                    stadiumLevel = (cSeed.rep / 20).coerceIn(1, 5),
                    trainingLevel = (cSeed.rep / 20).coerceIn(1, 5),
                    medicalLevel = (cSeed.rep / 22).coerceIn(1, 4),
                    academyLevel = (cSeed.rep / 20).coerceIn(1, 5)
                )
                clubs.add(club)

                // Add full real-world roster from RealPlayerDatabase (falling back to cSeed.stars if any)
                val usedPositions = mutableListOf<Position>()
                val realRoster = RealPlayerDatabase.getRealRosterForClub(club.id)
                val usedJerseys = mutableSetOf<Int>()

                realRoster.forEachIndexed { idx, seedPlayer ->
                    usedPlayerNames.add(seedPlayer.name)
                    usedPositions.add(seedPlayer.pos)
                    val jNum = (seedPlayer.jersey ?: (idx + 1)).also { usedJerseys.add(it) }
                    val localHomeNat = if (lSeed.country in listOf("Africa", "Asia")) false else !seedPlayer.nationality.equals(lSeed.country, ignoreCase = true)
                    players.add(
                        buildRealSeedPlayer(
                            id = "p_${playerCounter++}",
                            seedPlayer = seedPlayer,
                            club = club,
                            jersey = jNum,
                            isForeign = localHomeNat,
                            rng = rng
                        )
                    )
                }
                if (realRoster.isEmpty()) {
                    cSeed.stars.forEachIndexed { idx, star ->
                        usedPlayerNames.add(star.first)
                        usedPositions.add(star.second)
                        val jNum = (idx + 1).coerceIn(1, 99).also { usedJerseys.add(it) }
                        val nat = RealPlayerDatabase.resolveNationality(lSeed.country, lSeed.continent, false, rng)
                        players.add(
                            buildPlayer(
                                id = "p_${playerCounter++}",
                                name = star.first,
                                nationality = nat,
                                continent = lSeed.continent,
                                pos = star.second,
                                ovr = star.third,
                                clubId = club.id,
                                clubNameEn = club.nameEn,
                                jersey = jNum,
                                age = rng.nextInt(21, 31),
                                isForeign = false,
                                rng = rng
                            )
                        )
                    }
                }

                // Fill remaining squad depth up to 18 first-team players using culturally authentic unique names
                val remainingSlots = squadTemplate.toMutableList()
                usedPositions.forEach { pos -> remainingSlots.remove(pos) }
                var nextJersey = 12
                remainingSlots.forEach { pos ->
                    while (nextJersey in usedJerseys && nextJersey < 99) nextJersey++
                    usedJerseys.add(nextJersey)
                    val baseOvr = (cSeed.rep * 0.65 + 31).toInt().coerceIn(50, 84)
                    val ovr = (baseOvr + rng.nextInt(-4, 5)).coerceIn(48, 86)
                    val isForeign = rng.nextInt(100) < (lSeed.foreignLimit * 2).coerceAtMost(40)
                    val pContinent = if (isForeign) Continent.entries.random(rng) else lSeed.continent
                    val nat = RealPlayerDatabase.resolveNationality(lSeed.country, pContinent, isForeign, rng)
                    val pName = RealPlayerDatabase.generateAuthenticName(nat, usedPlayerNames, rng)
                    val pAge = rng.nextInt(19, 33)
                    players.add(
                        buildPlayer(
                            id = "p_${playerCounter++}",
                            name = pName,
                            nationality = nat,
                            continent = pContinent,
                            pos = pos,
                            ovr = ovr,
                            clubId = club.id,
                            clubNameEn = club.nameEn,
                            jersey = nextJersey.coerceIn(1, 99),
                            age = pAge,
                            isForeign = isForeign,
                            rng = rng
                        )
                    )
                }

                // Add 6 youth academy players (2 U21, 2 U19, 2 U17) with real regional names
                val youthTiers = listOf(YouthTier.U21, YouthTier.U21, YouthTier.U19, YouthTier.U19, YouthTier.U17, YouthTier.U17)
                youthTiers.forEachIndexed { yIdx, yTier ->
                    val age = when (yTier) {
                        YouthTier.U17 -> rng.nextInt(15, 17)
                        YouthTier.U19 -> rng.nextInt(17, 19)
                        else -> rng.nextInt(19, 21)
                    }
                    val yOvr = (cSeed.rep / 2 + 24 + rng.nextInt(-3, 5)).coerceIn(42, 69)
                    val isWonder = rng.nextInt(100) < 12
                    val pot = if (isWonder) rng.nextInt(84, 94) else (yOvr + rng.nextInt(12, 24)).coerceIn(60, 85)
                    val yPos = listOf(Position.GK, Position.CB, Position.CM, Position.LW, Position.ST, Position.CAM)[yIdx]
                    val nat = RealPlayerDatabase.resolveNationality(lSeed.country, lSeed.continent, false, rng)
                    val yName = RealPlayerDatabase.generateAuthenticName(nat, usedPlayerNames, rng)
                    players.add(
                        buildPlayer(
                            id = "p_${playerCounter++}",
                            name = yName,
                            nationality = nat,
                            continent = lSeed.continent,
                            pos = yPos,
                            ovr = yOvr,
                            clubId = club.id,
                            clubNameEn = club.nameEn,
                            jersey = 30 + yIdx,
                            age = age,
                            isForeign = false,
                            rng = rng,
                            forcedPotential = pot,
                            youthTier = yTier,
                            isWonderkid = isWonder
                        )
                    )
                }
            }

            // Build initial standings & round-robin fixtures
            val standings = clubIds.map { StandingRow(clubId = it) }
            val maxClubForeign = clubIds.maxOfOrNull { cid ->
                players.count { it.clubId == cid && it.isForeign && it.youthTier == YouthTier.FIRST_TEAM }
            } ?: 0
            leagues.add(
                League(
                    id = lSeed.id,
                    nameAr = lSeed.nameAr,
                    nameEn = lSeed.nameEn,
                    country = lSeed.country,
                    continent = lSeed.continent,
                    tier = lSeed.tier,
                    reputation = lSeed.rep,
                    foreignPlayerLimit = max(lSeed.foreignLimit, maxClubForeign + 2),
                    prizeFirst = lSeed.prizeFirst,
                    prizePerRank = max(25_000L, lSeed.prizeFirst / 12),
                    promotionSpots = 0,
                    relegationSpots = 0,
                    promotedToLeagueId = null,
                    relegatedToLeagueId = null,
                    cupNameAr = lSeed.cupAr,
                    cupNameEn = lSeed.cupEn,
                    superCupNameAr = lSeed.superAr,
                    superCupNameEn = lSeed.superEn,
                    climate = lSeed.climate,
                    clubIds = clubIds,
                    standings = standings,
                    totalMatchdays = max(6, (clubIds.size - 1) * 2),
                    mostTitlesClub = lSeed.mostTitlesClub,
                    allTimeTopScorer = lSeed.topScorerHistory,
                    mostTitlesManager = "Sir Alex Ferguson (13)"
                )
            )
        }

        // Real Free Agents pool + 14 extra free agents with real nationalities
        val dummyFreeClub = Club(
            id = "FREE_AGENT", nameAr = "لاعب حر", nameEn = "Free Agent", shortName = "FA",
            leagueId = "", country = "International", continent = Continent.EUROPE,
            primaryColorHex = 0xFF334155, secondaryColorHex = 0xFFFFFFFF, kitPattern = KitPattern.SOLID,
            stadiumName = "", stadiumCity = "", stadiumCapacity = 0, reputation = 50,
            transferBudget = 0L, wageBudget = 0L, cashBalance = 0L, boardExpectationAr = "", boardExpectationEn = ""
        )
        RealPlayerDatabase.getRealFreeAgents().forEach { faSeed ->
            usedPlayerNames.add(faSeed.name)
            players.add(
                buildRealSeedPlayer(
                    id = "fa_${playerCounter++}",
                    seedPlayer = faSeed,
                    club = dummyFreeClub,
                    jersey = 99,
                    isForeign = true,
                    rng = rng
                ).copy(marketValue = 0L, contractYearsLeft = 0)
            )
        }
        repeat(14) {
            val cont = Continent.entries.random(rng)
            val pos = Position.entries.random(rng)
            val ovr = rng.nextInt(54, 72)
            val nat = RealPlayerDatabase.resolveNationality("International", cont, true, rng)
            val name = RealPlayerDatabase.generateAuthenticName(nat, usedPlayerNames, rng)
            players.add(
                buildPlayer(
                    id = "fa_${playerCounter++}",
                    name = name,
                    nationality = nat,
                    continent = cont,
                    pos = pos,
                    ovr = ovr,
                    clubId = "FREE_AGENT",
                    clubNameEn = "Free Agent",
                    jersey = 99,
                    age = rng.nextInt(20, 33),
                    isForeign = true,
                    rng = rng
                ).copy(marketValue = 0L, contractYearsLeft = 0)
            )
        }

        // Classic Legends Pack (available in Fantasy Draft / Legend Store)
        val legendSeeds = listOf(
            rp("Pelé", Position.ST, 95, 25, "Brazil", 173, "RIGHT", 95, 812, 757, 290, listOf("3x FIFA World Cup"), listOf("Santos FC", "NY Cosmos")),
            rp("Diego Maradona", Position.CAM, 95, 25, "Argentina", 165, "LEFT", 95, 588, 312, 195, listOf("FIFA World Cup", "2x Serie A"), listOf("Boca Juniors", "FC Barcelona", "SSC Napoli")),
            rp("Ronaldo Nazário", Position.ST, 94, 24, "Brazil", 183, "RIGHT", 94, 518, 352, 92, listOf("2x Ballon d'Or", "2x FIFA World Cup"), listOf("PSV", "FC Barcelona", "Inter Milan", "Real Madrid")),
            rp("Zinedine Zidane", Position.CAM, 94, 26, "France", 185, "RIGHT", 94, 689, 125, 184, listOf("Ballon d'Or", "FIFA World Cup", "Euro 2000", "Champions League"), listOf("Bordeaux", "Juventus", "Real Madrid")),
            rp("Ronaldinho", Position.LW, 93, 25, "Brazil", 182, "RIGHT", 93, 594, 224, 178, listOf("Ballon d'Or", "FIFA World Cup", "Champions League"), listOf("Gremio", "PSG", "FC Barcelona", "AC Milan")),
            rp("Paolo Maldini", Position.CB, 93, 27, "Italy", 186, "LEFT", 93, 902, 33, 42, listOf("5x Champions League", "7x Serie A"), listOf("AC Milan")),
            rp("Mohamed Aboutrika", Position.CAM, 88, 26, "Egypt", 183, "RIGHT", 88, 415, 165, 118, listOf("2x AFCON", "5x CAF Champions League"), listOf("Tersana", "Al Ahly SC")),
            rp("Mahmoud El Khatib", Position.ST, 88, 25, "Egypt", 180, "RIGHT", 88, 275, 159, 64, listOf("African Footballer of Year", "2x CAF CL"), listOf("Al Ahly SC")),
            rp("Majed Abdullah", Position.ST, 88, 25, "Saudi Arabia", 188, "RIGHT", 88, 455, 260, 58, listOf("2x Asian Cup", "6x Saudi Golden Boot"), listOf("Al Nassr FC"))
        )
        val legendClub = Club(
            id = "LEGENDS_POOL", nameAr = "الأساطير", nameEn = "World Legends", shortName = "LEG",
            leagueId = "", country = "International", continent = Continent.EUROPE,
            primaryColorHex = 0xFF38BDF8, secondaryColorHex = 0xFFF5B82E, kitPattern = KitPattern.SOLID,
            stadiumName = "", stadiumCity = "", stadiumCapacity = 0, reputation = 99,
            transferBudget = 0L, wageBudget = 0L, cashBalance = 0L, boardExpectationAr = "", boardExpectationEn = ""
        )
        legendSeeds.forEachIndexed { idx, leg ->
            players.add(
                buildRealSeedPlayer(
                    id = "leg_$idx",
                    seedPlayer = leg,
                    club = legendClub,
                    jersey = 10,
                    isForeign = false,
                    rng = rng
                ).copy(isLegendCard = true, traits = listOf(PlayerTrait.LEGEND, PlayerTrait.SKILLFUL))
            )
        }

        // Handle Create Club mode
        var activeClubId = ""
        var hasSelectedStarter = false
        var starterCandidates: List<String> = emptyList()

        if (gameMode == GameMode.CREATE_CLUB) {
            val targetLeague = leagues.firstOrNull { it.id == "egy_1" } ?: leagues.first()
            val newClubId = "custom_club_${seed % 10000}"
            val customClub = Club(
                id = newClubId,
                nameAr = customClubName,
                nameEn = customClubName,
                shortName = customClubName.take(3).uppercase().ifBlank { "FC" },
                leagueId = targetLeague.id,
                country = targetLeague.country,
                continent = targetLeague.continent,
                primaryColorHex = customPrimaryHex,
                secondaryColorHex = customSecondaryHex,
                kitPattern = customPattern,
                stadiumName = "$customClubCity Arena",
                stadiumCity = customClubCity,
                stadiumCapacity = 18500,
                reputation = 58,
                transferBudget = 1_500_000L,
                wageBudget = 120_000L,
                cashBalance = 1_900_000L,
                boardExpectationAr = "تقديم موسم قوي في الدوري الممتاز وبناء نادي تاريخي",
                boardExpectationEn = "Compete in the Top Division & build a dynasty",
                sponsorName = "Founder Partners",
                sponsorIncomePerSeason = 350_000L
            )
            clubs.add(customClub)
            val idxL = leagues.indexOfFirst { it.id == targetLeague.id }
            leagues[idxL] = targetLeague.copy(
                clubIds = targetLeague.clubIds + newClubId,
                standings = targetLeague.standings + StandingRow(newClubId)
            )
            squadTemplate.forEachIndexed { i, pos ->
                val nat = RealPlayerDatabase.resolveNationality(targetLeague.country, targetLeague.continent, false, rng)
                val pName = RealPlayerDatabase.generateAuthenticName(nat, usedPlayerNames, rng)
                players.add(
                    buildPlayer("custom_p_$i", pName, nat, targetLeague.continent, pos, rng.nextInt(62, 70), newClubId, customClubName, i + 1, rng.nextInt(18, 28), false, rng)
                )
            }
            activeClubId = newClubId
            hasSelectedStarter = true
        } else {
            // Expose ALL Tier 1 clubs so the player can freely pick whichever club they love
            starterCandidates = clubs.map { it.id }
            if (gameMode == GameMode.CHALLENGE) {
                activeClubId = clubs.minByOrNull { it.reputation }?.id ?: clubs.first().id
                hasSelectedStarter = true
            }
        }

        // Generate league fixtures
        val fixtures = generateAllLeagueFixtures(leagues, clubs)

        // Generate 48 National Teams
        val nationalTeams = WorldCatalog.nationalTeamSeeds.mapIndexed { idx, nt ->
            NationalTeam(
                id = nt.first,
                nameAr = nt.second.first,
                nameEn = nt.second.second,
                confederation = nt.third.first,
                fifaRank = idx + 1,
                overallRating = nt.third.second,
                primaryColorHex = 0xFF00D26A,
                secondaryColorHex = 0xFFFFFFFF,
                managerName = "${firstNamesByContinent[nt.third.first]!!.random(rng)} ${lastNamesByContinent[nt.third.first]!!.random(rng)}"
            )
        }

        val startingSkills = when (philosophy) {
            ManagerPhilosophy.TACTICIAN -> ManagerSkills(tactics = 43, motivation = 35, management = 35, scouting = 35)
            ManagerPhilosophy.MOTIVATOR -> ManagerSkills(tactics = 35, motivation = 43, management = 35, scouting = 35)
            ManagerPhilosophy.SCOUT -> ManagerSkills(tactics = 35, motivation = 35, management = 35, scouting = 43)
            ManagerPhilosophy.BALANCED -> ManagerSkills(tactics = 37, motivation = 37, management = 37, scouting = 37)
        }
        val manager = ManagerProfile(
            id = "mgr_user_$slotId",
            name = managerName.ifBlank { "كابتن أحمد" },
            nationality = nationality,
            appearance = appearance,
            reputation = 0,
            rating = 46,
            license = CoachingLicense.NONE,
            skills = startingSkills
        )

        val defaultStaff = listOf(
            StaffMember("st_1", "Tarek Mostafa", StaffRole.ASSISTANT, 52, 900L, nationality),
            StaffMember("st_2", "Essam El-Hadary Jr", StaffRole.GK_COACH, 54, 700L, "Egypt"),
            StaffMember("st_3", "Marco Rossi", StaffRole.FITNESS_COACH, 53, 750L, "Italy"),
            StaffMember("st_4", "Dr. Khaled Amr", StaffRole.DOCTOR, 55, 800L, "Egypt")
        )

        val defaultScouts = listOf(
            Scout("sc_1", "Ahmed El-Kass", Continent.AFRICA, 55, 58, "WONDERKID"),
            Scout("sc_2", "Carlos Mendes", Continent.SOUTH_AMERICA, 54, 60, "SKILLFUL")
        )

        val hallOfFame = listOf(
            HallOfFameEntry("hof_1", "السير أليكس فيرجسون", "Sir Alex Ferguson", "Scotland", 49, 1253, 9999, era = "1986-2013"),
            HallOfFameEntry("hof_2", "بيب غوارديولا", "Pep Guardiola", "Spain", 39, 710, 9650, era = "2008-Present"),
            HallOfFameEntry("hof_3", "كارلو أنشيلوتي", "Carlo Ancelotti", "Italy", 30, 760, 9400, era = "1995-Present"),
            HallOfFameEntry("hof_4", "حسن شحاتة", "Hassan Shehata", "Egypt", 14, 410, 8800, era = "2004-2011"),
            HallOfFameEntry("hof_5", "يورغن كلوب", "Jürgen Klopp", "Germany", 13, 595, 8900, era = "2001-2024")
        )

        val initialAchievements = listOf(
            Achievement("ach_1", "أول انتصار في المسيرة", "First Career Victory", "احصد أول 3 نقاط رسمية", "Win your first official match"),
            Achievement("ach_2", "بطل الدوري", "League Champion", "توج بلقب الدوري في أي دولة", "Win any league title"),
            Achievement("ach_3", "ملك الديربي", "Derby King", "اكسب مباراة ديربي كبرى", "Win a fierce rivalry derby"),
            Achievement("ach_4", "المدرب العالمي", "Pro License Master", "احصل على رخصة التدريب Pro", "Earn the Pro Coaching License"),
            Achievement("ach_5", "قاهر القارة", "Continental King", "توج بدوري الأبطال القاري", "Win a Continental Champions League"),
            Achievement("ach_6", "بطل كأس العالم", "World Cup Legend", "ارفع كأس العالم مع منتخب وطني", "Win the FIFA World Cup with a national team"),
            Achievement("ach_7", "تخطي فيرجسون", "Surpass Sir Alex", "اكسر رقم 49 بطولة في التاريخ", "Break Sir Alex Ferguson's 49-trophy record")
        )

        val dailyChallenges = listOf(
            DailyChallenge("dc_1", "اكسب المباراة القادمة بشباك نظيفة", "Win your next match with a clean sheet", 150_000L, 45, isWeekly = false),
            DailyChallenge("dc_2", "سجل 3 أهداف في مباراة واحدة", "Score 3+ goals in a single match", 200_000L, 60, isWeekly = false),
            DailyChallenge("wc_1", "حقق سلسلة 3 انتصارات متتالية", "Achieve a 3-match winning streak", 500_000L, 120, isWeekly = true)
        )

        val initialSponsorOffers = listOf(
            SponsorOffer("sp_1", "Nile Mobile Telecom", 280_000L, 2, "ابقِ الفريق في المنطقة الآمنة", "Finish outside relegation", 1),
            SponsorOffer("sp_2", "Desert Eagle Energy", 420_000L, 1, "سجل 30 هدفاً في الموسم", "Score 30+ league goals", 2),
            SponsorOffer("sp_3", "Royal Falcon Airlines", 750_000L, 3, "نافس على المراكز الأربعة الأولى", "Challenge for Top 4", 3)
        )

        val state = CareerSaveState(
            slotId = slotId,
            slotName = if (gameMode == GameMode.CREATE_CLUB) customClubName else manager.name,
            gameMode = gameMode,
            starterCandidateClubIds = starterCandidates,
            hasSelectedStarterClub = hasSelectedStarter,
            manager = manager,
            activeClubId = activeClubId,
            leagues = leagues,
            clubs = clubs,
            players = players,
            nationalTeams = nationalTeams,
            fixtures = fixtures,
            staff = defaultStaff,
            scouts = defaultScouts,
            hallOfFame = hallOfFame,
            achievements = initialAchievements,
            dailyChallenges = dailyChallenges,
            sponsorOffers = initialSponsorOffers,
            predictions = generateWeeklyPredictions(clubs, rng),
            inbox = listOf(
                InboxMessage(
                    id = "msg_welcome",
                    senderName = "الاتحاد الدولي لكرة القدم",
                    senderType = MessageSenderType.BOARD,
                    titleAr = "أهلاً بك في عالم التدريب الاحترافي",
                    titleEn = "Welcome to Global Football Management",
                    bodyAr = "سمعتك تبدأ من الصفر. اختر ناديك الأول من الفرق المتاحة، طور خطتك التكتيكية، واحصل على رخص التدريب للوصول لأكبر أندية العالم!",
                    bodyEn = "Your reputation starts at zero. Pick your starter club, build your tactical identity, earn coaching licenses, and rise to the world's elite!",
                    week = 1
                )
            ),
            news = listOf(
                NewsArticle(
                    id = "news_1", week = 1, season = 1,
                    headlineAr = "انطلاق موسم كروي ناري في كل الدوريات العالمية",
                    headlineEn = "Global Football Season Kicks Off Across All Continents",
                    bodyAr = "تترقب الجماهير موسماً استثنائياً من القاهرة إلى الرياض ومدريد ولندن وسط صفقات قوية ومدربين جدد.",
                    bodyEn = "Fans across Egypt, Saudi Arabia, Europe, and South America brace for an intense new campaign."
                )
            )
        )

        return if (activeClubId.isNotBlank()) {
            state.copy(tactics = buildBestTacticsForClub(activeClubId, players))
        } else {
            state
        }
    }

    fun buildBestTacticsForClub(clubId: String, players: List<Player>, formation: Formation = Formation.F_4_3_3): TacticalPlan {
        val squad = players.filter { it.clubId == clubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
            .sortedByDescending { it.overall }
        val chosen = mutableListOf<Player>()
        val usedIds = mutableSetOf<String>()
        for (slotPos in formation.slots) {
            val exact = squad.firstOrNull { it.id !in usedIds && it.position == slotPos }
                ?: squad.firstOrNull { it.id !in usedIds && it.position.line == slotPos.line }
                ?: squad.firstOrNull { it.id !in usedIds }
            if (exact != null) {
                chosen.add(exact)
                usedIds.add(exact.id)
            }
        }
        val bench = squad.filter { it.id !in usedIds }.take(7)
        val captain = chosen.maxByOrNull { it.mentality + it.age } ?: chosen.firstOrNull()
        val pk = chosen.maxByOrNull { it.shooting } ?: captain
        val fk = chosen.maxByOrNull { it.passing + it.shooting } ?: captain

        return TacticalPlan(
            formation = formation,
            starterIds = chosen.map { it.id },
            benchIds = bench.map { it.id },
            captainId = captain?.id,
            penaltyTakerId = pk?.id,
            freeKickTakerId = fk?.id,
            cornerTakerId = fk?.id
        )
    }

    private fun buildRealSeedPlayer(
        id: String,
        seedPlayer: RealPlayerSeed,
        club: Club,
        jersey: Int,
        isForeign: Boolean,
        rng: Random
    ): Player {
        val ovr = seedPlayer.ovr
        val pos = seedPlayer.pos
        val pace = (ovr + rng.nextInt(-5, 7)).coerceIn(38, 98)
        val shooting = (if (pos.line == 3 || pos == Position.CAM) ovr + 3 else ovr - 12 + rng.nextInt(-4, 6)).coerceIn(25, 98)
        val passing = (if (pos.line == 2) ovr + 3 else ovr - 4 + rng.nextInt(-5, 6)).coerceIn(35, 97)
        val defending = (if (pos.line == 1) ovr + 4 else if (pos == Position.GK) 40 else ovr - 18 + rng.nextInt(-5, 6)).coerceIn(20, 97)
        val physical = (ovr + rng.nextInt(-6, 7)).coerceIn(40, 95)
        val mentality = (ovr + rng.nextInt(-4, 7)).coerceIn(45, 96)
        val potential = seedPlayer.potential ?: if (seedPlayer.age <= 22) (ovr + rng.nextInt(4, 12)).coerceIn(ovr, 94) else ovr
        val contractLeft = seedPlayer.contractYears ?: rng.nextInt(1, 5)
        val isFree = club.id == "FREE_AGENT"
        val isLegend = club.id == "LEGENDS_POOL"

        val marketValue = com.example.engine.CareerEngine.recalculateMarketValue(
            ovr = ovr, potential = potential, age = seedPlayer.age,
            contractYearsLeft = contractLeft, avgRating = 7.0f, seasonGoals = 0,
            injuryWeeksLeft = 0, isFreeAgent = isFree, isLegend = isLegend
        )
        val weeklyWage = com.example.engine.CareerEngine.calculateExpectedWeeklyWage(ovr, seedPlayer.age)

        val traitPool = mutableListOf<PlayerTrait>()
        if (seedPlayer.isWonderkid) traitPool.add(PlayerTrait.WONDERKID)
        if (pace >= 85 || passing >= 85) traitPool.add(PlayerTrait.SKILLFUL)
        if (shooting >= 83 && pos.line == 3) traitPool.add(PlayerTrait.POACHER)
        if (defending >= 82 && pos.line == 1) traitPool.add(PlayerTrait.DEFENSIVE_ROCK)
        if (mentality >= 83 && seedPlayer.age >= 26) traitPool.add(PlayerTrait.CAPTAIN_MATERIAL)

        val portrait = RealPlayerDatabase.derivePortraitAppearance(seedPlayer.nationality, seedPlayer.name, seedPlayer.age)
        val agentName = "${firstNamesByContinent[Continent.EUROPE]!!.random(rng)} ${lastNamesByContinent[Continent.EUROPE]!!.random(rng)} Agency"
        val history = if (seedPlayer.clubHistory.isNotEmpty()) seedPlayer.clubHistory else listOf(club.nameEn)
        val apps = if (seedPlayer.careerApps > 0) seedPlayer.careerApps else ((seedPlayer.age - 17).coerceAtLeast(1) * rng.nextInt(20, 34))

        return Player(
            id = id,
            name = seedPlayer.name,
            nationality = seedPlayer.nationality,
            age = seedPlayer.age,
            heightCm = seedPlayer.heightCm,
            weightKg = (seedPlayer.heightCm - 104 + rng.nextInt(-3, 5)).coerceIn(60, 96),
            preferredFoot = seedPlayer.foot,
            position = pos,
            overall = ovr,
            potential = potential,
            pace = pace,
            shooting = shooting,
            passing = passing,
            defending = defending,
            physical = physical,
            mentality = mentality,
            jerseyNumber = jersey,
            clubId = club.id,
            youthTier = YouthTier.FIRST_TEAM,
            weeklyWage = weeklyWage,
            contractYearsLeft = contractLeft,
            marketValue = marketValue,
            releaseClause = if (isFree) 0L else (marketValue * 1.85).toLong(),
            isForeign = isForeign,
            languageFluency = if (isForeign) rng.nextInt(35, 80) else 100,
            personality = PlayerPersonality.entries.random(rng),
            traits = traitPool.distinct(),
            agentName = agentName,
            agentType = AgentType.entries.random(rng),
            careerApps = apps,
            careerGoals = seedPlayer.careerGoals,
            careerAssists = seedPlayer.careerAssists,
            fanFollowers = (ovr * ovr * rng.nextInt(4, 24)),
            isWonderkid = seedPlayer.isWonderkid,
            clubHistory = history,
            awards = seedPlayer.awards,
            wantsTransfer = seedPlayer.wantsTransfer,
            isTransferListed = seedPlayer.isTransferListed,
            skinToneIndex = portrait.skinToneIndex,
            hairStyleIndex = portrait.hairStyleIndex,
            hairColorHex = portrait.hairColorHex,
            facialHairIndex = portrait.facialHairIndex,
            happinessReasonAr = if (seedPlayer.wantsTransfer) "يبحث عن تحدٍ جديد خارج النادي" else "سعيد ومستقر مع الفريق",
            happinessReasonEn = if (seedPlayer.wantsTransfer) "Seeking a fresh challenge elsewhere" else "Happy and settled at the club"
        )
    }

    private fun buildPlayer(
        id: String,
        name: String,
        nationality: String,
        continent: Continent,
        pos: Position,
        ovr: Int,
        clubId: String,
        clubNameEn: String,
        jersey: Int,
        age: Int,
        isForeign: Boolean,
        rng: Random,
        forcedPotential: Int? = null,
        youthTier: YouthTier = YouthTier.FIRST_TEAM,
        isWonderkid: Boolean = false
    ): Player {
        val pace = (ovr + rng.nextInt(-8, 9)).coerceIn(35, 97)
        val shooting = (if (pos.line == 3 || pos == Position.CAM) ovr + 4 else ovr - 12 + rng.nextInt(-5, 6)).coerceIn(25, 97)
        val passing = (if (pos.line == 2) ovr + 4 else ovr - 4 + rng.nextInt(-6, 7)).coerceIn(35, 96)
        val defending = (if (pos.line == 1) ovr + 4 else if (pos == Position.GK) 40 else ovr - 18 + rng.nextInt(-6, 7)).coerceIn(20, 96)
        val physical = (ovr + rng.nextInt(-7, 8)).coerceIn(40, 95)
        val mentality = (ovr + rng.nextInt(-6, 8)).coerceIn(40, 95)
        val potential = forcedPotential ?: if (age <= 22) (ovr + rng.nextInt(5, 16)).coerceIn(ovr, 94) else ovr
        val contractLeft = if (clubId == "FREE_AGENT") 0 else rng.nextInt(1, 5)

        val marketValue = com.example.engine.CareerEngine.recalculateMarketValue(
            ovr = ovr, potential = potential, age = age,
            contractYearsLeft = contractLeft, avgRating = 6.8f, seasonGoals = 0,
            injuryWeeksLeft = 0, isFreeAgent = clubId == "FREE_AGENT", isLegend = false
        )
        val weeklyWage = com.example.engine.CareerEngine.calculateExpectedWeeklyWage(ovr, age)

        val traitPool = mutableListOf<PlayerTrait>()
        if (isWonderkid) traitPool.add(PlayerTrait.WONDERKID)
        if (pace >= 85 || passing >= 84) traitPool.add(PlayerTrait.SKILLFUL)
        if (shooting >= 82 && pos.line == 3) traitPool.add(PlayerTrait.POACHER)
        if (defending >= 80 && pos.line == 1) traitPool.add(PlayerTrait.DEFENSIVE_ROCK)
        if (mentality >= 82 && age >= 26) traitPool.add(PlayerTrait.CAPTAIN_MATERIAL)

        val portrait = RealPlayerDatabase.derivePortraitAppearance(nationality, name, age)
        val agentName = "${firstNamesByContinent[Continent.EUROPE]!!.random(rng)} ${lastNamesByContinent[Continent.EUROPE]!!.random(rng)} Agency"
        val yearsSenior = (age - 17).coerceAtLeast(1)
        val appsEst = if (youthTier != YouthTier.FIRST_TEAM) rng.nextInt(4, 24) else yearsSenior * rng.nextInt(16, 28)
        val goalsEst = if (pos.line == 3) (appsEst * 0.24).toInt() else if (pos.line == 2) (appsEst * 0.09).toInt() else (appsEst * 0.03).toInt()
        val assistsEst = if (pos.line >= 2) (appsEst * 0.12).toInt() else (appsEst * 0.03).toInt()

        return Player(
            id = id,
            name = name,
            nationality = nationality,
            age = age,
            heightCm = if (pos == Position.GK || pos == Position.CB) rng.nextInt(182, 196) else rng.nextInt(168, 187),
            weightKg = rng.nextInt(66, 86),
            preferredFoot = if (rng.nextInt(100) < 25) "LEFT" else "RIGHT",
            position = pos,
            overall = ovr,
            potential = potential,
            pace = pace,
            shooting = shooting,
            passing = passing,
            defending = defending,
            physical = physical,
            mentality = mentality,
            jerseyNumber = jersey,
            clubId = clubId,
            youthTier = youthTier,
            weeklyWage = weeklyWage,
            contractYearsLeft = contractLeft,
            marketValue = marketValue,
            releaseClause = if (clubId == "FREE_AGENT") 0L else (marketValue * 1.9).toLong(),
            isForeign = isForeign,
            languageFluency = if (isForeign) rng.nextInt(25, 65) else 100,
            personality = PlayerPersonality.entries.random(rng),
            traits = traitPool.distinct(),
            agentName = agentName,
            agentType = AgentType.entries.random(rng),
            careerApps = appsEst,
            careerGoals = goalsEst,
            careerAssists = assistsEst,
            fanFollowers = (ovr * ovr * rng.nextInt(2, 15)),
            isWonderkid = isWonderkid,
            clubHistory = listOf(clubNameEn),
            wantsTransfer = youthTier == YouthTier.FIRST_TEAM && rng.nextInt(100) < 7,
            isTransferListed = youthTier == YouthTier.FIRST_TEAM && rng.nextInt(100) < 9,
            skinToneIndex = portrait.skinToneIndex,
            hairStyleIndex = portrait.hairStyleIndex,
            hairColorHex = portrait.hairColorHex,
            facialHairIndex = portrait.facialHairIndex
        )
    }

    fun generateAllLeagueFixtures(leagues: List<League>, clubs: List<Club>): List<Fixture> {
        val fixtures = mutableListOf<Fixture>()
        val clubMap = clubs.associateBy { it.id }
        var fCounter = 1
        for (league in leagues) {
            val teamIds = league.clubIds.toMutableList()
            if (teamIds.size < 2) continue
            if (teamIds.size % 2 != 0) teamIds.add("BYE")
            val n = teamIds.size
            val half = n / 2
            val rot = teamIds.drop(1).toMutableList()

            for (round in 0 until (n - 1)) {
                val roundPairs = mutableListOf<Pair<String, String>>()
                val first = teamIds[0]
                val opp = rot[0]
                if (first != "BYE" && opp != "BYE") {
                    roundPairs.add(if (round % 2 == 0) first to opp else opp to first)
                }
                for (i in 1 until half) {
                    val t1 = rot[i]
                    val t2 = rot[n - 1 - i]
                    if (t1 != "BYE" && t2 != "BYE") {
                        roundPairs.add(if ((round + i) % 2 == 0) t1 to t2 else t2 to t1)
                    }
                }
                for ((homeId, awayId) in roundPairs) {
                    val hc = clubMap[homeId]
                    val ac = clubMap[awayId]
                    val isDerby = hc?.derbyRivalId == awayId || ac?.derbyRivalId == homeId
                    fixtures.add(
                        Fixture(
                            id = "fx_${fCounter++}",
                            competitionId = league.id,
                            competitionNameAr = league.nameAr,
                            competitionNameEn = league.nameEn,
                            roundLabel = "MD ${round + 1}",
                            matchday = round + 1,
                            homeClubId = homeId,
                            awayClubId = awayId,
                            isDerby = isDerby,
                            stadiumName = hc?.stadiumName ?: "Stadium"
                        )
                    )
                    // Second leg (away/home reversed)
                    fixtures.add(
                        Fixture(
                            id = "fx_${fCounter++}",
                            competitionId = league.id,
                            competitionNameAr = league.nameAr,
                            competitionNameEn = league.nameEn,
                            roundLabel = "MD ${round + n}",
                            matchday = round + n,
                            homeClubId = awayId,
                            awayClubId = homeId,
                            isDerby = isDerby,
                            stadiumName = ac?.stadiumName ?: "Stadium"
                        )
                    )
                }
                val last = rot.removeAt(rot.lastIndex)
                rot.add(0, last)
            }
        }
        return fixtures
    }

    fun generateWeeklyPredictions(clubs: List<Club>, rng: Random): List<PredictionMatch> {
        val topClubs = clubs.filter { it.reputation >= 72 }.shuffled(rng)
        return (0 until minOf(4, topClubs.size / 2)).map { i ->
            val h = topClubs[i * 2]
            val a = topClubs[i * 2 + 1]
            PredictionMatch("pred_${i}_${rng.nextInt(999)}", h.nameEn, a.nameEn)
        }
    }
}
