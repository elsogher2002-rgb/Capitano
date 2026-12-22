package com.example.data.world

import com.example.data.model.Continent
import com.example.data.model.Position
import kotlin.math.abs
import kotlin.random.Random

data class RealPlayerSeed(
    val name: String,
    val pos: Position,
    val ovr: Int,
    val age: Int,
    val nationality: String,
    val heightCm: Int = 180,
    val foot: String = "RIGHT",
    val potential: Int? = null,
    val careerApps: Int = 0,
    val careerGoals: Int = 0,
    val careerAssists: Int = 0,
    val awards: List<String> = emptyList(),
    val clubHistory: List<String> = emptyList(),
    val isWonderkid: Boolean = false,
    val contractYears: Int? = null,
    val wantsTransfer: Boolean = false,
    val isTransferListed: Boolean = false,
    val jersey: Int? = null
)

fun rp(
    name: String,
    pos: Position,
    ovr: Int,
    age: Int,
    nat: String,
    ht: Int = 180,
    foot: String = "RIGHT",
    pot: Int? = null,
    apps: Int = 0,
    goals: Int = 0,
    assists: Int = 0,
    awards: List<String> = emptyList(),
    history: List<String> = emptyList(),
    wonder: Boolean = false,
    contract: Int? = null,
    wantsMove: Boolean = false,
    listed: Boolean = false,
    jersey: Int? = null
) = RealPlayerSeed(
    name = name, pos = pos, ovr = ovr, age = age, nationality = nat, heightCm = ht, foot = foot,
    potential = pot, careerApps = apps, careerGoals = goals, careerAssists = assists,
    awards = awards, clubHistory = history, isWonderkid = wonder, contractYears = contract,
    wantsTransfer = wantsMove, isTransferListed = listed, jersey = jersey
)

data class PortraitSeed(
    val skinToneIndex: Int,
    val hairStyleIndex: Int,
    val hairColorHex: Long,
    val facialHairIndex: Int
)

object RealPlayerDatabase {

    val foreignCountriesByContinent = mapOf(
        Continent.AFRICA to listOf("Morocco", "Tunisia", "Nigeria", "Senegal", "Algeria", "Ghana", "Ivory Coast", "Mali", "Cameroon", "South Africa", "DR Congo"),
        Continent.EUROPE to listOf("Spain", "France", "England", "Germany", "Italy", "Portugal", "Netherlands", "Belgium", "Croatia", "Norway", "Denmark", "Serbia", "Switzerland", "Poland", "Sweden"),
        Continent.ASIA to listOf("Japan", "South Korea", "Saudi Arabia", "UAE", "Qatar", "Iraq", "Iran", "Australia", "Jordan", "Uzbekistan"),
        Continent.SOUTH_AMERICA to listOf("Brazil", "Argentina", "Uruguay", "Colombia", "Ecuador", "Chile", "Paraguay", "Peru"),
        Continent.NORTH_AMERICA to listOf("USA", "Mexico", "Canada", "Costa Rica", "Jamaica")
    )

    private val firstNamesByCountry = mapOf(
        "Egypt" to listOf("Mohamed", "Ahmed", "Mostafa", "Karim", "Youssef", "Omar", "Tarek", "Amr", "Ziad", "Ibrahim", "Mahmoud", "Khaled", "Islam", "Hossam", "Marwan", "Nasser", "Ayman", "Baha", "Ramy", "Shady", "Osama", "Walid"),
        "Saudi Arabia" to listOf("Salem", "Firas", "Salman", "Nasser", "Sultan", "Abdulrahman", "Saud", "Ali", "Fahad", "Mohammed", "Abdullah", "Nawaf", "Hassan", "Khalid", "Yasser", "Turki", "Riyadh", "Mishari", "Faisal", "Saleh"),
        "England" to listOf("Jack", "Harry", "Oliver", "George", "Charlie", "Alfie", "Liam", "Ethan", "Sam", "Ben", "Luke", "Callum", "Mason", "Jude", "Connor", "Harvey", "Lewis", "Morgan", "Tyler", "Elliot"),
        "Spain" to listOf("Pablo", "Gavi", "Carlos", "Alejandro", "Javier", "Sergio", "David", "Hugo", "Daniel", "Iker", "Unai", "Mikel", "Marc", "Ferran", "Pau", "Alvaro", "Ivan", "Raul", "Diego", "Adrian"),
        "Italy" to listOf("Lorenzo", "Marco", "Matteo", "Federico", "Nicolo", "Alessandro", "Davide", "Luca", "Andrea", "Filippo", "Tommaso", "Simone", "Riccardo", "Giacomo", "Edoardo", "Gabriele", "Samuele", "Pietro"),
        "Germany" to listOf("Lukas", "Jonas", "Maximilian", "Felix", "Julian", "Leon", "Tim", "Niklas", "Florian", "Jan", "Moritz", "Paul", "Tobias", "Fabian", "Kevin", "Robin", "Nico", "Finn"),
        "France" to listOf("Lucas", "Theo", "Hugo", "Enzo", "Leo", "Nathan", "Kylian", "Antoine", "Romain", "Julien", "Maxime", "Rayan", "Adrien", "Clement", "Baptiste", "Yanis", "Ibrahima", "Moussa"),
        "Brazil" to listOf("Gabriel", "Lucas", "Matheus", "Pedro", "Rafael", "Bruno", "Thiago", "Joao", "Felipe", "Gustavo", "Vinicius", "Rodrigo", "Caio", "Danilo", "Igor", "Murilo", "Henrique", "Vitor"),
        "Argentina" to listOf("Mateo", "Julian", "Lautaro", "Enzo", "Santiago", "Tomas", "Franco", "Facundo", "Agustin", "Nicolas", "Thiago", "Nahuel", "Valentín", "Luciano", "Federico", "Joaquin", "Gonzalo", "Ramiro"),
        "Turkey" to listOf("Kerem", "Baris", "Arda", "Orkun", "Semih", "Yunus", "Ferdi", "Mert", "Ismail", "Emre", "Kaan", "Cengiz", "Hakan", "Irfan", "Ozan", "Ugurcan"),
        "Netherlands" to listOf("Denzel", "Cody", "Tijjani", "Quinten", "Jorrel", "Bart", "Matthijs", "Frenkie", "Xavi", "Jurrien", "Brian", "Teun", "Jeremie", "Wout", "Mats", "Kenneth"),
        "Portugal" to listOf("Diogo", "Joao", "Rafael", "Pedro", "Goncalo", "Vitinha", "Bernardo", "Ruben", "Nuno", "Tiago", "Francisco", "Rodrigo", "Andre", "Matheus", "Antonio", "Renato"),
        "Morocco" to listOf("Achraf", "Hakim", "Yassine", "Noussair", "Sofyan", "Youssef", "Azzedine", "Brahim", "Bilal", "Abde", "Nayef", "Amine", "Chadi", "Ilias"),
        "Tunisia" to listOf("Youssef", "Aissa", "Ellyes", "Hannibal", "Ali", "Montassar", "Dylan", "Hamza", "Naim", "Seifeddine", "Mohamed", "Wajdi"),
        "Algeria" to listOf("Riyad", "Ismael", "Ramy", "Houssem", "Amine", "Baghdad", "Farès", "Youcef", "Aissa", "Nabil", "Mohamed", "Rayane"),
        "Nigeria" to listOf("Victor", "Ademola", "Alex", "Wilfred", "Calvin", "Samuel", "Taiwo", "Kelechi", "Ola", "Frank", "Bright", "Nathan"),
        "Senegal" to listOf("Sadio", "Kalidou", "Idrissa", "Pape", "Ismaila", "Nicolas", "Edouard", "Boulaye", "Habib", "Iliman", "Lamine", "Moussa"),
        "South Africa" to listOf("Percy", "Ronwen", "Teboho", "Themba", "Khuliso", "Lyle", "Evidence", "Aubrey", "Grant", "Sphephelo"),
        "Japan" to listOf("Takefusa", "Kaoru", "Wataru", "Ritsu", "Daizen", "Kyogo", "Ko", "Ao", "Takumi", "Ayase", "Zion", "Junya"),
        "South Korea" to listOf("Heung-min", "Min-jae", "Kang-in", "Hee-chan", "Jae-sung", "In-beom", "Young-woo", "Gue-sung", "Jun-ho", "Hyun-woo"),
        "USA" to listOf("Christian", "Weston", "Tyler", "Giovanni", "Folarin", "Antonee", "Tim", "Yunus", "Ricardo", "Brenden", "Johnny", "Malik"),
        "Mexico" to listOf("Santiago", "Edson", "Hirving", "Raul", "Johan", "Cesar", "Luis", "Orbelin", "Henry", "Julian", "Guillermo", "Jorge"),
        "UAE" to listOf("Ali", "Fabio", "Yahya", "Khalifa", "Sultan", "Caio", "Hareb", "Abdulla", "Mubarak", "Khaled"),
        "Qatar" to listOf("Akram", "Almoez", "Hassan", "Tarek", "Pedro", "Mohammed", "Assim", "Meshaal", "Bassam", "Jassem")
    )

    private val lastNamesByCountry = mapOf(
        "Egypt" to listOf("El-Shenawy", "Gabr", "Fathi", "Abdelmonem", "Hany", "Ashour", "Soliman", "Hamdy", "Attia", "Tawfik", "El-Said", "Adel", "Sobhi", "Mohsen", "Rayan", "Shalaby", "Mansour", "Gamal", "Zaki", "Morsy", "Metwally", "Tarek"),
        "Saudi Arabia" to listOf("Al-Dawsari", "Al-Buraikan", "Al-Ghannam", "Al-Bulayhi", "Al-Faraj", "Al-Shahrani", "Al-Muwallad", "Al-Qahtani", "Al-Harbi", "Al-Amri", "Al-Tambakti", "Kanno", "Al-Najei", "Al-Juwayr", "Al-Hamdan", "Al-Owais", "Al-Aqidi", "Al-Yami"),
        "England" to listOf("Walker", "Stones", "White", "Rice", "Gallagher", "Gordon", "Watkins", "Bowen", "Maddison", "Palmer", "Mainoo", "Wharton", "Guehi", "Branthwaite", "Konsa", "Pickford", "Ramsdale", "Mitchell", "Edwards", "Clarke"),
        "Spain" to listOf("Garcia", "Martinez", "Lopez", "Fernandez", "Sanchez", "Torres", "Ruiz", "Morata", "Olmo", "Merino", "Zubimendi", "Baena", "Porro", "Grimaldo", "Cucurella", "Simon", "Raya", "Williams", "Gomez", "Navarro"),
        "Italy" to listOf("Rossi", "Bianchi", "Moretti", "Conti", "Esposito", "Romano", "Ricci", "Colombo", "Raspadori", "Frattesi", "Pellegrini", "Scalvini", "Calafiori", "Buongiorno", "Udogie", "Bellanova", "Vicario", "Carnesecchi"),
        "Germany" to listOf("Muller", "Weber", "Bauer", "Wagner", "Becker", "Hoffmann", "Schulz", "Koch", "Richter", "Klein", "Tah", "Andrich", "Gross", "Beier", "Raum", "Henrichs", "Mittelstadt", "Baumann"),
        "France" to listOf("Dupont", "Morel", "Laurent", "Bernard", "Mercier", "Chevalier", "Clauss", "Gusto", "Konate", "Fofana", "Thuram", "Kolo Muani", "Barcola", "Olise", "Tolisso", "Cherki", "Samba", "Badiashile"),
        "Brazil" to listOf("Silva", "Santos", "Oliveira", "Souza", "Pereira", "Costa", "Rodrigues", "Almeida", "Nascimento", "Lima", "Araujo", "Ribeiro", "Barbosa", "Cardoso", "Teixeira", "Gomes", "Moura", "Bento"),
        "Argentina" to listOf("Martinez", "Gomez", "Fernandez", "Lopez", "Diaz", "Alvarez", "Romero", "Molina", "Tagliafico", "Medina", "Palacios", "Almada", "Garnacho", "Paz", "Buonanotte", "Castro", "Beltran", "Rulli"),
        "Turkey" to listOf("Yilmaz", "Kaya", "Demir", "Celik", "Sahin", "Yildiz", "Akturkoglu", "Kokcu", "Guler", "Kadioglu", "Yuksek", "Bardakci", "Ayhan", "Cakir", "Gunok", "Kahveci"),
        "Netherlands" to listOf("Bakker", "Van Dijk", "De Jong", "De Vrij", "Van de Ven", "Frimpong", "Reijnders", "Koopmeiners", "Simons", "Gakpo", "Malen", "Brobbey", "Zirkzee", "Verbruggen", "Geertruida", "Schouten"),
        "Portugal" to listOf("Silva", "Fernandes", "Dias", "Mendes", "Dalot", "Neves", "Cancelo", "Semedo", "Palhinha", "Jota", "Leao", "Neto", "Trincao", "Quenda", "Inacio", "Costa"),
        "Morocco" to listOf("Hakimi", "Ziyech", "Bounou", "Mazraoui", "Amrabat", "En-Nesyri", "Ounahi", "Aguerd", "El Khannouss", "Rahimi", "Ben Seghir", "Saibari"),
        "Tunisia" to listOf("Msakni", "Laidouni", "Skhiri", "Mejbri", "Abdi", "Talbi", "Bronn", "Jaziri", "Sliti", "Ben Romdhane"),
        "Algeria" to listOf("Mahrez", "Bennacer", "Bensebaini", "Aouar", "Gouiri", "Bounedjah", "Chaibi", "Atal", "Mandi", "Bentaleb"),
        "Nigeria" to listOf("Osimhen", "Lookman", "Iwobi", "Ndidi", "Bassey", "Chukwueze", "Awoniyi", "Iheanacho", "Aina", "Onyeka"),
        "Senegal" to listOf("Mane", "Koulibaly", "Gueye", "Sarr", "Jackson", "Mendy", "Dia", "Diallo", "Ndiaye", "Camara"),
        "South Africa" to listOf("Tau", "Williams", "Mokoena", "Zwane", "Mudau", "Foster", "Makgopa", "Modiba", "Kekana", "Sithole"),
        "Japan" to listOf("Kubo", "Mitoma", "Endo", "Doan", "Maeda", "Furuhashi", "Itakura", "Tanaka", "Minamino", "Ueda", "Suzuki", "Ito"),
        "South Korea" to listOf("Son", "Kim", "Lee", "Hwang", "Jung", "Cho", "Seol", "Bae", "Jo", "Paik"),
        "USA" to listOf("Pulisic", "McKennie", "Adams", "Reyna", "Balogun", "Robinson", "Weah", "Musah", "Pepi", "Aaronson"),
        "Mexico" to listOf("Gimenez", "Alvarez", "Lozano", "Jimenez", "Vasquez", "Montes", "Romo", "Pineda", "Martin", "Ochoa"),
        "UAE" to listOf("Mabkhout", "Lima", "Al-Ghassani", "Al-Hammadi", "Suhail", "Ramadan", "Salmeen", "Nader"),
        "Qatar" to listOf("Afif", "Ali", "Al-Haydos", "Salman", "Correia", "Waad", "Fathi", "Barsham")
    )

    fun resolveNationality(leagueCountry: String, continent: Continent, isForeign: Boolean, rng: Random): String {
        if (!isForeign) {
            return when (leagueCountry) {
                "Africa" -> listOf("Morocco", "Tunisia", "Algeria", "South Africa").random(rng)
                "Asia" -> listOf("UAE", "Qatar", "Japan", "South Korea").random(rng)
                else -> leagueCountry
            }
        }
        val pool = foreignCountriesByContinent[continent] ?: listOf("Brazil", "France", "Spain", "Morocco")
        return pool.random(rng)
    }

    fun generateAuthenticName(nationality: String, usedNames: MutableSet<String>, rng: Random): String {
        val firsts = firstNamesByCountry[nationality] ?: firstNamesByCountry["England"]!!
        val lasts = lastNamesByCountry[nationality] ?: lastNamesByCountry["England"]!!
        repeat(25) {
            val candidate = "${firsts.random(rng)} ${lasts.random(rng)}"
            if (usedNames.add(candidate)) return candidate
        }
        val fallback = "${firsts.random(rng)} ${firsts.random(rng).first()}. ${lasts.random(rng)}"
        usedNames.add(fallback)
        return fallback
    }

    fun derivePortraitAppearance(nationality: String, name: String, age: Int): PortraitSeed {
        val h = abs(name.hashCode())
        val skinTone = when (nationality) {
            "Nigeria", "Senegal", "Ghana", "Ivory Coast", "Cameroon", "DR Congo", "Mali", "Jamaica" -> 3 + (h % 2)
            "Egypt", "Morocco", "Tunisia", "Algeria", "Saudi Arabia", "UAE", "Qatar", "Iraq", "Iran", "Jordan", "South Africa" -> 1 + (h % 3)
            "Brazil", "Colombia", "Ecuador", "Mexico" -> 1 + (h % 3)
            "Japan", "South Korea" -> (h % 2)
            else -> h % 3
        }.coerceIn(0, 4)

        val hairColors = listOf(0xFF1A1614, 0xFF2D211B, 0xFF4A3525, 0xFF7A5634, 0xFFD4A74A, 0xFF8C8C8C)
        val hairColor = when {
            age >= 36 && h % 4 == 0 -> 0xFF8C8C8C
            nationality in listOf("Egypt", "Saudi Arabia", "Morocco", "Tunisia", "Algeria", "Japan", "South Korea", "Nigeria", "Senegal") ->
                if (h % 5 == 0) hairColors[1] else hairColors[0]
            else -> hairColors[h % 5]
        }

        val hairStyle = when {
            age >= 30 && h % 7 == 0 -> 5 // bald
            else -> h % 5 // short, buzz, curly, fade, long/waves
        }
        val facialHair = if (age <= 19) 0 else (h / 7) % 3
        return PortraitSeed(skinTone, hairStyle, hairColor, facialHair)
    }

    fun getRealRosterForClub(clubId: String): List<RealPlayerSeed> {
        return RealPlayerRosters.clubRosters[clubId]
            ?: RealPlayerRostersExtra.clubRosters[clubId]
            ?: emptyList()
    }

    fun getRealFreeAgents(): List<RealPlayerSeed> = RealPlayerRostersExtra.freeAgents
}
