package com.example.data.world

import com.example.data.model.Position

object RealPlayerRostersExtra {

    /**
     * Verified 2026/27 Season Tier-1 Club Rosters — Egypt, Saudi Arabia, South America,
     * Turkey, Netherlands, Portugal, Pan-Africa (incl. MC Alger & RS Berkane), Asia & North America.
     * Zero duplicate player names across RealPlayerRosters & RealPlayerRostersExtra.
     */
    val clubRosters: Map<String, List<RealPlayerSeed>> = mapOf(
        // ==================== EGYPTIAN PREMIER LEAGUE (2026/27) ====================
        "eg_ahly" to listOf(
            rp("Mohamed El Shenawy", Position.GK, 79, 38, "Egypt", 191, "RIGHT", 79, 480, 0, 0, listOf("4x CAF Champions League", "7x Egyptian Premier League"), listOf("Petrojet", "Al Ahly SC"), contract = 1, jersey = 1),
            rp("Mostafa Shobeir", Position.GK, 77, 26, "Egypt", 188, "RIGHT", 83, 105, 0, 0, listOf("2x CAF Champions League"), listOf("Al Ahly SC"), jersey = 31),
            rp("Hamza Alaa", Position.GK, 72, 25, "Egypt", 190, "RIGHT", 79, 45, 0, 0, listOf("AFCON U23 Best GK"), listOf("Al Ahly SC"), jersey = 16),
            rp("Mohamed Hany", Position.RB, 76, 30, "Egypt", 177, "RIGHT", 76, 380, 10, 34, listOf("4x CAF Champions League"), listOf("Al Ahly SC"), jersey = 30),
            rp("Karim Fouad", Position.RB, 75, 27, "Egypt", 178, "RIGHT", 78, 165, 9, 18, listOf("2x CAF Champions League"), listOf("ENPPI", "Al Ahly SC"), jersey = 28),
            rp("Yasser Ibrahim", Position.CB, 76, 33, "Egypt", 185, "RIGHT", 76, 345, 13, 5, listOf("4x CAF Champions League"), listOf("Al Ahly SC"), jersey = 6),
            rp("Yassin Marei", Position.CB, 74, 24, "Egypt", 186, "LEFT", 81, 95, 4, 2, emptyList(), listOf("Pharco", "Al Ahly SC"), wonder = true, jersey = 4),
            rp("Rami Rabia", Position.CB, 75, 33, "Egypt", 184, "RIGHT", 75, 390, 16, 7, listOf("5x CAF Champions League"), listOf("Al Ahly SC"), jersey = 5),
            rp("Ashraf Dari", Position.CB, 76, 27, "Morocco", 188, "RIGHT", 79, 195, 11, 4, listOf("CAF Champions League"), listOf("Wydad AC", "Al Ahly SC"), jersey = 15),
            rp("Youssef Belammari", Position.LB, 75, 28, "Morocco", 176, "LEFT", 78, 220, 12, 24, listOf("Botola Pro"), listOf("Raja CA", "Al Ahly SC"), jersey = 21),
            rp("Akram Tawfik", Position.RB, 75, 29, "Egypt", 175, "RIGHT", 76, 245, 7, 14, listOf("3x CAF Champions League"), listOf("ENPPI", "Al Ahly SC"), jersey = 8),
            rp("Marwan Attia", Position.CDM, 78, 28, "Egypt", 177, "RIGHT", 81, 215, 6, 13, listOf("2x CAF Champions League"), listOf("Al Ittihad Alex", "Al Ahly SC"), jersey = 13),
            rp("Ahmed Nabil Koka", Position.CDM, 75, 25, "Egypt", 180, "LEFT", 81, 135, 6, 9, listOf("CAF Champions League"), listOf("Al Ahly SC"), jersey = 36),
            rp("Emam Ashour", Position.CM, 81, 28, "Egypt", 181, "RIGHT", 83, 250, 54, 42, listOf("CAF Champions League", "Egyptian Premier League"), listOf("Zamalek", "Midtjylland", "Al Ahly SC"), jersey = 22),
            rp("Mohamed Magdy Afsha", Position.CAM, 76, 30, "Egypt", 175, "RIGHT", 76, 360, 56, 62, listOf("4x CAF Champions League", "Al Qadiya Momken"), listOf("Pyramids", "Al Ahly SC"), jersey = 19),
            rp("Ahmed Sayed Zizo", Position.RW, 81, 30, "Egypt", 179, "RIGHT", 81, 375, 118, 92, listOf("2x Egyptian Premier League", "Golden Boot"), listOf("Zamalek", "Al Ahly SC"), jersey = 25),
            rp("Reda Slim", Position.LW, 75, 27, "Morocco", 174, "RIGHT", 78, 175, 36, 28, listOf("Egyptian Premier League"), listOf("AS FAR", "Al Ahly SC"), jersey = 12),
            rp("Taher Mohamed", Position.LW, 75, 29, "Egypt", 186, "RIGHT", 76, 240, 32, 26, listOf("3x CAF Champions League"), listOf("Arab Contractors", "Al Ahly SC"), jersey = 29),
            rp("Achraf Bencharki", Position.LW, 78, 32, "Morocco", 176, "RIGHT", 78, 345, 88, 54, listOf("CAF Champions League", "Egyptian Premier League"), listOf("Wydad AC", "Zamalek", "Al Ahly SC"), jersey = 34),
            rp("Hussein El Shahat", Position.RW, 77, 34, "Egypt", 171, "RIGHT", 77, 410, 96, 72, listOf("4x CAF Champions League"), listOf("Al Ain", "Al Ahly SC"), jersey = 14),
            rp("Mohamed Abdallah", Position.RW, 72, 21, "Egypt", 175, "LEFT", 83, 45, 9, 8, emptyList(), listOf("Al Ahly SC"), wonder = true, jersey = 40),
            rp("Monsef Bakrar", Position.ST, 75, 25, "Algeria", 183, "RIGHT", 80, 145, 42, 12, emptyList(), listOf("NYCFC", "Al Ahly SC"), jersey = 9)
        ),
        "eg_zamalek" to listOf(
            rp("Mohamed Awad", Position.GK, 75, 34, "Egypt", 188, "RIGHT", 75, 345, 0, 0, listOf("CAF Confederation Cup", "CAF Super Cup"), listOf("Ismaily", "Zamalek SC"), jersey = 1),
            rp("Mohamed Sobhy", Position.GK, 74, 27, "Egypt", 186, "RIGHT", 79, 155, 0, 0, listOf("AFCON U23 Best GK"), listOf("Zamalek SC"), jersey = 16),
            rp("El Mahdy Soliman", Position.GK, 71, 39, "Egypt", 187, "RIGHT", 71, 410, 0, 0, emptyList(), listOf("Al Ittihad Alex", "Zamalek SC"), jersey = 23),
            rp("Omar Gaber", Position.RB, 73, 34, "Egypt", 176, "RIGHT", 73, 445, 18, 38, listOf("CAF Confederation Cup"), listOf("FC Basel", "Zamalek SC"), jersey = 4),
            rp("Mahmoud Hamdi El-Wensh", Position.CB, 76, 31, "Egypt", 185, "RIGHT", 76, 285, 12, 4, listOf("2x Egyptian Premier League", "CAF Confed"), listOf("Zamalek SC"), jersey = 28),
            rp("Hossam Abdelmaguid", Position.CB, 77, 25, "Egypt", 191, "RIGHT", 83, 170, 12, 3, listOf("CAF Confederation Cup"), listOf("Zamalek SC"), jersey = 5),
            rp("Mostafa El-Zenary", Position.CB, 72, 27, "Egypt", 184, "RIGHT", 75, 145, 3, 2, listOf("CAF Confederation Cup"), listOf("Zamalek SC"), jersey = 6),
            rp("Mohamed Ismail", Position.CB, 73, 27, "Egypt", 187, "RIGHT", 77, 130, 5, 2, emptyList(), listOf("ZED FC", "Zamalek SC"), jersey = 2),
            rp("Ahmed Fattouh", Position.LB, 76, 28, "Egypt", 176, "LEFT", 78, 270, 13, 28, listOf("2x Egyptian Premier League"), listOf("Zamalek SC"), jersey = 13),
            rp("Mahmoud Bentayg", Position.LB, 74, 27, "Morocco", 178, "LEFT", 78, 135, 6, 14, listOf("CAF Super Cup"), listOf("Raja CA", "Saint-Etienne", "Zamalek SC"), jersey = 3),
            rp("Mohamed Shehata", Position.CM, 76, 25, "Egypt", 178, "RIGHT", 82, 150, 12, 16, listOf("CAF Confederation Cup"), listOf("Zamalek SC"), jersey = 17),
            rp("Saif Farouk Jaafar", Position.CM, 72, 26, "Egypt", 178, "RIGHT", 77, 115, 9, 11, emptyList(), listOf("Pyramids", "Zamalek SC"), jersey = 18),
            rp("Abdallah El Said", Position.CAM, 76, 41, "Egypt", 176, "RIGHT", 76, 610, 156, 120, listOf("100 Club Scorer", "4x CAF Champions League"), listOf("Al Ahly", "Pyramids", "Zamalek SC"), contract = 1, jersey = 19),
            rp("Chico Banza", Position.LW, 75, 28, "Angola", 179, "RIGHT", 78, 185, 42, 22, emptyList(), listOf("Estrela", "Zamalek SC"), jersey = 11),
            rp("Oday Dabbagh", Position.ST, 76, 28, "Palestine", 183, "LEFT", 79, 215, 76, 18, emptyList(), listOf("Charleroi", "Zamalek SC"), jersey = 9),
            rp("Ahmed Sherif", Position.ST, 73, 23, "Egypt", 180, "RIGHT", 80, 95, 24, 9, emptyList(), listOf("Pharco", "Zamalek SC"), wonder = true, jersey = 22),
            rp("Hossam Ashraf", Position.ST, 72, 25, "Egypt", 183, "RIGHT", 78, 90, 26, 7, emptyList(), listOf("Baladiyat", "Zamalek SC"), jersey = 29),
            rp("Nasser Mansi", Position.ST, 75, 29, "Egypt", 183, "RIGHT", 76, 225, 64, 14, listOf("CAF Super Cup Hero"), listOf("Zamalek SC"), jersey = 30)
        ),
        "eg_pyramids" to listOf(
            rp("Ahmed El Shenawy", Position.GK, 76, 35, "Egypt", 190, "RIGHT", 76, 390, 0, 0, listOf("Egypt Cup"), listOf("Zamalek", "Pyramids FC"), jersey = 1),
            rp("Mahmoud Gad", Position.GK, 74, 28, "Egypt", 189, "RIGHT", 78, 205, 0, 0, emptyList(), listOf("Al Masry", "Pyramids FC"), jersey = 16),
            rp("Mohamed Chibi", Position.RB, 76, 33, "Morocco", 176, "RIGHT", 76, 315, 14, 46, listOf("Egypt Cup"), listOf("AS FAR", "Pyramids FC"), jersey = 15),
            rp("Mohamed Hamdy", Position.LB, 74, 31, "Egypt", 177, "LEFT", 74, 285, 8, 26, listOf("Egypt Cup"), listOf("Pyramids FC"), jersey = 21),
            rp("Walid El Karti", Position.CM, 76, 32, "Morocco", 182, "RIGHT", 76, 360, 50, 42, listOf("CAF Champions League"), listOf("Wydad AC", "Pyramids FC"), jersey = 18),
            rp("Mohanad Lasheen", Position.CDM, 75, 30, "Egypt", 182, "RIGHT", 76, 265, 9, 14, listOf("Egypt Cup"), listOf("Pyramids FC"), jersey = 14),
            rp("Nasser Maher", Position.CAM, 76, 29, "Egypt", 174, "RIGHT", 77, 245, 38, 44, listOf("CAF Confederation Cup"), listOf("Zamalek", "Pyramids FC"), jersey = 22),
            rp("Ahmed Abdelkader", Position.LW, 75, 27, "Egypt", 179, "RIGHT", 79, 195, 34, 28, listOf("3x CAF Champions League"), listOf("Al Ahly", "Pyramids FC"), jersey = 7),
            rp("Mostafa Fathi", Position.RW, 76, 32, "Egypt", 169, "LEFT", 76, 315, 68, 46, listOf("Egypt Cup"), listOf("Zamalek", "Pyramids FC"), jersey = 11),
            rp("Fiston Mayele", Position.ST, 79, 32, "DR Congo", 183, "RIGHT", 79, 270, 126, 24, listOf("CAF Confed Top Scorer", "Egypt Cup"), listOf("Young Africans", "Pyramids FC"), jersey = 9)
        ),
        "eg_masry" to listOf(
            rp("Baher El Mohamady", Position.CB, 71, 30, "Egypt", 182, "RIGHT", 71, 285, 13, 10, emptyList(), listOf("Al Masry SC"), jersey = 2),
            rp("Karim El Eraki", Position.RB, 71, 29, "Egypt", 175, "RIGHT", 72, 235, 7, 22, emptyList(), listOf("Al Masry SC"), jersey = 7),
            rp("Salah Mohsen", Position.ST, 73, 28, "Egypt", 180, "RIGHT", 74, 245, 66, 18, listOf("CAF Champions League"), listOf("Al Ahly", "Al Masry SC"), jersey = 9),
            rp("Mohamed El Shamy", Position.LW, 71, 30, "Egypt", 176, "RIGHT", 71, 270, 46, 26, emptyList(), listOf("Al Masry SC"), jersey = 11)
        ),
        "eg_ismaily" to listOf(
            rp("Ahmed Adel Abdelmoneim", Position.GK, 67, 39, "Egypt", 186, "RIGHT", 67, 385, 0, 0, listOf("Egyptian Premier League"), listOf("Ismaily SC"), jersey = 1),
            rp("Emad Hamdy", Position.CDM, 69, 33, "Egypt", 180, "RIGHT", 69, 310, 10, 14, emptyList(), listOf("Ismaily SC"), jersey = 14),
            rp("Omar El Saaiy", Position.CM, 72, 23, "Egypt", 178, "RIGHT", 80, 105, 11, 14, emptyList(), listOf("Ismaily SC"), wonder = true, jersey = 8),
            rp("Khaled El Nabris", Position.ST, 70, 23, "Palestine", 181, "RIGHT", 77, 115, 29, 9, emptyList(), listOf("Ismaily SC"), jersey = 9)
        ),
        "eg_ittihad_alex" to listOf(
            rp("Karim El Deeb", Position.CM, 69, 31, "Egypt", 179, "LEFT", 69, 275, 19, 26, emptyList(), listOf("Al Ittihad Alex"), jersey = 10),
            rp("Benjamin Boateng", Position.ST, 71, 26, "Ghana", 183, "RIGHT", 75, 145, 42, 10, emptyList(), listOf("Al Ittihad Alex"), jersey = 9)
        ),
        "eg_smouha" to listOf(
            rp("El Hany Soliman", Position.GK, 68, 42, "Egypt", 187, "RIGHT", 68, 460, 0, 0, emptyList(), listOf("Smouha SC"), jersey = 1),
            rp("Hossam Hassan", Position.ST, 72, 33, "Egypt", 182, "RIGHT", 72, 335, 96, 20, listOf("Smouha All-Time Scorer"), listOf("Smouha SC"), jersey = 9),
            rp("Abdelkabir El Ouadi", Position.LW, 70, 33, "Morocco", 175, "LEFT", 70, 285, 40, 32, emptyList(), listOf("Smouha SC"), jersey = 11)
        ),
        "eg_enppi" to listOf(
            rp("Reda El Sayed", Position.GK, 68, 34, "Egypt", 187, "RIGHT", 68, 270, 0, 0, emptyList(), listOf("ENPPI SC"), jersey = 1),
            rp("Ahmed Nader Hawash", Position.RW, 71, 23, "Egypt", 175, "LEFT", 79, 125, 22, 16, emptyList(), listOf("ENPPI SC"), wonder = true, jersey = 10),
            rp("Ahmed Amin Ofa", Position.ST, 72, 30, "Egypt", 184, "RIGHT", 73, 195, 52, 12, emptyList(), listOf("ENPPI SC"), jersey = 9)
        ),
        "eg_ceramica" to listOf(
            rp("Mohamed Bassam", Position.GK, 73, 35, "Egypt", 188, "RIGHT", 73, 365, 0, 0, listOf("Egypt League Cup"), listOf("Ceramica Cleopatra"), jersey = 1),
            rp("Ahmed Kendouci", Position.CM, 77, 27, "Algeria", 176, "LEFT", 81, 230, 44, 38, listOf("Egypt League Cup"), listOf("Al Ahly", "Ceramica Cleopatra"), jersey = 8),
            rp("Fagrie Lakay", Position.ST, 74, 29, "South Africa", 181, "RIGHT", 75, 255, 72, 26, emptyList(), listOf("Ceramica Cleopatra"), jersey = 11),
            rp("Ahmed Belhadji", Position.CAM, 74, 28, "Morocco", 177, "RIGHT", 76, 195, 38, 32, emptyList(), listOf("Ceramica Cleopatra"), jersey = 10)
        ),
        "eg_modern" to listOf(
            rp("Mahmoud Genesh", Position.GK, 70, 39, "Egypt", 188, "RIGHT", 70, 405, 0, 0, listOf("Egypt Cup"), listOf("Zamalek", "Modern Sport"), jersey = 16),
            rp("Ghanam Mohamed", Position.CDM, 72, 29, "Egypt", 179, "RIGHT", 73, 225, 10, 15, listOf("League Cup"), listOf("Modern Sport"), jersey = 8),
            rp("Ahmed Atef", Position.ST, 73, 28, "Egypt", 181, "RIGHT", 76, 205, 56, 14, listOf("League Cup"), listOf("Modern Sport"), jersey = 9)
        ),
        "eg_zed" to listOf(
            rp("Ali Lotfi", Position.GK, 72, 37, "Egypt", 187, "RIGHT", 72, 315, 0, 0, listOf("3x CAF Champions League"), listOf("Al Ahly", "ZED FC"), jersey = 1),
            rp("Mostafa Zico", Position.LW, 75, 29, "Egypt", 176, "RIGHT", 76, 220, 52, 24, emptyList(), listOf("ZED FC"), jersey = 10),
            rp("Shady Hussein", Position.ST, 71, 33, "Egypt", 183, "RIGHT", 71, 275, 74, 16, emptyList(), listOf("ZED FC"), jersey = 9)
        ),
        "eg_bank" to listOf(
            rp("Mohamed Abou Gabal", Position.GK, 72, 37, "Egypt", 196, "RIGHT", 72, 360, 0, 0, listOf("AFCON Final Hero"), listOf("National Bank of Egypt"), jersey = 1),
            rp("Osama Faisal", Position.ST, 75, 25, "Egypt", 183, "RIGHT", 80, 190, 50, 13, emptyList(), listOf("Zamalek", "National Bank of Egypt"), jersey = 9),
            rp("Yaw Annor", Position.RW, 73, 28, "Ghana", 173, "RIGHT", 75, 215, 62, 22, listOf("Ghana Premier Top Scorer"), listOf("National Bank of Egypt"), jersey = 7)
        ),

        // ==================== SAUDI PRO LEAGUE (2026/27) ====================
        "sa_hilal" to listOf(
            rp("Yassine Bounou", Position.GK, 85, 35, "Morocco", 195, "LEFT", 85, 475, 0, 0, listOf("2x Europa League", "Zamora Trophy", "Saudi Pro League"), listOf("Sevilla", "Al Hilal SFC"), jersey = 37),
            rp("Mohammed Al-Owais", Position.GK, 75, 35, "Saudi Arabia", 187, "RIGHT", 75, 210, 0, 0, listOf("Saudi Pro League"), listOf("Al Ahli", "Al Hilal SFC"), jersey = 21),
            rp("Kalidou Koulibaly", Position.CB, 82, 35, "Senegal", 186, "RIGHT", 82, 545, 23, 12, listOf("AFCON", "Saudi Pro League"), listOf("Napoli", "Chelsea", "Al Hilal SFC"), jersey = 3),
            rp("Hassan Al-Tambakti", Position.CB, 77, 27, "Saudi Arabia", 185, "RIGHT", 80, 175, 3, 2, listOf("Saudi Pro League"), listOf("Al Shabab", "Al Hilal SFC"), jersey = 87),
            rp("Hamad Al-Yami", Position.RB, 74, 27, "Saudi Arabia", 174, "RIGHT", 77, 130, 5, 11, listOf("Saudi Pro League"), listOf("Al Hilal SFC"), jersey = 88),
            rp("Theo Hernandez", Position.LB, 86, 29, "France", 184, "LEFT", 87, 385, 42, 56, listOf("Serie A", "Nations League"), listOf("Real Madrid", "AC Milan", "Al Hilal SFC"), jersey = 19),
            rp("Moteb Al-Harbi", Position.LB, 77, 26, "Saudi Arabia", 172, "LEFT", 80, 195, 10, 22, listOf("Saudi Pro League"), listOf("Al Shabab", "Al Hilal SFC"), jersey = 24),
            rp("Ruben Neves", Position.CDM, 85, 29, "Portugal", 180, "RIGHT", 85, 470, 48, 44, listOf("Nations League", "Saudi Pro League"), listOf("Wolves", "Al Hilal SFC"), jersey = 8),
            rp("Sergej Milinkovic-Savic", Position.CM, 85, 31, "Serbia", 192, "RIGHT", 85, 500, 108, 82, listOf("Coppa Italia", "Saudi Pro League"), listOf("Lazio", "Al Hilal SFC"), jersey = 22),
            rp("Mohamed Kanno", Position.CM, 76, 32, "Saudi Arabia", 192, "RIGHT", 76, 330, 24, 22, listOf("5x Saudi Pro League", "2x AFC CL"), listOf("Al Hilal SFC"), jersey = 28),
            rp("Nasser Al-Dawsari", Position.CM, 76, 28, "Saudi Arabia", 178, "LEFT", 78, 195, 12, 16, listOf("4x Saudi Pro League"), listOf("Al Hilal SFC"), jersey = 16),
            rp("Malcom", Position.RW, 83, 29, "Brazil", 172, "LEFT", 83, 410, 128, 78, listOf("Olympic Gold", "Saudi Pro League"), listOf("Barcelona", "Zenit", "Al Hilal SFC"), jersey = 77),
            rp("Crysencio Summerville", Position.LW, 80, 25, "Netherlands", 174, "RIGHT", 84, 185, 46, 28, listOf("Championship POTY"), listOf("Leeds", "West Ham", "Al Hilal SFC"), jersey = 17),
            rp("Salem Al-Dawsari", Position.LW, 81, 35, "Saudi Arabia", 171, "RIGHT", 81, 510, 134, 98, listOf("AFC Player of Year", "6x Saudi Pro League"), listOf("Al Hilal SFC"), jersey = 29),
            rp("Gabriel Martinelli", Position.LW, 84, 25, "Brazil", 178, "RIGHT", 87, 270, 68, 40, listOf("Olympic Gold", "FA Cup"), listOf("Arsenal", "Al Hilal SFC"), jersey = 11),
            rp("Ollie Watkins", Position.ST, 85, 30, "England", 180, "RIGHT", 85, 455, 182, 64, listOf("PL Playmaker"), listOf("Aston Villa", "Al Hilal SFC"), jersey = 18),
            rp("Karim Benzema", Position.ST, 84, 38, "France", 185, "RIGHT", 84, 895, 478, 192, listOf("Ballon d'Or 2022", "5x Champions League"), listOf("Real Madrid", "Al Ittihad", "Al Hilal SFC"), contract = 1, jersey = 9)
        ),
        "sa_nassr" to listOf(
            rp("Bento", Position.GK, 81, 27, "Brazil", 190, "RIGHT", 85, 230, 0, 0, emptyList(), listOf("Athletico Paranaense", "Al Nassr FC"), jersey = 24),
            rp("Nawaf Al Aqidi", Position.GK, 74, 26, "Saudi Arabia", 186, "RIGHT", 79, 105, 0, 0, emptyList(), listOf("Al Nassr FC"), jersey = 1),
            rp("Mohamed Simakan", Position.CB, 82, 26, "France", 187, "RIGHT", 85, 250, 12, 15, listOf("2x DFB-Pokal"), listOf("RB Leipzig", "Al Nassr FC"), jersey = 3),
            rp("Inigo Martinez", Position.CB, 82, 35, "Spain", 182, "LEFT", 82, 475, 26, 12, listOf("La Liga"), listOf("Athletic Club", "FC Barcelona", "Al Nassr FC"), jersey = 5),
            rp("Abdulelah Al-Amri", Position.CB, 74, 29, "Saudi Arabia", 187, "RIGHT", 75, 190, 8, 4, emptyList(), listOf("Al Nassr FC"), jersey = 4),
            rp("Nawaf Boushal", Position.RB, 73, 27, "Saudi Arabia", 177, "RIGHT", 77, 145, 5, 12, emptyList(), listOf("Al Nassr FC"), jersey = 13),
            rp("Sultan Al-Ghannam", Position.RB, 75, 32, "Saudi Arabia", 173, "RIGHT", 75, 345, 16, 48, listOf("Saudi Pro League"), listOf("Al Nassr FC"), jersey = 2),
            rp("Abdullah Al-Khaibari", Position.CDM, 75, 30, "Saudi Arabia", 178, "RIGHT", 76, 230, 6, 11, emptyList(), listOf("Al Nassr FC"), jersey = 17),
            rp("Samu Costa", Position.CDM, 79, 26, "Portugal", 184, "LEFT", 83, 195, 9, 10, emptyList(), listOf("Mallorca", "Al Nassr FC"), jersey = 12),
            rp("Ayman Yahya", Position.CAM, 74, 25, "Saudi Arabia", 174, "LEFT", 79, 145, 22, 18, emptyList(), listOf("Al Nassr FC"), jersey = 23),
            rp("Abdulrahman Ghareeb", Position.LW, 75, 29, "Saudi Arabia", 165, "RIGHT", 76, 235, 38, 42, emptyList(), listOf("Al Nassr FC"), jersey = 29),
            rp("Angelo Gabriel", Position.RW, 76, 22, "Brazil", 173, "LEFT", 85, 115, 18, 22, emptyList(), listOf("Chelsea", "Al Nassr FC"), wonder = true, jersey = 20),
            rp("Kingsley Coman", Position.RW, 83, 30, "France", 179, "RIGHT", 83, 415, 84, 78, listOf("Champions League", "8x Bundesliga"), listOf("PSG", "Juventus", "Bayern Munich", "Al Nassr FC"), jersey = 11),
            rp("Sadio Mane", Position.LW, 82, 34, "Senegal", 174, "RIGHT", 82, 620, 252, 108, listOf("AFCON", "Champions League", "Premier League"), listOf("Liverpool", "Bayern", "Al Nassr FC"), jersey = 10),
            rp("Joao Felix", Position.CAM, 82, 27, "Portugal", 181, "RIGHT", 85, 325, 86, 46, listOf("Golden Boy", "La Liga"), listOf("Atletico Madrid", "Chelsea", "Al Nassr FC"), jersey = 79),
            rp("Cristiano Ronaldo", Position.ST, 85, 41, "Portugal", 187, "RIGHT", 85, 1105, 835, 228, listOf("5x Ballon d'Or", "5x Champions League", "All-Time Top Scorer"), listOf("Man United", "Real Madrid", "Juventus", "Al Nassr FC"), contract = 1, jersey = 7)
        ),
        "sa_ittihad" to listOf(
            rp("Predrag Rajkovic", Position.GK, 80, 31, "Serbia", 191, "RIGHT", 80, 375, 0, 0, listOf("U20 World Cup"), listOf("Mallorca", "Al Ittihad Club"), jersey = 1),
            rp("Danilo Pereira", Position.CB, 79, 35, "Portugal", 188, "RIGHT", 79, 505, 30, 15, listOf("Euro 2016", "3x Ligue 1"), listOf("PSG", "Al Ittihad Club"), jersey = 2),
            rp("Georginio Wijnaldum", Position.CM, 77, 36, "Netherlands", 175, "RIGHT", 77, 660, 116, 60, listOf("Champions League", "Premier League"), listOf("Liverpool", "PSG", "Al Ettifaq", "Al Ittihad Club"), jersey = 25),
            rp("Richard Rios", Position.CM, 81, 26, "Colombia", 187, "RIGHT", 85, 195, 22, 18, listOf("Brasileirao"), listOf("Palmeiras", "Al Ittihad Club"), jersey = 6),
            rp("Houssem Aouar", Position.CAM, 80, 28, "Algeria", 175, "RIGHT", 81, 345, 64, 52, emptyList(), listOf("Lyon", "AS Roma", "Al Ittihad Club"), jersey = 10),
            rp("Steven Bergwijn", Position.LW, 80, 29, "Netherlands", 178, "RIGHT", 80, 385, 96, 56, listOf("3x Eredivisie"), listOf("Ajax", "Al Ittihad Club"), jersey = 34)
        ),
        "sa_ahli" to listOf(
            rp("Edouard Mendy", Position.GK, 81, 34, "Senegal", 194, "RIGHT", 81, 375, 0, 0, listOf("AFCON", "Champions League", "AFC CL Elite"), listOf("Chelsea", "Al Ahli Saudi"), jersey = 16),
            rp("Roger Ibanez", Position.CB, 81, 28, "Brazil", 185, "RIGHT", 83, 295, 18, 5, listOf("AFC CL Elite", "Conference League"), listOf("AS Roma", "Al Ahli Saudi"), jersey = 3),
            rp("Merih Demiral", Position.CB, 80, 28, "Turkey", 190, "RIGHT", 81, 265, 11, 5, listOf("Serie A", "AFC CL Elite"), listOf("Juventus", "Atalanta", "Al Ahli Saudi"), jersey = 28),
            rp("Francisco Trincao", Position.RW, 83, 27, "Portugal", 184, "LEFT", 85, 315, 68, 58, listOf("2x Primeira Liga"), listOf("FC Barcelona", "Sporting CP", "Al Ahli Saudi"), jersey = 17),
            rp("Eduard Spertsyan", Position.CAM, 80, 26, "Armenia", 178, "RIGHT", 84, 215, 58, 46, emptyList(), listOf("Krasnodar", "Al Ahli Saudi"), jersey = 10),
            rp("Galeno", Position.LW, 81, 29, "Brazil", 179, "RIGHT", 82, 315, 86, 62, listOf("AFC CL Elite", "Primeira Liga"), listOf("FC Porto", "Al Ahli Saudi"), jersey = 13),
            rp("Firas Al-Buraikan", Position.ST, 76, 26, "Saudi Arabia", 181, "LEFT", 79, 230, 68, 22, listOf("AFC CL Elite"), listOf("Al Ahli Saudi"), jersey = 9),
            rp("Ivan Toney", Position.ST, 83, 30, "England", 185, "RIGHT", 83, 465, 204, 46, listOf("AFC CL Elite", "Euro 2024 Finalist"), listOf("Brentford", "Al Ahli Saudi"), jersey = 99)
        ),
        "sa_qadsiah" to listOf(
            rp("Koen Casteels", Position.GK, 81, 34, "Belgium", 197, "LEFT", 81, 415, 0, 0, listOf("DFB-Pokal"), listOf("Wolfsburg", "Al Qadsiah"), jersey = 1),
            rp("Nacho Fernandez", Position.CB, 80, 36, "Spain", 180, "RIGHT", 80, 460, 20, 13, listOf("6x Champions League", "Euro 2024"), listOf("Real Madrid", "Al Qadsiah"), jersey = 6),
            rp("Julian Quinones", Position.LW, 79, 29, "Mexico", 177, "RIGHT", 79, 315, 128, 40, listOf("4x Liga MX"), listOf("Club America", "Al Qadsiah"), jersey = 33),
            rp("Pierre-Emerick Aubameyang", Position.ST, 79, 37, "Gabon", 187, "RIGHT", 79, 675, 354, 92, listOf("PL Golden Boot", "Bundesliga Golden Boot"), listOf("Arsenal", "Barcelona", "Al Qadsiah"), jersey = 10)
        ),
        "sa_shabab" to listOf(
            rp("Yannick Carrasco", Position.LW, 79, 33, "Belgium", 181, "RIGHT", 79, 495, 102, 92, listOf("La Liga"), listOf("Atletico Madrid", "Al Shabab FC"), jersey = 23),
            rp("Abderrazak Hamdallah", Position.ST, 78, 35, "Morocco", 182, "RIGHT", 78, 435, 298, 46, listOf("3x Saudi Pro Golden Boot"), listOf("Al Nassr", "Al Ittihad", "Al Shabab FC"), jersey = 9)
        ),
        "sa_ettifaq" to listOf(
            rp("Moussa Dembele", Position.ST, 78, 30, "France", 183, "RIGHT", 78, 395, 168, 36, listOf("Scottish Premiership"), listOf("Lyon", "Al Ettifaq"), jersey = 9)
        ),
        "sa_taawoun" to listOf(
            rp("Mailson", Position.GK, 73, 30, "Brazil", 197, "RIGHT", 74, 205, 0, 0, emptyList(), listOf("Al Taawoun"), jersey = 1),
            rp("Musa Barrow", Position.LW, 75, 28, "Gambia", 184, "RIGHT", 76, 260, 62, 34, emptyList(), listOf("Bologna", "Al Taawoun"), jersey = 99)
        ),
        "sa_fateh" to listOf(
            rp("Lucas Zelarayan", Position.CAM, 76, 34, "Armenia", 173, "RIGHT", 76, 390, 108, 88, listOf("MLS Cup MVP"), listOf("Al Fateh SC"), jersey = 10),
            rp("Djaniny", Position.ST, 73, 35, "Cape Verde", 190, "RIGHT", 73, 365, 124, 38, listOf("Liga MX Golden Boot"), listOf("Al Fateh SC"), jersey = 21)
        ),
        "sa_damac" to listOf(
            rp("Nicolae Stanciu", Position.CAM, 75, 33, "Romania", 170, "RIGHT", 75, 470, 104, 108, listOf("Czech First League"), listOf("Damac FC"), jersey = 10),
            rp("Georges-Kevin Nkoudou", Position.LW, 76, 31, "Cameroon", 172, "RIGHT", 76, 345, 72, 42, listOf("Super Lig"), listOf("Damac FC"), jersey = 11)
        ),

        // ==================== BRAZIL & ARGENTINA (2026) ====================
        "br_fla" to listOf(
            rp("Agustin Rossi", Position.GK, 79, 31, "Argentina", 193, "RIGHT", 80, 340, 0, 0, listOf("2x Argentine Primera"), listOf("Boca Juniors", "CR Flamengo"), jersey = 1),
            rp("Leo Ortiz", Position.CB, 80, 30, "Brazil", 185, "RIGHT", 80, 330, 19, 8, listOf("Copa do Brasil"), listOf("RB Bragantino", "CR Flamengo"), jersey = 3),
            rp("Danilo", Position.CB, 79, 35, "Brazil", 184, "RIGHT", 79, 545, 24, 48, listOf("2x Champions League", "Serie A"), listOf("Juventus", "CR Flamengo"), jersey = 13),
            rp("Emerson Royal", Position.RB, 78, 27, "Brazil", 183, "RIGHT", 80, 295, 12, 24, emptyList(), listOf("Tottenham", "AC Milan", "CR Flamengo"), jersey = 22),
            rp("Alex Sandro", Position.LB, 77, 35, "Brazil", 180, "LEFT", 77, 565, 21, 58, listOf("5x Serie A", "Copa America"), listOf("Juventus", "CR Flamengo"), jersey = 26),
            rp("Erick Pulgar", Position.CDM, 79, 32, "Chile", 187, "RIGHT", 79, 385, 26, 24, listOf("Copa America"), listOf("Fiorentina", "CR Flamengo"), jersey = 5),
            rp("Lucas Paqueta", Position.CAM, 83, 29, "Brazil", 180, "LEFT", 84, 360, 64, 54, listOf("Copa America", "Conference League"), listOf("West Ham", "CR Flamengo"), jersey = 10),
            rp("Giorgian de Arrascaeta", Position.CAM, 83, 32, "Uruguay", 174, "RIGHT", 83, 505, 134, 144, listOf("2x Copa Libertadores"), listOf("CR Flamengo"), jersey = 14),
            rp("Pedro", Position.ST, 83, 29, "Brazil", 185, "RIGHT", 84, 365, 188, 38, listOf("Copa Libertadores Golden Boot"), listOf("CR Flamengo"), jersey = 9)
        ),
        "br_pal" to listOf(
            rp("Carlos Miguel", Position.GK, 78, 28, "Brazil", 204, "RIGHT", 83, 115, 0, 0, emptyList(), listOf("Nottingham Forest", "SE Palmeiras"), jersey = 1),
            rp("Gustavo Gomez", Position.CB, 81, 33, "Paraguay", 185, "RIGHT", 81, 470, 48, 10, listOf("3x Copa Libertadores"), listOf("AC Milan", "SE Palmeiras"), jersey = 15),
            rp("Joaquin Piquerez", Position.LB, 79, 28, "Uruguay", 184, "LEFT", 80, 295, 16, 28, listOf("2x Copa Libertadores"), listOf("SE Palmeiras"), jersey = 22),
            rp("Andreas Pereira", Position.CM, 80, 30, "Brazil", 178, "RIGHT", 80, 385, 42, 48, emptyList(), listOf("Man United", "Fulham", "SE Palmeiras"), jersey = 18),
            rp("Felipe Anderson", Position.RW, 79, 33, "Brazil", 175, "RIGHT", 79, 545, 92, 86, listOf("Olympic Gold"), listOf("Lazio", "SE Palmeiras"), jersey = 7),
            rp("Jhon Arias", Position.RW, 81, 29, "Colombia", 170, "RIGHT", 82, 345, 58, 72, listOf("Copa Libertadores"), listOf("Fluminense", "SE Palmeiras"), jersey = 21),
            rp("Vitor Roque", Position.ST, 81, 21, "Brazil", 174, "RIGHT", 89, 155, 58, 14, emptyList(), listOf("FC Barcelona", "Real Betis", "SE Palmeiras"), wonder = true, jersey = 9),
            rp("Jose Manuel Lopez", Position.ST, 79, 26, "Argentina", 188, "LEFT", 82, 225, 76, 18, emptyList(), listOf("SE Palmeiras"), jersey = 42)
        ),
        "br_bot" to listOf(
            rp("Igor Jesus", Position.ST, 80, 25, "Brazil", 179, "RIGHT", 84, 210, 78, 22, listOf("Copa Libertadores"), listOf("Botafogo FR"), jersey = 99)
        ),
        "br_cam" to listOf(
            rp("Hulk", Position.ST, 78, 40, "Brazil", 180, "LEFT", 78, 810, 434, 178, listOf("Europa League", "Brasileirao Golden Boot"), listOf("Atletico Mineiro"), jersey = 7),
            rp("Paulinho", Position.LW, 80, 26, "Brazil", 177, "RIGHT", 83, 295, 94, 34, listOf("Olympic Gold"), listOf("Bayer Leverkusen", "Atletico Mineiro"), jersey = 10)
        ),
        "br_spfc" to listOf(
            rp("Lucas Moura", Position.RW, 79, 34, "Brazil", 172, "RIGHT", 79, 610, 140, 100, listOf("4x Ligue 1"), listOf("PSG", "Tottenham", "Sao Paulo FC"), jersey = 7),
            rp("Jonathan Calleri", Position.ST, 79, 33, "Argentina", 181, "RIGHT", 79, 460, 164, 38, listOf("Copa do Brasil"), listOf("Sao Paulo FC"), jersey = 9)
        ),
        "br_cor" to listOf(
            rp("Rodrigo Garro", Position.CAM, 81, 28, "Argentina", 174, "LEFT", 83, 240, 52, 56, emptyList(), listOf("SC Corinthians"), jersey = 10),
            rp("Yuri Alberto", Position.ST, 80, 25, "Brazil", 182, "RIGHT", 84, 300, 114, 26, listOf("Brasileirao Top Scorer"), listOf("SC Corinthians"), jersey = 9)
        ),
        "ar_riv" to listOf(
            rp("Franco Armani", Position.GK, 77, 40, "Argentina", 189, "RIGHT", 77, 645, 0, 0, listOf("FIFA World Cup", "2x Copa Libertadores"), listOf("River Plate"), jersey = 1),
            rp("Gonzalo Montiel", Position.RB, 79, 29, "Argentina", 175, "RIGHT", 79, 355, 16, 32, listOf("FIFA World Cup", "2x Copa America", "Europa League"), listOf("Sevilla", "River Plate"), jersey = 4),
            rp("Marcos Acuna", Position.LB, 78, 35, "Argentina", 172, "LEFT", 78, 495, 30, 62, listOf("FIFA World Cup", "2x Copa America"), listOf("Sevilla", "River Plate"), jersey = 24),
            rp("Agustin Ruberto", Position.ST, 75, 20, "Argentina", 185, "RIGHT", 86, 65, 24, 6, listOf("U17 WC Golden Boot"), listOf("River Plate"), wonder = true, jersey = 32),
            rp("Miguel Borja", Position.ST, 78, 33, "Colombia", 183, "RIGHT", 78, 465, 212, 28, listOf("Copa Libertadores"), listOf("River Plate"), jersey = 9)
        ),
        "ar_boc" to listOf(
            rp("Ayrton Costa", Position.CB, 76, 27, "Argentina", 179, "LEFT", 80, 165, 6, 4, emptyList(), listOf("Independiente", "Boca Juniors"), jersey = 32),
            rp("Leandro Paredes", Position.CDM, 81, 32, "Argentina", 180, "RIGHT", 81, 465, 34, 48, listOf("FIFA World Cup", "2x Copa America"), listOf("PSG", "AS Roma", "Boca Juniors"), jersey = 5),
            rp("Rodrigo Battaglia", Position.CDM, 77, 35, "Argentina", 187, "RIGHT", 77, 395, 22, 18, emptyList(), listOf("Atletico Mineiro", "Boca Juniors"), jersey = 25),
            rp("Carlos Palacios", Position.CAM, 77, 26, "Chile", 180, "RIGHT", 81, 215, 42, 34, emptyList(), listOf("Colo-Colo", "Boca Juniors"), jersey = 8),
            rp("Edinson Cavani", Position.ST, 77, 39, "Uruguay", 184, "RIGHT", 77, 855, 464, 92, listOf("Copa America", "6x Ligue 1"), listOf("PSG", "Man United", "Boca Juniors"), contract = 1, jersey = 10)
        ),
        "ar_rac" to listOf(
            rp("Juan Fernando Quintero", Position.CAM, 77, 33, "Colombia", 169, "LEFT", 77, 405, 76, 80, listOf("Copa Libertadores", "Copa Sudamericana"), listOf("River Plate", "Racing Club"), jersey = 8),
            rp("Adrian Martinez", Position.ST, 78, 34, "Argentina", 179, "LEFT", 78, 345, 152, 24, listOf("Copa Sudamericana Top Scorer"), listOf("Racing Club"), jersey = 9)
        ),
        "ar_ind" to listOf(
            rp("Rodrigo Rey", Position.GK, 76, 35, "Argentina", 190, "RIGHT", 76, 370, 0, 0, emptyList(), listOf("Independiente"), jersey = 33),
            rp("Gabriel Avalos", Position.ST, 74, 36, "Paraguay", 188, "RIGHT", 74, 360, 110, 20, emptyList(), listOf("Independiente"), jersey = 9)
        ),

        // ==================== TURKEY, NETHERLANDS, PORTUGAL (2026/27) ====================
        "tr_gal" to listOf(
            rp("Ugurcan Cakir", Position.GK, 81, 30, "Turkey", 191, "RIGHT", 81, 330, 0, 0, listOf("Super Lig"), listOf("Trabzonspor", "Galatasaray SK"), jersey = 1),
            rp("Davinson Sanchez", Position.CB, 82, 30, "Colombia", 187, "RIGHT", 82, 385, 16, 7, listOf("2x Super Lig"), listOf("Tottenham", "Galatasaray SK"), jersey = 6),
            rp("Wilfried Singo", Position.RB, 82, 26, "Ivory Coast", 190, "RIGHT", 85, 225, 12, 18, listOf("AFCON"), listOf("AS Monaco", "Galatasaray SK"), jersey = 90),
            rp("Lucas Torreira", Position.CDM, 82, 30, "Uruguay", 166, "RIGHT", 82, 420, 26, 28, listOf("3x Super Lig", "FA Cup"), listOf("Arsenal", "Galatasaray SK"), jersey = 34),
            rp("Ilkay Gundogan", Position.CM, 82, 36, "Germany", 180, "RIGHT", 82, 650, 116, 94, listOf("Champions League", "5x Premier League"), listOf("Man City", "FC Barcelona", "Galatasaray SK"), jersey = 8),
            rp("Gabriel Sara", Position.CM, 82, 27, "Brazil", 177, "LEFT", 85, 265, 42, 48, listOf("Super Lig"), listOf("Norwich City", "Galatasaray SK"), jersey = 20),
            rp("Baris Alper Yilmaz", Position.RW, 82, 26, "Turkey", 186, "RIGHT", 85, 230, 44, 32, listOf("3x Super Lig"), listOf("Galatasaray SK"), jersey = 53),
            rp("Leroy Sane", Position.RW, 83, 30, "Germany", 183, "LEFT", 83, 465, 126, 108, listOf("2x Premier League", "4x Bundesliga"), listOf("Man City", "Bayern Munich", "Galatasaray SK"), jersey = 10),
            rp("Rafael Leao", Position.LW, 86, 27, "Portugal", 188, "RIGHT", 88, 330, 96, 78, listOf("Serie A MVP"), listOf("AC Milan", "Galatasaray SK"), jersey = 17),
            rp("Mauro Icardi", Position.ST, 83, 33, "Argentina", 181, "RIGHT", 83, 515, 278, 52, listOf("2x Capocannoniere", "3x Super Lig"), listOf("Inter Milan", "PSG", "Galatasaray SK"), jersey = 9),
            rp("Victor Osimhen", Position.ST, 89, 27, "Nigeria", 186, "RIGHT", 91, 305, 178, 38, listOf("African Footballer of Year", "Super Lig Golden Boot"), listOf("SSC Napoli", "Galatasaray SK"), jersey = 45)
        ),
        "tr_fen" to listOf(
            rp("Ederson", Position.GK, 85, 33, "Brazil", 188, "LEFT", 85, 465, 0, 6, listOf("6x Premier League", "Champions League"), listOf("Benfica", "Man City", "Fenerbahce SK"), jersey = 31),
            rp("Milan Skriniar", Position.CB, 82, 31, "Slovakia", 188, "RIGHT", 82, 415, 18, 8, listOf("Serie A", "Ligue 1"), listOf("Inter Milan", "PSG", "Fenerbahce SK"), jersey = 37),
            rp("Nathan Ake", Position.CB, 82, 31, "Netherlands", 180, "LEFT", 82, 395, 24, 12, listOf("4x Premier League", "Champions League"), listOf("Man City", "Fenerbahce SK"), jersey = 6),
            rp("Nelson Semedo", Position.RB, 80, 33, "Portugal", 177, "RIGHT", 80, 465, 14, 42, listOf("2x La Liga"), listOf("FC Barcelona", "Wolves", "Fenerbahce SK"), jersey = 27),
            rp("N'Golo Kante", Position.CDM, 83, 35, "France", 168, "RIGHT", 83, 560, 28, 38, listOf("FIFA World Cup", "Champions League", "2x Premier League"), listOf("Chelsea", "Al Ittihad", "Fenerbahce SK"), jersey = 7),
            rp("Matteo Guendouzi", Position.CM, 81, 27, "France", 185, "RIGHT", 83, 345, 26, 34, emptyList(), listOf("Arsenal", "Marseille", "Lazio", "Fenerbahce SK"), jersey = 8),
            rp("Marco Asensio", Position.CAM, 81, 30, "Spain", 182, "LEFT", 81, 430, 88, 76, listOf("3x Champions League", "3x La Liga"), listOf("Real Madrid", "PSG", "Fenerbahce SK"), jersey = 21),
            rp("Anderson Talisca", Position.CAM, 80, 32, "Brazil", 190, "LEFT", 80, 430, 198, 46, listOf("Primeira Liga", "Super Lig"), listOf("Al Nassr", "Fenerbahce SK"), jersey = 94),
            rp("Kerem Akturkoglu", Position.LW, 81, 28, "Turkey", 173, "RIGHT", 82, 295, 76, 62, listOf("2x Super Lig"), listOf("Galatasaray", "Benfica", "Fenerbahce SK"), jersey = 9),
            rp("Mason Greenwood", Position.RW, 83, 25, "England", 181, "LEFT", 86, 245, 84, 32, emptyList(), listOf("Man United", "Marseille", "Fenerbahce SK"), jersey = 10),
            rp("Romelu Lukaku", Position.ST, 82, 33, "Belgium", 191, "LEFT", 82, 680, 336, 94, listOf("2x Serie A", "FA Cup"), listOf("Inter Milan", "Napoli", "Fenerbahce SK"), jersey = 90)
        ),
        "tr_bes" to listOf(
            rp("Gedson Fernandes", Position.CM, 80, 27, "Portugal", 183, "RIGHT", 83, 270, 24, 30, listOf("Turkish Cup"), listOf("Benfica", "Besiktas JK"), jersey = 83),
            rp("Semih Kilicsoy", Position.ST, 79, 21, "Turkey", 178, "RIGHT", 87, 115, 34, 12, listOf("Turkish Cup"), listOf("Besiktas JK"), wonder = true, jersey = 9),
            rp("Ciro Immobile", Position.ST, 79, 36, "Italy", 185, "RIGHT", 79, 615, 314, 66, listOf("European Golden Shoe", "4x Capocannoniere"), listOf("Lazio", "Besiktas JK"), jersey = 17)
        ),
        "tr_tra" to listOf(
            rp("Fabinho", Position.CDM, 81, 33, "Brazil", 188, "RIGHT", 81, 535, 38, 30, listOf("Champions League", "Premier League"), listOf("Liverpool", "Al Ittihad", "Trabzonspor"), jersey = 6),
            rp("Mohamed Salah", Position.RW, 88, 34, "Egypt", 175, "LEFT", 88, 635, 342, 158, listOf("4x PL Golden Boot", "PFA POTY", "2x Premier League", "Champions League"), listOf("AS Roma", "Liverpool FC", "Trabzonspor"), jersey = 10),
            rp("Edin Visca", Position.RW, 75, 36, "Bosnia", 172, "RIGHT", 75, 560, 142, 162, listOf("2x Super Lig"), listOf("Trabzonspor"), jersey = 7),
            rp("Simon Banza", Position.ST, 79, 30, "DR Congo", 189, "RIGHT", 79, 280, 118, 22, emptyList(), listOf("SC Braga", "Trabzonspor"), jersey = 17)
        ),
        "nl_ajx" to listOf(
            rp("Marc-Andre ter Stegen", Position.GK, 86, 34, "Germany", 187, "RIGHT", 86, 575, 0, 2, listOf("Champions League", "6x La Liga"), listOf("FC Barcelona", "AFC Ajax"), jersey = 1),
            rp("Sofyan Amrabat", Position.CDM, 80, 30, "Morocco", 185, "RIGHT", 80, 365, 9, 14, listOf("FA Cup", "World Cup Semifinalist"), listOf("Man United", "Fenerbahce", "AFC Ajax"), jersey = 6),
            rp("Julian Brandt", Position.CAM, 83, 30, "Germany", 185, "RIGHT", 83, 470, 88, 98, listOf("DFB-Pokal"), listOf("Borussia Dortmund", "AFC Ajax"), jersey = 10),
            rp("Kenneth Taylor", Position.CM, 80, 24, "Netherlands", 182, "LEFT", 84, 210, 32, 26, listOf("Eredivisie"), listOf("AFC Ajax"), jersey = 8),
            rp("Viktor Tsygankov", Position.RW, 81, 29, "Ukraine", 178, "LEFT", 82, 315, 108, 76, emptyList(), listOf("Girona", "AFC Ajax"), jersey = 15),
            rp("Simon Adingra", Position.LW, 79, 24, "Ivory Coast", 175, "RIGHT", 84, 175, 34, 24, listOf("AFCON"), listOf("Brighton", "AFC Ajax"), jersey = 11),
            rp("Marcos Leonardo", Position.ST, 81, 23, "Brazil", 175, "RIGHT", 87, 250, 102, 22, emptyList(), listOf("Santos", "Benfica", "Al Hilal", "AFC Ajax"), wonder = true, jersey = 9),
            rp("Kasper Dolberg", Position.ST, 79, 29, "Denmark", 187, "RIGHT", 80, 345, 118, 28, emptyList(), listOf("Anderlecht", "AFC Ajax"), jersey = 25)
        ),
        "nl_psv" to listOf(
            rp("Nick Olij", Position.GK, 78, 31, "Netherlands", 185, "RIGHT", 79, 275, 0, 0, emptyList(), listOf("Sparta Rotterdam", "PSV Eindhoven"), jersey = 1),
            rp("Lutsharel Geertruida", Position.RB, 82, 26, "Netherlands", 185, "RIGHT", 85, 295, 28, 18, listOf("Eredivisie"), listOf("Feyenoord", "RB Leipzig", "PSV Eindhoven"), jersey = 4),
            rp("Sergino Dest", Position.RB, 80, 26, "USA", 175, "RIGHT", 82, 265, 16, 34, listOf("2x Eredivisie"), listOf("FC Barcelona", "PSV Eindhoven"), jersey = 8),
            rp("Guus Til", Position.CAM, 79, 29, "Netherlands", 186, "RIGHT", 80, 355, 92, 44, listOf("2x Eredivisie"), listOf("PSV Eindhoven"), jersey = 20),
            rp("Ivan Perisic", Position.LW, 79, 37, "Croatia", 186, "LEFT", 79, 735, 182, 148, listOf("Champions League", "Serie A", "Eredivisie"), listOf("Inter Milan", "Bayern", "PSV Eindhoven"), jersey = 5),
            rp("Ricardo Pepi", Position.ST, 80, 23, "USA", 185, "RIGHT", 86, 195, 78, 18, listOf("2x Eredivisie"), listOf("PSV Eindhoven"), wonder = true, jersey = 14)
        ),
        "nl_fey" to listOf(
            rp("Tjark Ernst", Position.GK, 75, 23, "Germany", 193, "RIGHT", 82, 115, 0, 0, emptyList(), listOf("Hertha BSC", "Feyenoord"), jersey = 1),
            rp("Anis Hadj Moussa", Position.RW, 78, 24, "Algeria", 176, "LEFT", 84, 130, 26, 18, emptyList(), listOf("Feyenoord"), jersey = 23),
            rp("Reiss Nelson", Position.LW, 77, 27, "England", 175, "RIGHT", 80, 210, 36, 32, listOf("FA Cup"), listOf("Arsenal", "Feyenoord"), jersey = 11),
            rp("Shaqueel van Persie", Position.ST, 73, 20, "Netherlands", 184, "LEFT", 84, 42, 14, 5, emptyList(), listOf("Feyenoord"), wonder = true, jersey = 19)
        ),
        "nl_az" to listOf(
            rp("Troy Parrott", Position.ST, 77, 24, "Ireland", 185, "RIGHT", 83, 220, 68, 16, emptyList(), listOf("Tottenham", "AZ Alkmaar"), jersey = 9),
            rp("Ruben van Bommel", Position.LW, 77, 22, "Netherlands", 192, "RIGHT", 85, 135, 32, 16, emptyList(), listOf("AZ Alkmaar"), wonder = true, jersey = 7)
        ),
        "pt_ben" to listOf(
            rp("Anatoliy Trubin", Position.GK, 83, 25, "Ukraine", 199, "RIGHT", 88, 230, 0, 0, listOf("Ukrainian Premier League"), listOf("Shakhtar", "SL Benfica"), jersey = 1),
            rp("Tomas Araujo", Position.CB, 82, 24, "Portugal", 187, "RIGHT", 87, 145, 5, 4, emptyList(), listOf("SL Benfica"), wonder = true, jersey = 44),
            rp("Joao Palhinha", Position.CDM, 83, 31, "Portugal", 190, "RIGHT", 83, 415, 28, 14, listOf("Bundesliga", "Primeira Liga"), listOf("Fulham", "Bayern", "SL Benfica"), jersey = 6),
            rp("Heorhii Sudakov", Position.CAM, 82, 24, "Ukraine", 177, "RIGHT", 87, 195, 42, 34, listOf("Ukrainian Premier League"), listOf("Shakhtar", "SL Benfica"), wonder = true, jersey = 10),
            rp("Claudio Echeverri", Position.CAM, 79, 20, "Argentina", 171, "RIGHT", 89, 85, 18, 16, emptyList(), listOf("River Plate", "Man City", "SL Benfica"), wonder = true, jersey = 30),
            rp("Rafa Silva", Position.CAM, 80, 33, "Portugal", 172, "RIGHT", 80, 515, 140, 108, listOf("Euro 2016", "3x Primeira Liga"), listOf("Besiktas", "SL Benfica"), jersey = 27),
            rp("Vangelis Pavlidis", Position.ST, 83, 28, "Greece", 186, "RIGHT", 84, 310, 158, 30, listOf("Eredivisie Golden Boot"), listOf("AZ Alkmaar", "SL Benfica"), jersey = 14)
        ),
        "pt_por" to listOf(
            rp("Diogo Costa", Position.GK, 86, 27, "Portugal", 186, "RIGHT", 89, 260, 0, 1, listOf("2x Primeira Liga", "Nations League"), listOf("FC Porto"), jersey = 99),
            rp("Jakub Kiwior", Position.CB, 80, 26, "Poland", 189, "LEFT", 83, 225, 8, 6, emptyList(), listOf("Arsenal", "FC Porto"), jersey = 15),
            rp("Jan Bednarek", Position.CB, 78, 30, "Poland", 189, "RIGHT", 78, 375, 14, 7, emptyList(), listOf("Southampton", "FC Porto"), jersey = 35),
            rp("Seko Fofana", Position.CM, 79, 31, "Ivory Coast", 185, "RIGHT", 79, 375, 50, 28, listOf("AFCON"), listOf("Lens", "Al Nassr", "FC Porto"), jersey = 8),
            rp("Hwang In-Beom", Position.CM, 80, 30, "South Korea", 177, "RIGHT", 80, 340, 42, 46, emptyList(), listOf("Feyenoord", "FC Porto"), jersey = 6),
            rp("Gabri Veiga", Position.CAM, 81, 24, "Spain", 184, "RIGHT", 87, 185, 34, 22, listOf("AFC CL Elite"), listOf("Al Ahli Saudi", "FC Porto"), jersey = 24),
            rp("Borja Sainz", Position.LW, 79, 25, "Spain", 174, "RIGHT", 84, 185, 52, 22, emptyList(), listOf("Norwich City", "FC Porto"), jersey = 17)
        ),
        "pt_scp" to listOf(
            rp("Rui Silva", Position.GK, 80, 32, "Portugal", 191, "LEFT", 80, 335, 0, 0, listOf("Copa del Rey"), listOf("Real Betis", "Sporting CP"), jersey = 1),
            rp("Zeno Debast", Position.CB, 81, 23, "Belgium", 191, "RIGHT", 87, 175, 6, 7, listOf("Primeira Liga"), listOf("Anderlecht", "Sporting CP"), wonder = true, jersey = 6),
            rp("Fotis Ioannidis", Position.ST, 80, 26, "Greece", 187, "RIGHT", 84, 265, 98, 26, emptyList(), listOf("Panathinaikos", "Sporting CP"), jersey = 9),
            rp("Luis Suarez (COL)", Position.ST, 80, 29, "Colombia", 185, "RIGHT", 81, 315, 118, 28, emptyList(), listOf("Almeria", "Sporting CP"), jersey = 97)
        ),
        "pt_bra" to listOf(
            rp("Matheus", Position.GK, 78, 34, "Brazil", 187, "RIGHT", 78, 415, 0, 0, listOf("Taca de Portugal"), listOf("SC Braga"), jersey = 1),
            rp("Ricardo Horta", Position.LW, 80, 32, "Portugal", 173, "RIGHT", 80, 495, 152, 88, listOf("Taca de Portugal"), listOf("SC Braga"), jersey = 21)
        ),

        // ==================== PAN-AFRICAN PRO LEAGUE (2026/27) ====================
        "af_wyd" to listOf(
            rp("El Mehdi Benabid", Position.GK, 73, 28, "Morocco", 188, "RIGHT", 76, 175, 0, 0, emptyList(), listOf("AS FAR", "Wydad AC"), jersey = 1),
            rp("Abdelmounaim Boutouil", Position.CB, 73, 28, "Morocco", 187, "LEFT", 75, 195, 11, 4, listOf("PSL"), listOf("Sundowns", "Wydad AC"), jersey = 4),
            rp("Oussama Zemraoui", Position.CM, 74, 24, "Morocco", 177, "RIGHT", 80, 140, 18, 22, emptyList(), listOf("Wydad AC"), jersey = 8),
            rp("Hamza Hannouri", Position.ST, 74, 28, "Morocco", 181, "RIGHT", 76, 215, 68, 18, emptyList(), listOf("FUS Rabat", "Wydad AC"), jersey = 9)
        ),
        "af_raj" to listOf(
            rp("Anas Zniti", Position.GK, 74, 38, "Morocco", 184, "RIGHT", 74, 465, 0, 0, listOf("Botola Pro", "CAF Confed"), listOf("Raja CA"), jersey = 1),
            rp("Sabir Bougrine", Position.CAM, 74, 30, "Morocco", 176, "RIGHT", 74, 275, 38, 42, listOf("Botola Pro"), listOf("Esperance", "Raja CA"), jersey = 10),
            rp("Yousri Bouzok", Position.RW, 76, 30, "Algeria", 176, "LEFT", 76, 270, 58, 42, listOf("Botola Pro MVP"), listOf("Raja CA"), jersey = 26)
        ),
        "af_est" to listOf(
            rp("Amanallah Memmiche", Position.GK, 76, 22, "Tunisia", 191, "RIGHT", 84, 115, 0, 0, listOf("Tunisian Ligue 1"), listOf("Esperance de Tunis"), wonder = true, jersey = 1),
            rp("Yassine Meriah", Position.CB, 74, 33, "Tunisia", 188, "RIGHT", 74, 370, 22, 6, listOf("Tunisian Ligue 1"), listOf("Esperance de Tunis"), jersey = 5),
            rp("Yan Sasse", Position.RW, 75, 29, "Brazil", 174, "LEFT", 76, 250, 48, 28, listOf("Tunisian Ligue 1"), listOf("Esperance de Tunis"), jersey = 10),
            rp("Youssef Belaili", Position.LW, 77, 34, "Algeria", 178, "RIGHT", 77, 410, 134, 106, listOf("AFCON", "2x CAF Champions League"), listOf("MC Alger", "Esperance de Tunis"), jersey = 11)
        ),
        "af_sun" to listOf(
            rp("Ronwen Williams", Position.GK, 78, 34, "South Africa", 184, "RIGHT", 78, 460, 0, 0, listOf("AFCON Best GK", "African Football League"), listOf("Mamelodi Sundowns"), jersey = 30),
            rp("Khuliso Mudau", Position.RB, 76, 31, "South Africa", 178, "RIGHT", 76, 295, 14, 24, listOf("PSL"), listOf("Mamelodi Sundowns"), jersey = 25),
            rp("Teboho Mokoena", Position.CDM, 78, 29, "South Africa", 176, "RIGHT", 79, 300, 34, 28, listOf("AFCON Bronze"), listOf("Mamelodi Sundowns"), jersey = 4),
            rp("Lucas Ribeiro Costa", Position.CAM, 78, 28, "Brazil", 174, "LEFT", 79, 230, 62, 38, listOf("PSL POTY"), listOf("Mamelodi Sundowns"), jersey = 10),
            rp("Percy Tau", Position.LW, 76, 32, "South Africa", 170, "LEFT", 76, 330, 66, 46, listOf("CAF Interclub POTY", "2x CAF CL"), listOf("Brighton", "Al Ahly", "Mamelodi Sundowns"), jersey = 22),
            rp("Peter Shalulile", Position.ST, 77, 33, "Namibia", 177, "RIGHT", 77, 345, 152, 32, listOf("3x PSL Golden Boot"), listOf("Mamelodi Sundowns"), jersey = 38)
        ),
        "af_mca" to listOf(
            rp("Abdelatif Ramdane", Position.GK, 71, 25, "Algeria", 188, "RIGHT", 77, 110, 0, 0, listOf("Algerian Ligue 1"), listOf("MC Alger"), jersey = 1),
            rp("Ayoub Ghezala", Position.CB, 72, 31, "Algeria", 186, "RIGHT", 73, 245, 12, 4, listOf("Algerian Ligue 1"), listOf("MC Alger"), jersey = 5),
            rp("Marwane Khelif", Position.LB, 71, 26, "Algeria", 178, "LEFT", 76, 155, 6, 14, listOf("Algerian Ligue 1"), listOf("MC Alger"), jersey = 3),
            rp("Mohamed Zougrana", Position.CDM, 73, 25, "Ivory Coast", 182, "RIGHT", 79, 145, 10, 12, listOf("Algerian Ligue 1"), listOf("MC Alger"), jersey = 6),
            rp("Chahreddine Boukholda", Position.CAM, 72, 30, "Algeria", 177, "RIGHT", 73, 235, 34, 28, listOf("Algerian Ligue 1"), listOf("MC Alger"), jersey = 10),
            rp("Kipre Zunon", Position.RW, 73, 25, "Ivory Coast", 175, "LEFT", 78, 130, 32, 18, listOf("Algerian Ligue 1"), listOf("MC Alger"), jersey = 7)
        ),
        "af_ber" to listOf(
            rp("Munir El Kajoui", Position.GK, 75, 37, "Morocco", 192, "RIGHT", 75, 425, 0, 0, listOf("Botola Pro", "CAF Confed"), listOf("Malaga", "RS Berkane"), jersey = 12),
            rp("Jamal Harkass", Position.CB, 74, 31, "Morocco", 186, "RIGHT", 74, 265, 12, 5, listOf("Botola Pro"), listOf("Wydad AC", "RS Berkane"), jersey = 24),
            rp("Ismael Kandouss", Position.CB, 74, 29, "Morocco", 192, "RIGHT", 76, 255, 10, 4, emptyList(), listOf("Gent", "RS Berkane"), jersey = 4),
            rp("Youssef Ait Bennasser", Position.CM, 74, 30, "Morocco", 184, "RIGHT", 74, 295, 22, 24, listOf("Botola Pro"), listOf("Monaco", "RS Berkane"), jersey = 8),
            rp("Mounir Chouiar", Position.LW, 75, 27, "Morocco", 177, "RIGHT", 77, 255, 42, 36, emptyList(), listOf("Dijon", "RS Berkane"), jersey = 11),
            rp("Oussama Lamlioui", Position.ST, 74, 30, "Morocco", 182, "RIGHT", 75, 240, 74, 18, listOf("CAF Confed"), listOf("RS Berkane"), jersey = 9)
        ),

        // ==================== ASIAN ELITE LEAGUE (2026/27) ====================
        "as_ain" to listOf(
            rp("Khalid Eisa", Position.GK, 74, 37, "UAE", 179, "RIGHT", 74, 435, 0, 0, listOf("AFC Champions League"), listOf("Al Ain FC"), jersey = 17),
            rp("Kaku", Position.CAM, 77, 31, "Paraguay", 170, "LEFT", 77, 385, 86, 102, listOf("AFC Champions League"), listOf("Al Ain FC"), jersey = 10),
            rp("Soufiane Rahimi", Position.ST, 81, 30, "Morocco", 180, "RIGHT", 81, 340, 144, 58, listOf("AFC CL MVP", "Olympic Top Scorer"), listOf("Raja CA", "Al Ain FC"), jersey = 21),
            rp("Kodjo Fo-Doh Laba", Position.ST, 77, 34, "Togo", 185, "RIGHT", 77, 365, 198, 34, listOf("UAE Pro League Golden Boot"), listOf("Al Ain FC"), jersey = 9)
        ),
        "as_sad" to listOf(
            rp("Meshaal Barsham", Position.GK, 76, 28, "Qatar", 182, "RIGHT", 78, 210, 0, 0, listOf("2x Asian Cup"), listOf("Al Sadd SC"), jersey = 22),
            rp("Alessio Romagnoli", Position.CB, 80, 31, "Italy", 185, "LEFT", 80, 410, 16, 7, listOf("Serie A"), listOf("AC Milan", "SS Lazio", "Al Sadd SC"), jersey = 13),
            rp("Marcelo Brozovic", Position.CDM, 82, 34, "Croatia", 181, "RIGHT", 82, 575, 52, 62, listOf("Serie A", "World Cup Finalist"), listOf("Inter Milan", "Al Nassr", "Al Sadd SC"), jersey = 77),
            rp("Claudinho", Position.CAM, 80, 29, "Brazil", 170, "RIGHT", 81, 325, 76, 68, listOf("Olympic Gold", "Russian Premier MVP"), listOf("Zenit", "Al Sadd SC"), jersey = 10),
            rp("Akram Afif", Position.LW, 81, 30, "Qatar", 177, "RIGHT", 81, 370, 162, 138, listOf("2x AFC Player of Year", "2x Asian Cup"), listOf("Al Sadd SC"), jersey = 84),
            rp("Roberto Firmino", Position.ST, 79, 35, "Brazil", 181, "RIGHT", 79, 645, 226, 138, listOf("Champions League", "Premier League", "AFC CL Elite"), listOf("Liverpool", "Al Ahli Saudi", "Al Sadd SC"), jersey = 9)
        ),
        "as_kob" to listOf(
            rp("Yoshinori Muto", Position.RW, 75, 34, "Japan", 179, "RIGHT", 75, 415, 98, 52, listOf("2x J1 League"), listOf("Vissel Kobe"), jersey = 11),
            rp("Yuya Osako", Position.ST, 76, 36, "Japan", 182, "RIGHT", 76, 525, 164, 58, listOf("J1 League MVP"), listOf("Vissel Kobe"), jersey = 10)
        ),
        "as_uls" to listOf(
            rp("Jo Hyeon-woo", Position.GK, 76, 35, "South Korea", 189, "RIGHT", 76, 445, 0, 0, listOf("K League MVP", "AFC CL"), listOf("Ulsan HD"), jersey = 21),
            rp("Joo Min-kyu", Position.ST, 74, 36, "South Korea", 183, "RIGHT", 74, 405, 158, 28, listOf("2x K League Golden Boot"), listOf("Ulsan HD"), jersey = 18)
        ),

        // ==================== NORTH AMERICA (MLS & LIGA MX 2026) ====================
        "na_mia" to listOf(
            rp("Drake Callender", Position.GK, 75, 29, "USA", 191, "RIGHT", 77, 195, 0, 0, listOf("Leagues Cup"), listOf("Inter Miami CF"), jersey = 1),
            rp("Jordi Alba", Position.LB, 79, 37, "Spain", 170, "LEFT", 79, 735, 46, 146, listOf("Champions League", "Euro 2012", "6x La Liga"), listOf("FC Barcelona", "Inter Miami CF"), jersey = 18),
            rp("Sergio Busquets", Position.CDM, 79, 38, "Spain", 189, "RIGHT", 79, 870, 23, 66, listOf("FIFA World Cup", "3x Champions League"), listOf("FC Barcelona", "Inter Miami CF"), jersey = 5),
            rp("Rodrigo De Paul", Position.CM, 83, 32, "Argentina", 180, "RIGHT", 83, 440, 46, 66, listOf("FIFA World Cup", "2x Copa America"), listOf("Atletico Madrid", "Inter Miami CF"), jersey = 7),
            rp("Lionel Messi", Position.CAM, 88, 39, "Argentina", 170, "LEFT", 88, 1145, 892, 402, listOf("8x Ballon d'Or", "FIFA World Cup", "2x Copa America", "4x Champions League"), listOf("FC Barcelona", "PSG", "Inter Miami CF"), contract = 1, jersey = 10),
            rp("Luis Suarez", Position.ST, 80, 39, "Uruguay", 182, "RIGHT", 80, 925, 536, 260, listOf("2x Golden Shoe", "Champions League"), listOf("Liverpool", "FC Barcelona", "Inter Miami CF"), contract = 1, jersey = 9)
        ),
        "na_lafc" to listOf(
            rp("Hugo Lloris", Position.GK, 77, 39, "France", 188, "LEFT", 77, 790, 0, 0, listOf("FIFA World Cup"), listOf("Tottenham", "LAFC"), jersey = 1),
            rp("Denis Bouanga", Position.LW, 80, 32, "Gabon", 180, "RIGHT", 80, 400, 162, 58, listOf("MLS Golden Boot"), listOf("LAFC"), jersey = 99),
            rp("Olivier Giroud", Position.ST, 77, 40, "France", 193, "LEFT", 77, 805, 312, 96, listOf("FIFA World Cup", "Champions League"), listOf("AC Milan", "LAFC"), contract = 1, jersey = 9)
        ),
        "na_ame" to listOf(
            rp("Luis Malagon", Position.GK, 78, 29, "Mexico", 183, "RIGHT", 80, 250, 0, 0, listOf("3x Liga MX"), listOf("Club America"), jersey = 1),
            rp("Alvaro Fidalgo", Position.CM, 79, 29, "Spain", 174, "RIGHT", 80, 310, 22, 46, listOf("3x Liga MX"), listOf("Club America"), jersey = 8),
            rp("Henry Martin", Position.ST, 78, 34, "Mexico", 177, "RIGHT", 78, 425, 152, 60, listOf("Liga MX Golden Boot"), listOf("Club America"), jersey = 21)
        ),
        "na_mon" to listOf(
            rp("Sergio Canales", Position.CAM, 80, 35, "Spain", 176, "LEFT", 80, 545, 106, 98, listOf("Nations League"), listOf("Real Betis", "CF Monterrey"), jersey = 10),
            rp("Lucas Ocampos", Position.LW, 79, 32, "Argentina", 187, "RIGHT", 79, 495, 104, 62, listOf("2x Europa League"), listOf("Sevilla", "CF Monterrey"), jersey = 29),
            rp("German Berterame", Position.ST, 78, 28, "Mexico", 175, "RIGHT", 80, 280, 104, 22, emptyList(), listOf("CF Monterrey"), jersey = 7)
        )
    )

    val freeAgents: List<RealPlayerSeed> = listOf(
        rp("Robert Lewandowski", Position.ST, 84, 38, "Poland", 185, "RIGHT", 84, 815, 632, 152, listOf("2x FIFA The Best", "2x Golden Shoe", "Champions League"), listOf("Bayern Munich", "FC Barcelona"), contract = 0),
        rp("Sergio Ramos", Position.CB, 78, 40, "Spain", 184, "RIGHT", 78, 865, 122, 44, listOf("FIFA World Cup", "2x Euro", "4x Champions League"), listOf("Real Madrid", "PSG", "Sevilla"), contract = 0),
        rp("Dani Carvajal", Position.RB, 82, 34, "Spain", 173, "RIGHT", 82, 520, 18, 72, listOf("6x Champions League", "Euro 2024"), listOf("Real Madrid"), contract = 0),
        rp("David Alaba", Position.CB, 81, 34, "Austria", 180, "LEFT", 81, 560, 42, 64, listOf("4x Champions League", "10x Bundesliga"), listOf("Bayern Munich", "Real Madrid"), contract = 0),
        rp("Neymar Jr", Position.CAM, 82, 34, "Brazil", 175, "RIGHT", 82, 765, 452, 268, listOf("Champions League", "Copa Libertadores", "Olympic Gold"), listOf("FC Barcelona", "PSG", "Al Hilal", "Santos"), contract = 0),
        rp("Angel Di Maria", Position.RW, 80, 38, "Argentina", 180, "LEFT", 80, 825, 204, 276, listOf("FIFA World Cup", "2x Copa America", "Champions League"), listOf("Real Madrid", "PSG", "Benfica"), contract = 0),
        rp("Kyle Walker", Position.RB, 79, 36, "England", 183, "RIGHT", 79, 595, 15, 62, listOf("6x Premier League", "Champions League"), listOf("Tottenham", "Manchester City"), contract = 0),
        rp("Paul Pogba", Position.CM, 78, 33, "France", 191, "RIGHT", 78, 470, 80, 92, listOf("FIFA World Cup", "4x Serie A", "Golden Boy"), listOf("Man United", "Juventus"), contract = 0),
        rp("Memphis Depay", Position.ST, 79, 32, "Netherlands", 178, "RIGHT", 79, 520, 196, 108, listOf("Eredivisie Top Scorer", "La Liga"), listOf("Lyon", "FC Barcelona", "Corinthians"), contract = 0),
        rp("Keylor Navas", Position.GK, 77, 40, "Costa Rica", 185, "RIGHT", 77, 545, 0, 0, listOf("3x Champions League"), listOf("Real Madrid", "PSG"), contract = 0),
        rp("Miralem Pjanic", Position.CM, 74, 36, "Bosnia", 178, "RIGHT", 74, 625, 80, 122, listOf("4x Serie A"), listOf("AS Roma", "Juventus", "Barcelona"), contract = 0),
        rp("Mario Balotelli", Position.ST, 72, 36, "Italy", 189, "RIGHT", 72, 515, 214, 34, listOf("Champions League", "Premier League"), listOf("Inter Milan", "Man City", "AC Milan"), contract = 0),
        rp("Tarek Hamed", Position.CDM, 71, 38, "Egypt", 176, "RIGHT", 71, 445, 10, 17, listOf("Egyptian Premier League", "Saudi Pro League"), listOf("Zamalek", "Al Ittihad"), contract = 0),
        rp("Amr El Solia", Position.CM, 72, 36, "Egypt", 181, "RIGHT", 72, 465, 42, 40, listOf("4x CAF Champions League"), listOf("Ismaily", "Al Ahly"), contract = 0),
        rp("Yusuf Yazici", Position.CAM, 76, 29, "Turkey", 184, "LEFT", 77, 335, 84, 52, listOf("Ligue 1"), listOf("Lille", "Olympiacos"), contract = 0),
        rp("Dele Alli", Position.CAM, 72, 30, "England", 188, "RIGHT", 74, 335, 78, 66, listOf("2x PFA Young Player"), listOf("Tottenham", "Everton"), contract = 0),
        rp("Serge Aurier", Position.RB, 73, 33, "Ivory Coast", 176, "RIGHT", 73, 385, 17, 38, listOf("2x AFCON", "Ligue 1"), listOf("PSG", "Tottenham"), contract = 0),
        rp("Joel Matip", Position.CB, 75, 35, "Cameroon", 195, "RIGHT", 75, 480, 30, 15, listOf("Champions League", "Premier League"), listOf("Schalke 04", "Liverpool"), contract = 0)
    )
}
