package com.example.localization

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    ARABIC("ar", "العربية", true),
    ENGLISH("en", "English", false),
    FRENCH("fr", "Français", false),
    SPANISH("es", "Español", false),
    PORTUGUESE("pt", "Português", false),
    TURKISH("tr", "Türkçe", false),
    GERMAN("de", "Deutsch", false),
    ITALIAN("it", "Italiano", false)
}

object L10n {
    fun text(lang: AppLanguage, ar: String, en: String): String = when (lang) {
        AppLanguage.ARABIC -> ar
        AppLanguage.FRENCH -> frOverrides[en] ?: en
        AppLanguage.SPANISH -> esOverrides[en] ?: en
        AppLanguage.PORTUGUESE -> ptOverrides[en] ?: en
        AppLanguage.TURKISH -> trOverrides[en] ?: en
        AppLanguage.GERMAN -> deOverrides[en] ?: en
        AppLanguage.ITALIAN -> itOverrides[en] ?: en
        AppLanguage.ENGLISH -> en
    }

    private val frOverrides = mapOf(
        "Home" to "Accueil", "Squad" to "Équipe", "Tactics" to "Tactique",
        "Transfers" to "Transferts", "Match" to "Match", "Club" to "Club",
        "World" to "Monde", "Careers" to "Carrières", "Start Career" to "Nouvelle Carrière",
        "Play Match" to "Jouer le Match", "Next Week" to "Semaine Suivante",
        "Job Offers" to "Offres d'Emploi", "Inbox" to "Messages"
    )
    private val esOverrides = mapOf(
        "Home" to "Inicio", "Squad" to "Plantilla", "Tactics" to "Táctica",
        "Transfers" to "Fichajes", "Match" to "Partido", "Club" to "Club",
        "World" to "Mundo", "Careers" to "Carreras", "Start Career" to "Nueva Carrera",
        "Play Match" to "Jugar Partido", "Next Week" to "Siguiente Semana",
        "Job Offers" to "Ofertas", "Inbox" to "Mensajes"
    )
    private val ptOverrides = mapOf(
        "Home" to "Início", "Squad" to "Elenco", "Tactics" to "Tática",
        "Transfers" to "Transferências", "Match" to "Jogo", "Club" to "Clube",
        "World" to "Mundo", "Careers" to "Carreiras", "Start Career" to "Nova Carreira",
        "Play Match" to "Jogar", "Next Week" to "Próxima Semana",
        "Job Offers" to "Propostas", "Inbox" to "Mensagens"
    )
    private val trOverrides = mapOf(
        "Home" to "Ana Sayfa", "Squad" to "Kadro", "Tactics" to "Taktik",
        "Transfers" to "Transferler", "Match" to "Maç", "Club" to "Kulüp",
        "World" to "Dünya", "Careers" to "Kariyerler", "Start Career" to "Kariyer Başlat",
        "Play Match" to "Maça Başla", "Next Week" to "Sonraki Hafta",
        "Job Offers" to "İş Teklifleri", "Inbox" to "Mesajlar"
    )
    private val deOverrides = mapOf(
        "Home" to "Start", "Squad" to "Kader", "Tactics" to "Taktik",
        "Transfers" to "Transfers", "Match" to "Spiel", "Club" to "Verein",
        "World" to "Welt", "Careers" to "Karrieren", "Start Career" to "Karriere Starten",
        "Play Match" to "Spiel Starten", "Next Week" to "Nächste Woche",
        "Job Offers" to "Jobangebote", "Inbox" to "Posteingang"
    )
    private val itOverrides = mapOf(
        "Home" to "Home", "Squad" to "Rosa", "Tactics" to "Tattica",
        "Transfers" to "Mercato", "Match" to "Partita", "Club" to "Club",
        "World" to "Mondo", "Careers" to "Carriere", "Start Career" to "Nuova Carriera",
        "Play Match" to "Gioca Partita", "Next Week" to "Prossima Settimana",
        "Job Offers" to "Offerte", "Inbox" to "Messaggi"
    )
}
