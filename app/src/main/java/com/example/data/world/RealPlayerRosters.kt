package com.example.data.world

import com.example.data.model.Position

object RealPlayerRosters {

    /**
     * Verified 2026/27 Season Tier-1 Club Rosters — Europe Top 5 Leagues.
     * Every player name appears in ONE club only across RealPlayerRosters & RealPlayerRostersExtra.
     */
    val clubRosters: Map<String, List<RealPlayerSeed>> = mapOf(
        // ==================== ENGLAND (PREMIER LEAGUE 2026/27) ====================
        "en_liv" to listOf(
            rp("Alisson Becker", Position.GK, 88, 34, "Brazil", 193, "RIGHT", 88, 415, 1, 1, listOf("Champions League", "2x Premier League", "Golden Glove"), listOf("Internacional", "AS Roma", "Liverpool FC"), jersey = 1),
            rp("Giorgi Mamardashvili", Position.GK, 84, 26, "Georgia", 199, "LEFT", 88, 175, 0, 0, listOf("Euro 2024 Standout"), listOf("Valencia", "Liverpool FC"), jersey = 25),
            rp("Jeremie Frimpong", Position.RB, 86, 26, "Netherlands", 172, "RIGHT", 88, 255, 34, 52, listOf("Bundesliga Invincibles", "Premier League"), listOf("Celtic", "Bayer Leverkusen", "Liverpool FC"), jersey = 30),
            rp("Virgil van Dijk", Position.CB, 88, 35, "Netherlands", 195, "RIGHT", 88, 470, 36, 15, listOf("UEFA Player of Year", "2x Premier League", "Champions League"), listOf("Celtic", "Southampton", "Liverpool FC"), jersey = 4),
            rp("Ronald Araujo", Position.CB, 86, 27, "Uruguay", 192, "RIGHT", 88, 235, 12, 7, listOf("La Liga"), listOf("FC Barcelona", "Liverpool FC"), jersey = 2),
            rp("Milos Kerkez", Position.LB, 82, 23, "Hungary", 180, "LEFT", 87, 155, 7, 19, emptyList(), listOf("AZ Alkmaar", "Bournemouth", "Liverpool FC"), wonder = true, jersey = 6),
            rp("Alexis Mac Allister", Position.CM, 87, 28, "Argentina", 176, "RIGHT", 88, 315, 44, 38, listOf("FIFA World Cup", "Copa America", "Premier League"), listOf("Brighton", "Liverpool FC"), jersey = 10),
            rp("Ryan Gravenberch", Position.CDM, 85, 24, "Netherlands", 190, "RIGHT", 89, 255, 18, 22, listOf("Premier League", "Eredivisie", "Bundesliga"), listOf("Ajax", "Bayern Munich", "Liverpool FC"), jersey = 38),
            rp("Dominik Szoboszlai", Position.CAM, 85, 26, "Hungary", 186, "RIGHT", 88, 295, 62, 58, listOf("Premier League", "DFB-Pokal"), listOf("RB Leipzig", "Liverpool FC"), jersey = 8),
            rp("Florian Wirtz", Position.CAM, 90, 23, "Germany", 177, "RIGHT", 94, 230, 68, 72, listOf("Bundesliga POTY", "Bundesliga Invincibles"), listOf("Bayer Leverkusen", "Liverpool FC"), wonder = true, jersey = 7),
            rp("Cody Gakpo", Position.LW, 84, 27, "Netherlands", 193, "RIGHT", 86, 320, 108, 62, listOf("Premier League", "KNVB Cup"), listOf("PSV Eindhoven", "Liverpool FC"), jersey = 18),
            rp("Federico Chiesa", Position.RW, 82, 29, "Italy", 175, "RIGHT", 83, 305, 68, 46, listOf("Euro 2020", "Coppa Italia"), listOf("Fiorentina", "Juventus", "Liverpool FC"), jersey = 14),
            rp("Hugo Ekitike", Position.ST, 83, 24, "France", 189, "RIGHT", 87, 165, 58, 22, listOf("Ligue 1"), listOf("PSG", "Eintracht Frankfurt", "Liverpool FC"), jersey = 22),
            rp("Alexander Isak", Position.ST, 89, 27, "Sweden", 192, "RIGHT", 91, 335, 152, 28, listOf("Copa del Rey", "EFL Cup"), listOf("Real Sociedad", "Newcastle United", "Liverpool FC"), jersey = 9),
            rp("Wataru Endo", Position.CDM, 79, 33, "Japan", 178, "RIGHT", 79, 430, 24, 22, listOf("Premier League", "EFL Cup"), listOf("VfB Stuttgart", "Liverpool FC"), jersey = 3)
        ),
        "en_mci" to listOf(
            rp("Gianluigi Donnarumma", Position.GK, 89, 27, "Italy", 196, "RIGHT", 90, 470, 0, 0, listOf("Euro 2020 MVP", "Yashin Trophy", "Champions League"), listOf("AC Milan", "PSG", "Manchester City"), jersey = 1),
            rp("Geronimo Rulli", Position.GK, 80, 34, "Argentina", 189, "RIGHT", 80, 385, 0, 0, listOf("FIFA World Cup", "Europa League"), listOf("Villarreal", "Ajax", "Marseille", "Manchester City"), jersey = 13),
            rp("Ruben Dias", Position.CB, 88, 29, "Portugal", 187, "RIGHT", 89, 380, 16, 12, listOf("FWA Footballer of Year", "4x Premier League"), listOf("Benfica", "Manchester City"), jersey = 3),
            rp("Josko Gvardiol", Position.LB, 86, 24, "Croatia", 185, "LEFT", 90, 255, 24, 16, listOf("Premier League", "DFB-Pokal"), listOf("RB Leipzig", "Manchester City"), jersey = 24),
            rp("Marc Guehi", Position.CB, 84, 26, "England", 182, "RIGHT", 86, 255, 11, 6, listOf("FA Cup"), listOf("Crystal Palace", "Manchester City"), jersey = 6),
            rp("Rayan Ait-Nouri", Position.LB, 82, 25, "Algeria", 180, "LEFT", 85, 215, 16, 24, emptyList(), listOf("Wolves", "Manchester City"), jersey = 21),
            rp("Abdukodir Khusanov", Position.CB, 80, 22, "Uzbekistan", 186, "RIGHT", 87, 95, 3, 2, emptyList(), listOf("Lens", "Manchester City"), wonder = true, jersey = 45),
            rp("Matheus Nunes", Position.RB, 82, 28, "Portugal", 183, "RIGHT", 83, 275, 18, 26, listOf("Premier League"), listOf("Sporting CP", "Wolves", "Manchester City"), jersey = 27),
            rp("Mateo Kovacic", Position.CM, 83, 32, "Croatia", 177, "RIGHT", 83, 495, 26, 38, listOf("4x Champions League"), listOf("Real Madrid", "Chelsea", "Manchester City"), jersey = 8),
            rp("Rayan Cherki", Position.CAM, 85, 23, "France", 177, "LEFT", 90, 225, 42, 54, listOf("Olympic Silver"), listOf("Olympique Lyonnais", "Manchester City"), wonder = true, jersey = 10),
            rp("Phil Foden", Position.RW, 89, 26, "England", 171, "LEFT", 91, 350, 112, 68, listOf("PFA Player of Year 2024", "6x Premier League"), listOf("Manchester City"), jersey = 47),
            rp("Jeremy Doku", Position.LW, 84, 24, "Belgium", 173, "RIGHT", 88, 235, 36, 44, listOf("Premier League"), listOf("Rennes", "Manchester City"), jersey = 11),
            rp("Antoine Semenyo", Position.RW, 82, 26, "Ghana", 185, "RIGHT", 85, 215, 46, 24, emptyList(), listOf("Bournemouth", "Manchester City"), jersey = 20),
            rp("Erling Haaland", Position.ST, 92, 26, "Norway", 195, "LEFT", 94, 355, 328, 62, listOf("European Golden Shoe", "2x PL Golden Boot", "Champions League"), listOf("RB Salzburg", "Borussia Dortmund", "Manchester City"), jersey = 9)
        ),
        "en_ars" to listOf(
            rp("David Raya", Position.GK, 86, 31, "Spain", 183, "RIGHT", 86, 365, 0, 0, listOf("2x PL Golden Glove", "Euro 2024"), listOf("Brentford", "Arsenal FC"), jersey = 1),
            rp("Kepa Arrizabalaga", Position.GK, 80, 32, "Spain", 188, "RIGHT", 80, 325, 0, 0, listOf("Champions League", "Europa League"), listOf("Chelsea", "Real Madrid", "Arsenal FC"), jersey = 13),
            rp("William Saliba", Position.CB, 89, 25, "France", 192, "RIGHT", 92, 270, 12, 5, listOf("PFA Team of Year"), listOf("Marseille", "Arsenal FC"), jersey = 2),
            rp("Gabriel Magalhaes", Position.CB, 87, 28, "Brazil", 190, "LEFT", 88, 325, 28, 7, listOf("PFA Team of Year"), listOf("Lille", "Arsenal FC"), jersey = 6),
            rp("Ben White", Position.RB, 84, 29, "England", 186, "RIGHT", 84, 340, 10, 20, emptyList(), listOf("Brighton", "Arsenal FC"), jersey = 4),
            rp("Riccardo Calafiori", Position.LB, 83, 24, "Italy", 188, "LEFT", 88, 145, 7, 11, emptyList(), listOf("Bologna", "Arsenal FC"), jersey = 33),
            rp("Piero Hincapie", Position.CB, 83, 24, "Ecuador", 184, "LEFT", 88, 195, 8, 7, listOf("Bundesliga Invincibles"), listOf("Bayer Leverkusen", "Arsenal FC"), jersey = 5),
            rp("Jurrien Timber", Position.RB, 84, 25, "Netherlands", 179, "RIGHT", 88, 210, 10, 14, listOf("2x Eredivisie"), listOf("Ajax", "Arsenal FC"), jersey = 12),
            rp("Ezri Konsa", Position.CB, 83, 29, "England", 183, "RIGHT", 84, 295, 11, 5, emptyList(), listOf("Aston Villa", "Arsenal FC"), jersey = 15),
            rp("Myles Lewis-Skelly", Position.LB, 80, 20, "England", 178, "LEFT", 89, 65, 4, 7, emptyList(), listOf("Arsenal FC"), wonder = true, jersey = 49),
            rp("Declan Rice", Position.CDM, 88, 27, "England", 188, "RIGHT", 89, 380, 32, 36, listOf("UEFA Conference League"), listOf("West Ham United", "Arsenal FC"), jersey = 41),
            rp("Martin Zubimendi", Position.CDM, 86, 27, "Spain", 181, "RIGHT", 88, 285, 15, 14, listOf("Euro 2024", "Copa del Rey"), listOf("Real Sociedad", "Arsenal FC"), jersey = 36),
            rp("Bruno Guimaraes", Position.CM, 86, 29, "Brazil", 182, "RIGHT", 87, 350, 34, 42, listOf("Olympic Gold", "EFL Cup"), listOf("Lyon", "Newcastle United", "Arsenal FC"), jersey = 39),
            rp("Martin Odegaard", Position.CAM, 89, 28, "Norway", 178, "LEFT", 90, 405, 84, 88, listOf("PFA Team of Year"), listOf("Real Madrid", "Arsenal FC"), jersey = 8),
            rp("Eberechi Eze", Position.CAM, 84, 28, "England", 178, "RIGHT", 85, 295, 58, 42, listOf("FA Cup"), listOf("Crystal Palace", "Arsenal FC"), jersey = 10),
            rp("Mikel Merino", Position.CM, 84, 30, "Spain", 189, "LEFT", 84, 390, 42, 38, listOf("Euro 2024"), listOf("Real Sociedad", "Arsenal FC"), jersey = 23),
            rp("Bukayo Saka", Position.RW, 89, 25, "England", 178, "LEFT", 92, 315, 86, 84, listOf("PFA Young Player", "England POTY"), listOf("Arsenal FC"), jersey = 7),
            rp("Noni Madueke", Position.RW, 82, 24, "England", 182, "LEFT", 87, 175, 36, 18, listOf("Conference League"), listOf("PSV", "Chelsea", "Arsenal FC"), jersey = 20),
            rp("Viktor Gyokeres", Position.ST, 88, 28, "Sweden", 189, "RIGHT", 89, 310, 198, 54, listOf("2x Primeira Liga Golden Boot"), listOf("Sporting CP", "Arsenal FC"), jersey = 14),
            rp("Kai Havertz", Position.ST, 84, 27, "Germany", 193, "LEFT", 86, 415, 114, 56, listOf("Champions League Final Scorer"), listOf("Chelsea", "Arsenal FC"), jersey = 29),
            rp("Leandro Trossard", Position.LW, 83, 32, "Belgium", 172, "RIGHT", 83, 415, 114, 62, emptyList(), listOf("Brighton", "Arsenal FC"), jersey = 19)
        ),
        "en_che" to listOf(
            rp("Emiliano Martinez", Position.GK, 87, 34, "Argentina", 195, "RIGHT", 87, 345, 0, 0, listOf("2x Yashin Trophy", "FIFA World Cup", "2x Copa America"), listOf("Arsenal", "Aston Villa", "Chelsea FC"), jersey = 23),
            rp("Robert Sanchez", Position.GK, 81, 29, "Spain", 197, "RIGHT", 82, 220, 0, 0, emptyList(), listOf("Brighton", "Chelsea FC"), jersey = 1),
            rp("Reece James", Position.RB, 85, 27, "England", 179, "RIGHT", 87, 235, 16, 31, listOf("Champions League", "Conference League"), listOf("Chelsea FC"), jersey = 24),
            rp("Wesley Fofana", Position.CB, 82, 26, "France", 190, "RIGHT", 86, 175, 6, 4, listOf("FA Cup"), listOf("Leicester City", "Chelsea FC"), jersey = 29),
            rp("Levi Colwill", Position.CB, 84, 23, "England", 187, "LEFT", 88, 180, 6, 6, listOf("Conference League"), listOf("Brighton", "Chelsea FC"), jersey = 6),
            rp("Valentin Barco", Position.LB, 79, 22, "Argentina", 172, "LEFT", 87, 95, 6, 14, emptyList(), listOf("Boca Juniors", "Brighton", "Chelsea FC"), wonder = true, jersey = 19),
            rp("Jorrel Hato", Position.LB, 82, 20, "Netherlands", 182, "LEFT", 90, 130, 6, 11, emptyList(), listOf("AFC Ajax", "Chelsea FC"), wonder = true, jersey = 3),
            rp("Malo Gusto", Position.RB, 81, 23, "France", 179, "RIGHT", 86, 145, 4, 19, listOf("Conference League"), listOf("Lyon", "Chelsea FC"), jersey = 27),
            rp("Moises Caicedo", Position.CDM, 86, 25, "Ecuador", 178, "RIGHT", 89, 225, 12, 16, listOf("Conference League"), listOf("Brighton", "Chelsea FC"), jersey = 25),
            rp("Enzo Fernandez", Position.CM, 86, 25, "Argentina", 178, "RIGHT", 89, 255, 32, 42, listOf("FIFA World Cup", "Copa America", "Conference League"), listOf("Benfica", "Chelsea FC"), jersey = 8),
            rp("Cole Palmer", Position.CAM, 89, 24, "England", 185, "LEFT", 92, 195, 68, 42, listOf("PFA Young Player", "Conference League MVP"), listOf("Manchester City", "Chelsea FC"), wonder = true, jersey = 10),
            rp("Morgan Rogers", Position.CAM, 84, 24, "England", 188, "RIGHT", 89, 175, 38, 32, emptyList(), listOf("Aston Villa", "Chelsea FC"), wonder = true, jersey = 20),
            rp("Pedro Neto", Position.RW, 83, 26, "Portugal", 173, "LEFT", 86, 230, 32, 42, emptyList(), listOf("Wolves", "Chelsea FC"), jersey = 7),
            rp("Jamie Gittens", Position.LW, 83, 22, "England", 178, "RIGHT", 89, 135, 29, 19, emptyList(), listOf("Borussia Dortmund", "Chelsea FC"), wonder = true, jersey = 11),
            rp("Estevao", Position.RW, 82, 19, "Brazil", 176, "LEFT", 92, 95, 26, 18, listOf("Brasileirao Best Newcomer"), listOf("SE Palmeiras", "Chelsea FC"), wonder = true, jersey = 41),
            rp("Joao Pedro", Position.ST, 84, 25, "Brazil", 182, "RIGHT", 87, 235, 78, 26, emptyList(), listOf("Brighton", "Chelsea FC"), jersey = 9),
            rp("Emmanuel Emegha", Position.ST, 80, 23, "Netherlands", 195, "RIGHT", 86, 125, 42, 10, emptyList(), listOf("Strasbourg", "Chelsea FC"), wonder = true, jersey = 15),
            rp("Christopher Nkunku", Position.CAM, 82, 29, "France", 177, "RIGHT", 83, 320, 108, 68, listOf("Bundesliga Golden Boot"), listOf("RB Leipzig", "Chelsea FC"), jersey = 18)
        ),
        "en_mun" to listOf(
            rp("Senne Lammens", Position.GK, 81, 24, "Belgium", 193, "RIGHT", 86, 125, 0, 0, emptyList(), listOf("Royal Antwerp", "Manchester United"), jersey = 1),
            rp("Diogo Dalot", Position.RB, 82, 27, "Portugal", 183, "RIGHT", 83, 300, 12, 24, listOf("FA Cup"), listOf("FC Porto", "Manchester United"), jersey = 2),
            rp("Matthijs de Ligt", Position.CB, 84, 27, "Netherlands", 189, "RIGHT", 87, 365, 25, 8, listOf("Golden Boy", "Serie A", "Bundesliga"), listOf("Ajax", "Juventus", "Bayern", "Manchester United"), jersey = 4),
            rp("Leny Yoro", Position.CB, 82, 21, "France", 190, "RIGHT", 90, 115, 5, 2, emptyList(), listOf("Lille", "Manchester United"), wonder = true, jersey = 15),
            rp("Lisandro Martinez", Position.CB, 84, 28, "Argentina", 175, "LEFT", 85, 285, 13, 12, listOf("FIFA World Cup", "2x Copa America"), listOf("Ajax", "Manchester United"), jersey = 6),
            rp("Noussair Mazraoui", Position.RB, 82, 29, "Morocco", 183, "RIGHT", 83, 295, 11, 28, listOf("3x Eredivisie", "Bundesliga"), listOf("Ajax", "Bayern", "Manchester United"), jersey = 3),
            rp("Patrick Dorgu", Position.LB, 80, 22, "Denmark", 185, "LEFT", 87, 115, 8, 12, emptyList(), listOf("Lecce", "Manchester United"), wonder = true, jersey = 13),
            rp("Kobbie Mainoo", Position.CM, 83, 21, "England", 180, "RIGHT", 90, 125, 11, 9, listOf("FA Cup Final Scorer"), listOf("Manchester United"), wonder = true, jersey = 37),
            rp("Manuel Ugarte", Position.CDM, 81, 25, "Uruguay", 182, "RIGHT", 85, 245, 5, 8, listOf("Ligue 1"), listOf("PSG", "Manchester United"), jersey = 25),
            rp("Casemiro", Position.CDM, 81, 34, "Brazil", 185, "RIGHT", 81, 595, 58, 46, listOf("5x Champions League"), listOf("Real Madrid", "Manchester United"), jersey = 18),
            rp("Bruno Fernandes", Position.CAM, 87, 32, "Portugal", 179, "RIGHT", 87, 520, 174, 152, listOf("4x Busby POTY", "FA Cup"), listOf("Sporting CP", "Manchester United"), jersey = 8),
            rp("Amad Diallo", Position.RW, 83, 24, "Ivory Coast", 173, "LEFT", 87, 175, 38, 28, listOf("FA Cup"), listOf("Atalanta", "Manchester United"), jersey = 16),
            rp("Bryan Mbeumo", Position.RW, 84, 27, "Cameroon", 171, "LEFT", 86, 295, 84, 52, emptyList(), listOf("Brentford", "Manchester United"), jersey = 19),
            rp("Matheus Cunha", Position.CAM, 84, 27, "Brazil", 184, "RIGHT", 86, 285, 76, 42, listOf("Olympic Gold"), listOf("Atletico Madrid", "Wolves", "Manchester United"), jersey = 10),
            rp("Harry Maguire", Position.CB, 80, 33, "England", 194, "RIGHT", 80, 465, 26, 10, listOf("FA Cup", "EFL Cup"), listOf("Leicester City", "Manchester United"), jersey = 5),
            rp("Luke Shaw", Position.LB, 80, 31, "England", 185, "LEFT", 80, 345, 6, 36, listOf("Europa League", "FA Cup"), listOf("Southampton", "Manchester United"), jersey = 23),
            rp("Mason Mount", Position.CAM, 80, 27, "England", 181, "RIGHT", 82, 310, 48, 46, listOf("Champions League"), listOf("Chelsea", "Manchester United"), jersey = 7),
            rp("Andrey Santos", Position.CM, 80, 22, "Brazil", 180, "RIGHT", 88, 120, 18, 12, emptyList(), listOf("Strasbourg", "Chelsea", "Manchester United"), wonder = true, jersey = 14),
            rp("Ayden Heaven", Position.CB, 75, 20, "England", 189, "LEFT", 85, 35, 2, 1, emptyList(), listOf("Arsenal", "Manchester United"), wonder = true, jersey = 26),
            rp("Benjamin Sesko", Position.ST, 84, 23, "Slovenia", 195, "RIGHT", 90, 230, 94, 18, emptyList(), listOf("RB Salzburg", "RB Leipzig", "Manchester United"), wonder = true, jersey = 30),
            rp("Joshua Zirkzee", Position.ST, 80, 25, "Netherlands", 193, "RIGHT", 84, 195, 48, 22, emptyList(), listOf("Bologna", "Manchester United"), jersey = 9)
        ),
        "en_tot" to listOf(
            rp("Pedro Porro", Position.RB, 84, 27, "Spain", 173, "RIGHT", 85, 285, 28, 44, listOf("Primeira Liga"), listOf("Sporting CP", "Tottenham Hotspur"), jersey = 23),
            rp("Micky van de Ven", Position.CB, 84, 25, "Netherlands", 193, "LEFT", 88, 195, 8, 4, emptyList(), listOf("Wolfsburg", "Tottenham Hotspur"), jersey = 37),
            rp("Andrew Robertson", Position.LB, 83, 32, "Scotland", 178, "LEFT", 83, 435, 14, 76, listOf("Champions League", "2x Premier League"), listOf("Liverpool", "Tottenham Hotspur"), jersey = 26),
            rp("James Maddison", Position.CAM, 85, 30, "England", 175, "RIGHT", 85, 395, 104, 88, listOf("FA Cup"), listOf("Leicester City", "Tottenham Hotspur"), jersey = 10),
            rp("Dejan Kulusevski", Position.RW, 85, 26, "Sweden", 186, "LEFT", 87, 295, 54, 58, listOf("Coppa Italia"), listOf("Juventus", "Tottenham Hotspur"), jersey = 21),
            rp("Mohammed Kudus", Position.RW, 85, 26, "Ghana", 177, "LEFT", 88, 255, 68, 34, listOf("2x Eredivisie"), listOf("Ajax", "West Ham", "Tottenham Hotspur"), jersey = 14),
            rp("Omar Marmoush", Position.ST, 86, 27, "Egypt", 183, "RIGHT", 88, 255, 98, 42, listOf("Bundesliga POTM"), listOf("Wadi Degla", "Wolfsburg", "Eintracht Frankfurt", "Tottenham Hotspur"), jersey = 7),
            rp("Dominic Solanke", Position.ST, 82, 29, "England", 187, "RIGHT", 83, 330, 108, 30, emptyList(), listOf("Bournemouth", "Tottenham Hotspur"), jersey = 19),
            rp("Lucas Bergvall", Position.CM, 79, 20, "Sweden", 187, "RIGHT", 88, 110, 10, 12, emptyList(), listOf("Djurgarden", "Tottenham Hotspur"), wonder = true, jersey = 15)
        ),
        "en_new" to listOf(
            rp("Nick Pope", Position.GK, 82, 34, "England", 198, "RIGHT", 82, 385, 0, 0, listOf("EFL Cup"), listOf("Burnley", "Newcastle United"), jersey = 1),
            rp("Tino Livramento", Position.RB, 82, 24, "England", 181, "RIGHT", 87, 145, 4, 14, listOf("EFL Cup"), listOf("Southampton", "Newcastle United"), jersey = 21),
            rp("Lewis Hall", Position.LB, 81, 22, "England", 179, "LEFT", 87, 110, 5, 16, listOf("EFL Cup"), listOf("Chelsea", "Newcastle United"), wonder = true, jersey = 20),
            rp("Sven Botman", Position.CB, 82, 26, "Netherlands", 195, "LEFT", 86, 225, 8, 5, listOf("Ligue 1", "EFL Cup"), listOf("Lille", "Newcastle United"), jersey = 4),
            rp("Sandro Tonali", Position.CDM, 85, 26, "Italy", 181, "RIGHT", 88, 280, 22, 28, listOf("Serie A", "EFL Cup"), listOf("AC Milan", "Newcastle United"), jersey = 8),
            rp("Joelinton", Position.CM, 83, 30, "Brazil", 186, "RIGHT", 83, 325, 38, 26, listOf("EFL Cup"), listOf("Hoffenheim", "Newcastle United"), jersey = 7),
            rp("Harvey Barnes", Position.LW, 83, 29, "England", 174, "RIGHT", 84, 295, 76, 48, listOf("FA Cup", "EFL Cup"), listOf("Leicester City", "Newcastle United"), jersey = 11),
            rp("Yoane Wissa", Position.ST, 82, 30, "DR Congo", 176, "RIGHT", 82, 295, 96, 24, emptyList(), listOf("Brentford", "Newcastle United"), jersey = 9)
        ),
        "en_avl" to listOf(
            rp("Zion Suzuki", Position.GK, 81, 24, "Japan", 190, "RIGHT", 87, 130, 0, 0, emptyList(), listOf("Urawa Reds", "Parma", "Aston Villa"), wonder = true, jersey = 1),
            rp("Pau Torres", Position.CB, 83, 29, "Spain", 191, "LEFT", 84, 325, 14, 10, listOf("Europa League"), listOf("Villarreal", "Aston Villa"), jersey = 14),
            rp("Ian Maatsen", Position.LB, 81, 24, "Netherlands", 167, "LEFT", 86, 175, 12, 22, emptyList(), listOf("Chelsea", "Borussia Dortmund", "Aston Villa"), jersey = 22),
            rp("Youri Tielemans", Position.CM, 84, 29, "Belgium", 176, "RIGHT", 84, 485, 70, 78, listOf("FA Cup Final Winner"), listOf("Leicester City", "Aston Villa"), jersey = 8),
            rp("John McGinn", Position.CM, 81, 32, "Scotland", 178, "LEFT", 81, 430, 52, 54, emptyList(), listOf("Hibernian", "Aston Villa"), jersey = 7),
            rp("Amadou Onana", Position.CDM, 82, 25, "Belgium", 195, "RIGHT", 86, 220, 14, 9, emptyList(), listOf("Everton", "Aston Villa"), jersey = 24),
            rp("Nicolas Jackson", Position.ST, 83, 25, "Senegal", 187, "RIGHT", 86, 190, 62, 22, listOf("Conference League"), listOf("Villarreal", "Chelsea", "Aston Villa"), jersey = 11)
        ),
        "en_bha" to listOf(
            rp("Bart Verbruggen", Position.GK, 81, 24, "Netherlands", 194, "RIGHT", 86, 155, 0, 0, emptyList(), listOf("Anderlecht", "Brighton"), jersey = 1),
            rp("Lewis Dunk", Position.CB, 79, 35, "England", 192, "RIGHT", 79, 515, 34, 15, emptyList(), listOf("Brighton"), jersey = 5),
            rp("Carlos Baleba", Position.CDM, 83, 22, "Cameroon", 179, "LEFT", 89, 135, 9, 8, emptyList(), listOf("Lille", "Brighton"), wonder = true, jersey = 20),
            rp("Kaoru Mitoma", Position.LW, 83, 29, "Japan", 178, "RIGHT", 84, 265, 62, 46, listOf("J1 League"), listOf("Kawasaki Frontale", "Brighton"), jersey = 22),
            rp("Danny Welbeck", Position.ST, 78, 36, "England", 185, "RIGHT", 78, 470, 114, 46, listOf("Premier League", "FA Cup"), listOf("Man United", "Arsenal", "Brighton"), jersey = 18)
        ),
        "en_whu" to listOf(
            rp("Alphonse Areola", Position.GK, 80, 33, "France", 195, "RIGHT", 80, 340, 0, 0, listOf("FIFA World Cup"), listOf("PSG", "West Ham United"), jersey = 23),
            rp("Max Kilman", Position.CB, 79, 29, "England", 194, "LEFT", 80, 265, 7, 5, emptyList(), listOf("Wolves", "West Ham United"), jersey = 26),
            rp("Jarrod Bowen", Position.RW, 84, 29, "England", 175, "LEFT", 84, 400, 138, 58, listOf("Conference League Winner"), listOf("Hull City", "West Ham United"), jersey = 20),
            rp("Niclas Fullkrug", Position.ST, 79, 33, "Germany", 189, "RIGHT", 79, 390, 144, 36, listOf("Bundesliga Top Scorer"), listOf("Borussia Dortmund", "West Ham United"), jersey = 11)
        ),

        // ==================== SPAIN (LA LIGA 2026/27) ====================
        "es_rma" to listOf(
            rp("Thibaut Courtois", Position.GK, 89, 34, "Belgium", 200, "LEFT", 89, 575, 0, 0, listOf("2x Champions League", "Yashin Trophy", "La Liga"), listOf("Chelsea", "Real Madrid"), jersey = 1),
            rp("Andriy Lunin", Position.GK, 82, 27, "Ukraine", 191, "RIGHT", 85, 145, 0, 0, listOf("Champions League", "La Liga"), listOf("Real Madrid"), jersey = 13),
            rp("Trent Alexander-Arnold", Position.RB, 87, 28, "England", 175, "RIGHT", 88, 385, 22, 98, listOf("Champions League", "2x Premier League"), listOf("Liverpool", "Real Madrid"), jersey = 12),
            rp("Denzel Dumfries", Position.RB, 84, 30, "Netherlands", 188, "RIGHT", 84, 365, 36, 48, listOf("Serie A", "2x Coppa Italia"), listOf("PSV", "Inter Milan", "Real Madrid"), jersey = 24),
            rp("Eder Militao", Position.CB, 86, 28, "Brazil", 186, "RIGHT", 88, 285, 16, 8, listOf("2x Champions League", "Copa America"), listOf("FC Porto", "Real Madrid"), jersey = 3),
            rp("Dean Huijsen", Position.CB, 83, 21, "Spain", 197, "RIGHT", 91, 95, 7, 3, emptyList(), listOf("Juventus", "Bournemouth", "Real Madrid"), wonder = true, jersey = 4),
            rp("Ibrahima Konate", Position.CB, 85, 27, "France", 194, "RIGHT", 87, 245, 10, 4, listOf("Premier League", "FA Cup"), listOf("RB Leipzig", "Liverpool", "Real Madrid"), jersey = 16),
            rp("Antonio Rudiger", Position.CB, 86, 33, "Germany", 190, "RIGHT", 86, 485, 24, 10, listOf("2x Champions League", "La Liga"), listOf("Chelsea", "Real Madrid"), jersey = 22),
            rp("Marc Cucurella", Position.LB, 84, 28, "Spain", 173, "LEFT", 85, 335, 14, 28, listOf("Euro 2024", "Conference League"), listOf("Brighton", "Chelsea", "Real Madrid"), jersey = 17),
            rp("Alvaro Carreras", Position.LB, 82, 23, "Spain", 186, "LEFT", 88, 125, 8, 14, listOf("Primeira Liga"), listOf("Benfica", "Real Madrid"), wonder = true, jersey = 18),
            rp("Raul Asencio", Position.CB, 80, 23, "Spain", 184, "RIGHT", 86, 85, 3, 2, emptyList(), listOf("Real Madrid"), wonder = true, jersey = 2),
            rp("Ferland Mendy", Position.LB, 81, 31, "France", 180, "LEFT", 81, 315, 7, 15, listOf("2x Champions League"), listOf("Lyon", "Real Madrid"), jersey = 23),
            rp("Federico Valverde", Position.CM, 89, 28, "Uruguay", 182, "RIGHT", 90, 370, 42, 42, listOf("2x Champions League", "3x La Liga"), listOf("Real Madrid"), jersey = 8),
            rp("Aurelien Tchouameni", Position.CDM, 85, 26, "France", 188, "RIGHT", 88, 285, 12, 13, listOf("Champions League"), listOf("Monaco", "Real Madrid"), jersey = 14),
            rp("Eduardo Camavinga", Position.CM, 85, 24, "France", 182, "LEFT", 89, 280, 9, 19, listOf("2x Champions League"), listOf("Rennes", "Real Madrid"), jersey = 6),
            rp("Bernardo Silva", Position.CM, 86, 32, "Portugal", 173, "LEFT", 86, 525, 94, 108, listOf("6x Premier League", "Champions League"), listOf("Monaco", "Manchester City", "Real Madrid"), jersey = 20),
            rp("Jude Bellingham", Position.CAM, 91, 23, "England", 186, "RIGHT", 94, 305, 86, 58, listOf("Golden Boy", "Kopa Trophy", "Champions League"), listOf("Borussia Dortmund", "Real Madrid"), wonder = true, jersey = 5),
            rp("Arda Guler", Position.CAM, 83, 21, "Turkey", 175, "LEFT", 90, 145, 26, 28, listOf("Champions League"), listOf("Fenerbahce", "Real Madrid"), wonder = true, jersey = 15),
            rp("Rodrygo", Position.RW, 86, 25, "Brazil", 174, "RIGHT", 89, 335, 86, 56, listOf("2x Champions League"), listOf("Santos", "Real Madrid"), jersey = 11),
            rp("Brahim Diaz", Position.RW, 83, 27, "Morocco", 170, "RIGHT", 85, 295, 58, 42, listOf("Serie A", "La Liga", "Champions League"), listOf("AC Milan", "Real Madrid"), jersey = 21),
            rp("Vinicius Junior", Position.LW, 91, 26, "Brazil", 176, "RIGHT", 93, 390, 138, 98, listOf("FIFA The Best 2024", "2x Champions League"), listOf("Flamengo", "Real Madrid"), jersey = 7),
            rp("Kylian Mbappe", Position.ST, 93, 28, "France", 178, "RIGHT", 94, 475, 378, 152, listOf("FIFA World Cup", "European Golden Shoe"), listOf("AS Monaco", "PSG", "Real Madrid"), jersey = 10),
            rp("Endrick", Position.ST, 82, 20, "Brazil", 173, "LEFT", 91, 145, 42, 11, listOf("2x Brasileirao"), listOf("Palmeiras", "Real Madrid"), wonder = true, jersey = 9)
        ),
        "es_fcb" to listOf(
            rp("Joan Garcia", Position.GK, 84, 25, "Spain", 191, "RIGHT", 89, 135, 0, 0, listOf("Olympic Gold"), listOf("Espanyol", "FC Barcelona"), wonder = true, jersey = 1),
            rp("Wojciech Szczesny", Position.GK, 83, 36, "Poland", 196, "RIGHT", 83, 565, 0, 0, listOf("3x Serie A", "La Liga"), listOf("Arsenal", "Juventus", "FC Barcelona"), jersey = 13),
            rp("Dominik Livakovic", Position.GK, 81, 31, "Croatia", 188, "RIGHT", 81, 395, 0, 0, listOf("6x Croatian First League"), listOf("Dinamo Zagreb", "Fenerbahce", "FC Barcelona"), jersey = 25),
            rp("Jules Kounde", Position.RB, 86, 28, "France", 180, "RIGHT", 87, 365, 16, 24, listOf("2x La Liga", "Europa League"), listOf("Sevilla", "FC Barcelona"), jersey = 23),
            rp("Joao Cancelo", Position.RB, 84, 32, "Portugal", 182, "RIGHT", 84, 485, 26, 68, listOf("Champions League", "3x Premier League", "Serie A"), listOf("Man City", "Al Hilal", "FC Barcelona"), jersey = 2),
            rp("Pau Cubarsi", Position.CB, 85, 19, "Spain", 184, "RIGHT", 92, 112, 2, 4, listOf("Olympic Gold", "La Liga"), listOf("FC Barcelona"), wonder = true, jersey = 5),
            rp("Alejandro Balde", Position.LB, 84, 23, "Spain", 175, "LEFT", 88, 165, 4, 19, listOf("2x La Liga"), listOf("FC Barcelona"), wonder = true, jersey = 3),
            rp("Andreas Christensen", Position.CB, 82, 30, "Denmark", 187, "RIGHT", 83, 365, 10, 6, listOf("Champions League", "2x La Liga"), listOf("Chelsea", "FC Barcelona"), jersey = 15),
            rp("Eric Garcia", Position.CB, 80, 25, "Spain", 182, "RIGHT", 84, 225, 8, 5, listOf("Olympic Gold", "La Liga"), listOf("Girona", "FC Barcelona"), jersey = 24),
            rp("Rodri", Position.CDM, 90, 30, "Spain", 191, "RIGHT", 90, 460, 42, 42, listOf("Ballon d'Or 2024", "Euro 2024 MVP", "Champions League"), listOf("Atletico Madrid", "Man City", "FC Barcelona"), jersey = 16),
            rp("Pedri", Position.CM, 89, 24, "Spain", 174, "RIGHT", 92, 270, 34, 38, listOf("Golden Boy", "Kopa Trophy", "Euro 2024", "2x La Liga"), listOf("Las Palmas", "FC Barcelona"), wonder = true, jersey = 8),
            rp("Gavi", Position.CM, 85, 22, "Spain", 173, "RIGHT", 90, 200, 14, 22, listOf("Golden Boy", "2x La Liga"), listOf("FC Barcelona"), wonder = true, jersey = 6),
            rp("Frenkie de Jong", Position.CM, 86, 29, "Netherlands", 181, "RIGHT", 87, 375, 25, 38, listOf("Eredivisie", "2x La Liga"), listOf("Ajax", "FC Barcelona"), jersey = 21),
            rp("Dani Olmo", Position.CAM, 86, 28, "Spain", 179, "RIGHT", 86, 330, 76, 58, listOf("Euro 2024 Top Scorer", "La Liga"), listOf("RB Leipzig", "FC Barcelona"), jersey = 20),
            rp("Fermin Lopez", Position.CAM, 82, 23, "Spain", 174, "RIGHT", 87, 130, 28, 12, listOf("Euro 2024", "Olympic Gold"), listOf("FC Barcelona"), jersey = 7),
            rp("Marc Bernal", Position.CDM, 79, 19, "Spain", 191, "LEFT", 89, 55, 4, 4, listOf("La Liga"), listOf("FC Barcelona"), wonder = true, jersey = 22),
            rp("Lamine Yamal", Position.RW, 90, 19, "Spain", 180, "LEFT", 96, 145, 38, 48, listOf("Golden Boy 2024", "Kopa Trophy 2024", "Euro 2024"), listOf("FC Barcelona"), wonder = true, jersey = 10),
            rp("Raphinha", Position.LW, 88, 30, "Brazil", 176, "LEFT", 88, 400, 126, 94, listOf("2x La Liga"), listOf("Leeds United", "FC Barcelona"), jersey = 11),
            rp("Karim Adeyemi", Position.LW, 82, 24, "Germany", 180, "LEFT", 86, 235, 62, 34, listOf("UEFA U21 Euro"), listOf("RB Salzburg", "Borussia Dortmund", "FC Barcelona"), jersey = 14),
            rp("Anthony Gordon", Position.LW, 84, 25, "England", 183, "RIGHT", 87, 235, 44, 34, listOf("UEFA U21 Euro MVP", "EFL Cup"), listOf("Newcastle United", "FC Barcelona"), jersey = 17),
            rp("Gabriel Jesus", Position.ST, 83, 29, "Brazil", 175, "RIGHT", 83, 410, 148, 68, listOf("4x Premier League", "Copa America"), listOf("Man City", "Arsenal", "FC Barcelona"), jersey = 9)
        ),
        "es_atm" to listOf(
            rp("Jan Oblak", Position.GK, 87, 33, "Slovenia", 188, "RIGHT", 87, 545, 0, 0, listOf("5x Zamora Trophy", "La Liga"), listOf("Benfica", "Atletico Madrid"), jersey = 13),
            rp("Cristian Romero", Position.CB, 86, 28, "Argentina", 185, "RIGHT", 87, 285, 18, 6, listOf("FIFA World Cup", "2x Copa America"), listOf("Tottenham", "Atletico Madrid"), jersey = 17),
            rp("Jose Maria Gimenez", Position.CB, 82, 31, "Uruguay", 185, "RIGHT", 82, 385, 15, 11, listOf("La Liga", "Europa League"), listOf("Atletico Madrid"), jersey = 2),
            rp("Alex Grimaldo", Position.LB, 86, 31, "Spain", 171, "LEFT", 86, 445, 44, 98, listOf("Euro 2024", "Bundesliga Invincibles"), listOf("Benfica", "Bayer Leverkusen", "Atletico Madrid"), jersey = 20),
            rp("Marcos Llorente", Position.RB, 83, 31, "Spain", 184, "RIGHT", 83, 385, 44, 44, listOf("Champions League", "La Liga"), listOf("Real Madrid", "Atletico Madrid"), jersey = 14),
            rp("Pablo Barrios", Position.CM, 83, 23, "Spain", 181, "RIGHT", 88, 140, 9, 12, listOf("Olympic Gold"), listOf("Atletico Madrid"), wonder = true, jersey = 8),
            rp("Alex Baena", Position.CAM, 85, 25, "Spain", 174, "RIGHT", 88, 225, 38, 52, listOf("Euro 2024", "Olympic Gold"), listOf("Villarreal CF", "Atletico Madrid"), jersey = 16),
            rp("Lee Kang-in", Position.CAM, 82, 25, "South Korea", 174, "LEFT", 86, 245, 32, 36, listOf("2x Ligue 1", "Champions League"), listOf("PSG", "Atletico Madrid"), jersey = 18),
            rp("Giuliano Simeone", Position.RW, 80, 24, "Argentina", 173, "RIGHT", 85, 125, 24, 18, emptyList(), listOf("Alaves", "Atletico Madrid"), jersey = 22),
            rp("Ademola Lookman", Position.LW, 85, 29, "Nigeria", 174, "RIGHT", 86, 325, 108, 48, listOf("African Footballer of Year", "Europa League"), listOf("Atalanta", "Atletico Madrid"), jersey = 11),
            rp("Julian Alvarez", Position.ST, 88, 26, "Argentina", 170, "RIGHT", 90, 325, 142, 58, listOf("FIFA World Cup", "2x Copa America", "Champions League"), listOf("River Plate", "Man City", "Atletico Madrid"), jersey = 19),
            rp("Jonathan David", Position.ST, 84, 26, "Canada", 178, "RIGHT", 86, 335, 162, 38, listOf("Ligue 1"), listOf("LOSC Lille", "Atletico Madrid"), jersey = 9),
            rp("Alexander Sorloth", Position.ST, 82, 31, "Norway", 195, "LEFT", 82, 385, 148, 34, listOf("Super Lig Golden Boot"), listOf("Villarreal", "Atletico Madrid"), jersey = 21)
        ),
        "es_ath" to listOf(
            rp("Unai Simon", Position.GK, 85, 29, "Spain", 190, "RIGHT", 85, 275, 0, 0, listOf("Euro 2024", "Zamora Trophy"), listOf("Athletic Club"), jersey = 1),
            rp("Dani Vivian", Position.CB, 83, 27, "Spain", 184, "RIGHT", 85, 210, 8, 4, listOf("Euro 2024", "Copa del Rey"), listOf("Athletic Club"), jersey = 3),
            rp("Oihan Sancet", Position.CAM, 83, 26, "Spain", 188, "RIGHT", 86, 230, 48, 24, listOf("Copa del Rey"), listOf("Athletic Club"), jersey = 8),
            rp("Inaki Williams", Position.RW, 82, 32, "Ghana", 186, "RIGHT", 82, 505, 122, 70, listOf("Copa del Rey"), listOf("Athletic Club"), jersey = 9),
            rp("Nico Williams", Position.LW, 87, 24, "Spain", 181, "RIGHT", 91, 215, 42, 48, listOf("Euro 2024 Final MVP", "Copa del Rey"), listOf("Athletic Club"), wonder = true, jersey = 10)
        ),
        "es_rso" to listOf(
            rp("Alex Remiro", Position.GK, 83, 31, "Spain", 191, "RIGHT", 83, 310, 0, 0, listOf("Euro 2024", "Copa del Rey"), listOf("Real Sociedad"), jersey = 1),
            rp("Takefusa Kubo", Position.RW, 83, 25, "Japan", 173, "LEFT", 86, 265, 44, 38, emptyList(), listOf("Real Sociedad"), jersey = 14),
            rp("Mikel Oyarzabal", Position.ST, 82, 29, "Spain", 181, "LEFT", 82, 425, 118, 62, listOf("Euro 2024 Final Winner", "Copa del Rey"), listOf("Real Sociedad"), jersey = 10)
        ),
        "es_vil" to listOf(
            rp("Gerard Moreno", Position.ST, 81, 34, "Spain", 180, "LEFT", 81, 465, 168, 52, listOf("Europa League"), listOf("Villarreal CF"), jersey = 7),
            rp("Ayoze Perez", Position.ST, 81, 33, "Spain", 178, "RIGHT", 81, 425, 118, 40, listOf("Euro 2024"), listOf("Real Betis", "Villarreal CF"), jersey = 22)
        ),
        "es_bet" to listOf(
            rp("Isco", Position.CAM, 83, 34, "Spain", 176, "RIGHT", 83, 570, 92, 96, listOf("5x Champions League", "Golden Boy"), listOf("Real Madrid", "Real Betis"), jersey = 22),
            rp("Giovani Lo Celso", Position.CAM, 82, 30, "Argentina", 177, "LEFT", 82, 355, 52, 54, listOf("2x Copa America"), listOf("Tottenham", "Real Betis"), jersey = 20),
            rp("Johnny Cardoso", Position.CDM, 81, 25, "USA", 186, "RIGHT", 85, 225, 15, 11, emptyList(), listOf("Real Betis"), jersey = 4)
        ),
        "es_sev" to listOf(
            rp("Dodi Lukebakio", Position.RW, 81, 29, "Belgium", 187, "LEFT", 81, 325, 84, 42, emptyList(), listOf("Hertha BSC", "Sevilla FC"), jersey = 11),
            rp("Isaac Romero", Position.ST, 78, 26, "Spain", 183, "LEFT", 82, 115, 28, 11, emptyList(), listOf("Sevilla FC"), jersey = 7)
        ),

        // ==================== ITALY (SERIE A 2026/27) ====================
        "it_int" to listOf(
            rp("Guglielmo Vicario", Position.GK, 84, 30, "Italy", 194, "RIGHT", 84, 295, 0, 0, emptyList(), listOf("Tottenham", "Inter Milan"), jersey = 1),
            rp("Josep Martinez", Position.GK, 82, 28, "Spain", 191, "RIGHT", 85, 175, 0, 0, emptyList(), listOf("Genoa", "Inter Milan"), jersey = 13),
            rp("Ivan Provedel", Position.GK, 81, 32, "Italy", 194, "RIGHT", 81, 295, 1, 0, listOf("Serie A Best GK"), listOf("SS Lazio", "Inter Milan"), jersey = 94),
            rp("Alessandro Bastoni", Position.CB, 88, 27, "Italy", 190, "LEFT", 90, 320, 11, 26, listOf("2x Serie A", "Euro 2020"), listOf("Inter Milan"), jersey = 95),
            rp("Benjamin Pavard", Position.CB, 84, 30, "France", 186, "RIGHT", 84, 375, 14, 18, listOf("FIFA World Cup", "Champions League", "Serie A"), listOf("Bayern Munich", "Inter Milan"), jersey = 28),
            rp("Yann Bisseck", Position.CB, 82, 26, "Germany", 196, "RIGHT", 86, 155, 8, 6, listOf("Serie A"), listOf("Inter Milan"), jersey = 31),
            rp("Manuel Akanji", Position.CB, 84, 31, "Switzerland", 188, "RIGHT", 84, 410, 12, 8, listOf("2x Premier League", "Champions League"), listOf("Man City", "Inter Milan"), jersey = 25),
            rp("Federico Dimarco", Position.LB, 86, 29, "Italy", 175, "LEFT", 86, 295, 29, 48, listOf("Serie A", "2x Coppa Italia"), listOf("Inter Milan"), jersey = 32),
            rp("Carlos Augusto", Position.LB, 81, 27, "Brazil", 184, "LEFT", 83, 245, 18, 24, listOf("Serie A"), listOf("Monza", "Inter Milan"), jersey = 30),
            rp("Nicolo Barella", Position.CM, 88, 29, "Italy", 175, "RIGHT", 88, 405, 40, 68, listOf("2x Serie A", "Euro 2020"), listOf("Inter Milan"), jersey = 23),
            rp("Hakan Calhanoglu", Position.CDM, 86, 32, "Turkey", 178, "RIGHT", 86, 535, 108, 114, listOf("Serie A", "2x Coppa Italia"), listOf("AC Milan", "Inter Milan"), jersey = 20),
            rp("Davide Frattesi", Position.CM, 83, 27, "Italy", 178, "RIGHT", 86, 255, 36, 22, listOf("Serie A"), listOf("Sassuolo", "Inter Milan"), jersey = 16),
            rp("Piotr Zielinski", Position.CM, 82, 32, "Poland", 180, "RIGHT", 82, 495, 62, 68, listOf("Serie A"), listOf("Napoli", "Inter Milan"), jersey = 7),
            rp("Henrikh Mkhitaryan", Position.CM, 80, 37, "Armenia", 177, "RIGHT", 80, 685, 148, 152, listOf("Serie A", "Europa League"), listOf("AS Roma", "Inter Milan"), contract = 1, jersey = 22),
            rp("Curtis Jones", Position.CM, 82, 25, "England", 185, "RIGHT", 86, 210, 24, 24, listOf("Premier League", "U21 Euro"), listOf("Liverpool", "Inter Milan"), jersey = 17),
            rp("Marcus Thuram", Position.ST, 85, 29, "France", 192, "RIGHT", 86, 360, 108, 56, listOf("Serie A"), listOf("Gladbach", "Inter Milan"), jersey = 9),
            rp("Lautaro Martinez", Position.ST, 89, 29, "Argentina", 174, "RIGHT", 90, 445, 208, 56, listOf("FIFA World Cup", "2x Copa America", "2x Serie A"), listOf("Racing Club", "Inter Milan"), jersey = 10),
            rp("Pio Esposito", Position.ST, 78, 21, "Italy", 191, "RIGHT", 87, 85, 32, 8, emptyList(), listOf("Spezia", "Inter Milan"), wonder = true, jersey = 94)
        ),
        "it_mil" to listOf(
            rp("Mike Maignan", Position.GK, 87, 31, "France", 191, "RIGHT", 88, 395, 0, 2, listOf("Ligue 1", "Serie A"), listOf("Lille", "AC Milan"), jersey = 16),
            rp("Fikayo Tomori", Position.CB, 82, 28, "England", 185, "RIGHT", 84, 305, 12, 5, listOf("Serie A"), listOf("Chelsea", "AC Milan"), jersey = 23),
            rp("Strahinja Pavlovic", Position.CB, 81, 25, "Serbia", 194, "LEFT", 85, 195, 11, 5, emptyList(), listOf("RB Salzburg", "AC Milan"), jersey = 31),
            rp("Pervis Estupinan", Position.LB, 81, 28, "Ecuador", 175, "LEFT", 82, 295, 12, 34, listOf("Europa League"), listOf("Brighton", "AC Milan"), jersey = 2),
            rp("Luka Modric", Position.CM, 83, 41, "Croatia", 172, "RIGHT", 83, 845, 92, 152, listOf("Ballon d'Or 2018", "6x Champions League"), listOf("Tottenham", "Real Madrid", "AC Milan"), contract = 1, jersey = 10),
            rp("Adrien Rabiot", Position.CM, 83, 31, "France", 188, "LEFT", 83, 510, 54, 44, listOf("5x Ligue 1", "Serie A"), listOf("PSG", "Juventus", "Marseille", "AC Milan"), jersey = 25),
            rp("Tijjani Reijnders", Position.CM, 86, 28, "Netherlands", 185, "RIGHT", 87, 295, 44, 34, emptyList(), listOf("AZ Alkmaar", "AC Milan"), jersey = 14),
            rp("Christian Pulisic", Position.RW, 85, 28, "USA", 177, "RIGHT", 86, 400, 96, 68, listOf("Champions League"), listOf("Borussia Dortmund", "Chelsea", "AC Milan"), jersey = 11),
            rp("Goncalo Ramos", Position.ST, 83, 25, "Portugal", 185, "RIGHT", 86, 245, 102, 24, listOf("Champions League", "Ligue 1"), listOf("Benfica", "PSG", "AC Milan"), jersey = 9)
        ),
        "it_juv" to listOf(
            rp("Kamil Grabara", Position.GK, 81, 27, "Poland", 195, "RIGHT", 84, 245, 0, 0, listOf("Danish Superliga"), listOf("Wolfsburg", "Juventus FC"), jersey = 1),
            rp("Michele Di Gregorio", Position.GK, 82, 29, "Italy", 187, "RIGHT", 84, 235, 0, 0, listOf("Serie A Best GK"), listOf("Monza", "Juventus FC"), jersey = 29),
            rp("Bremer", Position.CB, 86, 29, "Brazil", 188, "RIGHT", 87, 295, 25, 6, listOf("Serie A Best Defender"), listOf("Torino", "Juventus FC"), jersey = 3),
            rp("Pierre Kalulu", Position.CB, 82, 26, "France", 182, "RIGHT", 85, 215, 7, 6, listOf("Serie A"), listOf("AC Milan", "Juventus FC"), jersey = 15),
            rp("Andrea Cambiaso", Position.LB, 83, 26, "Italy", 182, "LEFT", 86, 210, 12, 22, listOf("Coppa Italia"), listOf("Genoa", "Juventus FC"), jersey = 27),
            rp("Teun Koopmeiners", Position.CAM, 83, 28, "Netherlands", 184, "LEFT", 84, 360, 84, 40, listOf("Europa League"), listOf("Atalanta", "Juventus FC"), jersey = 8),
            rp("Manuel Locatelli", Position.CDM, 82, 28, "Italy", 185, "RIGHT", 83, 355, 19, 28, listOf("Euro 2020", "Coppa Italia"), listOf("Sassuolo", "Juventus FC"), jersey = 5),
            rp("Kenan Yildiz", Position.CAM, 84, 21, "Turkey", 185, "RIGHT", 91, 125, 28, 22, listOf("Coppa Italia"), listOf("Juventus FC"), wonder = true, jersey = 10),
            rp("Edon Zhegrova", Position.RW, 82, 27, "Kosovo", 181, "LEFT", 84, 250, 54, 36, emptyList(), listOf("LOSC Lille", "Juventus FC"), jersey = 23),
            rp("Francisco Conceicao", Position.RW, 81, 24, "Portugal", 170, "LEFT", 86, 175, 26, 28, emptyList(), listOf("FC Porto", "Juventus FC"), jersey = 7),
            rp("Randal Kolo Muani", Position.ST, 82, 28, "France", 187, "RIGHT", 84, 285, 86, 36, listOf("Ligue 1"), listOf("Eintracht Frankfurt", "PSG", "Juventus FC"), jersey = 20),
            rp("Dusan Vlahovic", Position.ST, 84, 26, "Serbia", 190, "LEFT", 86, 310, 136, 22, listOf("Coppa Italia"), listOf("Fiorentina", "Juventus FC"), jersey = 9)
        ),
        "it_nap" to listOf(
            rp("Alex Meret", Position.GK, 82, 29, "Italy", 190, "LEFT", 83, 270, 0, 0, listOf("2x Serie A", "Euro 2020"), listOf("SSC Napoli"), jersey = 1),
            rp("Vanja Milinkovic-Savic", Position.GK, 81, 29, "Serbia", 202, "RIGHT", 82, 235, 0, 0, emptyList(), listOf("Torino", "SSC Napoli"), jersey = 32),
            rp("Giovanni Di Lorenzo", Position.RB, 82, 33, "Italy", 183, "RIGHT", 82, 430, 26, 42, listOf("2x Serie A", "Euro 2020"), listOf("SSC Napoli"), jersey = 22),
            rp("Amir Rrahmani", Position.CB, 82, 32, "Kosovo", 192, "RIGHT", 82, 345, 16, 6, listOf("2x Serie A"), listOf("Verona", "SSC Napoli"), jersey = 13),
            rp("Stanislav Lobotka", Position.CDM, 84, 32, "Slovakia", 170, "RIGHT", 84, 385, 10, 19, listOf("2x Serie A"), listOf("SSC Napoli"), jersey = 68),
            rp("Scott McTominay", Position.CM, 85, 30, "Scotland", 193, "RIGHT", 86, 335, 52, 18, listOf("Serie A MVP", "FA Cup"), listOf("Man United", "SSC Napoli"), jersey = 8),
            rp("Kevin De Bruyne", Position.CAM, 86, 35, "Belgium", 181, "RIGHT", 86, 635, 162, 268, listOf("2x PFA POTY", "6x Premier League", "Champions League"), listOf("Man City", "SSC Napoli"), contract = 1, jersey = 11),
            rp("David Neres", Position.RW, 82, 29, "Brazil", 176, "LEFT", 82, 335, 76, 62, listOf("Serie A", "Primeira Liga"), listOf("Ajax", "Benfica", "SSC Napoli"), jersey = 7),
            rp("Noa Lang", Position.LW, 81, 27, "Netherlands", 179, "RIGHT", 83, 275, 68, 48, listOf("2x Eredivisie"), listOf("Club Brugge", "PSV", "SSC Napoli"), jersey = 70),
            rp("Rasmus Hojlund", Position.ST, 82, 23, "Denmark", 191, "LEFT", 87, 195, 62, 14, listOf("FA Cup"), listOf("Atalanta", "Man United", "SSC Napoli"), jersey = 9)
        ),
        "it_rom" to listOf(
            rp("Mile Svilar", Position.GK, 82, 27, "Serbia", 189, "RIGHT", 85, 165, 0, 0, emptyList(), listOf("Benfica", "AS Roma"), jersey = 99),
            rp("Gianluca Mancini", Position.CB, 81, 30, "Italy", 190, "RIGHT", 81, 335, 25, 10, listOf("Conference League"), listOf("AS Roma"), jersey = 23),
            rp("Evan Ndicka", Position.CB, 82, 27, "Ivory Coast", 192, "LEFT", 84, 295, 14, 7, listOf("AFCON", "Europa League"), listOf("Eintracht Frankfurt", "AS Roma"), jersey = 5),
            rp("Manu Kone", Position.CM, 83, 25, "France", 185, "RIGHT", 86, 225, 14, 11, listOf("Olympic Silver"), listOf("Gladbach", "AS Roma"), jersey = 17),
            rp("Paulo Dybala", Position.CAM, 85, 33, "Argentina", 177, "LEFT", 85, 545, 192, 92, listOf("FIFA World Cup", "5x Serie A"), listOf("Juventus", "AS Roma"), jersey = 21),
            rp("Matias Soule", Position.RW, 80, 23, "Argentina", 182, "LEFT", 86, 145, 28, 18, emptyList(), listOf("Juventus", "Frosinone", "AS Roma"), wonder = true, jersey = 18),
            rp("Donyell Malen", Position.ST, 82, 27, "Netherlands", 176, "RIGHT", 84, 310, 104, 38, emptyList(), listOf("Borussia Dortmund", "AS Roma"), jersey = 14),
            rp("Artem Dovbyk", Position.ST, 83, 29, "Ukraine", 189, "LEFT", 83, 295, 138, 32, listOf("Pichichi Trophy"), listOf("Girona", "AS Roma"), jersey = 11),
            rp("Santiago Castro", Position.ST, 79, 22, "Argentina", 179, "RIGHT", 86, 115, 32, 12, emptyList(), listOf("Bologna", "AS Roma"), wonder = true, jersey = 9)
        ),
        "it_laz" to listOf(
            rp("Mattia Zaccagni", Position.LW, 82, 31, "Italy", 177, "RIGHT", 82, 350, 72, 52, emptyList(), listOf("SS Lazio"), jersey = 10),
            rp("Nicolo Rovella", Position.CDM, 82, 25, "Italy", 179, "RIGHT", 86, 200, 5, 18, emptyList(), listOf("SS Lazio"), jersey = 6),
            rp("Valentin Castellanos", Position.ST, 81, 28, "Argentina", 178, "RIGHT", 82, 290, 112, 36, listOf("MLS Golden Boot"), listOf("Girona", "SS Lazio"), jersey = 11)
        ),

        // ==================== GERMANY (BUNDESLIGA 2026/27) ====================
        "de_bay" to listOf(
            rp("Manuel Neuer", Position.GK, 85, 40, "Germany", 193, "RIGHT", 85, 795, 0, 1, listOf("FIFA World Cup", "2x Champions League", "12x Bundesliga"), listOf("Schalke 04", "Bayern Munich"), contract = 1, jersey = 1),
            rp("Jonas Urbig", Position.GK, 78, 23, "Germany", 189, "RIGHT", 86, 75, 0, 0, listOf("Bundesliga"), listOf("1. FC Koln", "Bayern Munich"), wonder = true, jersey = 40),
            rp("Dayot Upamecano", Position.CB, 85, 28, "France", 186, "RIGHT", 86, 325, 12, 7, listOf("3x Bundesliga"), listOf("RB Leipzig", "Bayern Munich"), jersey = 2),
            rp("Kim Min-jae", Position.CB, 85, 30, "South Korea", 190, "RIGHT", 85, 315, 11, 5, listOf("Serie A Best Defender", "Bundesliga"), listOf("Napoli", "Bayern Munich"), jersey = 3),
            rp("Jonathan Tah", Position.CB, 85, 30, "Germany", 195, "RIGHT", 85, 450, 19, 13, listOf("Bundesliga Invincibles"), listOf("Bayer Leverkusen", "Bayern Munich"), jersey = 4),
            rp("John Stones", Position.CB, 84, 32, "England", 188, "RIGHT", 84, 420, 21, 12, listOf("6x Premier League", "Champions League"), listOf("Man City", "Bayern Munich"), jersey = 5),
            rp("Josip Stanisic", Position.RB, 82, 26, "Croatia", 187, "RIGHT", 85, 175, 8, 12, listOf("Bundesliga Invincibles"), listOf("Bayern Munich"), jersey = 44),
            rp("Hiroki Ito", Position.CB, 81, 27, "Japan", 188, "LEFT", 84, 195, 6, 8, listOf("Bundesliga"), listOf("VfB Stuttgart", "Bayern Munich"), jersey = 21),
            rp("Alphonso Davies", Position.LB, 85, 26, "Canada", 183, "LEFT", 87, 320, 19, 46, listOf("Champions League", "6x Bundesliga"), listOf("Bayern Munich"), jersey = 19),
            rp("Konrad Laimer", Position.CDM, 83, 29, "Austria", 180, "RIGHT", 83, 355, 26, 32, listOf("Bundesliga"), listOf("RB Leipzig", "Bayern Munich"), jersey = 27),
            rp("Joshua Kimmich", Position.CDM, 88, 31, "Germany", 177, "RIGHT", 88, 530, 48, 128, listOf("Champions League", "9x Bundesliga"), listOf("Bayern Munich"), jersey = 6),
            rp("Aleksandar Pavlovic", Position.CDM, 83, 22, "Germany", 188, "RIGHT", 89, 115, 8, 9, listOf("Bundesliga"), listOf("Bayern Munich"), wonder = true, jersey = 45),
            rp("Ismael Saibari", Position.CM, 82, 25, "Morocco", 185, "RIGHT", 86, 175, 34, 28, listOf("2x Eredivisie"), listOf("PSV", "Bayern Munich"), jersey = 28),
            rp("Jamal Musiala", Position.CAM, 90, 23, "Germany", 184, "RIGHT", 94, 245, 76, 48, listOf("Champions League", "5x Bundesliga"), listOf("Bayern Munich"), wonder = true, jersey = 10),
            rp("Michael Olise", Position.RW, 87, 25, "France", 184, "LEFT", 90, 225, 56, 64, listOf("Bundesliga", "Olympic Silver"), listOf("Crystal Palace", "Bayern Munich"), jersey = 17),
            rp("Luis Diaz", Position.LW, 85, 29, "Colombia", 178, "RIGHT", 85, 345, 96, 52, listOf("Premier League", "Primeira Liga"), listOf("FC Porto", "Liverpool", "Bayern Munich"), jersey = 14),
            rp("Bradley Barcola", Position.LW, 85, 24, "France", 186, "RIGHT", 90, 175, 48, 36, listOf("2x Ligue 1", "Champions League"), listOf("Lyon", "PSG", "Bayern Munich"), jersey = 29),
            rp("Marcus Rashford", Position.LW, 82, 29, "England", 185, "RIGHT", 83, 475, 148, 72, listOf("Europa League", "FA Cup"), listOf("Man United", "Bayern Munich"), jersey = 11),
            rp("Serge Gnabry", Position.RW, 82, 31, "Germany", 176, "RIGHT", 82, 425, 134, 84, listOf("Champions League", "6x Bundesliga"), listOf("Bayern Munich"), jersey = 7),
            rp("Lennart Karl", Position.CAM, 76, 18, "Germany", 175, "LEFT", 89, 28, 6, 7, emptyList(), listOf("Bayern Munich"), wonder = true, jersey = 42),
            rp("Harry Kane", Position.ST, 91, 33, "England", 188, "RIGHT", 91, 620, 438, 108, listOf("European Golden Shoe", "Bundesliga", "3x PL Golden Boot"), listOf("Tottenham", "Bayern Munich"), jersey = 9)
        ),
        "de_bvb" to listOf(
            rp("Gregor Kobel", Position.GK, 87, 29, "Switzerland", 195, "RIGHT", 88, 280, 0, 0, listOf("DFB-Pokal"), listOf("Borussia Dortmund"), jersey = 1),
            rp("Nico Schlotterbeck", Position.CB, 85, 27, "Germany", 191, "LEFT", 87, 255, 14, 12, emptyList(), listOf("Borussia Dortmund"), jersey = 4),
            rp("Waldemar Anton", Position.CB, 82, 30, "Germany", 189, "RIGHT", 82, 315, 12, 7, emptyList(), listOf("Stuttgart", "Borussia Dortmund"), jersey = 3),
            rp("Ramy Bensebaini", Position.LB, 80, 31, "Algeria", 187, "LEFT", 80, 315, 28, 24, listOf("AFCON"), listOf("Gladbach", "Borussia Dortmund"), jersey = 5),
            rp("Jobe Bellingham", Position.CM, 80, 21, "England", 191, "RIGHT", 89, 145, 22, 14, listOf("Championship Promotion"), listOf("Sunderland", "Borussia Dortmund"), wonder = true, jersey = 7),
            rp("Ethan Nwaneri", Position.CAM, 80, 19, "England", 176, "LEFT", 91, 75, 16, 12, listOf("Youngest PL Player"), listOf("Arsenal", "Borussia Dortmund"), wonder = true, jersey = 11),
            rp("Joey Veerman", Position.CM, 82, 28, "Netherlands", 185, "RIGHT", 83, 305, 42, 82, listOf("2x Eredivisie"), listOf("PSV Eindhoven", "Borussia Dortmund"), jersey = 23),
            rp("Maximilian Beier", Position.ST, 81, 24, "Germany", 185, "RIGHT", 86, 165, 46, 18, emptyList(), listOf("Hoffenheim", "Borussia Dortmund"), jersey = 14),
            rp("Serhou Guirassy", Position.ST, 86, 30, "Guinea", 187, "RIGHT", 86, 335, 164, 28, listOf("UCL Top Scorer"), listOf("Stuttgart", "Borussia Dortmund"), jersey = 9)
        ),
        "de_lev" to listOf(
            rp("Mark Flekken", Position.GK, 81, 33, "Netherlands", 195, "RIGHT", 81, 345, 0, 0, emptyList(), listOf("Brentford", "Bayer Leverkusen"), jersey = 1),
            rp("Edmond Tapsoba", Position.CB, 83, 27, "Burkina Faso", 194, "RIGHT", 85, 265, 10, 4, listOf("Bundesliga Invincibles"), listOf("Bayer Leverkusen"), jersey = 12),
            rp("Jarell Quansah", Position.CB, 81, 23, "England", 190, "RIGHT", 88, 125, 6, 3, listOf("Premier League"), listOf("Liverpool", "Bayer Leverkusen"), wonder = true, jersey = 4),
            rp("Loic Bade", Position.CB, 82, 26, "France", 191, "RIGHT", 85, 200, 6, 4, listOf("Europa League", "Olympic Silver"), listOf("Sevilla", "Bayer Leverkusen"), jersey = 5),
            rp("Lucas Vazquez", Position.RB, 79, 35, "Spain", 173, "RIGHT", 79, 510, 42, 82, listOf("5x Champions League", "4x La Liga"), listOf("Real Madrid", "Bayer Leverkusen"), jersey = 17),
            rp("Malik Tillman", Position.CAM, 83, 24, "USA", 187, "RIGHT", 87, 190, 48, 36, listOf("2x Eredivisie"), listOf("PSV Eindhoven", "Bayer Leverkusen"), jersey = 10),
            rp("Moussa Diaby", Position.RW, 84, 27, "France", 170, "LEFT", 86, 335, 78, 86, listOf("Nations League"), listOf("Aston Villa", "Al Ittihad", "Bayer Leverkusen"), jersey = 19),
            rp("Patrik Schick", Position.ST, 83, 30, "Czechia", 191, "LEFT", 83, 325, 134, 22, listOf("Bundesliga Invincibles"), listOf("Bayer Leverkusen"), jersey = 14)
        ),
        "de_rbl" to listOf(
            rp("Peter Gulacsi", Position.GK, 81, 36, "Hungary", 191, "RIGHT", 81, 455, 0, 0, listOf("2x DFB-Pokal"), listOf("RB Leipzig"), jersey = 1),
            rp("Castello Lukeba", Position.CB, 83, 23, "France", 184, "LEFT", 88, 190, 6, 3, listOf("Olympic Silver"), listOf("Lyon", "RB Leipzig"), wonder = true, jersey = 23),
            rp("Xavi Simons", Position.CAM, 86, 23, "Netherlands", 179, "RIGHT", 91, 215, 58, 54, listOf("Eredivisie Top Scorer"), listOf("PSV", "RB Leipzig"), wonder = true, jersey = 10),
            rp("Lois Openda", Position.ST, 84, 26, "Belgium", 177, "RIGHT", 87, 285, 126, 32, emptyList(), listOf("Lens", "RB Leipzig"), jersey = 11)
        ),
        "de_stu" to listOf(
            rp("Alexander Nubel", Position.GK, 81, 30, "Germany", 193, "RIGHT", 82, 260, 0, 0, listOf("Champions League"), listOf("VfB Stuttgart"), jersey = 33),
            rp("Angelo Stiller", Position.CDM, 83, 25, "Germany", 183, "LEFT", 87, 195, 10, 26, emptyList(), listOf("VfB Stuttgart"), jersey = 6),
            rp("Deniz Undav", Position.ST, 81, 30, "Germany", 179, "RIGHT", 81, 295, 132, 40, emptyList(), listOf("Brighton", "VfB Stuttgart"), jersey = 26)
        ),
        "de_fra" to listOf(
            rp("Kevin Trapp", Position.GK, 79, 36, "Germany", 189, "RIGHT", 79, 520, 0, 0, listOf("Europa League"), listOf("Eintracht Frankfurt"), jersey = 1),
            rp("Hugo Larsson", Position.CM, 81, 22, "Sweden", 187, "RIGHT", 87, 145, 14, 11, emptyList(), listOf("Malmo FF", "Eintracht Frankfurt"), wonder = true, jersey = 16)
        ),

        // ==================== FRANCE (LIGUE 1 2026/27) ====================
        "fr_psg" to listOf(
            rp("Lucas Chevalier", Position.GK, 84, 25, "France", 189, "RIGHT", 88, 190, 0, 0, emptyList(), listOf("LOSC Lille", "PSG"), wonder = true, jersey = 30),
            rp("Matvey Safonov", Position.GK, 82, 27, "Russia", 192, "RIGHT", 85, 210, 0, 0, listOf("Ligue 1", "Champions League"), listOf("Krasnodar", "PSG"), jersey = 39),
            rp("Achraf Hakimi", Position.RB, 88, 28, "Morocco", 181, "RIGHT", 89, 400, 48, 76, listOf("2x Champions League", "Serie A", "4x Ligue 1"), listOf("Inter Milan", "PSG"), jersey = 2),
            rp("Marquinhos", Position.CB, 86, 32, "Brazil", 183, "RIGHT", 86, 575, 44, 16, listOf("10x Ligue 1", "Champions League"), listOf("PSG"), jersey = 5),
            rp("Willian Pacho", Position.CB, 84, 25, "Ecuador", 188, "LEFT", 88, 175, 5, 4, listOf("Ligue 1", "Champions League"), listOf("Eintracht Frankfurt", "PSG"), jersey = 51),
            rp("Lucas Beraldo", Position.CB, 80, 23, "Brazil", 186, "LEFT", 86, 130, 5, 3, listOf("2x Ligue 1", "Champions League"), listOf("Sao Paulo", "PSG"), jersey = 4),
            rp("Lucas Hernandez", Position.CB, 82, 30, "France", 184, "LEFT", 82, 345, 8, 12, listOf("FIFA World Cup", "2x Champions League"), listOf("Bayern Munich", "PSG"), jersey = 21),
            rp("Ilya Zabarnyi", Position.CB, 83, 24, "Ukraine", 189, "RIGHT", 88, 195, 7, 4, emptyList(), listOf("Bournemouth", "PSG"), wonder = true, jersey = 6),
            rp("Nuno Mendes", Position.LB, 86, 24, "Portugal", 180, "LEFT", 89, 235, 12, 28, listOf("4x Ligue 1", "Champions League"), listOf("Sporting CP", "PSG"), jersey = 25),
            rp("Lucas Digne", Position.LB, 81, 33, "France", 178, "LEFT", 81, 460, 14, 58, listOf("La Liga", "Ligue 1"), listOf("Aston Villa", "PSG"), jersey = 12),
            rp("Vitinha", Position.CM, 88, 26, "Portugal", 172, "RIGHT", 90, 295, 34, 34, listOf("3x Ligue 1", "Champions League"), listOf("FC Porto", "PSG"), jersey = 17),
            rp("Joao Neves", Position.CDM, 86, 22, "Portugal", 174, "RIGHT", 92, 165, 14, 20, listOf("Champions League", "Nations League"), listOf("Benfica", "PSG"), wonder = true, jersey = 87),
            rp("Fabian Ruiz", Position.CM, 85, 30, "Spain", 189, "LEFT", 85, 395, 36, 42, listOf("Euro 2024", "Champions League"), listOf("SSC Napoli", "PSG"), jersey = 8),
            rp("Warren Zaire-Emery", Position.CM, 84, 20, "France", 178, "RIGHT", 91, 155, 14, 18, listOf("3x Ligue 1", "Champions League"), listOf("PSG"), wonder = true, jersey = 33),
            rp("Maghnes Akliouche", Position.RW, 82, 24, "France", 183, "LEFT", 87, 155, 28, 26, listOf("Olympic Silver"), listOf("AS Monaco", "PSG"), wonder = true, jersey = 29),
            rp("Desire Doue", Position.LW, 85, 21, "France", 181, "RIGHT", 92, 140, 32, 28, listOf("Champions League", "Ligue 1"), listOf("Rennes", "PSG"), wonder = true, jersey = 14),
            rp("Ousmane Dembele", Position.RW, 88, 29, "France", 178, "LEFT", 88, 405, 102, 118, listOf("FIFA World Cup", "Champions League", "Ligue 1"), listOf("FC Barcelona", "PSG"), jersey = 10),
            rp("Khvicha Kvaratskhelia", Position.LW, 87, 25, "Georgia", 183, "RIGHT", 90, 275, 72, 62, listOf("Serie A MVP", "Champions League"), listOf("SSC Napoli", "PSG"), jersey = 7),
            rp("Ferran Torres", Position.ST, 83, 26, "Spain", 184, "RIGHT", 86, 335, 92, 42, listOf("Euro 2024", "2x La Liga"), listOf("Man City", "FC Barcelona", "PSG"), jersey = 11)
        ),
        "fr_om" to listOf(
            rp("Pierre-Emile Hojbjerg", Position.CDM, 82, 31, "Denmark", 185, "RIGHT", 82, 465, 29, 36, listOf("Champions League"), listOf("Tottenham", "Olympique Marseille"), jersey = 23)
        ),
        "fr_ol" to listOf(
            rp("Lucas Perri", Position.GK, 80, 29, "Brazil", 197, "RIGHT", 82, 210, 0, 0, emptyList(), listOf("Botafogo", "Olympique Lyonnais"), jersey = 23),
            rp("Georges Mikautadze", Position.ST, 80, 26, "Georgia", 176, "RIGHT", 83, 240, 104, 28, listOf("Euro 2024 Golden Boot"), listOf("Metz", "Olympique Lyonnais"), jersey = 69),
            rp("Alexandre Lacazette", Position.ST, 79, 35, "France", 175, "RIGHT", 79, 600, 264, 82, listOf("FA Cup", "Olympic Silver"), listOf("Arsenal", "Olympique Lyonnais"), jersey = 10)
        ),
        "fr_asm" to listOf(
            rp("Vanderson", Position.RB, 82, 25, "Brazil", 180, "RIGHT", 85, 210, 14, 22, emptyList(), listOf("AS Monaco"), jersey = 2),
            rp("Aleksandr Golovin", Position.CAM, 81, 30, "Russia", 180, "RIGHT", 81, 370, 54, 62, emptyList(), listOf("AS Monaco"), jersey = 10),
            rp("Folarin Balogun", Position.ST, 80, 25, "USA", 178, "RIGHT", 84, 200, 62, 16, emptyList(), listOf("Arsenal", "AS Monaco"), jersey = 9)
        ),
        "fr_lil" to listOf(
            rp("Angel Gomes", Position.CAM, 80, 26, "England", 168, "RIGHT", 82, 240, 20, 36, listOf("UEFA U21 Euro"), listOf("LOSC Lille"), jersey = 8)
        ),
        "fr_nic" to listOf(
            rp("Marcin Bulka", Position.GK, 81, 27, "Poland", 199, "RIGHT", 84, 160, 0, 0, emptyList(), listOf("OGC Nice"), jersey = 1),
            rp("Evann Guessand", Position.ST, 80, 25, "Ivory Coast", 188, "RIGHT", 84, 200, 48, 20, emptyList(), listOf("OGC Nice"), jersey = 29)
        )
    )

    val freeAgents: List<RealPlayerSeed> = emptyList() // populated in RealPlayerRostersExtra
}
