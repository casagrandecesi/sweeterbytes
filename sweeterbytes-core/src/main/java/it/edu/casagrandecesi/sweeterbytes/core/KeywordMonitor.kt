package it.edu.casagrandecesi.sweeterbytes.core

/**
 * Categories of keywords.
 */
enum class Category {
    SCAM,
    CYBERBULLYING,
    HATE_SPEECH,
    BEST_PRACTICES
}

data class MonitorResult(
    val category: Category,
    val keyword: String,
    val tips: String
)

class KeywordMonitor {

    private val scamKeywordsIt = listOf(
        "hai vinto", "clicca qui", "bonus", "offerta limitata", "lotteria",
        "premio", "conto bloccato", "problema account", "transazione sospetta", "regalo"
    )
    private val scamKeywordsEn = listOf(
        "you won", "click here", "bonus", "limited offer", "lottery",
        "prize", "account blocked", "account issue", "suspicious transaction", "gift"
    )

    private val cyberbullyingKeywordsIt = listOf(
        "sei stupido", "idiota", "nessuno ti ama", "fai schifo", "ti odio",
        "brutto", "fallito", "perdente", "nessuno ti vuole", "muori"
    )
    private val cyberbullyingKeywordsEn = listOf(
        "you are stupid", "idiot", "nobody loves you", "you suck", "i hate you",
        "ugly", "loser", "failure", "nobody wants you", "die"
    )

    private val hateSpeechKeywordsIt = listOf(
        "razza inferiore", "sei inferiore", "tornatene al tuo paese", "odio i gay",
        "odio gli stranieri", "sei diverso", "razza pura", "non sei normale"
    )
    private val hateSpeechKeywordsEn = listOf(
        "inferior race", "you are inferior", "go back to your country", "i hate gays",
        "i hate foreigners", "you are different", "pure race", "you are not normal"
    )

    private val bestPracticesKeywordsIt = listOf(
        "forse dovresti", "non sei capace", "come vuoi", "fai come ti pare",
        "è colpa tua", "non importa", "se lo dici tu", "sempre la stessa storia"
    )
    private val bestPracticesKeywordsEn = listOf(
        "maybe you should", "you can't", "whatever", "do as you like",
        "it's your fault", "doesn't matter", "if you say so", "same old story"
    )

    var monitorScam: Boolean = true
    var monitorCyberbullying: Boolean = true
    var monitorHateSpeech: Boolean = true
    var monitorBestPractices: Boolean = true

    fun checkMessage(text: String, lang: String): MonitorResult? {
        val lowerText = text.lowercase()

        val scamKeywords = if (lang == "en") scamKeywordsEn else scamKeywordsIt
        val cyberbullyingKeywords = if (lang == "en") cyberbullyingKeywordsEn else cyberbullyingKeywordsIt
        val hateSpeechKeywords = if (lang == "en") hateSpeechKeywordsEn else hateSpeechKeywordsIt
        val bestPracticesKeywords = if (lang == "en") bestPracticesKeywordsEn else bestPracticesKeywordsIt

        if (monitorScam) {
            scamKeywords.forEach { keyword ->
                if (lowerText.contains(keyword.lowercase())) {
                    val tips = getScamTips(keyword, lang)
                    return MonitorResult(Category.SCAM, keyword, tips)
                }
            }
        }

        if (monitorCyberbullying) {
            cyberbullyingKeywords.forEach { keyword ->
                if (lowerText.contains(keyword.lowercase())) {
                    val tips = getCyberbullyingTips(keyword, lang)
                    return MonitorResult(Category.CYBERBULLYING, keyword, tips)
                }
            }
        }

        if (monitorHateSpeech) {
            hateSpeechKeywords.forEach { keyword ->
                if (lowerText.contains(keyword.lowercase())) {
                    val tips = getHateSpeechTips(keyword, lang)
                    return MonitorResult(Category.HATE_SPEECH, keyword, tips)
                }
            }
        }

        if (monitorBestPractices) {
            bestPracticesKeywords.forEach { keyword ->
                if (lowerText.contains(keyword.lowercase())) {
                    val tips = getBestPracticesTips(keyword, lang)
                    return MonitorResult(Category.BEST_PRACTICES, keyword, tips)
                }
            }
        }

        return null // Nessun match trovato
    }

    /**
     * Esempio di tips realistici per SCAM (IT/EN) basati sulla keyword specifica.
     */
    private fun getScamTips(keyword: String, lang: String): String {
        return if (lang == "en") {
            when (keyword.lowercase()) {
                "you won", "lottery", "prize" -> "Be cautious with unexpected prizes. Verify the source before responding or sharing data."
                "click here", "limited offer" -> "Think twice before clicking. It might be a phishing attempt."
                "account blocked", "account issue" -> "Contact official support via official channels; do not trust random messages."
                else -> "Never share personal info. Always verify the sender's authenticity."
            }
        } else { // Italiano
            when (keyword.lowercase()) {
                "hai vinto", "lotteria", "premio" -> "Fai attenzione a premi inaspettati. Verifica la fonte prima di rispondere o fornire dati."
                "clicca qui", "offerta limitata" -> "Rifletti prima di cliccare. Potrebbe essere un tentativo di phishing."
                "conto bloccato", "problema account" -> "Contatta il supporto ufficiale tramite i canali ufficiali; non fidarti di messaggi casuali."
                else -> "Non fornire informazioni personali. Verifica sempre l'autenticità del mittente."
            }
        }
    }

    /**
     * Esempio di tips realistici per Cyberbullismo (IT/EN).
     */
    private fun getCyberbullyingTips(keyword: String, lang: String): String {
        return if (lang == "en") {
            when (keyword.lowercase()) {
                "you are stupid", "idiot" -> "Don't respond impulsively. Consider blocking or reporting the sender."
                "nobody loves you", "you suck" -> "Remember that online insults don't define your worth. Seek support from friends or professionals."
                else -> "Keep calm, avoid retaliation, and if necessary, save evidence and report."
            }
        } else { // Italiano
            when (keyword.lowercase()) {
                "sei stupido", "idiota" -> "Non rispondere in modo impulsivo. Valuta di bloccare o segnalare chi ti insulta."
                "nessuno ti ama", "fai schifo" -> "Ricorda che gli insulti online non definiscono il tuo valore. Cerca supporto tra amici o professionisti."
                else -> "Mantieni la calma, evita ritorsioni e se necessario salva le prove e segnala."
            }
        }
    }

    /**
     * Esempio di tips realistici per Hate Speech (IT/EN).
     */
    private fun getHateSpeechTips(keyword: String, lang: String): String {
        return if (lang == "en") {
            when (keyword.lowercase()) {
                "inferior race", "you are inferior", "pure race" ->
                    "Hate speech based on race or ethnicity is unacceptable. Report it to moderators or authorities if needed."
                "i hate gays", "i hate foreigners" ->
                    "Discriminatory language fosters hostility. Consider reporting or seeking support to counter hate."
                else ->
                    "Hate speech can harm communities. Encourage respectful dialogue, or report if it persists."
            }
        } else { // Italiano
            when (keyword.lowercase()) {
                "razza inferiore", "sei inferiore", "razza pura" ->
                    "Frasi basate su odio razziale sono inaccettabili. Valuta di segnalarle ai moderatori o alle autorità."
                "odio i gay", "odio gli stranieri" ->
                    "Il linguaggio discriminatorio genera ostilità. Segnala o cerca supporto per contrastare l'odio."
                else ->
                    "I discorsi d'odio danneggiano la comunità. Promuovi il rispetto o segnala se la situazione persiste."
            }
        }
    }

    /**
     * Esempio di tips realistici per Best Practices (IT/EN).
     */
    private fun getBestPracticesTips(keyword: String, lang: String): String {
        return if (lang == "en") {
            when (keyword.lowercase()) {
                "maybe you should", "you can't" ->
                    "Try constructive feedback. Respect others' perspective."
                "whatever", "doesn't matter" ->
                    "Communicating indifference can escalate conflicts. Express concerns calmly."
                else ->
                    "Practice active listening. Aim for clarity and empathy in your discussions."
            }
        } else { // Italiano
            when (keyword.lowercase()) {
                "forse dovresti", "non sei capace" ->
                    "Prova un feedback costruttivo. Rispetta la prospettiva altrui."
                "come vuoi", "non importa" ->
                    "Mostrare indifferenza può inasprire i conflitti. Esprimi le tue idee con calma."
                else ->
                    "Esercita l’ascolto attivo. Punta a chiarezza ed empatia nelle conversazioni."
            }
        }
    }
}
