package com.example.data.world

import com.example.data.model.Position

object RealPlayerRostersExtra {

    val clubRosters: Map<String, List<RealPlayerSeed>> = mapOf(
        // ==================== EGYPT (TIERS 1, 2, 3) ====================
        "eg_ahly" to listOf(
            rp("Mohamed El Shenawy", Position.GK, 79, 36, "Egypt", 191, "RIGHT", 79, 430, 0, 0, listOf("4x CAF Champions League", "6x Egyptian Premier League"), listOf("Tala'ea El Gaish", "Petrojet", "Al Ahly SC"), contract = 1, jersey = 1),
            rp("Mostafa Shobeir", Position.GK, 75, 24, "Egypt", 188, "RIGHT", 82, 55, 0, 0, listOf("2x CAF Champions League"), listOf("Al Ahly SC"), jersey = 31),
            rp("Mohamed Hany", Position.RB, 75, 28, "Egypt", 177, "RIGHT", 76, 330, 8, 28, listOf("4x CAF Champions League"), listOf("Al Ahly SC"), jersey = 30),
            rp("Yasser Ibrahim", Position.CB, 76, 31, "Egypt", 185, "RIGHT", 76, 295, 11, 4, listOf("4x CAF Champions League"), listOf("Smouha", "Al Ahly SC"), jersey = 6),
            rp("Rami Rabia", Position.CB, 75, 31, "Egypt", 184, "RIGHT", 75, 340, 14, 6, listOf("5x CAF Champions League"), listOf("Sporting CP", "Al Ahly SC"), jersey = 5),
            rp("Ashraf Dari", Position.CB, 75, 25, "Morocco", 188, "RIGHT", 79, 145, 9, 3, listOf("CAF Champions League", "Botola Pro"), listOf("Wydad AC", "Brest", "Al Ahly SC"), jersey = 15),
            rp("Yahya Attiyat Allah", Position.LB, 75, 29, "Morocco", 176, "LEFT", 75, 215, 11, 24, listOf("World Cup Semifinalist", "CAF Champions League"), listOf("Wydad AC", "Al Ahly SC"), jersey = 21),
            rp("Marwan Attia", Position.CDM, 77, 26, "Egypt", 177, "RIGHT", 81, 160, 4, 9, listOf("2x CAF Champions League"), listOf("Al Ittihad Alex", "Al Ahly SC"), jersey = 13),
            rp("Emam Ashour", Position.CM, 80, 26, "Egypt", 181, "RIGHT", 83, 195, 38, 29, listOf("CAF Champions League", "Egyptian Premier League"), listOf("Zamalek", "Midtjylland", "Al Ahly SC"), jersey = 22),
            rp("Mohamed Magdy Afsha", Position.CAM, 76, 28, "Egypt", 175, "RIGHT", 76, 310, 48, 52, listOf("4x CAF Champions League", "Al Qadiya Momken Goal"), listOf("ENPPI", "Pyramids", "Al Ahly SC"), jersey = 19),
            rp("Hussein El Shahat", Position.RW, 78, 32, "Egypt", 171, "RIGHT", 78, 360, 86, 64, listOf("4x CAF Champions League", "FIFA Club WC Bronze"), listOf("Misr El Makkasa", "Al Ain", "Al Ahly SC"), jersey = 14),
            rp("Reda Slim", Position.LW, 75, 25, "Morocco", 172, "RIGHT", 79, 155, 34, 26, listOf("Botola Pro MVP"), listOf("AS FAR", "Al Ahly SC"), jersey = 12),
            rp("Percy Tau", Position.RW, 76, 30, "South Africa", 170, "LEFT", 76, 285, 58, 41, listOf("CAF Interclub POTY", "2x CAF Champions League"), listOf("Sundowns", "Brighton", "Al Ahly SC"), contract = 1, jersey = 10),
            rp("Wessam Abou Ali", Position.ST, 79, 25, "Palestine", 186, "RIGHT", 83, 175, 76, 18, listOf("Egyptian Premier Golden Boot"), listOf("Vendsyssel", "Sirius", "Al Ahly SC"), jersey = 9)
        ),
        "eg_zamalek" to listOf(
            rp("Mohamed Awad", Position.GK, 75, 32, "Egypt", 188, "RIGHT", 75, 295, 0, 0, listOf("CAF Confederation Cup", "CAF Super Cup"), listOf("Ismaily", "Al Wehda", "Zamalek SC"), jersey = 1),
            rp("Mohamed Sobhy", Position.GK, 73, 25, "Egypt", 186, "RIGHT", 79, 105, 0, 0, listOf("AFCON U23 Best GK"), listOf("Pharco", "Zamalek SC"), jersey = 16),
            rp("Omar Gaber", Position.RB, 73, 32, "Egypt", 176, "RIGHT", 73, 395, 16, 34, listOf("CAF Confederation Cup", "Swiss Super League"), listOf("FC Basel", "LAFC", "Pyramids", "Zamalek SC"), jersey = 4),
            rp("Hossam Abdelmaguid", Position.CB, 75, 23, "Egypt", 191, "RIGHT", 82, 115, 9, 2, listOf("Egyptian Premier League", "CAF Confederation Cup"), listOf("Zamalek SC"), wonder = true, jersey = 5),
            rp("Ahmed Fatouh", Position.LB, 75, 26, "Egypt", 176, "LEFT", 78, 215, 11, 24, listOf("2x Egyptian Premier League", "CAF Confederation Cup"), listOf("Smouha", "Zamalek SC"), jersey = 13),
            rp("Nabil Emad Dunga", Position.CDM, 74, 28, "Egypt", 182, "RIGHT", 75, 245, 12, 11, listOf("CAF Confederation Cup"), listOf("Pyramids", "Zamalek SC"), jersey = 8),
            rp("Mohamed Shehata", Position.CM, 74, 23, "Egypt", 178, "RIGHT", 81, 95, 8, 12, listOf("CAF Confederation Cup"), listOf("Tala'ea El Gaish", "Zamalek SC"), jersey = 17),
            rp("Abdallah El Said", Position.CAM, 77, 39, "Egypt", 176, "RIGHT", 77, 560, 148, 112, listOf("100 Club Scorer", "4x CAF Champions League"), listOf("Ismaily", "Al Ahly", "Pyramids", "Zamalek SC"), contract = 1, jersey = 19),
            rp("Nasser Maher", Position.CAM, 75, 27, "Egypt", 174, "RIGHT", 77, 195, 28, 34, listOf("CAF Confederation Cup"), listOf("Al Ahly", "Modern Future", "Zamalek SC"), jersey = 22),
            rp("Ahmed Sayed Zizo", Position.RW, 80, 28, "Egypt", 179, "RIGHT", 81, 315, 96, 78, listOf("2x Egyptian Premier League", "Golden Boot"), listOf("Moreirense", "Zamalek SC"), contract = 1, jersey = 25),
            rp("Mostafa Shalaby", Position.LW, 74, 30, "Egypt", 178, "RIGHT", 74, 190, 34, 26, listOf("CAF Confederation Cup"), listOf("ENPPI", "Zamalek SC"), jersey = 11),
            rp("Seifeddine Jaziri", Position.ST, 76, 31, "Tunisia", 183, "RIGHT", 76, 285, 92, 24, listOf("2x Egyptian Premier League"), listOf("Club Africain", "Arab Contractors", "Zamalek SC"), jersey = 30),
            rp("Nasser Mansi", Position.ST, 74, 27, "Egypt", 183, "RIGHT", 76, 175, 48, 11, listOf("CAF Super Cup Hero"), listOf("Tala'ea El Gaish", "National Bank", "Zamalek SC"), jersey = 9)
        ),
        "eg_pyramids" to listOf(
            rp("Ahmed El Shenawy", Position.GK, 76, 33, "Egypt", 190, "RIGHT", 76, 340, 0, 0, listOf("Egypt Cup"), listOf("Al Masry", "Zamalek", "Pyramids FC"), jersey = 1),
            rp("Mohamed Chibi", Position.RB, 75, 31, "Morocco", 176, "RIGHT", 75, 260, 12, 38, listOf("Egypt Cup"), listOf("AS FAR", "Pyramids FC"), jersey = 15),
            rp("Ali Gabr", Position.CB, 74, 35, "Egypt", 193, "RIGHT", 74, 385, 22, 5, listOf("Egypt Cup"), listOf("Zamalek", "West Brom", "Pyramids FC"), jersey = 5),
            rp("Mohamed Hamdy", Position.LB, 74, 29, "Egypt", 177, "LEFT", 75, 235, 7, 22, listOf("Egypt Cup"), listOf("Al Masry", "Pyramids FC"), jersey = 21),
            rp("Walid El Karti", Position.CM, 76, 30, "Morocco", 182, "RIGHT", 76, 310, 44, 36, listOf("CAF Champions League"), listOf("Wydad AC", "Pyramids FC"), jersey = 18),
            rp("Ibrahim Adel", Position.LW, 78, 23, "Egypt", 178, "RIGHT", 86, 145, 39, 22, listOf("AFCON U23 MVP", "Olympic Semifinalist"), listOf("Pyramids FC"), wonder = true, jersey = 30),
            rp("Ramadan Sobhi", Position.LW, 77, 27, "Egypt", 183, "RIGHT", 79, 275, 52, 44, listOf("2x Egyptian Premier League", "AFCON U23"), listOf("Al Ahly", "Stoke City", "Huddersfield", "Pyramids FC"), jersey = 10),
            rp("Mostafa Fathi", Position.RW, 76, 30, "Egypt", 169, "LEFT", 76, 265, 58, 39, listOf("Egypt Cup"), listOf("Zamalek", "Al Taawoun", "Pyramids FC"), jersey = 11),
            rp("Fiston Mayele", Position.ST, 78, 30, "DR Congo", 183, "RIGHT", 78, 215, 98, 19, listOf("CAF Confederation Top Scorer", "Egypt Cup"), listOf("Young Africans", "Pyramids FC"), jersey = 9)
        ),
        "eg_masry" to listOf(
            rp("Mahmoud Gad", Position.GK, 73, 26, "Egypt", 189, "RIGHT", 77, 155, 0, 0, emptyList(), listOf("ENPPI", "Al Masry SC"), jersey = 1),
            rp("Baher El Mohamady", Position.CB, 71, 28, "Egypt", 182, "RIGHT", 72, 235, 11, 9, emptyList(), listOf("Ismaily", "Al Masry SC"), jersey = 2),
            rp("Karim El Eraki", Position.RB, 70, 27, "Egypt", 175, "RIGHT", 72, 185, 6, 18, listOf("AFCON U23"), listOf("Al Masry SC"), jersey = 7),
            rp("Salah Mohsen", Position.ST, 72, 26, "Egypt", 180, "RIGHT", 75, 195, 52, 14, listOf("CAF Champions League"), listOf("ENPPI", "Al Ahly", "Al Masry SC"), jersey = 9),
            rp("Mohamed El Shamy", Position.LW, 71, 28, "Egypt", 176, "RIGHT", 72, 220, 38, 22, emptyList(), listOf("Zamalek", "Ismaily", "Al Masry SC"), jersey = 11)
        ),
        "eg_ismaily" to listOf(
            rp("Ahmed Adel Abdelmoneim", Position.GK, 68, 37, "Egypt", 186, "RIGHT", 68, 340, 0, 0, listOf("Egyptian Premier League"), listOf("Al Ahly", "Ismaily SC"), jersey = 1),
            rp("Emad Hamdy", Position.CDM, 69, 31, "Egypt", 180, "RIGHT", 69, 260, 8, 12, emptyList(), listOf("Ismaily SC"), jersey = 14),
            rp("Omar El Saaiy", Position.CM, 70, 21, "Egypt", 178, "RIGHT", 79, 58, 6, 8, emptyList(), listOf("Ismaily SC"), wonder = true, jersey = 8),
            rp("Khaled El Nabris", Position.ST, 69, 21, "Palestine", 181, "RIGHT", 76, 65, 18, 6, emptyList(), listOf("Ismaily SC"), jersey = 9)
        ),
        "eg_ittihad_alex" to listOf(
            rp("El Mahdy Soliman", Position.GK, 70, 37, "Egypt", 187, "RIGHT", 70, 360, 0, 0, emptyList(), listOf("Smouha", "Pyramids", "Al Ittihad Alex"), jersey = 1),
            rp("Karim El Deeb", Position.CM, 69, 29, "Egypt", 179, "LEFT", 70, 225, 16, 22, emptyList(), listOf("Al Ittihad Alex"), jersey = 10),
            rp("Benjamin Boateng", Position.ST, 70, 24, "Ghana", 183, "RIGHT", 75, 95, 28, 7, emptyList(), listOf("Smouha", "Al Ittihad Alex"), jersey = 9)
        ),
        "eg_smouha" to listOf(
            rp("El Hany Soliman", Position.GK, 69, 40, "Egypt", 187, "RIGHT", 69, 420, 0, 0, emptyList(), listOf("Ittihad Alex", "Smouha SC"), jersey = 1),
            rp("Hossam Hassan", Position.ST, 72, 31, "Egypt", 182, "RIGHT", 72, 285, 84, 18, listOf("Smouha All-Time Scorer"), listOf("Al Ahly", "Smouha SC"), jersey = 9),
            rp("Abdelkabir El Ouadi", Position.LW, 70, 31, "Morocco", 175, "LEFT", 70, 235, 34, 28, emptyList(), listOf("Raja CA", "Smouha SC"), jersey = 11)
        ),
        "eg_enppi" to listOf(
            rp("Reda El Sayed", Position.GK, 68, 32, "Egypt", 187, "RIGHT", 68, 220, 0, 0, emptyList(), listOf("ENPPI SC"), jersey = 1),
            rp("Ahmed Nader Hawash", Position.RW, 69, 21, "Egypt", 175, "LEFT", 78, 75, 12, 10, emptyList(), listOf("ENPPI SC"), wonder = true, jersey = 10),
            rp("Ahmed Amin Ofa", Position.ST, 71, 28, "Egypt", 184, "RIGHT", 73, 145, 38, 9, emptyList(), listOf("ENPPI SC"), jersey = 9)
        ),
        "eg_ceramica" to listOf(
            rp("Mohamed Bassam", Position.GK, 73, 33, "Egypt", 188, "RIGHT", 73, 315, 0, 0, listOf("Egypt League Cup"), listOf("Tala'ea El Gaish", "Ceramica Cleopatra"), jersey = 1),
            rp("Ahmed Kendouci", Position.CM, 76, 25, "Algeria", 176, "LEFT", 81, 175, 34, 28, listOf("Egypt League Cup"), listOf("ES Setif", "Al Ahly", "Ceramica Cleopatra"), jersey = 8),
            rp("Fagrie Lakay", Position.ST, 73, 27, "South Africa", 181, "RIGHT", 75, 205, 58, 22, emptyList(), listOf("Cape Town City", "Pyramids", "Ceramica Cleopatra"), jersey = 11),
            rp("Ahmed Belhadji", Position.CAM, 73, 26, "Morocco", 177, "RIGHT", 76, 145, 28, 24, emptyList(), listOf("Aswan", "Zamalek", "Ceramica Cleopatra"), jersey = 10)
        ),
        "eg_modern" to listOf(
            rp("Mahmoud Genesh", Position.GK, 71, 37, "Egypt", 188, "RIGHT", 71, 355, 0, 0, listOf("Egypt Cup", "League Cup"), listOf("Zamalek", "Modern Sport"), jersey = 16),
            rp("Ghanam Mohamed", Position.CDM, 71, 27, "Egypt", 179, "RIGHT", 73, 175, 8, 12, listOf("League Cup"), listOf("Modern Sport"), jersey = 8),
            rp("Ahmed Atef", Position.ST, 72, 26, "Egypt", 181, "RIGHT", 76, 155, 42, 11, listOf("League Cup"), listOf("Wadi Degla", "Modern Sport"), jersey = 9)
        ),
        "eg_zed" to listOf(
            rp("Ali Lotfi", Position.GK, 72, 35, "Egypt", 187, "RIGHT", 72, 265, 0, 0, listOf("3x CAF Champions League"), listOf("ENPPI", "Al Ahly", "ZED FC"), jersey = 1),
            rp("Mostafa Zico", Position.LW, 74, 27, "Egypt", 176, "RIGHT", 76, 165, 38, 18, emptyList(), listOf("Haras El Hodoud", "ZED FC"), jersey = 10),
            rp("Shady Hussein", Position.ST, 71, 31, "Egypt", 183, "RIGHT", 71, 225, 62, 14, emptyList(), listOf("Ceramica", "Al Ahly", "ZED FC"), jersey = 9)
        ),
        "eg_bank" to listOf(
            rp("Mohamed Abou Gabal", Position.GK, 73, 35, "Egypt", 196, "RIGHT", 73, 310, 0, 0, listOf("AFCON Final Hero", "Egyptian Premier League"), listOf("Smouha", "Zamalek", "National Bank of Egypt"), jersey = 1),
            rp("Osama Faisal", Position.ST, 73, 23, "Egypt", 183, "RIGHT", 79, 135, 34, 9, emptyList(), listOf("Zamalek", "National Bank of Egypt"), jersey = 9),
            rp("Yaw Annor", Position.RW, 72, 26, "Ghana", 173, "RIGHT", 75, 165, 48, 18, listOf("Ghana Premier Top Scorer"), listOf("Ashanti Gold", "Ismaily", "National Bank of Egypt"), jersey = 7)
        ),
        "eg2_mahalla" to listOf(
            rp("Amer Amer", Position.GK, 65, 37, "Egypt", 187, "RIGHT", 65, 320, 0, 0, emptyList(), listOf("El Entag El Harby", "Ghazl El Mahalla"), jersey = 1),
            rp("Abdo Yehia", Position.ST, 66, 25, "Egypt", 179, "RIGHT", 71, 145, 38, 14, emptyList(), listOf("Ghazl El Mahalla"), jersey = 9),
            rp("Mohamed Ashraf Ben Sharki", Position.CAM, 65, 23, "Egypt", 177, "RIGHT", 72, 95, 16, 14, emptyList(), listOf("Ghazl El Mahalla"), jersey = 10)
        ),
        "eg2_wadi" to listOf(
            rp("Amr Hossam", Position.GK, 64, 33, "Egypt", 186, "RIGHT", 64, 240, 0, 0, emptyList(), listOf("Eastern Company", "Wadi Degla"), jersey = 1),
            rp("Mahmoud Diasty", Position.RW, 65, 24, "Egypt", 175, "RIGHT", 71, 110, 22, 16, emptyList(), listOf("Wadi Degla"), jersey = 7)
        ),
        "eg2_petrojet" to listOf(
            rp("Omar Salah", Position.GK, 65, 26, "Egypt", 187, "RIGHT", 69, 130, 0, 0, emptyList(), listOf("Zamalek", "Petrojet FC"), jersey = 1),
            rp("Baha Magdy", Position.LB, 64, 35, "Egypt", 176, "LEFT", 64, 310, 9, 26, emptyList(), listOf("Ismaily", "Al Masry", "Petrojet FC"), jersey = 3),
            rp("Rashad El Metwally", Position.CM, 65, 25, "Egypt", 179, "RIGHT", 70, 125, 18, 14, emptyList(), listOf("Petrojet FC"), jersey = 8)
        ),
        "eg2_harras" to listOf(
            rp("Mohamed Fawzi", Position.GK, 65, 31, "Egypt", 188, "RIGHT", 65, 210, 0, 0, emptyList(), listOf("Ismaily", "Haras El Hodoud"), jersey = 1),
            rp("Mahmoud Mamdouh", Position.ST, 65, 23, "Egypt", 182, "RIGHT", 72, 95, 24, 6, emptyList(), listOf("Haras El Hodoud"), jersey = 9)
        ),
        "eg2_qanater" to listOf(
            rp("Mohamed Magdy", Position.GK, 62, 29, "Egypt", 185, "RIGHT", 62, 160, 0, 0, emptyList(), listOf("El Qanah FC"), jersey = 1),
            rp("Sayed Shabrawy", Position.RW, 63, 27, "Egypt", 175, "RIGHT", 65, 175, 28, 19, emptyList(), listOf("El Qanah FC"), jersey = 11)
        ),
        "eg2_tanta" to listOf(
            rp("Mostafa El Koomi", Position.GK, 62, 28, "Egypt", 186, "RIGHT", 63, 140, 0, 0, emptyList(), listOf("Tanta SC"), jersey = 1),
            rp("Hassan Magdy", Position.ST, 63, 26, "Egypt", 181, "RIGHT", 66, 135, 32, 9, emptyList(), listOf("Tanta SC"), jersey = 9)
        ),
        "eg2_proxy" to listOf(
            rp("Farag Shawky", Position.CDM, 64, 34, "Egypt", 180, "RIGHT", 64, 310, 12, 16, emptyList(), listOf("Al Masry", "Proxy SC"), jersey = 6),
            rp("Kamel Kabonga", Position.ST, 63, 25, "Egypt", 183, "RIGHT", 68, 115, 29, 7, emptyList(), listOf("Proxy SC"), jersey = 9)
        ),
        "eg2_la_vienna" to listOf(
            rp("Mohamed Essam", Position.GK, 61, 24, "Egypt", 186, "RIGHT", 68, 65, 0, 0, emptyList(), listOf("La Viena FC"), jersey = 1),
            rp("Owen Nduka", Position.ST, 63, 22, "Nigeria", 184, "RIGHT", 72, 60, 21, 5, emptyList(), listOf("La Viena FC"), jersey = 9)
        ),
        "eg3_tersana" to listOf(
            rp("Mohamed El Akhras", Position.GK, 56, 29, "Egypt", 185, "RIGHT", 57, 170, 0, 0, emptyList(), listOf("Tersana SC"), jersey = 1),
            rp("Ahmed Koshary", Position.ST, 57, 26, "Egypt", 181, "RIGHT", 60, 120, 28, 6, emptyList(), listOf("Tersana SC"), jersey = 9)
        ),
        "eg3_aswan" to listOf(
            rp("Islam Soliman", Position.GK, 56, 30, "Egypt", 186, "RIGHT", 56, 185, 0, 0, emptyList(), listOf("Aswan SC"), jersey = 1),
            rp("Mohamed Hamdy Zaki", Position.RW, 58, 33, "Egypt", 176, "RIGHT", 58, 295, 68, 24, emptyList(), listOf("Al Ahly", "Ismaily", "Aswan SC"), jersey = 10)
        ),
        "eg3_mansoura" to listOf(
            rp("Ayman El Shamy", Position.GK, 55, 28, "Egypt", 185, "RIGHT", 56, 150, 0, 0, emptyList(), listOf("El Mansoura SC"), jersey = 1),
            rp("Karim Badir", Position.CAM, 57, 25, "Egypt", 177, "RIGHT", 62, 115, 19, 16, emptyList(), listOf("El Mansoura SC"), jersey = 10)
        ),

        // ==================== SAUDI ARABIA (ROSHN, YELO, DIV 2) ====================
        "sa_hilal" to listOf(
            rp("Yassine Bounou", Position.GK, 84, 33, "Morocco", 195, "LEFT", 84, 420, 0, 0, listOf("2x Europa League", "Zamora Trophy", "Saudi Pro League"), listOf("Girona", "Sevilla", "Al Hilal SFC"), jersey = 37),
            rp("Kalidou Koulibaly", Position.CB, 83, 33, "Senegal", 186, "RIGHT", 83, 495, 21, 11, listOf("AFCON", "Saudi Pro League"), listOf("Napoli", "Chelsea", "Al Hilal SFC"), jersey = 3),
            rp("Ali Al-Bulayhi", Position.CB, 76, 35, "Saudi Arabia", 182, "LEFT", 76, 310, 19, 5, listOf("5x Saudi Pro League", "2x AFC Champions League"), listOf("Al Fateh", "Al Hilal SFC"), jersey = 5),
            rp("Joao Cancelo", Position.RB, 85, 30, "Portugal", 182, "RIGHT", 85, 435, 24, 62, listOf("Champions League", "3x Premier League", "Serie A", "Bundesliga"), listOf("Juventus", "Man City", "Bayern", "Barcelona", "Al Hilal SFC"), jersey = 20),
            rp("Renan Lodi", Position.LB, 79, 26, "Brazil", 173, "LEFT", 80, 265, 9, 26, listOf("La Liga", "Saudi Pro League"), listOf("Atletico Madrid", "Marseille", "Al Hilal SFC"), jersey = 6),
            rp("Ruben Neves", Position.CDM, 84, 27, "Portugal", 180, "RIGHT", 85, 415, 42, 34, listOf("Nations League", "Saudi Pro League"), listOf("FC Porto", "Wolves", "Al Hilal SFC"), jersey = 8),
            rp("Sergej Milinkovic-Savic", Position.CM, 85, 29, "Serbia", 192, "RIGHT", 85, 445, 92, 68, listOf("Coppa Italia", "Saudi Pro League"), listOf("Lazio", "Al Hilal SFC"), jersey = 22),
            rp("Malcom", Position.RW, 83, 27, "Brazil", 172, "LEFT", 83, 355, 108, 64, listOf("Olympic Gold", "Saudi Pro League"), listOf("Bordeaux", "Barcelona", "Zenit", "Al Hilal SFC"), jersey = 77),
            rp("Salem Al-Dawsari", Position.LW, 81, 33, "Saudi Arabia", 171, "RIGHT", 81, 455, 118, 86, listOf("AFC Player of Year", "6x Saudi Pro League", "2x AFC CL"), listOf("Villarreal", "Al Hilal SFC"), jersey = 29),
            rp("Marcos Leonardo", Position.ST, 79, 21, "Brazil", 175, "RIGHT", 86, 195, 76, 16, emptyList(), listOf("Santos", "Benfica", "Al Hilal SFC"), wonder = true, jersey = 11),
            rp("Aleksandar Mitrovic", Position.ST, 85, 30, "Serbia", 189, "RIGHT", 85, 495, 268, 48, listOf("Championship Record 43 Goals", "Saudi Pro League"), listOf("Anderlecht", "Newcastle", "Fulham", "Al Hilal SFC"), jersey = 9)
        ),
        "sa_nassr" to listOf(
            rp("Bento", Position.GK, 79, 25, "Brazil", 190, "RIGHT", 84, 175, 0, 0, emptyList(), listOf("Athletico Paranaense", "Al Nassr FC"), jersey = 24),
            rp("Aymeric Laporte", Position.CB, 83, 30, "Spain", 191, "LEFT", 83, 440, 22, 8, listOf("Euro 2024", "Champions League", "5x Premier League"), listOf("Athletic Club", "Man City", "Al Nassr FC"), jersey = 27),
            rp("Mohamed Simakan", Position.CB, 81, 24, "France", 187, "RIGHT", 85, 195, 9, 12, listOf("2x DFB-Pokal"), listOf("Strasbourg", "RB Leipzig", "Al Nassr FC"), jersey = 2),
            rp("Sultan Al-Ghannam", Position.RB, 75, 30, "Saudi Arabia", 173, "RIGHT", 75, 295, 14, 42, listOf("Saudi Pro League"), listOf("Al Faisaly", "Al Nassr FC"), jersey = 2),
            rp("Marcelo Brozovic", Position.CDM, 83, 32, "Croatia", 181, "RIGHT", 83, 520, 48, 56, listOf("Serie A", "2x Coppa Italia", "World Cup Finalist"), listOf("Dinamo Zagreb", "Inter Milan", "Al Nassr FC"), jersey = 77),
            rp("Otavio", Position.CAM, 82, 29, "Portugal", 172, "RIGHT", 82, 395, 52, 74, listOf("3x Primeira Liga"), listOf("FC Porto", "Al Nassr FC"), jersey = 25),
            rp("Anderson Talisca", Position.CAM, 81, 30, "Brazil", 190, "LEFT", 81, 380, 178, 42, listOf("Primeira Liga", "Super Lig"), listOf("Benfica", "Besiktas", "Al Nassr FC"), jersey = 94),
            rp("Sadio Mane", Position.LW, 83, 32, "Senegal", 174, "RIGHT", 83, 565, 228, 98, listOf("AFCON", "Champions League", "Premier League"), listOf("Southampton", "Liverpool", "Bayern Munich", "Al Nassr FC"), jersey = 10),
            rp("Cristiano Ronaldo", Position.ST, 86, 39, "Portugal", 187, "RIGHT", 86, 1045, 785, 218, listOf("5x Ballon d'Or", "5x Champions League", "Euro 2016", "All-Time Top Scorer"), listOf("Sporting CP", "Man United", "Real Madrid", "Juventus", "Al Nassr FC"), contract = 1, jersey = 7)
        ),
        "sa_ittihad" to listOf(
            rp("Predrag Rajkovic", Position.GK, 79, 29, "Serbia", 191, "RIGHT", 80, 320, 0, 0, listOf("U20 World Cup"), listOf("Reims", "Mallorca", "Al Ittihad Club"), jersey = 1),
            rp("Danilo Pereira", Position.CB, 80, 33, "Portugal", 188, "RIGHT", 80, 455, 28, 14, listOf("Euro 2016", "3x Ligue 1"), listOf("FC Porto", "PSG", "Al Ittihad Club"), jersey = 2),
            rp("N'Golo Kante", Position.CDM, 84, 33, "France", 168, "RIGHT", 84, 510, 26, 34, listOf("FIFA World Cup", "Champions League", "2x Premier League"), listOf("Leicester City", "Chelsea", "Al Ittihad Club"), jersey = 7),
            rp("Fabinho", Position.CDM, 82, 31, "Brazil", 188, "RIGHT", 82, 485, 36, 28, listOf("Champions League", "Premier League", "Ligue 1"), listOf("AS Monaco", "Liverpool", "Al Ittihad Club"), jersey = 8),
            rp("Houssem Aouar", Position.CAM, 80, 26, "Algeria", 175, "RIGHT", 82, 290, 52, 42, emptyList(), listOf("Lyon", "AS Roma", "Al Ittihad Club"), jersey = 10),
            rp("Steven Bergwijn", Position.LW, 80, 27, "Netherlands", 178, "RIGHT", 81, 330, 82, 48, listOf("3x Eredivisie"), listOf("PSV", "Tottenham", "Ajax", "Al Ittihad Club"), jersey = 34),
            rp("Moussa Diaby", Position.RW, 83, 25, "France", 170, "LEFT", 86, 280, 66, 74, listOf("Nations League"), listOf("PSG", "Bayer Leverkusen", "Aston Villa", "Al Ittihad Club"), jersey = 19),
            rp("Karim Benzema", Position.ST, 85, 36, "France", 185, "RIGHT", 85, 840, 442, 178, listOf("Ballon d'Or 2022", "5x Champions League", "4x La Liga"), listOf("Lyon", "Real Madrid", "Al Ittihad Club"), jersey = 9)
        ),
        "sa_ahli" to listOf(
            rp("Edouard Mendy", Position.GK, 81, 32, "Senegal", 194, "RIGHT", 81, 320, 0, 0, listOf("AFCON", "Champions League", "FIFA Best GK"), listOf("Rennes", "Chelsea", "Al Ahli Saudi"), jersey = 16),
            rp("Roger Ibanez", Position.CB, 80, 26, "Brazil", 185, "RIGHT", 83, 240, 14, 4, listOf("Conference League"), listOf("Atalanta", "AS Roma", "Al Ahli Saudi"), jersey = 3),
            rp("Merih Demiral", Position.CB, 79, 26, "Turkey", 190, "RIGHT", 81, 210, 9, 4, listOf("Serie A", "Coppa Italia"), listOf("Juventus", "Atalanta", "Al Ahli Saudi"), jersey = 28),
            rp("Franck Kessie", Position.CM, 82, 27, "Ivory Coast", 183, "RIGHT", 82, 375, 58, 28, listOf("AFCON", "Serie A", "La Liga"), listOf("AC Milan", "FC Barcelona", "Al Ahli Saudi"), jersey = 79),
            rp("Gabri Veiga", Position.CAM, 78, 22, "Spain", 184, "RIGHT", 86, 130, 22, 12, emptyList(), listOf("Celta Vigo", "Al Ahli Saudi"), wonder = true, jersey = 24),
            rp("Riyad Mahrez", Position.RW, 84, 33, "Algeria", 179, "LEFT", 84, 595, 174, 152, listOf("AFCON", "Champions League", "5x Premier League"), listOf("Leicester City", "Man City", "Al Ahli Saudi"), jersey = 7),
            rp("Firas Al-Buraikan", Position.ST, 75, 24, "Saudi Arabia", 181, "LEFT", 79, 175, 52, 16, emptyList(), listOf("Al Nassr", "Al Fateh", "Al Ahli Saudi"), jersey = 9),
            rp("Ivan Toney", Position.ST, 82, 28, "England", 185, "RIGHT", 83, 410, 168, 38, listOf("Euro 2024 Finalist"), listOf("Peterborough", "Brentford", "Al Ahli Saudi"), jersey = 99)
        ),
        "sa_qadsiah" to listOf(
            rp("Koen Casteels", Position.GK, 81, 32, "Belgium", 197, "LEFT", 81, 365, 0, 0, listOf("DFB-Pokal"), listOf("Wolfsburg", "Al Qadsiah"), jersey = 1),
            rp("Nacho Fernandez", Position.CB, 81, 34, "Spain", 180, "RIGHT", 81, 410, 18, 12, listOf("6x Champions League", "Euro 2024"), listOf("Real Madrid", "Al Qadsiah"), jersey = 6),
            rp("Julian Quinones", Position.LW, 78, 27, "Mexico", 177, "RIGHT", 79, 260, 108, 34, listOf("4x Liga MX"), listOf("Atlas", "Club America", "Al Qadsiah"), jersey = 33),
            rp("Pierre-Emerick Aubameyang", Position.ST, 80, 35, "Gabon", 187, "RIGHT", 80, 625, 328, 86, listOf("PL Golden Boot", "Bundesliga Golden Boot"), listOf("Dortmund", "Arsenal", "Barcelona", "Marseille", "Al Qadsiah"), jersey = 10)
        ),
        "sa_shabab" to listOf(
            rp("Yannick Carrasco", Position.LW, 80, 31, "Belgium", 181, "RIGHT", 80, 445, 92, 84, listOf("La Liga", "Europa League"), listOf("AS Monaco", "Atletico Madrid", "Al Shabab FC"), jersey = 23),
            rp("Giacomo Bonaventura", Position.CM, 78, 35, "Italy", 181, "RIGHT", 78, 510, 74, 58, listOf("Supercoppa Italiana"), listOf("Atalanta", "AC Milan", "Fiorentina", "Al Shabab FC"), jersey = 7),
            rp("Abderrazak Hamdallah", Position.ST, 78, 33, "Morocco", 182, "RIGHT", 78, 385, 268, 42, listOf("3x Saudi Pro Golden Boot", "IFFHS World Top Scorer"), listOf("Al Nassr", "Al Ittihad", "Al Shabab FC"), jersey = 9)
        ),
        "sa_ettifaq" to listOf(
            rp("Georginio Wijnaldum", Position.CM, 78, 34, "Netherlands", 175, "RIGHT", 78, 610, 108, 54, listOf("Champions League", "Premier League", "Ligue 1"), listOf("PSV", "Newcastle", "Liverpool", "PSG", "Al Ettifaq"), jersey = 25),
            rp("Seko Fofana", Position.CM, 79, 29, "Ivory Coast", 185, "RIGHT", 80, 320, 44, 24, listOf("AFCON", "Marc-Vivien Foe Award"), listOf("Udinese", "Lens", "Al Nassr", "Al Ettifaq"), jersey = 8),
            rp("Moussa Dembele", Position.ST, 78, 28, "France", 183, "RIGHT", 79, 345, 148, 32, listOf("Scottish Premiership"), listOf("Celtic", "Lyon", "Atletico Madrid", "Al Ettifaq"), jersey = 9)
        ),
        "sa_taawoun" to listOf(
            rp("Mailson", Position.GK, 73, 28, "Brazil", 197, "RIGHT", 75, 155, 0, 0, emptyList(), listOf("Sport Recife", "Al Taawoun"), jersey = 1),
            rp("Musa Barrow", Position.LW, 74, 26, "Gambia", 184, "RIGHT", 76, 210, 48, 28, emptyList(), listOf("Atalanta", "Bologna", "Al Taawoun"), jersey = 99)
        ),
        "sa_fateh" to listOf(
            rp("Lucas Zelarayan", Position.CAM, 76, 32, "Armenia", 173, "RIGHT", 76, 340, 96, 78, listOf("MLS Cup MVP"), listOf("Tigres", "Columbus Crew", "Al Fateh SC"), jersey = 10),
            rp("Djaniny", Position.ST, 73, 33, "Cape Verde", 190, "RIGHT", 73, 320, 112, 34, listOf("Liga MX Golden Boot", "Super Lig"), listOf("Santos Laguna", "Al Ahli", "Trabzonspor", "Al Fateh SC"), jersey = 21)
        ),
        "sa_damac" to listOf(
            rp("Nicolae Stanciu", Position.CAM, 75, 31, "Romania", 170, "RIGHT", 75, 420, 94, 98, listOf("Czech First League"), listOf("Anderlecht", "Slavia Prague", "Damac FC"), jersey = 10),
            rp("Georges-Kevin Nkoudou", Position.LW, 76, 29, "Cameroon", 172, "RIGHT", 76, 295, 58, 34, listOf("Super Lig"), listOf("Tottenham", "Besiktas", "Damac FC"), jersey = 11)
        ),
        "sa2_neom" to listOf(
            rp("Ahmed Hegazi", Position.CB, 74, 33, "Egypt", 194, "RIGHT", 74, 395, 19, 6, listOf("Saudi Pro League"), listOf("Fiorentina", "West Brom", "Al Ittihad", "NEOM SC"), jersey = 26),
            rp("Salman Al-Faraj", Position.CM, 72, 35, "Saudi Arabia", 179, "LEFT", 72, 415, 32, 58, listOf("7x Saudi Pro League", "2x AFC CL"), listOf("Al Hilal", "NEOM SC"), jersey = 7),
            rp("Romarinho", Position.ST, 75, 33, "Brazil", 176, "RIGHT", 75, 445, 178, 52, listOf("Copa Libertadores", "Saudi Pro League"), listOf("Corinthians", "Al Jazira", "Al Ittihad", "NEOM SC"), jersey = 90)
        ),
        "sa2_abha" to listOf(
            rp("Saad Bguir", Position.CAM, 70, 30, "Tunisia", 173, "LEFT", 70, 295, 76, 54, listOf("CAF Champions League"), listOf("Esperance", "Abha Club"), jersey = 10)
        ),
        "sa2_faisaly" to listOf(
            rp("Lucas Souza", Position.CDM, 69, 34, "Brazil", 186, "RIGHT", 69, 325, 22, 16, listOf("Cypriot First Division"), listOf("APOEL", "Al Faisaly FC"), jersey = 6)
        ),

        // ==================== BRAZIL, ARGENTINA, TURKEY, NED, POR, AFRICA, ASIA, MLS ====================
        "br_fla" to listOf(
            rp("Agustin Rossi", Position.GK, 78, 29, "Argentina", 193, "RIGHT", 80, 285, 0, 0, listOf("2x Argentine Primera"), listOf("Boca Juniors", "Al Nassr", "CR Flamengo"), jersey = 1),
            rp("Gerson", Position.CM, 82, 27, "Brazil", 184, "LEFT", 84, 340, 36, 44, listOf("Copa Libertadores", "2x Brasileirao"), listOf("AS Roma", "Marseille", "CR Flamengo"), jersey = 8),
            rp("Giorgian de Arrascaeta", Position.CAM, 83, 30, "Uruguay", 174, "RIGHT", 83, 455, 118, 128, listOf("2x Copa Libertadores", "2x Brasileirao"), listOf("Cruzeiro", "CR Flamengo"), jersey = 14),
            rp("Pedro", Position.ST, 82, 27, "Brazil", 185, "RIGHT", 84, 310, 158, 32, listOf("Copa Libertadores Golden Boot"), listOf("Fluminense", "Fiorentina", "CR Flamengo"), jersey = 9)
        ),
        "br_pal" to listOf(
            rp("Weverton", Position.GK, 80, 36, "Brazil", 189, "RIGHT", 80, 560, 0, 0, listOf("2x Copa Libertadores", "Olympic Gold"), listOf("Athletico Paranaense", "SE Palmeiras"), jersey = 21),
            rp("Gustavo Gomez", Position.CB, 81, 31, "Paraguay", 185, "RIGHT", 81, 415, 42, 9, listOf("2x Copa Libertadores", "3x Brasileirao"), listOf("Lanus", "AC Milan", "SE Palmeiras"), jersey = 15),
            rp("Raphael Veiga", Position.CAM, 82, 29, "Brazil", 176, "LEFT", 82, 395, 112, 54, listOf("2x Copa Libertadores"), listOf("Coritiba", "SE Palmeiras"), jersey = 23),
            rp("Estevao", Position.RW, 79, 17, "Brazil", 176, "LEFT", 91, 48, 15, 11, listOf("Brasileirao Best Newcomer"), listOf("SE Palmeiras"), wonder = true, jersey = 41)
        ),
        "br_bot" to listOf(
            rp("Luiz Henrique", Position.RW, 80, 23, "Brazil", 182, "LEFT", 86, 185, 32, 26, listOf("Copa Libertadores MVP"), listOf("Fluminense", "Real Betis", "Botafogo FR"), jersey = 7),
            rp("Thiago Almada", Position.CAM, 81, 23, "Argentina", 171, "RIGHT", 87, 215, 54, 48, listOf("FIFA World Cup", "Copa Libertadores"), listOf("Velez Sarsfield", "Atlanta United", "Botafogo FR"), jersey = 23),
            rp("Igor Jesus", Position.ST, 79, 23, "Brazil", 179, "RIGHT", 84, 155, 58, 18, listOf("Copa Libertadores"), listOf("Shabab Al Ahli", "Botafogo FR"), jersey = 99)
        ),
        "br_cam" to listOf(
            rp("Hulk", Position.ST, 80, 38, "Brazil", 180, "LEFT", 80, 760, 412, 168, listOf("Europa League", "Brasileirao Golden Boot"), listOf("FC Porto", "Zenit", "Atletico Mineiro"), jersey = 7),
            rp("Paulinho", Position.LW, 79, 24, "Brazil", 177, "RIGHT", 83, 240, 76, 28, listOf("Olympic Gold", "Brasileirao Golden Boot"), listOf("Vasco", "Bayer Leverkusen", "Atletico Mineiro"), jersey = 10)
        ),
        "br_spfc" to listOf(
            rp("Lucas Moura", Position.RW, 80, 32, "Brazil", 172, "RIGHT", 80, 560, 128, 92, listOf("4x Ligue 1", "Copa Sudamericana"), listOf("PSG", "Tottenham", "Sao Paulo FC"), jersey = 7),
            rp("Jonathan Calleri", Position.ST, 79, 31, "Argentina", 181, "RIGHT", 79, 410, 148, 34, listOf("Copa do Brasil"), listOf("Boca Juniors", "Espanyol", "Sao Paulo FC"), jersey = 9)
        ),
        "br_cor" to listOf(
            rp("Rodrigo Garro", Position.CAM, 80, 26, "Argentina", 174, "LEFT", 83, 185, 38, 42, emptyList(), listOf("Talleres", "SC Corinthians"), jersey = 10),
            rp("Yuri Alberto", Position.ST, 79, 23, "Brazil", 182, "RIGHT", 84, 245, 92, 22, listOf("Brasileirao Top Scorer"), listOf("Internacional", "Zenit", "SC Corinthians"), jersey = 9)
        ),
        "br2_san" to listOf(
            rp("Neymar Jr", Position.CAM, 85, 32, "Brazil", 175, "RIGHT", 85, 725, 439, 257, listOf("Champions League", "Copa Libertadores", "Olympic Gold", "Brazil All-Time Scorer"), listOf("FC Barcelona", "Paris Saint-Germain", "Al Hilal", "Santos FC"), contract = 1, jersey = 10),
            rp("Guilherme", Position.LW, 74, 29, "Brazil", 176, "RIGHT", 74, 265, 58, 32, listOf("Serie B"), listOf("Gremio", "Fortaleza", "Santos FC"), jersey = 11)
        ),
        "ar_riv" to listOf(
            rp("Franco Armani", Position.GK, 79, 38, "Argentina", 189, "RIGHT", 79, 595, 0, 0, listOf("FIFA World Cup", "2x Copa Libertadores"), listOf("Atletico Nacional", "River Plate"), jersey = 1),
            rp("Marcos Acuna", Position.LB, 80, 33, "Argentina", 172, "LEFT", 80, 445, 28, 56, listOf("FIFA World Cup", "2x Copa America", "Europa League"), listOf("Sporting CP", "Sevilla", "River Plate"), jersey = 24),
            rp("Franco Mastantuono", Position.CAM, 76, 17, "Argentina", 177, "LEFT", 89, 38, 6, 4, emptyList(), listOf("River Plate"), wonder = true, jersey = 30),
            rp("Miguel Borja", Position.ST, 78, 31, "Colombia", 183, "RIGHT", 78, 415, 186, 26, listOf("Copa Libertadores"), listOf("Palmeiras", "Junior", "River Plate"), jersey = 9)
        ),
        "ar_boc" to listOf(
            rp("Marcos Rojo", Position.CB, 77, 34, "Argentina", 187, "LEFT", 77, 385, 22, 12, listOf("Europa League", "FA Cup"), listOf("Sporting CP", "Man United", "Boca Juniors"), jersey = 6),
            rp("Kevin Zenon", Position.CM, 77, 23, "Argentina", 177, "LEFT", 83, 145, 16, 18, emptyList(), listOf("Union", "Boca Juniors"), jersey = 22),
            rp("Edinson Cavani", Position.ST, 79, 37, "Uruguay", 184, "RIGHT", 79, 815, 448, 88, listOf("Copa America", "6x Ligue 1", "Capocannoniere"), listOf("Napoli", "PSG", "Man United", "Valencia", "Boca Juniors"), contract = 1, jersey = 10)
        ),
        "ar_rac" to listOf(
            rp("Juan Fernando Quintero", Position.CAM, 78, 31, "Colombia", 169, "LEFT", 78, 355, 68, 72, listOf("Copa Libertadores", "Copa Sudamericana"), listOf("FC Porto", "River Plate", "Racing Club"), jersey = 8),
            rp("Adrian Martinez", Position.ST, 77, 32, "Argentina", 179, "LEFT", 77, 295, 128, 22, listOf("Copa Sudamericana Top Scorer"), listOf("Libertad", "Instituto", "Racing Club"), jersey = 9)
        ),
        "ar_ind" to listOf(
            rp("Rodrigo Rey", Position.GK, 76, 33, "Argentina", 190, "RIGHT", 76, 320, 0, 0, emptyList(), listOf("PAOK", "Gimnasia", "Independiente"), jersey = 33),
            rp("Gabriel Avalos", Position.ST, 75, 34, "Paraguay", 188, "RIGHT", 75, 310, 96, 18, emptyList(), listOf("Argentinos Juniors", "Independiente"), jersey = 9)
        ),
        "tr_gal" to listOf(
            rp("Fernando Muslera", Position.GK, 80, 38, "Uruguay", 190, "RIGHT", 80, 695, 1, 0, listOf("Copa America", "7x Super Lig"), listOf("Lazio", "Galatasaray SK"), contract = 1, jersey = 1),
            rp("Davinson Sanchez", Position.CB, 82, 28, "Colombia", 187, "RIGHT", 83, 330, 14, 6, listOf("Copa Libertadores", "Super Lig"), listOf("Ajax", "Tottenham", "Galatasaray SK"), jersey = 6),
            rp("Lucas Torreira", Position.CDM, 82, 28, "Uruguay", 166, "RIGHT", 83, 365, 22, 24, listOf("2x Super Lig", "FA Cup"), listOf("Sampdoria", "Arsenal", "Atletico Madrid", "Galatasaray SK"), jersey = 34),
            rp("Baris Alper Yilmaz", Position.RW, 80, 24, "Turkey", 186, "RIGHT", 85, 175, 32, 22, listOf("2x Super Lig"), listOf("Keciorengucu", "Galatasaray SK"), jersey = 53),
            rp("Mauro Icardi", Position.ST, 84, 31, "Argentina", 181, "RIGHT", 84, 465, 254, 48, listOf("2x Capocannoniere", "2x Super Lig", "Super Lig Golden Boot"), listOf("Inter Milan", "PSG", "Galatasaray SK"), jersey = 9),
            rp("Victor Osimhen", Position.ST, 88, 25, "Nigeria", 186, "RIGHT", 90, 245, 138, 32, listOf("African Footballer of Year", "Serie A Capocannoniere"), listOf("Lille", "SSC Napoli", "Galatasaray SK"), jersey = 45)
        ),
        "tr_fen" to listOf(
            rp("Dominik Livakovic", Position.GK, 81, 29, "Croatia", 188, "RIGHT", 82, 345, 0, 0, listOf("6x Croatian First League"), listOf("Dinamo Zagreb", "Fenerbahce SK"), jersey = 40),
            rp("Sofyan Amrabat", Position.CDM, 80, 28, "Morocco", 185, "RIGHT", 81, 310, 8, 12, listOf("FA Cup", "World Cup Semifinalist"), listOf("Fiorentina", "Man United", "Fenerbahce SK"), jersey = 34),
            rp("Dusan Tadic", Position.LW, 81, 36, "Serbia", 181, "LEFT", 81, 710, 212, 244, listOf("3x Eredivisie"), listOf("Southampton", "Ajax", "Fenerbahce SK"), jersey = 10),
            rp("Youssef En-Nesyri", Position.ST, 82, 27, "Morocco", 188, "LEFT", 84, 320, 128, 18, listOf("2x Europa League"), listOf("Leganes", "Sevilla", "Fenerbahce SK"), jersey = 19),
            rp("Edin Dzeko", Position.ST, 80, 38, "Bosnia", 193, "RIGHT", 80, 825, 372, 118, listOf("2x Premier League", "Bundesliga", "Capocannoniere"), listOf("Wolfsburg", "Man City", "AS Roma", "Inter Milan", "Fenerbahce SK"), contract = 1, jersey = 9)
        ),
        "tr_bes" to listOf(
            rp("Gedson Fernandes", Position.CM, 79, 25, "Portugal", 183, "RIGHT", 83, 215, 19, 24, listOf("Turkish Cup"), listOf("Benfica", "Tottenham", "Besiktas JK"), jersey = 83),
            rp("Rafa Silva", Position.CAM, 81, 31, "Portugal", 172, "RIGHT", 81, 465, 124, 96, listOf("Euro 2016", "3x Primeira Liga"), listOf("Braga", "Benfica", "Besiktas JK"), jersey = 27),
            rp("Semih Kilicsoy", Position.ST, 76, 19, "Turkey", 178, "RIGHT", 86, 60, 19, 7, listOf("Turkish Cup"), listOf("Besiktas JK"), wonder = true, jersey = 9),
            rp("Ciro Immobile", Position.ST, 80, 34, "Italy", 185, "RIGHT", 80, 565, 294, 62, listOf("European Golden Shoe", "4x Capocannoniere", "Euro 2020"), listOf("Dortmund", "Lazio", "Besiktas JK"), jersey = 17)
        ),
        "tr_tra" to listOf(
            rp("Ugurcan Cakir", Position.GK, 79, 28, "Turkey", 191, "RIGHT", 80, 275, 0, 0, listOf("Super Lig"), listOf("Trabzonspor"), jersey = 1),
            rp("Edin Visca", Position.RW, 76, 34, "Bosnia", 172, "RIGHT", 76, 515, 134, 152, listOf("2x Super Lig"), listOf("Istanbul Basaksehir", "Trabzonspor"), jersey = 7),
            rp("Simon Banza", Position.ST, 78, 28, "DR Congo", 189, "RIGHT", 79, 225, 92, 18, emptyList(), listOf("Lens", "SC Braga", "Trabzonspor"), jersey = 17)
        ),
        "nl_ajx" to listOf(
            rp("Jorrel Hato", Position.LB, 79, 18, "Netherlands", 182, "LEFT", 88, 78, 4, 7, emptyList(), listOf("AFC Ajax"), wonder = true, jersey = 4),
            rp("Jordan Henderson", Position.CDM, 78, 34, "England", 182, "RIGHT", 78, 625, 42, 78, listOf("Champions League", "Premier League"), listOf("Liverpool", "Al Ettifaq", "AFC Ajax"), jersey = 6),
            rp("Kenneth Taylor", Position.CM, 78, 22, "Netherlands", 182, "LEFT", 83, 155, 22, 18, listOf("Eredivisie"), listOf("AFC Ajax"), jersey = 8),
            rp("Brian Brobbey", Position.ST, 79, 22, "Netherlands", 180, "RIGHT", 84, 165, 58, 19, listOf("2x Eredivisie"), listOf("RB Leipzig", "AFC Ajax"), jersey = 9)
        ),
        "nl_psv" to listOf(
            rp("Walter Benitez", Position.GK, 80, 31, "Argentina", 191, "RIGHT", 80, 330, 0, 0, listOf("Eredivisie"), listOf("Nice", "PSV Eindhoven"), jersey = 1),
            rp("Joey Veerman", Position.CM, 81, 26, "Netherlands", 185, "RIGHT", 84, 245, 36, 68, listOf("Eredivisie"), listOf("Heerenveen", "PSV Eindhoven"), jersey = 23),
            rp("Malik Tillman", Position.CAM, 80, 22, "USA", 187, "RIGHT", 86, 130, 32, 24, listOf("Eredivisie"), listOf("Bayern Munich", "Rangers", "PSV Eindhoven"), jersey = 7),
            rp("Johan Bakayoko", Position.RW, 81, 21, "Belgium", 179, "LEFT", 87, 135, 31, 26, listOf("Eredivisie"), listOf("PSV Eindhoven"), wonder = true, jersey = 11),
            rp("Luuk de Jong", Position.ST, 80, 34, "Netherlands", 188, "RIGHT", 80, 620, 276, 98, listOf("5x Eredivisie", "Europa League"), listOf("PSV", "Sevilla", "FC Barcelona", "PSV Eindhoven"), jersey = 9)
        ),
        "nl_fey" to listOf(
            rp("David Hancko", Position.CB, 82, 26, "Slovakia", 188, "LEFT", 85, 255, 24, 14, listOf("Eredivisie"), listOf("Fiorentina", "Sparta Prague", "Feyenoord"), jersey = 33),
            rp("Quinten Timber", Position.CM, 81, 23, "Netherlands", 179, "RIGHT", 86, 175, 22, 19, listOf("Eredivisie", "KNVB Cup"), listOf("Utrecht", "Feyenoord"), jersey = 8),
            rp("Santiago Gimenez", Position.ST, 81, 23, "Mexico", 182, "LEFT", 86, 210, 88, 18, listOf("Eredivisie", "CONCACAF Gold Cup"), listOf("Cruz Azul", "Feyenoord"), jersey = 29)
        ),
        "nl_az" to listOf(
            rp("Troy Parrott", Position.ST, 75, 22, "Ireland", 185, "RIGHT", 82, 165, 48, 12, emptyList(), listOf("Tottenham", "Excelsior", "AZ Alkmaar"), jersey = 9),
            rp("Ruben van Bommel", Position.LW, 74, 20, "Netherlands", 192, "RIGHT", 83, 80, 18, 9, emptyList(), listOf("MVV", "AZ Alkmaar"), wonder = true, jersey = 7)
        ),
        "pt_ben" to listOf(
            rp("Anatoliy Trubin", Position.GK, 81, 23, "Ukraine", 199, "RIGHT", 87, 175, 0, 0, listOf("Ukrainian Premier League"), listOf("Shakhtar Donetsk", "SL Benfica"), jersey = 1),
            rp("Antonio Silva", Position.CB, 81, 21, "Portugal", 187, "RIGHT", 88, 120, 8, 2, listOf("Primeira Liga"), listOf("SL Benfica"), wonder = true, jersey = 4),
            rp("Orkun Kokcu", Position.CM, 82, 23, "Turkey", 175, "RIGHT", 86, 260, 48, 44, listOf("Eredivisie MVP"), listOf("Feyenoord", "SL Benfica"), jersey = 10),
            rp("Angel Di Maria", Position.RW, 83, 36, "Argentina", 180, "LEFT", 83, 785, 192, 264, listOf("FIFA World Cup", "2x Copa America", "Champions League"), listOf("Benfica", "Real Madrid", "PSG", "Juventus", "SL Benfica"), contract = 1, jersey = 11),
            rp("Vangelis Pavlidis", Position.ST, 81, 26, "Greece", 186, "RIGHT", 83, 255, 122, 24, listOf("Eredivisie Golden Boot"), listOf("AZ Alkmaar", "SL Benfica"), jersey = 14)
        ),
        "pt_por" to listOf(
            rp("Diogo Costa", Position.GK, 85, 25, "Portugal", 186, "RIGHT", 89, 205, 0, 1, listOf("2x Primeira Liga", "Euro 2024 Quarterfinal Hero"), listOf("FC Porto"), jersey = 99),
            rp("Alan Varela", Position.CDM, 81, 23, "Argentina", 177, "RIGHT", 86, 175, 6, 12, listOf("Argentine Primera"), listOf("Boca Juniors", "FC Porto"), jersey = 22),
            rp("Samu Omorodion", Position.ST, 81, 20, "Spain", 193, "RIGHT", 89, 75, 28, 4, listOf("Olympic Gold"), listOf("Alaves", "Atletico Madrid", "FC Porto"), wonder = true, jersey = 9)
        ),
        "pt_scp" to listOf(
            rp("Goncalo Inacio", Position.CB, 83, 23, "Portugal", 185, "LEFT", 88, 195, 16, 11, listOf("2x Primeira Liga"), listOf("Sporting CP"), jersey = 25),
            rp("Morten Hjulmand", Position.CDM, 83, 25, "Denmark", 185, "RIGHT", 86, 235, 10, 14, listOf("Primeira Liga"), listOf("Lecce", "Sporting CP"), jersey = 42),
            rp("Pedro Goncalves", Position.CAM, 83, 26, "Portugal", 173, "RIGHT", 85, 245, 92, 56, listOf("2x Primeira Liga", "Golden Boot"), listOf("Famalicao", "Sporting CP"), jersey = 8),
            rp("Geovany Quenda", Position.RW, 78, 17, "Portugal", 172, "LEFT", 89, 35, 6, 8, emptyList(), listOf("Sporting CP"), wonder = true, jersey = 57),
            rp("Viktor Gyokeres", Position.ST, 87, 26, "Sweden", 189, "RIGHT", 89, 295, 152, 42, listOf("Primeira Liga MVP & Golden Boot"), listOf("Brighton", "Coventry City", "Sporting CP"), jersey = 9)
        ),
        "pt_bra" to listOf(
            rp("Matheus", Position.GK, 78, 32, "Brazil", 187, "RIGHT", 78, 365, 0, 0, listOf("Taca de Portugal"), listOf("America MG", "SC Braga"), jersey = 1),
            rp("Ricardo Horta", Position.LW, 80, 30, "Portugal", 173, "RIGHT", 80, 445, 134, 78, listOf("Taca de Portugal"), listOf("Malaga", "SC Braga"), jersey = 21)
        ),
        "af_wyd" to listOf(
            rp("Jamal Harkass", Position.CB, 73, 29, "Morocco", 186, "RIGHT", 74, 210, 9, 4, emptyList(), listOf("Raja CA", "Wydad AC"), jersey = 24),
            rp("Oussama Zemraoui", Position.CM, 72, 22, "Morocco", 177, "RIGHT", 79, 85, 11, 14, emptyList(), listOf("Chabab Mohammedia", "Wydad AC"), jersey = 8)
        ),
        "af_raj" to listOf(
            rp("Anas Zniti", Position.GK, 75, 36, "Morocco", 184, "RIGHT", 75, 420, 0, 0, listOf("Botola Pro", "CAF Confederation Cup"), listOf("MAS Fez", "Raja CA"), jersey = 1),
            rp("Yousri Bouzok", Position.RW, 75, 28, "Algeria", 176, "LEFT", 76, 215, 46, 34, listOf("Botola Pro MVP"), listOf("Paradou AC", "Raja CA"), jersey = 26)
        ),
        "af_est" to listOf(
            rp("Amanallah Memmiche", Position.GK, 74, 20, "Tunisia", 191, "RIGHT", 83, 60, 0, 0, listOf("Tunisian Ligue 1"), listOf("Esperance de Tunis"), wonder = true, jersey = 1),
            rp("Youssef Belaili", Position.LW, 77, 32, "Algeria", 178, "RIGHT", 77, 360, 118, 92, listOf("AFCON", "2x CAF Champions League"), listOf("MC Alger", "Ajaccio", "Esperance de Tunis"), jersey = 11),
            rp("Yan Sasse", Position.RW, 74, 27, "Brazil", 174, "LEFT", 76, 195, 38, 22, listOf("Tunisian Ligue 1"), listOf("Coritiba", "Esperance de Tunis"), jersey = 10)
        ),
        "af_sun" to listOf(
            rp("Ronwen Williams", Position.GK, 78, 32, "South Africa", 184, "RIGHT", 78, 410, 0, 0, listOf("AFCON Best GK", "African Football League"), listOf("SuperSport United", "Mamelodi Sundowns"), jersey = 30),
            rp("Teboho Mokoena", Position.CDM, 77, 27, "South Africa", 176, "RIGHT", 79, 245, 28, 22, listOf("AFCON Bronze"), listOf("SuperSport United", "Mamelodi Sundowns"), jersey = 4),
            rp("Lucas Ribeiro Costa", Position.CAM, 76, 26, "Brazil", 174, "LEFT", 78, 175, 44, 26, listOf("PSL"), listOf("Beveren", "Mamelodi Sundowns"), jersey = 10),
            rp("Peter Shalulile", Position.ST, 77, 31, "Namibia", 177, "RIGHT", 77, 295, 134, 28, listOf("3x PSL Golden Boot"), listOf("Highlands Park", "Mamelodi Sundowns"), jersey = 38)
        ),
        "as_ain" to listOf(
            rp("Khalid Eisa", Position.GK, 74, 35, "UAE", 179, "RIGHT", 74, 385, 0, 0, listOf("AFC Champions League"), listOf("Al Jazira", "Al Ain FC"), jersey = 17),
            rp("Kaku", Position.CAM, 77, 29, "Paraguay", 170, "LEFT", 77, 330, 74, 88, listOf("AFC Champions League"), listOf("NY Red Bulls", "Al Taawoun", "Al Ain FC"), jersey = 10),
            rp("Soufiane Rahimi", Position.ST, 80, 28, "Morocco", 180, "RIGHT", 81, 285, 118, 48, listOf("AFC CL MVP & Golden Boot", "Olympic Top Scorer"), listOf("Raja CA", "Al Ain FC"), jersey = 21)
        ),
        "as_sad" to listOf(
            rp("Meshaal Barsham", Position.GK, 75, 26, "Qatar", 182, "RIGHT", 78, 155, 0, 0, listOf("2x Asian Cup"), listOf("Al Sadd SC"), jersey = 22),
            rp("Akram Afif", Position.LW, 80, 28, "Qatar", 177, "RIGHT", 81, 315, 134, 118, listOf("2x AFC Player of Year", "2x Asian Cup"), listOf("Villarreal", "Eupen", "Al Sadd SC"), jersey = 84)
        ),
        "as_kob" to listOf(
            rp("Yoshinori Muto", Position.RW, 75, 32, "Japan", 179, "RIGHT", 75, 365, 88, 46, listOf("2x J1 League"), listOf("Mainz 05", "Newcastle", "Vissel Kobe"), jersey = 11),
            rp("Yuya Osako", Position.ST, 76, 34, "Japan", 182, "RIGHT", 76, 480, 148, 52, listOf("J1 League MVP & Top Scorer"), listOf("Werder Bremen", "Vissel Kobe"), jersey = 10)
        ),
        "as_uls" to listOf(
            rp("Jo Hyeon-woo", Position.GK, 76, 33, "South Korea", 189, "RIGHT", 76, 395, 0, 0, listOf("K League MVP", "AFC CL"), listOf("Daegu FC", "Ulsan HD"), jersey = 21),
            rp("Joo Min-kyu", Position.ST, 74, 34, "South Korea", 183, "RIGHT", 74, 360, 142, 26, listOf("2x K League Golden Boot"), listOf("Jeju United", "Ulsan HD"), jersey = 18)
        ),
        "na_mia" to listOf(
            rp("Jordi Alba", Position.LB, 80, 35, "Spain", 170, "LEFT", 80, 685, 42, 134, listOf("Champions League", "Euro 2012", "6x La Liga"), listOf("Valencia", "FC Barcelona", "Inter Miami CF"), jersey = 18),
            rp("Sergio Busquets", Position.CDM, 81, 36, "Spain", 189, "RIGHT", 81, 820, 22, 62, listOf("FIFA World Cup", "3x Champions League", "9x La Liga"), listOf("FC Barcelona", "Inter Miami CF"), jersey = 5),
            rp("Lionel Messi", Position.CAM, 89, 37, "Argentina", 170, "LEFT", 89, 1085, 850, 378, listOf("8x Ballon d'Or", "FIFA World Cup", "2x Copa America", "4x Champions League"), listOf("FC Barcelona", "Paris Saint-Germain", "Inter Miami CF"), contract = 1, jersey = 10),
            rp("Luis Suarez", Position.ST, 82, 37, "Uruguay", 182, "RIGHT", 82, 875, 512, 248, listOf("2x European Golden Shoe", "Champions League", "Copa America"), listOf("Ajax", "Liverpool", "FC Barcelona", "Atletico Madrid", "Inter Miami CF"), jersey = 9)
        ),
        "na_lafc" to listOf(
            rp("Hugo Lloris", Position.GK, 79, 37, "France", 188, "LEFT", 79, 740, 0, 0, listOf("FIFA World Cup", "Nations League"), listOf("Lyon", "Tottenham", "LAFC"), jersey = 1),
            rp("Denis Bouanga", Position.LW, 79, 30, "Gabon", 180, "RIGHT", 79, 345, 134, 48, listOf("MLS Golden Boot"), listOf("Saint-Etienne", "LAFC"), jersey = 99),
            rp("Olivier Giroud", Position.ST, 79, 38, "France", 193, "LEFT", 79, 760, 298, 92, listOf("FIFA World Cup", "Champions League", "France Top Scorer"), listOf("Arsenal", "Chelsea", "AC Milan", "LAFC"), jersey = 9)
        ),
        "na_ame" to listOf(
            rp("Luis Malagon", Position.GK, 77, 27, "Mexico", 183, "RIGHT", 80, 195, 0, 0, listOf("2x Liga MX"), listOf("Necaxa", "Club America"), jersey = 1),
            rp("Alvaro Fidalgo", Position.CM, 78, 27, "Spain", 174, "RIGHT", 79, 255, 18, 36, listOf("2x Liga MX"), listOf("Real Madrid Castilla", "Club America"), jersey = 8),
            rp("Henry Martin", Position.ST, 78, 32, "Mexico", 177, "RIGHT", 78, 375, 136, 52, listOf("Liga MX Golden Boot", "CONCACAF Gold Cup"), listOf("Tijuana", "Club America"), jersey = 21)
        ),
        "na_mon" to listOf(
            rp("Sergio Canales", Position.CAM, 80, 33, "Spain", 176, "LEFT", 80, 495, 92, 88, listOf("Nations League", "Copa del Rey"), listOf("Real Madrid", "Real Betis", "CF Monterrey"), jersey = 10),
            rp("Lucas Ocampos", Position.LW, 79, 30, "Argentina", 187, "RIGHT", 79, 445, 94, 56, listOf("2x Europa League"), listOf("Marseille", "Sevilla", "CF Monterrey"), jersey = 29),
            rp("German Berterame", Position.ST, 77, 26, "Mexico", 175, "RIGHT", 80, 225, 84, 18, emptyList(), listOf("Atletico San Luis", "CF Monterrey"), jersey = 7)
        )
    )

    val freeAgents: List<RealPlayerSeed> = listOf(
        rp("Sergio Ramos", Position.CB, 81, 38, "Spain", 184, "RIGHT", 81, 825, 118, 42, listOf("FIFA World Cup", "2x Euro", "4x Champions League"), listOf("Sevilla", "Real Madrid", "PSG", "Sevilla"), contract = 0),
        rp("Paul Pogba", Position.CM, 79, 31, "France", 191, "RIGHT", 79, 445, 76, 88, listOf("FIFA World Cup", "4x Serie A", "Golden Boy"), listOf("Manchester United", "Juventus"), contract = 0),
        rp("Memphis Depay", Position.ST, 79, 30, "Netherlands", 178, "RIGHT", 79, 470, 178, 98, listOf("Eredivisie Top Scorer", "La Liga"), listOf("PSV", "Lyon", "Barcelona", "Atletico Madrid"), contract = 0),
        rp("Keylor Navas", Position.GK, 79, 37, "Costa Rica", 185, "RIGHT", 79, 510, 0, 0, listOf("3x Champions League", "3x Ligue 1"), listOf("Levante", "Real Madrid", "PSG"), contract = 0),
        rp("Wissam Ben Yedder", Position.ST, 79, 34, "France", 170, "RIGHT", 79, 495, 258, 72, listOf("Nations League", "Ligue 1 Golden Boot"), listOf("Toulouse", "Sevilla", "AS Monaco"), contract = 0),
        rp("Dele Alli", Position.CAM, 73, 28, "England", 188, "RIGHT", 75, 315, 76, 64, listOf("2x PFA Young Player of Year"), listOf("MK Dons", "Tottenham", "Everton"), contract = 0),
        rp("Joel Matip", Position.CB, 77, 33, "Cameroon", 195, "RIGHT", 77, 460, 29, 14, listOf("Champions League", "Premier League"), listOf("Schalke 04", "Liverpool"), contract = 0),
        rp("Serge Aurier", Position.RB, 75, 31, "Ivory Coast", 176, "RIGHT", 75, 355, 16, 36, listOf("2x AFCON", "Ligue 1"), listOf("PSG", "Tottenham", "Nottingham Forest"), contract = 0),
        rp("Miralem Pjanic", Position.CM, 76, 34, "Bosnia", 178, "RIGHT", 76, 595, 78, 118, listOf("4x Serie A"), listOf("AS Roma", "Juventus", "Barcelona"), contract = 0),
        rp("Mario Balotelli", Position.ST, 74, 34, "Italy", 189, "RIGHT", 74, 495, 208, 32, listOf("Champions League", "Premier League", "Golden Boy"), listOf("Inter Milan", "Man City", "AC Milan", "Nice"), contract = 0),
        rp("Layvin Kurzawa", Position.LB, 73, 32, "France", 182, "LEFT", 73, 295, 24, 34, listOf("5x Ligue 1"), listOf("AS Monaco", "PSG"), contract = 0),
        rp("Rafinha Alcantara", Position.CM, 75, 31, "Brazil", 174, "LEFT", 75, 295, 38, 32, listOf("Champions League", "Olympic Gold"), listOf("FC Barcelona", "Inter Milan", "PSG"), contract = 0),
        rp("Tarek Hamed", Position.CDM, 73, 36, "Egypt", 176, "RIGHT", 73, 410, 9, 16, listOf("Egyptian Premier League", "Saudi Pro League"), listOf("Zamalek", "Al Ittihad", "Damac"), contract = 0),
        rp("Ahmed Fathi", Position.RB, 70, 39, "Egypt", 176, "RIGHT", 70, 565, 28, 52, listOf("3x AFCON", "4x CAF Champions League"), listOf("Ismaily", "Al Ahly", "Pyramids"), contract = 0),
        rp("Amr El Solia", Position.CM, 72, 34, "Egypt", 181, "RIGHT", 72, 420, 38, 36, listOf("4x CAF Champions League"), listOf("Ismaily", "Al Ahly"), contract = 0),
        rp("Francis Coquelin", Position.CDM, 75, 33, "France", 178, "RIGHT", 75, 390, 9, 22, listOf("Europa League", "2x FA Cup"), listOf("Arsenal", "Valencia", "Villarreal"), contract = 0),
        rp("Mariano Diaz", Position.ST, 72, 31, "Dominican Rep", 180, "RIGHT", 72, 210, 58, 12, listOf("2x Champions League"), listOf("Lyon", "Real Madrid", "Sevilla"), contract = 0),
        rp("Daniel Amartey", Position.CB, 74, 29, "Ghana", 186, "RIGHT", 74, 265, 11, 6, listOf("Premier League", "FA Cup"), listOf("Leicester City", "Besiktas"), contract = 0),
        rp("Bouna Sarr", Position.RB, 72, 32, "Senegal", 177, "RIGHT", 72, 265, 11, 24, listOf("AFCON", "3x Bundesliga"), listOf("Marseille", "Bayern Munich"), contract = 0),
        rp("Koffi Djidji", Position.CB, 73, 32, "Ivory Coast", 184, "RIGHT", 73, 295, 7, 4, emptyList(), listOf("Nantes", "Torino"), contract = 0),
        rp("Cedric Soares", Position.RB, 73, 33, "Portugal", 172, "RIGHT", 73, 380, 12, 38, listOf("Euro 2016"), listOf("Southampton", "Inter Milan", "Arsenal"), contract = 0),
        rp("Loris Karius", Position.GK, 73, 31, "Germany", 189, "RIGHT", 73, 240, 0, 0, emptyList(), listOf("Mainz 05", "Liverpool", "Newcastle"), contract = 0),
        rp("Yusuf Yazici", Position.CAM, 76, 27, "Turkey", 184, "LEFT", 78, 295, 74, 46, listOf("Ligue 1"), listOf("Trabzonspor", "Lille"), contract = 0),
        rp("Brandon Williams", Position.LB, 70, 24, "England", 182, "RIGHT", 74, 115, 4, 7, emptyList(), listOf("Man United", "Ipswich"), contract = 0),
        rp("Ayman Ashraf", Position.CB, 69, 33, "Egypt", 176, "LEFT", 69, 360, 11, 18, listOf("3x CAF Champions League"), listOf("Smouha", "Al Ahly", "National Bank"), contract = 0),
        rp("Salif Sane", Position.CB, 72, 34, "Senegal", 196, "RIGHT", 72, 310, 21, 9, emptyList(), listOf("Hannover 96", "Schalke 04"), contract = 0),
        rp("Viktor Moses", Position.RW, 72, 33, "Nigeria", 177, "RIGHT", 72, 415, 52, 48, listOf("AFCON", "Premier League", "Europa League"), listOf("Chelsea", "Inter Milan", "Spartak Moscow"), contract = 0),
        rp("Max Meyer", Position.CM, 72, 29, "Germany", 173, "RIGHT", 73, 320, 44, 38, listOf("UEFA U21 Euro"), listOf("Schalke 04", "Crystal Palace", "Luzern"), contract = 0),
        rp("Sokratis Papastathopoulos", Position.CB, 74, 36, "Greece", 186, "RIGHT", 74, 540, 24, 9, listOf("FA Cup", "Serie A"), listOf("Dortmund", "Arsenal", "Real Betis"), contract = 0),
        rp("Jairo Riedewald", Position.CDM, 73, 28, "Netherlands", 182, "LEFT", 74, 245, 8, 10, emptyList(), listOf("Ajax", "Crystal Palace"), contract = 0),
        rp("M'Baye Niang", Position.ST, 72, 29, "Senegal", 186, "RIGHT", 72, 355, 92, 26, emptyList(), listOf("AC Milan", "Rennes", "Empoli"), contract = 0),
        rp("Roque Mesa", Position.CM, 72, 35, "Spain", 171, "RIGHT", 72, 395, 19, 32, emptyList(), listOf("Las Palmas", "Swansea", "Sevilla"), contract = 0),
        rp("Etienne Capoue", Position.CDM, 75, 36, "France", 189, "RIGHT", 75, 495, 28, 22, listOf("Europa League"), listOf("Tottenham", "Watford", "Villarreal"), contract = 0),
        rp("Ryan Bertrand", Position.LB, 72, 35, "England", 179, "LEFT", 72, 410, 11, 34, listOf("Champions League", "Premier League"), listOf("Chelsea", "Southampton", "Leicester City"), contract = 0),
        rp("Cheikhou Kouyate", Position.CDM, 73, 34, "Senegal", 189, "RIGHT", 73, 470, 29, 18, listOf("AFCON"), listOf("West Ham", "Crystal Palace", "Nottingham Forest"), contract = 0),
        rp("Nampalys Mendy", Position.CDM, 72, 32, "Senegal", 167, "RIGHT", 72, 295, 4, 10, listOf("AFCON", "FA Cup"), listOf("Nice", "Leicester City", "Lens"), contract = 0)
    )
}
