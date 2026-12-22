package com.example.data.world

import com.example.data.model.Position

object RealPlayerRosters {

    val clubRosters: Map<String, List<RealPlayerSeed>> = mapOf(
        // ==================== ENGLAND (PREMIER LEAGUE, CHAMPIONSHIP, LEAGUE TWO) ====================
        "en_liv" to listOf(
            rp("Alisson Becker", Position.GK, 89, 32, "Brazil", 193, "RIGHT", 89, 360, 1, 1, listOf("Champions League", "Premier League", "Golden Glove"), listOf("Internacional", "AS Roma", "Liverpool FC"), jersey = 1),
            rp("Caoimhin Kelleher", Position.GK, 79, 26, "Ireland", 188, "RIGHT", 82, 68, 0, 0, listOf("EFL Cup"), listOf("Liverpool FC"), jersey = 62),
            rp("Trent Alexander-Arnold", Position.RB, 86, 26, "England", 175, "RIGHT", 88, 325, 19, 83, listOf("Champions League", "Premier League"), listOf("Liverpool FC"), contract = 1, jersey = 66),
            rp("Virgil van Dijk", Position.CB, 89, 33, "Netherlands", 195, "RIGHT", 89, 410, 32, 14, listOf("UEFA Player of Year", "Premier League", "Champions League"), listOf("Groningen", "Celtic", "Southampton", "Liverpool FC"), contract = 1, jersey = 4),
            rp("Ibrahima Konate", Position.CB, 84, 25, "France", 194, "RIGHT", 87, 190, 8, 3, listOf("FA Cup"), listOf("Sochaux", "RB Leipzig", "Liverpool FC"), jersey = 5),
            rp("Andy Robertson", Position.LB, 84, 30, "Scotland", 178, "LEFT", 84, 380, 12, 68, listOf("Champions League", "Premier League"), listOf("Dundee United", "Hull City", "Liverpool FC"), jersey = 26),
            rp("Alexis Mac Allister", Position.CM, 86, 26, "Argentina", 176, "RIGHT", 88, 255, 38, 29, listOf("FIFA World Cup", "Copa America"), listOf("Argentinos Juniors", "Boca Juniors", "Brighton", "Liverpool FC"), jersey = 10),
            rp("Ryan Gravenberch", Position.CDM, 83, 22, "Netherlands", 190, "RIGHT", 88, 195, 14, 15, listOf("Eredivisie", "Bundesliga"), listOf("Ajax", "Bayern Munich", "Liverpool FC"), wonder = true, jersey = 38),
            rp("Dominik Szoboszlai", Position.CAM, 83, 24, "Hungary", 186, "RIGHT", 87, 235, 52, 46, listOf("DFB-Pokal"), listOf("RB Salzburg", "RB Leipzig", "Liverpool FC"), jersey = 8),
            rp("Mohamed Salah", Position.RW, 90, 32, "Egypt", 175, "LEFT", 90, 565, 298, 134, listOf("3x PL Golden Boot", "PFA Player of Year", "Champions League", "Premier League"), listOf("El Mokawloon", "FC Basel", "Chelsea", "Fiorentina", "AS Roma", "Liverpool FC"), contract = 1, jersey = 11),
            rp("Luis Diaz", Position.LW, 84, 27, "Colombia", 178, "RIGHT", 85, 285, 78, 41, listOf("Primeira Liga", "FA Cup"), listOf("Junior", "FC Porto", "Liverpool FC"), jersey = 7),
            rp("Cody Gakpo", Position.LW, 83, 25, "Netherlands", 193, "RIGHT", 86, 260, 88, 52, listOf("KNVB Cup", "Euro Golden Boot Co-Winner"), listOf("PSV Eindhoven", "Liverpool FC"), jersey = 18),
            rp("Diogo Jota", Position.ST, 84, 28, "Portugal", 178, "RIGHT", 85, 315, 118, 42, listOf("Championship", "FA Cup"), listOf("Pacos Ferreira", "Wolves", "Liverpool FC"), jersey = 20),
            rp("Darwin Nunez", Position.ST, 82, 25, "Uruguay", 187, "RIGHT", 86, 240, 96, 31, listOf("Liga Portugal Top Scorer"), listOf("Penarol", "Almeria", "Benfica", "Liverpool FC"), jersey = 9),
            rp("Curtis Jones", Position.CM, 80, 23, "England", 185, "RIGHT", 84, 155, 18, 16, listOf("UEFA U21 Euro"), listOf("Liverpool FC"), jersey = 17),
            rp("Harvey Elliott", Position.CAM, 79, 21, "England", 170, "LEFT", 86, 145, 15, 22, listOf("UEFA U21 Euro"), listOf("Fulham", "Liverpool FC"), wonder = true, jersey = 19)
        ),
        "en_mci" to listOf(
            rp("Ederson", Position.GK, 88, 31, "Brazil", 188, "LEFT", 88, 410, 0, 5, listOf("6x Premier League", "Champions League", "FIFA Best GK"), listOf("Rio Ave", "Benfica", "Manchester City"), jersey = 31),
            rp("Stefan Ortega", Position.GK, 81, 32, "Germany", 185, "RIGHT", 81, 275, 0, 0, listOf("Premier League", "FA Cup"), listOf("Arminia Bielefeld", "Manchester City"), jersey = 18),
            rp("Kyle Walker", Position.RB, 82, 34, "England", 183, "RIGHT", 82, 540, 14, 58, listOf("6x Premier League", "Champions League"), listOf("Sheffield United", "Tottenham", "Manchester City"), contract = 1, jersey = 2),
            rp("Ruben Dias", Position.CB, 88, 27, "Portugal", 187, "RIGHT", 89, 320, 14, 11, listOf("FWA Footballer of Year", "4x Premier League"), listOf("Benfica", "Manchester City"), jersey = 3),
            rp("Josko Gvardiol", Position.LB, 85, 22, "Croatia", 185, "LEFT", 89, 195, 16, 12, listOf("DFB-Pokal", "Premier League"), listOf("Dinamo Zagreb", "RB Leipzig", "Manchester City"), wonder = true, jersey = 24),
            rp("John Stones", Position.CB, 84, 30, "England", 188, "RIGHT", 84, 365, 18, 10, listOf("6x Premier League", "Champions League"), listOf("Barnsley", "Everton", "Manchester City"), jersey = 5),
            rp("Rodri", Position.CDM, 91, 28, "Spain", 191, "RIGHT", 91, 410, 38, 36, listOf("Ballon d'Or 2024", "Euro 2024 MVP", "Champions League"), listOf("Villarreal", "Atletico Madrid", "Manchester City"), jersey = 16),
            rp("Kevin De Bruyne", Position.CAM, 89, 33, "Belgium", 181, "RIGHT", 89, 580, 152, 248, listOf("2x PFA Player of Year", "6x Premier League", "Champions League"), listOf("Genk", "Chelsea", "Wolfsburg", "Manchester City"), contract = 1, jersey = 17),
            rp("Bernardo Silva", Position.CAM, 87, 30, "Portugal", 173, "LEFT", 87, 465, 86, 98, listOf("6x Premier League", "Ligue 1", "Champions League"), listOf("Benfica", "AS Monaco", "Manchester City"), jersey = 20),
            rp("Phil Foden", Position.RW, 88, 24, "England", 171, "LEFT", 90, 290, 92, 56, listOf("PFA Player of Year 2024", "6x Premier League"), listOf("Manchester City"), jersey = 47),
            rp("Savinho", Position.RW, 82, 20, "Brazil", 176, "LEFT", 88, 115, 22, 24, listOf("La Liga Assist Leader"), listOf("Atletico Mineiro", "Girona", "Manchester City"), wonder = true, jersey = 26),
            rp("Jeremy Doku", Position.LW, 82, 22, "Belgium", 173, "RIGHT", 87, 175, 26, 30, listOf("Premier League"), listOf("Anderlecht", "Rennes", "Manchester City"), wonder = true, jersey = 11),
            rp("Erling Haaland", Position.ST, 91, 24, "Norway", 195, "LEFT", 94, 295, 262, 52, listOf("European Golden Shoe", "2x PL Golden Boot", "Champions League"), listOf("Molde", "RB Salzburg", "Borussia Dortmund", "Manchester City"), jersey = 9),
            rp("Mateo Kovacic", Position.CM, 83, 30, "Croatia", 177, "RIGHT", 83, 445, 22, 34, listOf("4x Champions League", "FIFA Club WC"), listOf("Inter Milan", "Real Madrid", "Chelsea", "Manchester City"), jersey = 8)
        ),
        "en_ars" to listOf(
            rp("David Raya", Position.GK, 85, 29, "Spain", 183, "RIGHT", 86, 310, 0, 0, listOf("PL Golden Glove", "Euro 2024"), listOf("Blackburn", "Brentford", "Arsenal FC"), jersey = 22),
            rp("William Saliba", Position.CB, 88, 23, "France", 192, "RIGHT", 91, 210, 10, 4, listOf("Ligue 1 Young Player", "PFA Team of Year"), listOf("Saint-Etienne", "Nice", "Marseille", "Arsenal FC"), jersey = 2),
            rp("Gabriel Magalhaes", Position.CB, 86, 26, "Brazil", 190, "LEFT", 87, 265, 22, 5, listOf("FA Community Shield"), listOf("Avai", "Lille", "Arsenal FC"), jersey = 6),
            rp("Ben White", Position.RB, 84, 27, "England", 186, "RIGHT", 85, 285, 8, 16, listOf("Championship"), listOf("Brighton", "Leeds United", "Arsenal FC"), jersey = 4),
            rp("Jurrien Timber", Position.LB, 83, 23, "Netherlands", 179, "RIGHT", 87, 155, 8, 9, listOf("2x Eredivisie"), listOf("Ajax", "Arsenal FC"), jersey = 12),
            rp("Declan Rice", Position.CDM, 87, 25, "England", 188, "RIGHT", 89, 320, 26, 28, listOf("UEFA Conference League"), listOf("West Ham United", "Arsenal FC"), jersey = 41),
            rp("Martin Odegaard", Position.CAM, 89, 26, "Norway", 178, "LEFT", 90, 345, 72, 74, listOf("Copa del Rey", "PFA Team of Year"), listOf("Real Madrid", "Real Sociedad", "Arsenal FC"), jersey = 8),
            rp("Mikel Merino", Position.CM, 83, 28, "Spain", 189, "LEFT", 84, 330, 34, 32, listOf("Euro 2024", "Copa del Rey"), listOf("Osasuna", "Newcastle", "Real Sociedad", "Arsenal FC"), jersey = 23),
            rp("Bukayo Saka", Position.RW, 88, 23, "England", 178, "LEFT", 91, 255, 68, 66, listOf("PFA Young Player of Year", "2x England POTY"), listOf("Arsenal FC"), jersey = 7),
            rp("Gabriel Martinelli", Position.LW, 83, 23, "Brazil", 178, "RIGHT", 87, 210, 51, 29, listOf("Olympic Gold", "FA Cup"), listOf("Ituano", "Arsenal FC"), jersey = 11),
            rp("Kai Havertz", Position.ST, 84, 25, "Germany", 193, "LEFT", 86, 355, 96, 48, listOf("Champions League Final Scorer"), listOf("Bayer Leverkusen", "Chelsea", "Arsenal FC"), jersey = 29),
            rp("Leandro Trossard", Position.LW, 83, 30, "Belgium", 172, "RIGHT", 83, 360, 98, 54, listOf("Belgian Pro League"), listOf("Genk", "Brighton", "Arsenal FC"), jersey = 19),
            rp("Ethan Nwaneri", Position.CAM, 76, 17, "England", 176, "LEFT", 89, 25, 6, 3, listOf("Youngest PL Player"), listOf("Arsenal FC"), wonder = true, jersey = 53)
        ),
        "en_che" to listOf(
            rp("Robert Sanchez", Position.GK, 80, 27, "Spain", 197, "RIGHT", 82, 165, 0, 0, emptyList(), listOf("Brighton", "Chelsea FC"), jersey = 1),
            rp("Reece James", Position.RB, 84, 25, "England", 179, "RIGHT", 86, 195, 13, 24, listOf("Champions League"), listOf("Wigan", "Chelsea FC"), jersey = 24),
            rp("Levi Colwill", Position.CB, 82, 21, "England", 187, "LEFT", 87, 120, 4, 4, listOf("UEFA U21 Euro"), listOf("Huddersfield", "Brighton", "Chelsea FC"), wonder = true, jersey = 6),
            rp("Marc Cucurella", Position.LB, 82, 26, "Spain", 173, "LEFT", 84, 275, 10, 22, listOf("Euro 2024"), listOf("Eibar", "Getafe", "Brighton", "Chelsea FC"), jersey = 3),
            rp("Moises Caicedo", Position.CDM, 84, 23, "Ecuador", 178, "RIGHT", 88, 165, 8, 11, emptyList(), listOf("Independiente del Valle", "Brighton", "Chelsea FC"), jersey = 25),
            rp("Enzo Fernandez", Position.CM, 84, 23, "Argentina", 178, "RIGHT", 88, 195, 24, 28, listOf("FIFA World Cup Young Player", "Copa America"), listOf("River Plate", "Benfica", "Chelsea FC"), jersey = 8),
            rp("Cole Palmer", Position.CAM, 87, 22, "England", 185, "LEFT", 91, 130, 44, 25, listOf("PFA Young Player of Year", "Euro 2024 Finalist"), listOf("Manchester City", "Chelsea FC"), wonder = true, jersey = 20),
            rp("Pedro Neto", Position.RW, 82, 24, "Portugal", 173, "LEFT", 86, 175, 22, 31, emptyList(), listOf("Braga", "Lazio", "Wolves", "Chelsea FC"), jersey = 7),
            rp("Noni Madueke", Position.RW, 80, 22, "England", 182, "LEFT", 85, 165, 36, 18, listOf("KNVB Cup"), listOf("PSV Eindhoven", "Chelsea FC"), jersey = 11),
            rp("Nicolas Jackson", Position.ST, 82, 23, "Senegal", 187, "RIGHT", 86, 130, 42, 14, emptyList(), listOf("Villarreal", "Chelsea FC"), jersey = 15),
            rp("Christopher Nkunku", Position.CAM, 83, 27, "France", 177, "RIGHT", 84, 270, 96, 62, listOf("Bundesliga Golden Boot"), listOf("PSG", "RB Leipzig", "Chelsea FC"), jersey = 18)
        ),
        "en_mun" to listOf(
            rp("Andre Onana", Position.GK, 84, 28, "Cameroon", 190, "RIGHT", 85, 330, 0, 0, listOf("3x Eredivisie", "Coppa Italia"), listOf("Ajax", "Inter Milan", "Manchester United"), jersey = 24),
            rp("Diogo Dalot", Position.RB, 82, 25, "Portugal", 183, "RIGHT", 84, 240, 10, 19, listOf("FA Cup", "EFL Cup"), listOf("FC Porto", "AC Milan", "Manchester United"), jersey = 20),
            rp("Matthijs de Ligt", Position.CB, 84, 25, "Netherlands", 189, "RIGHT", 87, 305, 22, 7, listOf("Golden Boy", "Serie A", "Bundesliga"), listOf("Ajax", "Juventus", "Bayern Munich", "Manchester United"), jersey = 4),
            rp("Lisandro Martinez", Position.CB, 84, 26, "Argentina", 175, "LEFT", 85, 235, 11, 10, listOf("FIFA World Cup", "2x Copa America"), listOf("Defensa y Justicia", "Ajax", "Manchester United"), jersey = 6),
            rp("Kobbie Mainoo", Position.CM, 81, 19, "England", 180, "RIGHT", 88, 65, 6, 4, listOf("FA Cup Final Scorer"), listOf("Manchester United"), wonder = true, jersey = 37),
            rp("Manuel Ugarte", Position.CDM, 81, 23, "Uruguay", 182, "RIGHT", 85, 185, 4, 6, listOf("Ligue 1"), listOf("Fenix", "Sporting CP", "PSG", "Manchester United"), jersey = 25),
            rp("Bruno Fernandes", Position.CAM, 87, 30, "Portugal", 179, "RIGHT", 87, 460, 152, 131, listOf("4x Sir Matt Busby POTY", "FA Cup"), listOf("Sampdoria", "Sporting CP", "Manchester United"), jersey = 8),
            rp("Amad Diallo", Position.RW, 81, 22, "Ivory Coast", 173, "LEFT", 86, 115, 24, 16, listOf("FA Cup"), listOf("Atalanta", "Sunderland", "Manchester United"), wonder = true, jersey = 16),
            rp("Alejandro Garnacho", Position.LW, 81, 20, "Argentina", 180, "RIGHT", 88, 115, 25, 14, listOf("FIFA Puskas Award", "Copa America"), listOf("Atletico Madrid", "Manchester United"), wonder = true, jersey = 17),
            rp("Marcus Rashford", Position.LW, 81, 27, "England", 185, "RIGHT", 82, 425, 138, 65, listOf("Europa League", "FA Cup"), listOf("Manchester United"), wantsMove = true, jersey = 10),
            rp("Rasmus Hojlund", Position.ST, 80, 21, "Denmark", 191, "LEFT", 86, 135, 44, 10, listOf("FA Cup"), listOf("Copenhagen", "Sturm Graz", "Atalanta", "Manchester United"), jersey = 9)
        ),
        "en_tot" to listOf(
            rp("Guglielmo Vicario", Position.GK, 83, 28, "Italy", 194, "RIGHT", 84, 240, 0, 0, emptyList(), listOf("Empoli", "Tottenham Hotspur"), jersey = 1),
            rp("Cristian Romero", Position.CB, 85, 26, "Argentina", 185, "RIGHT", 87, 230, 15, 5, listOf("FIFA World Cup", "2x Copa America"), listOf("Genoa", "Atalanta", "Tottenham Hotspur"), jersey = 17),
            rp("Micky van de Ven", Position.CB, 83, 23, "Netherlands", 193, "LEFT", 87, 135, 6, 3, emptyList(), listOf("Volendam", "Wolfsburg", "Tottenham Hotspur"), jersey = 37),
            rp("Pedro Porro", Position.RB, 83, 25, "Spain", 173, "RIGHT", 85, 225, 24, 34, listOf("Primeira Liga"), listOf("Girona", "Sporting CP", "Tottenham Hotspur"), jersey = 23),
            rp("James Maddison", Position.CAM, 84, 28, "England", 175, "RIGHT", 84, 340, 88, 78, listOf("FA Cup"), listOf("Norwich City", "Leicester City", "Tottenham Hotspur"), jersey = 10),
            rp("Dejan Kulusevski", Position.RW, 84, 24, "Sweden", 186, "LEFT", 87, 235, 42, 45, listOf("Coppa Italia"), listOf("Atalanta", "Parma", "Juventus", "Tottenham Hotspur"), jersey = 21),
            rp("Son Heung-min", Position.LW, 87, 32, "South Korea", 183, "RIGHT", 87, 575, 220, 114, listOf("PL Golden Boot", "FIFA Puskas Award"), listOf("Hamburg", "Bayer Leverkusen", "Tottenham Hotspur"), contract = 1, jersey = 7),
            rp("Dominic Solanke", Position.ST, 82, 27, "England", 187, "RIGHT", 83, 275, 92, 26, listOf("U20 World Cup Golden Ball"), listOf("Chelsea", "Liverpool", "Bournemouth", "Tottenham Hotspur"), jersey = 19),
            rp("Lucas Bergvall", Position.CM, 76, 18, "Sweden", 187, "RIGHT", 87, 55, 6, 7, emptyList(), listOf("Djurgarden", "Tottenham Hotspur"), wonder = true, jersey = 15)
        ),
        "en_new" to listOf(
            rp("Nick Pope", Position.GK, 82, 32, "England", 198, "RIGHT", 82, 330, 0, 0, emptyList(), listOf("Charlton", "Burnley", "Newcastle United"), jersey = 22),
            rp("Sven Botman", Position.CB, 82, 24, "Netherlands", 195, "LEFT", 86, 180, 6, 4, listOf("Ligue 1"), listOf("Ajax", "Lille", "Newcastle United"), jersey = 4),
            rp("Bruno Guimaraes", Position.CM, 85, 27, "Brazil", 182, "RIGHT", 87, 290, 28, 34, listOf("Olympic Gold"), listOf("Athletico Paranaense", "Lyon", "Newcastle United"), jersey = 39),
            rp("Sandro Tonali", Position.CDM, 84, 24, "Italy", 181, "RIGHT", 87, 220, 16, 20, listOf("Serie A"), listOf("Brescia", "AC Milan", "Newcastle United"), jersey = 8),
            rp("Anthony Gordon", Position.LW, 83, 23, "England", 183, "RIGHT", 87, 175, 32, 26, listOf("UEFA U21 Euro MVP"), listOf("Everton", "Newcastle United"), jersey = 10),
            rp("Alexander Isak", Position.ST, 87, 25, "Sweden", 192, "RIGHT", 90, 275, 118, 22, listOf("Copa del Rey"), listOf("AIK", "Dortmund", "Real Sociedad", "Newcastle United"), jersey = 14)
        ),
        "en_avl" to listOf(
            rp("Emiliano Martinez", Position.GK, 87, 32, "Argentina", 195, "RIGHT", 87, 285, 0, 0, listOf("2x Yashin Trophy", "FIFA World Cup", "2x Copa America"), listOf("Arsenal", "Getafe", "Aston Villa"), jersey = 23),
            rp("Pau Torres", Position.CB, 82, 27, "Spain", 191, "LEFT", 84, 265, 12, 8, listOf("Europa League"), listOf("Villarreal", "Aston Villa"), jersey = 14),
            rp("Youri Tielemans", Position.CM, 83, 27, "Belgium", 176, "RIGHT", 84, 425, 62, 68, listOf("FA Cup Final Winner"), listOf("Anderlecht", "Monaco", "Leicester City", "Aston Villa"), jersey = 8),
            rp("Amadou Onana", Position.CDM, 81, 23, "Belgium", 195, "RIGHT", 85, 160, 10, 7, emptyList(), listOf("Hamburg", "Lille", "Everton", "Aston Villa"), jersey = 24),
            rp("Morgan Rogers", Position.CAM, 81, 22, "England", 188, "RIGHT", 87, 115, 22, 18, emptyList(), listOf("Middlesbrough", "Aston Villa"), wonder = true, jersey = 27),
            rp("Ollie Watkins", Position.ST, 85, 28, "England", 180, "RIGHT", 85, 395, 152, 54, listOf("PL Playmaker of Season"), listOf("Exeter City", "Brentford", "Aston Villa"), jersey = 11)
        ),
        "en_bha" to listOf(
            rp("Bart Verbruggen", Position.GK, 79, 22, "Netherlands", 194, "RIGHT", 85, 95, 0, 0, emptyList(), listOf("Anderlecht", "Brighton"), jersey = 1),
            rp("Lewis Dunk", Position.CB, 80, 33, "England", 192, "RIGHT", 80, 465, 31, 14, emptyList(), listOf("Brighton"), jersey = 5),
            rp("Carlos Baleba", Position.CDM, 80, 20, "Cameroon", 179, "LEFT", 88, 75, 4, 4, emptyList(), listOf("Lille", "Brighton"), wonder = true, jersey = 20),
            rp("Kaoru Mitoma", Position.LW, 82, 27, "Japan", 178, "RIGHT", 84, 205, 48, 36, listOf("J1 League"), listOf("Kawasaki Frontale", "Union SG", "Brighton"), jersey = 22),
            rp("Joao Pedro", Position.ST, 81, 23, "Brazil", 182, "RIGHT", 86, 175, 58, 18, emptyList(), listOf("Fluminense", "Watford", "Brighton"), jersey = 9),
            rp("Danny Welbeck", Position.ST, 78, 34, "England", 185, "RIGHT", 78, 430, 102, 42, listOf("Premier League", "FA Cup"), listOf("Manchester United", "Arsenal", "Brighton"), jersey = 18)
        ),
        "en_whu" to listOf(
            rp("Alphonse Areola", Position.GK, 80, 31, "France", 195, "RIGHT", 80, 290, 0, 0, listOf("FIFA World Cup", "Ligue 1"), listOf("PSG", "Real Madrid", "West Ham United"), jersey = 23),
            rp("Max Kilman", Position.CB, 79, 27, "England", 194, "LEFT", 81, 210, 5, 4, emptyList(), listOf("Wolves", "West Ham United"), jersey = 26),
            rp("Lucas Paqueta", Position.CAM, 82, 27, "Brazil", 180, "LEFT", 84, 305, 52, 44, listOf("Copa America", "Conference League"), listOf("Flamengo", "AC Milan", "Lyon", "West Ham United"), jersey = 10),
            rp("Mohammed Kudus", Position.RW, 83, 24, "Ghana", 177, "LEFT", 87, 195, 54, 22, listOf("2x Eredivisie"), listOf("Nordsjaelland", "Ajax", "West Ham United"), jersey = 14),
            rp("Jarrod Bowen", Position.RW, 83, 27, "England", 175, "LEFT", 84, 340, 118, 48, listOf("Conference League Winner"), listOf("Hull City", "West Ham United"), jersey = 20),
            rp("Niclas Fullkrug", Position.ST, 80, 31, "Germany", 189, "RIGHT", 80, 340, 128, 32, listOf("Bundesliga Top Scorer"), listOf("Werder Bremen", "Borussia Dortmund", "West Ham United"), jersey = 11)
        ),
        "en2_leeds" to listOf(
            rp("Illan Meslier", Position.GK, 75, 24, "France", 197, "LEFT", 81, 200, 0, 0, listOf("Championship"), listOf("Lorient", "Leeds United"), jersey = 1),
            rp("Pascal Struijk", Position.CB, 75, 25, "Netherlands", 190, "LEFT", 80, 155, 11, 3, emptyList(), listOf("Ajax", "Leeds United"), jersey = 5),
            rp("Ethan Ampadu", Position.CDM, 75, 24, "Wales", 183, "RIGHT", 79, 215, 4, 8, emptyList(), listOf("Chelsea", "Spezia", "Leeds United"), jersey = 4),
            rp("Wilfried Gnonto", Position.LW, 75, 21, "Italy", 170, "RIGHT", 83, 145, 26, 18, listOf("Swiss Super League"), listOf("FC Zurich", "Leeds United"), wonder = true, jersey = 29),
            rp("Mateo Joseph", Position.ST, 72, 21, "Spain", 185, "RIGHT", 81, 70, 16, 8, emptyList(), listOf("Espanyol", "Leeds United"), jersey = 19)
        ),
        "en2_burnley" to listOf(
            rp("James Trafford", Position.GK, 75, 22, "England", 198, "RIGHT", 83, 120, 0, 0, listOf("UEFA U21 Euro Hero"), listOf("Manchester City", "Bolton", "Burnley FC"), jersey = 1),
            rp("Maxime Esteve", Position.CB, 74, 22, "France", 193, "LEFT", 81, 110, 3, 2, emptyList(), listOf("Montpellier", "Burnley FC"), jersey = 5),
            rp("Josh Brownhill", Position.CM, 74, 28, "England", 180, "RIGHT", 75, 360, 38, 34, listOf("Championship"), listOf("Bristol City", "Burnley FC"), jersey = 8),
            rp("Luca Koleosho", Position.LW, 73, 20, "Italy", 175, "RIGHT", 82, 55, 8, 6, emptyList(), listOf("Espanyol", "Burnley FC"), wonder = true, jersey = 30)
        ),
        "en2_sunderland" to listOf(
            rp("Anthony Patterson", Position.GK, 73, 24, "England", 188, "RIGHT", 79, 145, 0, 0, emptyList(), listOf("Sunderland AFC"), jersey = 1),
            rp("Dan Ballard", Position.CB, 74, 25, "Northern Ireland", 187, "RIGHT", 78, 155, 8, 3, emptyList(), listOf("Arsenal", "Millwall", "Sunderland AFC"), jersey = 5),
            rp("Jobe Bellingham", Position.CM, 75, 19, "England", 191, "RIGHT", 86, 90, 14, 7, emptyList(), listOf("Birmingham City", "Sunderland AFC"), wonder = true, jersey = 7),
            rp("Chris Rigg", Position.CAM, 72, 17, "England", 177, "LEFT", 86, 48, 7, 4, emptyList(), listOf("Sunderland AFC"), wonder = true, jersey = 11),
            rp("Wilson Isidor", Position.ST, 72, 24, "France", 186, "RIGHT", 78, 115, 28, 8, emptyList(), listOf("Monaco", "Zenit", "Sunderland AFC"), jersey = 18)
        ),
        "en2_sheff" to listOf(
            rp("Michael Cooper", Position.GK, 74, 25, "England", 186, "RIGHT", 80, 175, 0, 0, listOf("League One"), listOf("Plymouth Argyle", "Sheffield United"), jersey = 1),
            rp("Anel Ahmedhodzic", Position.CB, 75, 25, "Bosnia", 192, "RIGHT", 79, 195, 14, 6, listOf("Allsvenskan"), listOf("Malmo FF", "Sheffield United"), jersey = 15),
            rp("Gustavo Hamer", Position.CM, 76, 27, "Netherlands", 169, "RIGHT", 78, 260, 42, 48, emptyList(), listOf("PEC Zwolle", "Coventry City", "Sheffield United"), jersey = 8),
            rp("Kieffer Moore", Position.ST, 72, 32, "Wales", 196, "RIGHT", 72, 330, 92, 22, emptyList(), listOf("Cardiff", "Bournemouth", "Sheffield United"), jersey = 9)
        ),
        "en2_boro" to listOf(
            rp("Seny Dieng", Position.GK, 73, 30, "Senegal", 193, "RIGHT", 74, 185, 0, 0, listOf("AFCON"), listOf("QPR", "Middlesbrough"), jersey = 1),
            rp("Rav van den Berg", Position.CB, 73, 20, "Netherlands", 190, "RIGHT", 82, 75, 3, 1, emptyList(), listOf("PEC Zwolle", "Middlesbrough"), wonder = true, jersey = 3),
            rp("Hayden Hackney", Position.CM, 74, 22, "England", 178, "RIGHT", 82, 110, 9, 11, emptyList(), listOf("Middlesbrough"), jersey = 7),
            rp("Emmanuel Latte Lath", Position.ST, 74, 25, "Ivory Coast", 177, "RIGHT", 79, 150, 48, 10, emptyList(), listOf("Atalanta", "St. Gallen", "Middlesbrough"), jersey = 9)
        ),
        "en2_norwich" to listOf(
            rp("Angus Gunn", Position.GK, 73, 28, "Scotland", 196, "RIGHT", 75, 210, 0, 0, emptyList(), listOf("Southampton", "Norwich City"), jersey = 1),
            rp("Marcelino Nunez", Position.CM, 73, 24, "Chile", 173, "RIGHT", 78, 175, 18, 22, emptyList(), listOf("Universidad Catolica", "Norwich City"), jersey = 26),
            rp("Borja Sainz", Position.LW, 75, 23, "Spain", 174, "RIGHT", 81, 130, 32, 14, emptyList(), listOf("Alaves", "Giresunspor", "Norwich City"), jersey = 7),
            rp("Josh Sargent", Position.ST, 74, 24, "USA", 185, "RIGHT", 79, 195, 58, 15, emptyList(), listOf("Werder Bremen", "Norwich City"), jersey = 9)
        ),
        "en3_morecambe" to listOf(
            rp("Stuart Moore", Position.GK, 58, 30, "England", 188, "RIGHT", 59, 180, 0, 0, emptyList(), listOf("Reading", "Blackpool", "Morecambe FC"), jersey = 1),
            rp("Rhys Williams", Position.CB, 61, 23, "England", 195, "RIGHT", 67, 90, 2, 1, emptyList(), listOf("Liverpool", "Swansea", "Morecambe FC"), jersey = 4),
            rp("Yann Songo'o", Position.CDM, 59, 32, "Cameroon", 184, "RIGHT", 59, 310, 12, 8, emptyList(), listOf("Plymouth", "Bradford", "Morecambe FC"), jersey = 6),
            rp("Hallam Hope", Position.ST, 58, 30, "Barbados", 180, "RIGHT", 59, 290, 56, 20, emptyList(), listOf("Carlisle", "Oldham", "Morecambe FC"), jersey = 9)
        ),
        "en3_accrington" to listOf(
            rp("Billy Crellin", Position.GK, 59, 24, "England", 190, "RIGHT", 65, 85, 0, 0, listOf("U17 World Cup"), listOf("Fleetwood", "Everton", "Accrington Stanley"), jersey = 1),
            rp("Farrend Rawson", Position.CB, 60, 28, "England", 191, "RIGHT", 61, 265, 11, 5, emptyList(), listOf("Forest Green", "Morecambe", "Accrington Stanley"), jersey = 5),
            rp("Shaun Whalley", Position.RW, 60, 37, "England", 175, "RIGHT", 60, 490, 74, 82, emptyList(), listOf("Shrewsbury", "Accrington Stanley"), jersey = 7),
            rp("Dara Costelloe", Position.ST, 59, 22, "Ireland", 181, "RIGHT", 68, 65, 12, 6, emptyList(), listOf("Burnley", "Accrington Stanley"), jersey = 11)
        ),
        "en3_harrogate" to listOf(
            rp("James Belshaw", Position.GK, 59, 34, "England", 185, "RIGHT", 59, 360, 0, 0, emptyList(), listOf("Bristol Rovers", "Harrogate Town"), jersey = 1),
            rp("Anthony O'Connor", Position.CB, 60, 32, "Ireland", 184, "RIGHT", 60, 410, 18, 9, emptyList(), listOf("Bradford City", "Morecambe", "Harrogate Town"), jersey = 6),
            rp("Matty Daly", Position.CAM, 60, 23, "England", 177, "RIGHT", 67, 130, 22, 16, emptyList(), listOf("Huddersfield", "Harrogate Town"), jersey = 10),
            rp("Jack Muldoon", Position.ST, 59, 35, "England", 182, "RIGHT", 59, 440, 89, 31, emptyList(), listOf("Lincoln City", "Harrogate Town"), jersey = 18)
        ),
        "en3_barrow" to listOf(
            rp("Paul Farman", Position.GK, 60, 35, "England", 186, "RIGHT", 60, 430, 0, 0, emptyList(), listOf("Lincoln City", "Stevenage", "Barrow AFC"), jersey = 1),
            rp("Theo Vassell", Position.CB, 60, 27, "England", 185, "RIGHT", 62, 220, 9, 4, emptyList(), listOf("Salford City", "Barrow AFC"), jersey = 4),
            rp("Robbie Gotts", Position.CM, 61, 25, "England", 174, "RIGHT", 66, 165, 11, 22, emptyList(), listOf("Leeds United", "Barrow AFC"), jersey = 15),
            rp("Dom Telford", Position.ST, 61, 28, "England", 175, "RIGHT", 62, 275, 76, 19, listOf("League Two Golden Boot"), listOf("Newport County", "Crawley", "Barrow AFC"), jersey = 9)
        ),
        "en3_newport" to listOf(
            rp("Nick Townsend", Position.GK, 59, 30, "Antigua", 191, "RIGHT", 60, 245, 0, 0, emptyList(), listOf("Barnsley", "Newport County"), jersey = 1),
            rp("Kyle Jameson", Position.CB, 58, 26, "England", 188, "LEFT", 61, 145, 5, 2, emptyList(), listOf("Oldham", "Tranmere", "Newport County"), jersey = 4),
            rp("Aaron Wildig", Position.CM, 60, 32, "England", 178, "RIGHT", 60, 380, 46, 39, emptyList(), listOf("Morecambe", "Newport County"), jersey = 8),
            rp("Courtney Baker-Richardson", Position.ST, 59, 29, "England", 188, "RIGHT", 60, 210, 52, 12, emptyList(), listOf("Swansea", "Crewe", "Newport County"), jersey = 9)
        ),
        "en3_carlisle" to listOf(
            rp("Gabriel Breeze", Position.GK, 58, 21, "England", 189, "RIGHT", 68, 45, 0, 0, emptyList(), listOf("Carlisle United"), jersey = 13),
            rp("Sam Lavelle", Position.CB, 60, 28, "Scotland", 185, "RIGHT", 61, 280, 14, 6, emptyList(), listOf("Morecambe", "Charlton", "Carlisle United"), jersey = 5),
            rp("Callum Guy", Position.CM, 60, 28, "England", 174, "RIGHT", 62, 235, 9, 28, emptyList(), listOf("Blackpool", "Carlisle United"), jersey = 8),
            rp("Charlie Wyke", Position.ST, 62, 32, "England", 188, "RIGHT", 62, 365, 118, 24, emptyList(), listOf("Sunderland", "Wigan", "Carlisle United"), jersey = 9)
        ),

        // ==================== SPAIN (LA LIGA, SEGUNDA, PRIMERA FED) ====================
        "es_rma" to listOf(
            rp("Thibaut Courtois", Position.GK, 89, 32, "Belgium", 200, "LEFT", 89, 520, 0, 0, listOf("2x Champions League", "Yashin Trophy", "Premier League", "La Liga"), listOf("Genk", "Atletico Madrid", "Chelsea", "Real Madrid"), jersey = 1),
            rp("Andriy Lunin", Position.GK, 81, 25, "Ukraine", 191, "RIGHT", 85, 110, 0, 0, listOf("Champions League", "La Liga"), listOf("Leganes", "Real Madrid"), jersey = 13),
            rp("Dani Carvajal", Position.RB, 86, 32, "Spain", 173, "RIGHT", 86, 480, 16, 68, listOf("6x Champions League", "Euro 2024"), listOf("Bayer Leverkusen", "Real Madrid"), jersey = 2),
            rp("Antonio Rudiger", Position.CB, 88, 31, "Germany", 190, "RIGHT", 88, 430, 21, 9, listOf("2x Champions League", "La Liga"), listOf("Stuttgart", "AS Roma", "Chelsea", "Real Madrid"), jersey = 22),
            rp("Eder Militao", Position.CB, 85, 26, "Brazil", 186, "RIGHT", 87, 235, 14, 7, listOf("2x Champions League", "Copa America"), listOf("Sao Paulo", "FC Porto", "Real Madrid"), jersey = 3),
            rp("Ferland Mendy", Position.LB, 82, 29, "France", 180, "LEFT", 82, 275, 7, 14, listOf("2x Champions League"), listOf("Lyon", "Real Madrid"), jersey = 23),
            rp("Federico Valverde", Position.CM, 88, 26, "Uruguay", 182, "RIGHT", 90, 310, 32, 34, listOf("2x Champions League", "3x La Liga"), listOf("Penarol", "Real Madrid"), jersey = 8),
            rp("Aurelien Tchouameni", Position.CDM, 85, 24, "France", 188, "RIGHT", 88, 225, 10, 11, listOf("Champions League"), listOf("Bordeaux", "Monaco", "Real Madrid"), jersey = 14),
            rp("Eduardo Camavinga", Position.CM, 84, 22, "France", 182, "LEFT", 89, 220, 6, 14, listOf("2x Champions League"), listOf("Rennes", "Real Madrid"), wonder = true, jersey = 6),
            rp("Luka Modric", Position.CM, 85, 39, "Croatia", 172, "RIGHT", 85, 790, 88, 142, listOf("Ballon d'Or 2018", "6x Champions League"), listOf("Dinamo Zagreb", "Tottenham", "Real Madrid"), contract = 1, jersey = 10),
            rp("Jude Bellingham", Position.CAM, 90, 21, "England", 186, "RIGHT", 94, 245, 68, 42, listOf("Golden Boy", "Kopa Trophy", "Champions League", "La Liga POTY"), listOf("Birmingham City", "Borussia Dortmund", "Real Madrid"), wonder = true, jersey = 5),
            rp("Arda Guler", Position.CAM, 80, 19, "Turkey", 175, "LEFT", 89, 85, 16, 14, listOf("Champions League"), listOf("Fenerbahce", "Real Madrid"), wonder = true, jersey = 15),
            rp("Rodrygo", Position.RW, 86, 23, "Brazil", 174, "RIGHT", 89, 275, 72, 46, listOf("2x Champions League"), listOf("Santos", "Real Madrid"), jersey = 11),
            rp("Vinicius Junior", Position.LW, 91, 24, "Brazil", 176, "RIGHT", 93, 330, 112, 82, listOf("FIFA The Best 2024", "2x Champions League"), listOf("Flamengo", "Real Madrid"), jersey = 7),
            rp("Kylian Mbappe", Position.ST, 92, 26, "France", 178, "RIGHT", 94, 415, 315, 134, listOf("FIFA World Cup", "World Cup Golden Boot", "7x Ligue 1"), listOf("AS Monaco", "Paris Saint-Germain", "Real Madrid"), jersey = 9),
            rp("Endrick", Position.ST, 79, 18, "Brazil", 173, "LEFT", 90, 95, 28, 6, listOf("2x Brasileirao"), listOf("Palmeiras", "Real Madrid"), wonder = true, jersey = 16)
        ),
        "es_fcb" to listOf(
            rp("Marc-Andre ter Stegen", Position.GK, 88, 32, "Germany", 187, "RIGHT", 88, 530, 0, 2, listOf("Champions League", "5x La Liga"), listOf("Gladbach", "FC Barcelona"), jersey = 1),
            rp("Jules Kounde", Position.RB, 85, 26, "France", 180, "RIGHT", 87, 305, 14, 18, listOf("Europa League", "La Liga"), listOf("Bordeaux", "Sevilla", "FC Barcelona"), jersey = 23),
            rp("Ronald Araujo", Position.CB, 86, 25, "Uruguay", 192, "RIGHT", 88, 195, 10, 6, listOf("La Liga"), listOf("Boston River", "FC Barcelona"), jersey = 4),
            rp("Pau Cubarsi", Position.CB, 82, 17, "Spain", 184, "RIGHT", 91, 52, 0, 2, listOf("Olympic Gold"), listOf("FC Barcelona"), wonder = true, jersey = 2),
            rp("Alejandro Balde", Position.LB, 82, 21, "Spain", 175, "LEFT", 87, 105, 2, 12, listOf("La Liga"), listOf("FC Barcelona"), wonder = true, jersey = 3),
            rp("Pedri", Position.CM, 87, 22, "Spain", 174, "RIGHT", 91, 210, 26, 24, listOf("Golden Boy", "Kopa Trophy", "Euro 2024"), listOf("Las Palmas", "FC Barcelona"), wonder = true, jersey = 8),
            rp("Gavi", Position.CM, 84, 20, "Spain", 173, "RIGHT", 89, 145, 9, 16, listOf("Golden Boy", "Kopa Trophy", "Nations League"), listOf("FC Barcelona"), wonder = true, jersey = 6),
            rp("Frenkie de Jong", Position.CM, 86, 27, "Netherlands", 181, "RIGHT", 87, 320, 22, 32, listOf("Eredivisie", "La Liga"), listOf("Ajax", "FC Barcelona"), jersey = 21),
            rp("Dani Olmo", Position.CAM, 85, 26, "Spain", 179, "RIGHT", 86, 275, 62, 48, listOf("Euro 2024 Top Scorer", "2x DFB-Pokal"), listOf("Dinamo Zagreb", "RB Leipzig", "FC Barcelona"), jersey = 20),
            rp("Lamine Yamal", Position.RW, 87, 17, "Spain", 180, "LEFT", 95, 85, 18, 25, listOf("Golden Boy 2024", "Kopa Trophy 2024", "Euro 2024"), listOf("FC Barcelona"), wonder = true, jersey = 19),
            rp("Raphinha", Position.LW, 86, 28, "Brazil", 176, "LEFT", 87, 340, 94, 72, listOf("La Liga"), listOf("Sporting CP", "Leeds United", "FC Barcelona"), jersey = 11),
            rp("Robert Lewandowski", Position.ST, 88, 36, "Poland", 185, "RIGHT", 88, 760, 588, 142, listOf("2x FIFA The Best", "2x European Golden Shoe", "Champions League"), listOf("Borussia Dortmund", "Bayern Munich", "FC Barcelona"), jersey = 9),
            rp("Fermin Lopez", Position.CAM, 80, 21, "Spain", 174, "RIGHT", 85, 75, 16, 6, listOf("Euro 2024", "Olympic Gold"), listOf("FC Barcelona"), jersey = 16)
        ),
        "es_atm" to listOf(
            rp("Jan Oblak", Position.GK, 88, 31, "Slovenia", 188, "RIGHT", 88, 490, 0, 0, listOf("5x Zamora Trophy", "La Liga"), listOf("Benfica", "Atletico Madrid"), jersey = 13),
            rp("Jose Maria Gimenez", Position.CB, 83, 29, "Uruguay", 185, "RIGHT", 84, 340, 14, 10, listOf("La Liga", "Europa League"), listOf("Atletico Madrid"), jersey = 2),
            rp("Marcos Llorente", Position.RB, 83, 29, "Spain", 184, "RIGHT", 83, 330, 38, 36, listOf("Champions League", "La Liga"), listOf("Real Madrid", "Atletico Madrid"), jersey = 14),
            rp("Rodrigo De Paul", Position.CM, 84, 30, "Argentina", 180, "RIGHT", 84, 385, 39, 54, listOf("FIFA World Cup", "2x Copa America"), listOf("Valencia", "Udinese", "Atletico Madrid"), jersey = 5),
            rp("Pablo Barrios", Position.CM, 79, 21, "Spain", 181, "RIGHT", 86, 80, 4, 6, listOf("Olympic Gold"), listOf("Atletico Madrid"), wonder = true, jersey = 8),
            rp("Antoine Griezmann", Position.CAM, 87, 33, "France", 176, "LEFT", 87, 680, 278, 124, listOf("FIFA World Cup", "Atletico All-Time Top Scorer"), listOf("Real Sociedad", "FC Barcelona", "Atletico Madrid"), jersey = 7),
            rp("Julian Alvarez", Position.ST, 86, 24, "Argentina", 170, "RIGHT", 89, 265, 110, 46, listOf("FIFA World Cup", "2x Copa America", "Champions League"), listOf("River Plate", "Manchester City", "Atletico Madrid"), jersey = 19),
            rp("Alexander Sorloth", Position.ST, 82, 29, "Norway", 195, "LEFT", 83, 335, 128, 32, listOf("Super Lig Golden Boot"), listOf("Crystal Palace", "Real Sociedad", "Villarreal", "Atletico Madrid"), jersey = 9)
        ),
        "es_ath" to listOf(
            rp("Unai Simon", Position.GK, 84, 27, "Spain", 190, "RIGHT", 85, 220, 0, 0, listOf("Euro 2024", "Zamora Trophy"), listOf("Athletic Club"), jersey = 1),
            rp("Dani Vivian", Position.CB, 82, 25, "Spain", 184, "RIGHT", 85, 155, 6, 3, listOf("Euro 2024", "Copa del Rey"), listOf("Mirandes", "Athletic Club"), jersey = 3),
            rp("Oihan Sancet", Position.CAM, 82, 24, "Spain", 188, "RIGHT", 86, 175, 36, 18, listOf("Copa del Rey"), listOf("Athletic Club"), jersey = 8),
            rp("Inaki Williams", Position.RW, 82, 30, "Ghana", 186, "RIGHT", 82, 445, 108, 62, listOf("Copa del Rey"), listOf("Athletic Club"), jersey = 9),
            rp("Nico Williams", Position.LW, 86, 22, "Spain", 181, "RIGHT", 90, 155, 29, 34, listOf("Euro 2024 Final MVP", "Copa del Rey"), listOf("Athletic Club"), wonder = true, jersey = 10)
        ),
        "es_rso" to listOf(
            rp("Alex Remiro", Position.GK, 83, 29, "Spain", 191, "RIGHT", 83, 255, 0, 0, listOf("Euro 2024", "Copa del Rey"), listOf("Athletic Club", "Real Sociedad"), jersey = 1),
            rp("Martin Zubimendi", Position.CDM, 85, 25, "Spain", 181, "RIGHT", 88, 225, 11, 10, listOf("Euro 2024", "Copa del Rey"), listOf("Real Sociedad"), jersey = 4),
            rp("Takefusa Kubo", Position.RW, 82, 23, "Japan", 173, "LEFT", 86, 210, 34, 28, emptyList(), listOf("Mallorca", "Villarreal", "Real Sociedad"), jersey = 14),
            rp("Mikel Oyarzabal", Position.ST, 82, 27, "Spain", 181, "LEFT", 83, 370, 104, 54, listOf("Euro 2024 Final Winner", "Copa del Rey"), listOf("Real Sociedad"), jersey = 10)
        ),
        "es_vil" to listOf(
            rp("Alex Baena", Position.CAM, 83, 23, "Spain", 174, "RIGHT", 87, 165, 26, 38, listOf("Euro 2024", "Olympic Gold"), listOf("Girona", "Villarreal CF"), jersey = 16),
            rp("Gerard Moreno", Position.ST, 82, 32, "Spain", 180, "LEFT", 82, 415, 152, 48, listOf("Europa League"), listOf("Espanyol", "Villarreal CF"), jersey = 7),
            rp("Ayoze Perez", Position.ST, 81, 31, "Spain", 178, "RIGHT", 81, 380, 102, 36, listOf("Euro 2024", "FA Cup"), listOf("Newcastle", "Leicester City", "Real Betis", "Villarreal CF"), jersey = 22)
        ),
        "es_bet" to listOf(
            rp("Isco", Position.CAM, 84, 32, "Spain", 176, "RIGHT", 84, 520, 82, 86, listOf("5x Champions League", "Golden Boy"), listOf("Malaga", "Real Madrid", "Sevilla", "Real Betis"), jersey = 22),
            rp("Giovani Lo Celso", Position.CAM, 82, 28, "Argentina", 177, "LEFT", 83, 305, 42, 46, listOf("2x Copa America"), listOf("PSG", "Tottenham", "Villarreal", "Real Betis"), jersey = 20),
            rp("Johnny Cardoso", Position.CDM, 79, 23, "USA", 186, "RIGHT", 84, 175, 11, 8, emptyList(), listOf("Internacional", "Real Betis"), jersey = 4)
        ),
        "es_sev" to listOf(
            rp("Loic Bade", Position.CB, 80, 24, "France", 191, "RIGHT", 85, 145, 4, 3, listOf("Europa League", "Olympic Silver"), listOf("Lens", "Rennes", "Sevilla FC"), jersey = 22),
            rp("Dodi Lukebakio", Position.RW, 80, 27, "Belgium", 187, "LEFT", 81, 270, 68, 34, emptyList(), listOf("Hertha BSC", "Wolfsburg", "Sevilla FC"), jersey = 11),
            rp("Isaac Romero", Position.ST, 76, 24, "Spain", 183, "LEFT", 81, 65, 16, 7, emptyList(), listOf("Sevilla FC"), jersey = 7)
        ),
        "es2_lev" to listOf(
            rp("Andres Fernandez", Position.GK, 73, 37, "Spain", 189, "RIGHT", 73, 355, 0, 0, listOf("Europa League"), listOf("Osasuna", "Villarreal", "Levante UD"), jersey = 1),
            rp("Giorgi Kochorashvili", Position.CM, 74, 25, "Georgia", 179, "RIGHT", 79, 130, 14, 11, emptyList(), listOf("Levante UD"), jersey = 6),
            rp("Jose Luis Morales", Position.ST, 74, 37, "Spain", 180, "RIGHT", 74, 460, 128, 52, emptyList(), listOf("Villarreal", "Levante UD"), jersey = 11)
        ),
        "es2_zar" to listOf(
            rp("Gaetan Poussin", Position.GK, 70, 25, "France", 184, "RIGHT", 74, 135, 0, 0, emptyList(), listOf("Bordeaux", "Real Zaragoza"), jersey = 1),
            rp("Keidi Bare", Position.CDM, 72, 27, "Albania", 174, "RIGHT", 74, 210, 6, 11, emptyList(), listOf("Espanyol", "Real Zaragoza"), jersey = 8),
            rp("Mario Soberon", Position.ST, 71, 27, "Spain", 179, "RIGHT", 73, 185, 46, 12, emptyList(), listOf("Eldense", "Real Zaragoza"), jersey = 18)
        ),
        "es2_mal" to listOf(
            rp("Alfonso Herrero", Position.GK, 73, 30, "Spain", 183, "RIGHT", 74, 225, 0, 0, emptyList(), listOf("Real Oviedo", "Malaga CF"), jersey = 1),
            rp("Antonito Cordero", Position.LW, 70, 18, "Spain", 178, "RIGHT", 82, 35, 8, 6, emptyList(), listOf("Malaga CF"), wonder = true, jersey = 26),
            rp("Dioni Villalba", Position.ST, 70, 34, "Spain", 179, "RIGHT", 70, 390, 115, 22, emptyList(), listOf("Atletico Baleares", "Malaga CF"), jersey = 17)
        ),
        "es2_elc" to listOf(
            rp("Matias Dituro", Position.GK, 73, 37, "Argentina", 191, "RIGHT", 73, 340, 0, 0, listOf("Chilean Primera"), listOf("Universidad Catolica", "Celta Vigo", "Elche CF"), jersey = 1),
            rp("Nico Castro", Position.CAM, 74, 24, "Argentina", 181, "RIGHT", 80, 130, 18, 19, emptyList(), listOf("Newell's Old Boys", "Genk", "Elche CF"), jersey = 8),
            rp("Agustin Alvarez", Position.ST, 72, 23, "Uruguay", 180, "RIGHT", 79, 125, 36, 10, listOf("Copa Sudamericana Top Scorer"), listOf("Penarol", "Sassuolo", "Elche CF"), jersey = 19)
        ),
        "es3_herc" to listOf(
            rp("Carlos Abad", Position.GK, 62, 29, "Spain", 193, "RIGHT", 63, 195, 0, 0, emptyList(), listOf("Tenerife", "Deportivo", "Hercules CF"), jersey = 1),
            rp("Josema Gomez", Position.CB, 61, 28, "Spain", 184, "LEFT", 62, 210, 6, 3, emptyList(), listOf("Elche", "Leganes", "Hercules CF"), jersey = 4),
            rp("Oriol Soldevila", Position.CAM, 62, 23, "Spain", 179, "RIGHT", 69, 95, 18, 11, emptyList(), listOf("Birmingham City", "Intercity", "Hercules CF"), jersey = 10)
        ),
        "es3_alco" to listOf(
            rp("Jaume Valens", Position.GK, 60, 28, "Spain", 187, "RIGHT", 61, 150, 0, 0, emptyList(), listOf("Mallorca", "CD Alcoyano"), jersey = 1),
            rp("Primi Ferriz", Position.CB, 59, 28, "Spain", 185, "RIGHT", 60, 220, 8, 2, emptyList(), listOf("Elche", "CD Alcoyano"), jersey = 5),
            rp("Mario Losada", Position.ST, 60, 27, "Spain", 184, "RIGHT", 62, 165, 38, 9, emptyList(), listOf("Unionistas", "CD Alcoyano"), jersey = 9)
        ),
        "es3_merida" to listOf(
            rp("Juanpa Palomares", Position.GK, 59, 28, "Spain", 186, "RIGHT", 60, 175, 0, 0, emptyList(), listOf("AD Merida"), jersey = 1),
            rp("Mateo Prevedini", Position.CDM, 59, 24, "Argentina", 181, "RIGHT", 64, 90, 4, 6, emptyList(), listOf("AD Merida"), jersey = 6),
            rp("Carlos Doncel", Position.LW, 60, 27, "Spain", 177, "LEFT", 62, 195, 28, 22, emptyList(), listOf("Deportivo", "SD Logrones", "AD Merida"), jersey = 11)
        ),
        "es3_segov" to listOf(
            rp("Pablo Carmona", Position.GK, 58, 26, "Spain", 185, "RIGHT", 60, 130, 0, 0, emptyList(), listOf("Gimnastica Segoviana"), jersey = 1),
            rp("Javi Borrego", Position.LW, 59, 28, "Spain", 176, "RIGHT", 60, 210, 34, 18, emptyList(), listOf("Gimnastica Segoviana"), jersey = 11),
            rp("Davo Fernandez", Position.ST, 59, 25, "Spain", 182, "RIGHT", 63, 115, 29, 8, emptyList(), listOf("Gimnastica Segoviana"), jersey = 9)
        ),

        // ==================== ITALY (SERIE A, B, C) ====================
        "it_int" to listOf(
            rp("Yann Sommer", Position.GK, 86, 35, "Switzerland", 183, "RIGHT", 86, 610, 0, 0, listOf("Bundesliga", "Serie A"), listOf("FC Basel", "Gladbach", "Bayern Munich", "Inter Milan"), jersey = 1),
            rp("Alessandro Bastoni", Position.CB, 87, 25, "Italy", 190, "LEFT", 90, 260, 8, 21, listOf("2x Serie A", "Euro 2020"), listOf("Atalanta", "Inter Milan"), jersey = 95),
            rp("Federico Dimarco", Position.LB, 85, 27, "Italy", 175, "LEFT", 86, 240, 24, 38, listOf("Serie A", "2x Coppa Italia"), listOf("Verona", "Inter Milan"), jersey = 32),
            rp("Nicolo Barella", Position.CM, 87, 27, "Italy", 175, "RIGHT", 88, 345, 34, 58, listOf("2x Serie A", "Euro 2020"), listOf("Cagliari", "Inter Milan"), jersey = 23),
            rp("Hakan Calhanoglu", Position.CDM, 86, 30, "Turkey", 178, "RIGHT", 86, 480, 96, 102, listOf("Serie A", "2x Coppa Italia"), listOf("Bayer Leverkusen", "AC Milan", "Inter Milan"), jersey = 20),
            rp("Marcus Thuram", Position.ST, 84, 27, "France", 192, "RIGHT", 86, 305, 86, 46, listOf("Serie A"), listOf("Sochaux", "Gladbach", "Inter Milan"), jersey = 9),
            rp("Lautaro Martinez", Position.ST, 89, 27, "Argentina", 174, "RIGHT", 90, 385, 178, 49, listOf("FIFA World Cup", "2x Copa America", "2x Serie A", "Capocannoniere"), listOf("Racing Club", "Inter Milan"), jersey = 10)
        ),
        "it_mil" to listOf(
            rp("Mike Maignan", Position.GK, 87, 29, "France", 191, "RIGHT", 88, 340, 0, 2, listOf("Ligue 1", "Serie A"), listOf("Lille", "AC Milan"), jersey = 16),
            rp("Theo Hernandez", Position.LB, 87, 27, "France", 184, "LEFT", 88, 330, 36, 46, listOf("Serie A", "Nations League"), listOf("Real Madrid", "AC Milan"), jersey = 19),
            rp("Fikayo Tomori", Position.CB, 82, 26, "England", 185, "RIGHT", 84, 255, 11, 4, listOf("Serie A"), listOf("Chelsea", "AC Milan"), jersey = 23),
            rp("Tijjani Reijnders", Position.CM, 84, 26, "Netherlands", 185, "RIGHT", 86, 235, 32, 24, emptyList(), listOf("AZ Alkmaar", "AC Milan"), jersey = 14),
            rp("Christian Pulisic", Position.RW, 84, 26, "USA", 177, "RIGHT", 85, 345, 78, 56, listOf("Champions League"), listOf("Borussia Dortmund", "Chelsea", "AC Milan"), jersey = 11),
            rp("Rafael Leao", Position.LW, 86, 25, "Portugal", 188, "RIGHT", 89, 275, 76, 62, listOf("Serie A MVP"), listOf("Sporting CP", "Lille", "AC Milan"), jersey = 10),
            rp("Alvaro Morata", Position.ST, 82, 32, "Spain", 189, "RIGHT", 82, 540, 198, 68, listOf("Euro 2024", "2x Champions League", "2x Serie A"), listOf("Real Madrid", "Juventus", "Atletico Madrid", "AC Milan"), jersey = 7)
        ),
        "it_juv" to listOf(
            rp("Michele Di Gregorio", Position.GK, 81, 27, "Italy", 187, "RIGHT", 84, 185, 0, 0, listOf("Serie A Best GK"), listOf("Monza", "Juventus FC"), jersey = 29),
            rp("Bremer", Position.CB, 86, 27, "Brazil", 188, "RIGHT", 87, 245, 22, 5, listOf("Serie A Best Defender"), listOf("Torino", "Juventus FC"), jersey = 3),
            rp("Andrea Cambiaso", Position.LB, 82, 24, "Italy", 182, "LEFT", 86, 155, 9, 16, listOf("Coppa Italia"), listOf("Genoa", "Bologna", "Juventus FC"), jersey = 27),
            rp("Teun Koopmeiners", Position.CAM, 83, 26, "Netherlands", 184, "LEFT", 85, 305, 74, 34, listOf("Europa League"), listOf("AZ Alkmaar", "Atalanta", "Juventus FC"), jersey = 8),
            rp("Kenan Yildiz", Position.CAM, 81, 19, "Turkey", 185, "RIGHT", 89, 65, 14, 10, listOf("Coppa Italia"), listOf("Bayern Munich", "Juventus FC"), wonder = true, jersey = 10),
            rp("Dusan Vlahovic", Position.ST, 85, 24, "Serbia", 190, "LEFT", 88, 255, 114, 18, listOf("Coppa Italia"), listOf("Partizan", "Fiorentina", "Juventus FC"), jersey = 9)
        ),
        "it_nap" to listOf(
            rp("Alex Meret", Position.GK, 81, 27, "Italy", 190, "LEFT", 83, 215, 0, 0, listOf("Serie A", "Euro 2020"), listOf("SPAL", "SSC Napoli"), jersey = 1),
            rp("Giovanni Di Lorenzo", Position.RB, 82, 31, "Italy", 183, "RIGHT", 82, 375, 24, 38, listOf("Serie A", "Euro 2020"), listOf("Empoli", "SSC Napoli"), jersey = 22),
            rp("Stanislav Lobotka", Position.CDM, 83, 30, "Slovakia", 170, "RIGHT", 83, 330, 8, 16, listOf("Serie A"), listOf("Celta Vigo", "SSC Napoli"), jersey = 68),
            rp("Scott McTominay", Position.CM, 82, 28, "Scotland", 193, "RIGHT", 83, 275, 34, 12, listOf("FA Cup"), listOf("Manchester United", "SSC Napoli"), jersey = 8),
            rp("Khvicha Kvaratskhelia", Position.LW, 86, 23, "Georgia", 183, "RIGHT", 90, 215, 56, 48, listOf("Serie A MVP"), listOf("Rubin Kazan", "SSC Napoli"), jersey = 77),
            rp("Romelu Lukaku", Position.ST, 83, 31, "Belgium", 191, "LEFT", 83, 625, 308, 86, listOf("Serie A MVP", "FA Cup"), listOf("Chelsea", "Everton", "Man United", "Inter Milan", "SSC Napoli"), jersey = 11)
        ),
        "it_rom" to listOf(
            rp("Mile Svilar", Position.GK, 80, 25, "Serbia", 189, "RIGHT", 84, 105, 0, 0, emptyList(), listOf("Benfica", "AS Roma"), jersey = 99),
            rp("Gianluca Mancini", Position.CB, 81, 28, "Italy", 190, "RIGHT", 82, 280, 22, 9, listOf("Conference League"), listOf("Atalanta", "AS Roma"), jersey = 23),
            rp("Manu Kone", Position.CM, 80, 23, "France", 185, "RIGHT", 85, 165, 10, 7, listOf("Olympic Silver"), listOf("Toulouse", "Gladbach", "AS Roma"), jersey = 17),
            rp("Paulo Dybala", Position.CAM, 86, 31, "Argentina", 177, "LEFT", 86, 495, 178, 84, listOf("FIFA World Cup", "5x Serie A"), listOf("Palermo", "Juventus", "AS Roma"), jersey = 21),
            rp("Artem Dovbyk", Position.ST, 83, 27, "Ukraine", 189, "LEFT", 84, 240, 118, 28, listOf("Pichichi Trophy"), listOf("Dnipro-1", "Girona", "AS Roma"), jersey = 11)
        ),
        "it_laz" to listOf(
            rp("Ivan Provedel", Position.GK, 80, 30, "Italy", 194, "RIGHT", 80, 245, 1, 0, listOf("Serie A Best GK"), listOf("Spezia", "SS Lazio"), jersey = 94),
            rp("Alessio Romagnoli", Position.CB, 80, 29, "Italy", 185, "LEFT", 81, 355, 14, 6, listOf("Serie A"), listOf("AC Milan", "SS Lazio"), jersey = 13),
            rp("Nicolo Rovella", Position.CDM, 80, 23, "Italy", 179, "RIGHT", 85, 145, 3, 12, emptyList(), listOf("Genoa", "Monza", "SS Lazio"), jersey = 6),
            rp("Mattia Zaccagni", Position.LW, 82, 29, "Italy", 177, "RIGHT", 82, 295, 58, 42, emptyList(), listOf("Verona", "SS Lazio"), jersey = 10),
            rp("Valentin Castellanos", Position.ST, 80, 26, "Argentina", 178, "RIGHT", 82, 235, 92, 31, listOf("MLS Golden Boot"), listOf("NYCFC", "Girona", "SS Lazio"), jersey = 11)
        ),
        "it2_pal" to listOf(
            rp("Sebastiano Desplanches", Position.GK, 70, 21, "Italy", 187, "RIGHT", 79, 55, 0, 0, listOf("U20 World Cup Best GK"), listOf("Vicenza", "Palermo FC"), jersey = 1),
            rp("Filippo Ranocchia", Position.CM, 71, 23, "Italy", 181, "RIGHT", 77, 110, 11, 8, emptyList(), listOf("Juventus", "Empoli", "Palermo FC"), jersey = 10),
            rp("Matteo Brunori", Position.ST, 74, 30, "Italy", 180, "RIGHT", 74, 310, 122, 21, emptyList(), listOf("Juventus", "Palermo FC"), jersey = 9)
        ),
        "it2_sam" to listOf(
            rp("Simone Romagnoli", Position.CB, 71, 34, "Italy", 191, "RIGHT", 71, 410, 18, 6, emptyList(), listOf("Empoli", "Frosinone", "UC Sampdoria"), jersey = 5),
            rp("Simone Pafundi", Position.CAM, 72, 18, "Italy", 166, "LEFT", 84, 42, 6, 7, emptyList(), listOf("Udinese", "Lausanne", "UC Sampdoria"), wonder = true, jersey = 20),
            rp("Massimo Coda", Position.ST, 74, 36, "Italy", 184, "RIGHT", 74, 495, 188, 46, listOf("3x Serie B Top Scorer"), listOf("Lecce", "Genoa", "UC Sampdoria"), jersey = 9)
        ),
        "it2_pis" to listOf(
            rp("Adrian Semper", Position.GK, 72, 26, "Croatia", 194, "RIGHT", 76, 175, 0, 0, emptyList(), listOf("Genoa", "Como", "Pisa SC"), jersey = 47),
            rp("Matteo Tramoni", Position.LW, 73, 24, "France", 174, "RIGHT", 78, 130, 26, 18, emptyList(), listOf("Cagliari", "Pisa SC"), jersey = 11),
            rp("Nicholas Bonfanti", Position.ST, 71, 22, "Italy", 180, "LEFT", 78, 105, 32, 7, emptyList(), listOf("Inter Milan", "Modena", "Pisa SC"), jersey = 9)
        ),
        "it2_bar" to listOf(
            rp("Boris Radunovic", Position.GK, 71, 28, "Serbia", 194, "RIGHT", 73, 180, 0, 0, emptyList(), listOf("Atalanta", "Cagliari", "SSC Bari"), jersey = 1),
            rp("Mattia Maita", Position.CM, 70, 30, "Italy", 176, "RIGHT", 70, 320, 14, 24, emptyList(), listOf("Catanzaro", "SSC Bari"), jersey = 4),
            rp("Kevin Lasagna", Position.ST, 71, 32, "Italy", 186, "LEFT", 71, 355, 86, 24, emptyList(), listOf("Udinese", "Verona", "SSC Bari"), jersey = 15)
        ),
        "it3_pro" to listOf(
            rp("Matteo Rizzo", Position.GK, 58, 24, "Italy", 188, "RIGHT", 64, 75, 0, 0, emptyList(), listOf("Pro Vercelli"), jersey = 1),
            rp("Mattia Iotti", Position.CM, 60, 24, "Italy", 178, "RIGHT", 66, 130, 14, 18, emptyList(), listOf("Pro Vercelli"), jersey = 10),
            rp("Gianmario Comi", Position.ST, 60, 32, "Italy", 187, "RIGHT", 60, 350, 88, 16, emptyList(), listOf("AC Milan", "Pro Vercelli"), jersey = 9)
        ),
        "it3_foggia" to listOf(
            rp("Victor De Lucia", Position.GK, 59, 28, "Italy", 188, "RIGHT", 61, 145, 0, 0, emptyList(), listOf("Feralpisalo", "Calcio Foggia"), jersey = 1),
            rp("Michele Emmausso", Position.LW, 61, 27, "Italy", 175, "RIGHT", 64, 210, 44, 18, emptyList(), listOf("Messina", "Calcio Foggia"), jersey = 10),
            rp("Jacopo Murano", Position.ST, 60, 34, "Italy", 185, "RIGHT", 60, 360, 108, 19, listOf("Serie C Top Scorer"), listOf("Picerno", "Calcio Foggia"), jersey = 9)
        ),
        "it3_pont" to listOf(
            rp("Elia Tantalocchi", Position.GK, 56, 20, "Italy", 186, "RIGHT", 65, 35, 0, 0, emptyList(), listOf("Sampdoria", "US Pontedera"), jersey = 1),
            rp("Giacomo Corona", Position.ST, 58, 20, "Italy", 190, "RIGHT", 68, 48, 12, 3, emptyList(), listOf("Palermo", "US Pontedera"), jersey = 9)
        ),
        "it3_gub" to listOf(
            rp("Giacomo Venturi", Position.GK, 58, 32, "Italy", 186, "RIGHT", 58, 255, 0, 0, emptyList(), listOf("Reggiana", "AS Gubbio"), jersey = 1),
            rp("Christian Tommasini", Position.ST, 59, 26, "Italy", 183, "RIGHT", 63, 155, 32, 9, emptyList(), listOf("Pescara", "AS Gubbio"), jersey = 9)
        ),

        // ==================== GERMANY (BUNDESLIGA, 2. BUNDESLIGA, 3. LIGA) ====================
        "de_bay" to listOf(
            rp("Manuel Neuer", Position.GK, 87, 38, "Germany", 193, "RIGHT", 87, 740, 0, 1, listOf("FIFA World Cup", "2x Champions League", "11x Bundesliga"), listOf("Schalke 04", "Bayern Munich"), contract = 1, jersey = 1),
            rp("Dayot Upamecano", Position.CB, 84, 26, "France", 186, "RIGHT", 86, 265, 9, 6, listOf("2x Bundesliga"), listOf("RB Leipzig", "Bayern Munich"), jersey = 2),
            rp("Kim Min-jae", Position.CB, 85, 28, "South Korea", 190, "RIGHT", 86, 255, 9, 4, listOf("Serie A Best Defender"), listOf("Fenerbahce", "Napoli", "Bayern Munich"), jersey = 3),
            rp("Alphonso Davies", Position.LB, 84, 24, "Canada", 183, "LEFT", 87, 265, 16, 38, listOf("Champions League", "5x Bundesliga"), listOf("Vancouver", "Bayern Munich"), contract = 1, jersey = 19),
            rp("Joshua Kimmich", Position.CDM, 87, 29, "Germany", 177, "RIGHT", 87, 470, 44, 114, listOf("Champions League", "8x Bundesliga"), listOf("RB Leipzig", "Bayern Munich"), contract = 1, jersey = 6),
            rp("Aleksandar Pavlovic", Position.CDM, 81, 20, "Germany", 188, "RIGHT", 88, 55, 4, 5, emptyList(), listOf("Bayern Munich"), wonder = true, jersey = 45),
            rp("Jamal Musiala", Position.CAM, 89, 21, "Germany", 184, "RIGHT", 93, 185, 56, 36, listOf("Champions League", "4x Bundesliga"), listOf("Chelsea", "Bayern Munich"), wonder = true, jersey = 42),
            rp("Michael Olise", Position.RW, 84, 23, "France", 184, "LEFT", 88, 165, 34, 38, listOf("Olympic Silver"), listOf("Reading", "Crystal Palace", "Bayern Munich"), jersey = 17),
            rp("Leroy Sane", Position.RW, 84, 28, "Germany", 183, "LEFT", 84, 410, 112, 98, listOf("2x Premier League", "3x Bundesliga"), listOf("Schalke 04", "Man City", "Bayern Munich"), contract = 1, jersey = 10),
            rp("Harry Kane", Position.ST, 90, 31, "England", 188, "RIGHT", 90, 560, 375, 94, listOf("European Golden Shoe", "3x PL Golden Boot", "World Cup Golden Boot"), listOf("Tottenham", "Bayern Munich"), jersey = 9)
        ),
        "de_bvb" to listOf(
            rp("Gregor Kobel", Position.GK, 87, 27, "Switzerland", 195, "RIGHT", 88, 225, 0, 0, listOf("DFB-Pokal"), listOf("Stuttgart", "Borussia Dortmund"), jersey = 1),
            rp("Nico Schlotterbeck", Position.CB, 84, 25, "Germany", 191, "LEFT", 87, 195, 11, 9, emptyList(), listOf("Freiburg", "Borussia Dortmund"), jersey = 4),
            rp("Julian Brandt", Position.CAM, 84, 28, "Germany", 185, "RIGHT", 84, 415, 76, 84, listOf("DFB-Pokal"), listOf("Bayer Leverkusen", "Borussia Dortmund"), jersey = 10),
            rp("Karim Adeyemi", Position.LW, 80, 22, "Germany", 180, "LEFT", 85, 175, 48, 26, listOf("UEFA U21 Euro"), listOf("RB Salzburg", "Borussia Dortmund"), jersey = 27),
            rp("Jamie Gittens", Position.LW, 81, 20, "England", 178, "RIGHT", 88, 80, 17, 11, emptyList(), listOf("Borussia Dortmund"), wonder = true, jersey = 43),
            rp("Serhou Guirassy", Position.ST, 85, 28, "Guinea", 187, "RIGHT", 85, 275, 128, 24, emptyList(), listOf("Rennes", "Stuttgart", "Borussia Dortmund"), jersey = 9)
        ),
        "de_lev" to listOf(
            rp("Lukas Hradecky", Position.GK, 82, 35, "Finland", 192, "RIGHT", 82, 460, 0, 0, listOf("Bundesliga Invincibles", "2x DFB-Pokal"), listOf("Eintracht Frankfurt", "Bayer Leverkusen"), jersey = 1),
            rp("Jonathan Tah", Position.CB, 85, 28, "Germany", 195, "RIGHT", 85, 395, 16, 12, listOf("Bundesliga Invincibles"), listOf("Hamburg", "Bayer Leverkusen"), contract = 1, jersey = 4),
            rp("Jeremie Frimpong", Position.RB, 85, 24, "Netherlands", 172, "RIGHT", 87, 205, 29, 44, listOf("Bundesliga Invincibles"), listOf("Celtic", "Bayer Leverkusen"), jersey = 30),
            rp("Alex Grimaldo", Position.LB, 86, 29, "Spain", 171, "LEFT", 86, 390, 38, 86, listOf("Euro 2024", "Bundesliga Invincibles"), listOf("Benfica", "Bayer Leverkusen"), jersey = 20),
            rp("Granit Xhaka", Position.CDM, 86, 32, "Switzerland", 186, "LEFT", 86, 520, 44, 52, listOf("Bundesliga Invincibles", "2x FA Cup"), listOf("Gladbach", "Arsenal", "Bayer Leverkusen"), jersey = 34),
            rp("Florian Wirtz", Position.CAM, 89, 21, "Germany", 177, "RIGHT", 93, 175, 52, 54, listOf("Bundesliga Player of Year", "Bundesliga Invincibles"), listOf("Bayer Leverkusen"), wonder = true, jersey = 10),
            rp("Victor Boniface", Position.ST, 83, 23, "Nigeria", 190, "RIGHT", 87, 145, 62, 24, listOf("Bundesliga Invincibles"), listOf("Bodo/Glimt", "Union SG", "Bayer Leverkusen"), jersey = 22)
        ),
        "de_rbl" to listOf(
            rp("Peter Gulacsi", Position.GK, 82, 34, "Hungary", 191, "RIGHT", 82, 410, 0, 0, listOf("2x DFB-Pokal"), listOf("RB Salzburg", "RB Leipzig"), jersey = 1),
            rp("Castello Lukeba", Position.CB, 81, 21, "France", 184, "LEFT", 87, 130, 4, 2, listOf("Olympic Silver"), listOf("Lyon", "RB Leipzig"), wonder = true, jersey = 23),
            rp("Xavi Simons", Position.CAM, 85, 21, "Netherlands", 179, "RIGHT", 90, 155, 42, 38, listOf("Eredivisie Top Scorer"), listOf("PSG", "PSV Eindhoven", "RB Leipzig"), wonder = true, jersey = 10),
            rp("Benjamin Sesko", Position.ST, 82, 21, "Slovenia", 195, "RIGHT", 88, 170, 68, 14, listOf("Austrian Bundesliga"), listOf("RB Salzburg", "RB Leipzig"), wonder = true, jersey = 30),
            rp("Lois Openda", Position.ST, 84, 24, "Belgium", 177, "RIGHT", 87, 225, 102, 26, emptyList(), listOf("Vitesse", "Lens", "RB Leipzig"), jersey = 11)
        ),
        "de_stu" to listOf(
            rp("Alexander Nubel", Position.GK, 80, 28, "Germany", 193, "RIGHT", 82, 205, 0, 0, listOf("Champions League"), listOf("Schalke 04", "Monaco", "VfB Stuttgart"), jersey = 33),
            rp("Angelo Stiller", Position.CDM, 81, 23, "Germany", 183, "LEFT", 85, 135, 7, 18, emptyList(), listOf("Hoffenheim", "VfB Stuttgart"), jersey = 6),
            rp("Enzo Millot", Position.CAM, 80, 22, "France", 175, "LEFT", 85, 105, 18, 16, listOf("Olympic Silver"), listOf("Monaco", "VfB Stuttgart"), jersey = 8),
            rp("Deniz Undav", Position.ST, 81, 28, "Germany", 179, "RIGHT", 82, 245, 114, 34, emptyList(), listOf("Union SG", "Brighton", "VfB Stuttgart"), jersey = 26)
        ),
        "de_fra" to listOf(
            rp("Kevin Trapp", Position.GK, 80, 34, "Germany", 189, "RIGHT", 80, 480, 0, 0, listOf("Europa League"), listOf("PSG", "Eintracht Frankfurt"), jersey = 1),
            rp("Hugo Larsson", Position.CM, 78, 20, "Sweden", 187, "RIGHT", 86, 85, 8, 6, emptyList(), listOf("Malmo FF", "Eintracht Frankfurt"), wonder = true, jersey = 16),
            rp("Hugo Ekitike", Position.ST, 80, 22, "France", 189, "RIGHT", 85, 105, 32, 14, listOf("Ligue 1"), listOf("Reims", "PSG", "Eintracht Frankfurt"), jersey = 11),
            rp("Omar Marmoush", Position.ST, 85, 25, "Egypt", 183, "RIGHT", 88, 195, 74, 31, listOf("Bundesliga Player of Month"), listOf("Wadi Degla", "Wolfsburg", "Eintracht Frankfurt"), jersey = 7)
        ),
        "de2_hsv" to listOf(
            rp("Daniel Heuer Fernandes", Position.GK, 72, 32, "Portugal", 188, "RIGHT", 72, 260, 0, 0, emptyList(), listOf("Darmstadt", "Hamburger SV"), jersey = 1),
            rp("Ludovit Reis", Position.CM, 74, 24, "Netherlands", 178, "RIGHT", 79, 175, 18, 16, emptyList(), listOf("Barcelona B", "Hamburger SV"), jersey = 14),
            rp("Robert Glatzel", Position.ST, 75, 30, "Germany", 193, "RIGHT", 75, 285, 118, 22, listOf("2. Bundesliga Golden Boot"), listOf("Cardiff", "Hamburger SV"), jersey = 9)
        ),
        "de2_sch" to listOf(
            rp("Justin Heekeren", Position.GK, 68, 24, "Germany", 192, "RIGHT", 74, 65, 0, 0, emptyList(), listOf("FC Schalke 04"), jersey = 28),
            rp("Paul Seguin", Position.CM, 71, 29, "Germany", 186, "RIGHT", 71, 265, 18, 28, emptyList(), listOf("Greuther Furth", "Union Berlin", "FC Schalke 04"), jersey = 7),
            rp("Kenan Karaman", Position.CAM, 73, 30, "Turkey", 189, "RIGHT", 73, 295, 68, 32, emptyList(), listOf("Fortuna Dusseldorf", "Besiktas", "FC Schalke 04"), jersey = 19),
            rp("Moussa Sylla", Position.ST, 73, 25, "Mali", 181, "RIGHT", 79, 145, 42, 14, emptyList(), listOf("Monaco", "Pau FC", "FC Schalke 04"), jersey = 9)
        ),
        "de2_kol" to listOf(
            rp("Marvin Schwabe", Position.GK, 75, 29, "Germany", 190, "RIGHT", 76, 260, 0, 0, listOf("Danish Superliga"), listOf("Brondby", "1. FC Koln"), jersey = 1),
            rp("Eric Martel", Position.CDM, 74, 22, "Germany", 188, "RIGHT", 81, 130, 8, 6, emptyList(), listOf("Austria Wien", "1. FC Koln"), jersey = 6),
            rp("Tim Lemperle", Position.ST, 72, 22, "Germany", 187, "RIGHT", 79, 95, 22, 10, emptyList(), listOf("1. FC Koln"), jersey = 19)
        ),
        "de2_her" to listOf(
            rp("Tjark Ernst", Position.GK, 71, 21, "Germany", 193, "RIGHT", 79, 60, 0, 0, emptyList(), listOf("Hertha BSC"), jersey = 1),
            rp("Ibrahim Maza", Position.CAM, 74, 19, "Algeria", 180, "RIGHT", 85, 50, 11, 8, emptyList(), listOf("Hertha BSC"), wonder = true, jersey = 10),
            rp("Fabian Reese", Position.LW, 75, 27, "Germany", 187, "RIGHT", 77, 235, 48, 46, emptyList(), listOf("Holstein Kiel", "Hertha BSC"), jersey = 11)
        ),
        "de3_saar" to listOf(
            rp("Phillip Menzel", Position.GK, 62, 26, "Germany", 191, "RIGHT", 65, 165, 0, 0, emptyList(), listOf("Austria Klagenfurt", "1. FC Saarbrucken"), jersey = 1),
            rp("Patrick Sontheimer", Position.CDM, 63, 26, "Germany", 171, "RIGHT", 65, 225, 12, 18, emptyList(), listOf("Viktoria Koln", "1. FC Saarbrucken"), jersey = 6),
            rp("Kai Brunker", Position.ST, 63, 30, "Germany", 189, "RIGHT", 63, 275, 76, 18, emptyList(), listOf("Magdeburg", "1. FC Saarbrucken"), jersey = 9)
        ),
        "de3_verl" to listOf(
            rp("Philipp Schulze", Position.GK, 58, 21, "Germany", 190, "RIGHT", 67, 50, 0, 0, emptyList(), listOf("Wolfsburg", "SC Verl"), jersey = 1),
            rp("Berkan Taz", Position.CAM, 61, 25, "Turkey", 179, "RIGHT", 64, 155, 28, 22, emptyList(), listOf("Waldhof Mannheim", "SC Verl"), jersey = 10)
        ),
        "de3_uhach" to listOf(
            rp("Konstantin Heide", Position.GK, 58, 18, "Germany", 188, "RIGHT", 75, 25, 0, 0, listOf("U17 World Cup Winner"), listOf("SpVgg Unterhaching"), wonder = true, jersey = 1),
            rp("Simon Skarlatidis", Position.RW, 60, 33, "Greece", 174, "RIGHT", 60, 320, 46, 52, emptyList(), listOf("Kaiserslautern", "SpVgg Unterhaching"), jersey = 30)
        ),
        "de3_havel" to listOf(
            rp("Tom Opitz", Position.GK, 56, 24, "Germany", 187, "RIGHT", 60, 75, 0, 0, emptyList(), listOf("TSV Havelse"), jersey = 1),
            rp("Julius Duker", Position.CM, 58, 28, "Germany", 185, "RIGHT", 59, 210, 22, 15, emptyList(), listOf("Eintracht Braunschweig", "TSV Havelse"), jersey = 8)
        ),

        // ==================== FRANCE (LIGUE 1, LIGUE 2, NATIONAL) ====================
        "fr_psg" to listOf(
            rp("Gianluigi Donnarumma", Position.GK, 88, 25, "Italy", 196, "RIGHT", 90, 410, 0, 0, listOf("Euro 2020 MVP", "Yashin Trophy", "3x Ligue 1"), listOf("AC Milan", "Paris Saint-Germain"), jersey = 1),
            rp("Achraf Hakimi", Position.RB, 87, 26, "Morocco", 181, "RIGHT", 88, 340, 38, 62, listOf("Champions League", "Serie A", "3x Ligue 1"), listOf("Real Madrid", "Dortmund", "Inter Milan", "Paris Saint-Germain"), jersey = 2),
            rp("Marquinhos", Position.CB, 86, 30, "Brazil", 183, "RIGHT", 86, 515, 41, 14, listOf("9x Ligue 1", "Copa America", "Olympic Gold"), listOf("Corinthians", "AS Roma", "Paris Saint-Germain"), jersey = 5),
            rp("Nuno Mendes", Position.LB, 84, 22, "Portugal", 180, "LEFT", 88, 175, 8, 19, listOf("Primeira Liga", "3x Ligue 1"), listOf("Sporting CP", "Paris Saint-Germain"), jersey = 25),
            rp("Vitinha", Position.CM, 86, 24, "Portugal", 172, "RIGHT", 88, 235, 24, 22, listOf("2x Ligue 1", "Primeira Liga"), listOf("FC Porto", "Paris Saint-Germain"), jersey = 17),
            rp("Joao Neves", Position.CDM, 84, 20, "Portugal", 174, "RIGHT", 90, 105, 8, 11, listOf("Primeira Liga", "Nations League"), listOf("Benfica", "Paris Saint-Germain"), wonder = true, jersey = 87),
            rp("Warren Zaire-Emery", Position.CM, 82, 18, "France", 178, "RIGHT", 90, 95, 8, 10, listOf("2x Ligue 1"), listOf("Paris Saint-Germain"), wonder = true, jersey = 33),
            rp("Ousmane Dembele", Position.RW, 87, 27, "France", 178, "LEFT", 88, 345, 76, 98, listOf("FIFA World Cup", "3x La Liga", "Ligue 1"), listOf("Dortmund", "FC Barcelona", "Paris Saint-Germain"), jersey = 10),
            rp("Bradley Barcola", Position.LW, 84, 22, "France", 186, "RIGHT", 89, 115, 29, 21, listOf("Ligue 1"), listOf("Lyon", "Paris Saint-Germain"), wonder = true, jersey = 29),
            rp("Goncalo Ramos", Position.ST, 81, 23, "Portugal", 185, "RIGHT", 85, 190, 78, 18, listOf("Primeira Liga", "Ligue 1"), listOf("Benfica", "Paris Saint-Germain"), jersey = 9)
        ),
        "fr_om" to listOf(
            rp("Geronimo Rulli", Position.GK, 80, 32, "Argentina", 189, "RIGHT", 80, 345, 0, 0, listOf("FIFA World Cup", "Europa League"), listOf("Real Sociedad", "Villarreal", "Ajax", "Olympique Marseille"), jersey = 1),
            rp("Pierre-Emile Hojbjerg", Position.CDM, 82, 29, "Denmark", 185, "RIGHT", 82, 410, 26, 32, listOf("Champions League"), listOf("Southampton", "Tottenham", "Olympique Marseille"), jersey = 23),
            rp("Adrien Rabiot", Position.CM, 83, 29, "France", 188, "LEFT", 83, 455, 48, 39, listOf("5x Ligue 1", "Serie A", "Nations League"), listOf("PSG", "Juventus", "Olympique Marseille"), jersey = 25),
            rp("Mason Greenwood", Position.RW, 82, 23, "England", 181, "LEFT", 86, 185, 58, 22, emptyList(), listOf("Man United", "Getafe", "Olympique Marseille"), jersey = 10)
        ),
        "fr_ol" to listOf(
            rp("Lucas Perri", Position.GK, 79, 27, "Brazil", 197, "RIGHT", 82, 155, 0, 0, emptyList(), listOf("Botafogo", "Olympique Lyonnais"), jersey = 23),
            rp("Rayan Cherki", Position.CAM, 81, 21, "France", 177, "LEFT", 87, 165, 26, 31, listOf("Olympic Silver"), listOf("Olympique Lyonnais"), wonder = true, jersey = 18),
            rp("Georges Mikautadze", Position.ST, 79, 24, "Georgia", 176, "RIGHT", 83, 185, 86, 22, listOf("Euro 2024 Golden Boot Co-Winner"), listOf("Metz", "Ajax", "Olympique Lyonnais"), jersey = 69),
            rp("Alexandre Lacazette", Position.ST, 81, 33, "France", 175, "RIGHT", 81, 560, 248, 78, listOf("FA Cup", "Olympic Silver"), listOf("Arsenal", "Olympique Lyonnais"), jersey = 10)
        ),
        "fr_asm" to listOf(
            rp("Vanderson", Position.RB, 80, 23, "Brazil", 180, "RIGHT", 84, 155, 10, 16, emptyList(), listOf("Gremio", "AS Monaco"), jersey = 2),
            rp("Maghnes Akliouche", Position.RW, 80, 22, "France", 183, "LEFT", 86, 95, 18, 14, listOf("Olympic Silver"), listOf("AS Monaco"), wonder = true, jersey = 11),
            rp("Aleksandr Golovin", Position.CAM, 81, 28, "Russia", 180, "RIGHT", 81, 320, 48, 56, emptyList(), listOf("CSKA Moscow", "AS Monaco"), jersey = 10),
            rp("Folarin Balogun", Position.ST, 79, 23, "USA", 178, "RIGHT", 84, 145, 48, 12, emptyList(), listOf("Arsenal", "Reims", "AS Monaco"), jersey = 9)
        ),
        "fr_lil" to listOf(
            rp("Lucas Chevalier", Position.GK, 82, 23, "France", 189, "RIGHT", 87, 130, 0, 0, emptyList(), listOf("LOSC Lille"), wonder = true, jersey = 30),
            rp("Angel Gomes", Position.CAM, 79, 24, "England", 168, "RIGHT", 82, 185, 16, 28, listOf("UEFA U21 Euro"), listOf("Man United", "LOSC Lille"), jersey = 8),
            rp("Edon Zhegrova", Position.RW, 81, 25, "Kosovo", 181, "LEFT", 84, 195, 42, 28, emptyList(), listOf("FC Basel", "LOSC Lille"), jersey = 23),
            rp("Jonathan David", Position.ST, 84, 24, "Canada", 178, "RIGHT", 86, 275, 136, 32, listOf("Ligue 1"), listOf("Gent", "LOSC Lille"), contract = 1, jersey = 9)
        ),
        "fr_nic" to listOf(
            rp("Marcin Bulka", Position.GK, 80, 25, "Poland", 199, "RIGHT", 84, 105, 0, 0, emptyList(), listOf("Chelsea", "PSG", "OGC Nice"), jersey = 1),
            rp("Dante", Position.CB, 77, 41, "Brazil", 188, "LEFT", 77, 680, 22, 18, listOf("Champions League", "3x Bundesliga"), listOf("Bayern Munich", "Wolfsburg", "OGC Nice"), jersey = 4),
            rp("Evann Guessand", Position.ST, 78, 23, "Ivory Coast", 188, "RIGHT", 83, 145, 32, 14, emptyList(), listOf("Nantes", "OGC Nice"), jersey = 29)
        ),
        "fr2_pfc" to listOf(
            rp("Obed Nkambadio", Position.GK, 69, 21, "France", 184, "RIGHT", 78, 55, 0, 0, listOf("Olympic Silver"), listOf("Paris FC"), jersey = 16),
            rp("Maxime Lopez", Position.CM, 75, 27, "France", 167, "RIGHT", 76, 285, 16, 28, emptyList(), listOf("Marseille", "Sassuolo", "Paris FC"), jersey = 21),
            rp("Jean-Philippe Krasso", Position.ST, 73, 27, "Ivory Coast", 187, "LEFT", 75, 175, 58, 22, listOf("AFCON"), listOf("Saint-Etienne", "Red Star", "Paris FC"), jersey = 11)
        ),
        "fr2_lor" to listOf(
            rp("Yvon Mvogo", Position.GK, 73, 30, "Switzerland", 190, "RIGHT", 74, 260, 0, 0, listOf("KNVB Cup"), listOf("PSV Eindhoven", "RB Leipzig", "FC Lorient"), jersey = 38),
            rp("Eli Junior Kroupi", Position.ST, 73, 18, "France", 179, "RIGHT", 85, 52, 16, 6, emptyList(), listOf("FC Lorient"), wonder = true, jersey = 22)
        ),
        "fr2_metz" to listOf(
            rp("Alexandre Oukidja", Position.GK, 72, 36, "Algeria", 185, "RIGHT", 72, 350, 0, 0, listOf("AFCON"), listOf("Strasbourg", "FC Metz"), jersey = 16),
            rp("Gauthier Hein", Position.CAM, 73, 28, "France", 173, "LEFT", 74, 240, 44, 38, listOf("Ligue 2 POTY"), listOf("Auxerre", "FC Metz"), jersey = 7)
        ),
        "fr2_cae" to listOf(
            rp("Anthony Mandrea", Position.GK, 71, 28, "Algeria", 186, "RIGHT", 74, 155, 0, 0, emptyList(), listOf("Angers", "SM Caen"), jersey = 1),
            rp("Alexandre Mendy", Position.ST, 73, 30, "Guinea-Bissau", 184, "RIGHT", 73, 285, 102, 16, listOf("Ligue 2 Golden Boot"), listOf("Bordeaux", "Brest", "SM Caen"), jersey = 19)
        ),
        "fr3_orl" to listOf(
            rp("Vincent Viot", Position.GK, 59, 30, "France", 186, "RIGHT", 59, 170, 0, 0, emptyList(), listOf("US Orleans"), jersey = 1),
            rp("Kevin Fortuné", Position.ST, 60, 35, "Martinique", 182, "RIGHT", 60, 340, 88, 28, emptyList(), listOf("Lens", "Troyes", "US Orleans"), jersey = 9)
        ),
        "fr3_bou" to listOf(
            rp("Lenny Agba", Position.GK, 57, 23, "France", 185, "RIGHT", 63, 45, 0, 0, emptyList(), listOf("US Boulogne"), jersey = 1),
            rp("Thibault Rambaud", Position.ST, 59, 27, "France", 181, "RIGHT", 61, 145, 36, 10, emptyList(), listOf("US Boulogne"), jersey = 9)
        ),
        "fr3_cha" to listOf(
            rp("Moussa Tounkara", Position.GK, 58, 25, "Mali", 187, "RIGHT", 62, 75, 0, 0, emptyList(), listOf("LB Chateauroux"), jersey = 1),
            rp("Ferris N'Goma", Position.CAM, 59, 31, "DR Congo", 178, "RIGHT", 59, 220, 24, 21, emptyList(), listOf("Brest", "LB Chateauroux"), jersey = 10)
        ),
        "fr3_flev" to listOf(
            rp("Antoine Petit", Position.GK, 57, 29, "France", 184, "RIGHT", 58, 165, 0, 0, emptyList(), listOf("FC Fleury 91"), jersey = 1),
            rp("Marvine Golitin", Position.ST, 58, 25, "France", 182, "RIGHT", 62, 120, 26, 8, emptyList(), listOf("FC Fleury 91"), jersey = 9)
        )
    )

    val freeAgents: List<RealPlayerSeed> = emptyList() // populated in RealPlayerRostersExtra
}
