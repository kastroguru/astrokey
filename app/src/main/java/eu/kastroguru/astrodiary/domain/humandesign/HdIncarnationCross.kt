package eu.kastroguru.astrodiary.domain.humandesign

/**
 * The incarnation cross: the gates of the Sun and the Earth on both sides of the chart, about 70 %
 * of what is said to imprint a person. The four gates and the angle are plain derivation; the
 * names people know are a published table and are deliberately not reproduced: ours are in [reading].
 */
data class HdIncarnationCross(
    val personalitySun: Int,
    val personalityEarth: Int,
    val designSun: Int,
    val designEarth: Int,
    val angle: HdCrossAngle,
) {
    /** The customary notation, e.g. "38/39 | 48/21". */
    val notation: String get() = "$personalitySun/$personalityEarth | $designSun/$designEarth"
}

enum class HdCrossAngle { RIGHT, JUXTAPOSITION, LEFT }

/** Seven profiles walk their own road, 4/1 a fixed one, and the last four meet theirs through others. */
fun crossAngle(personalityLine: Int, designLine: Int): HdCrossAngle = when {
    personalityLine == 4 && designLine == 1 -> HdCrossAngle.JUXTAPOSITION
    personalityLine >= 5 -> HdCrossAngle.LEFT
    else -> HdCrossAngle.RIGHT
}

fun HumanDesignChart.incarnationCross(): HdIncarnationCross? {
    fun gate(side: List<HdActivation>, body: HdBody) = side.firstOrNull { it.body == body }?.gate
    return HdIncarnationCross(
        gate(personality, HdBody.SUN) ?: return null, gate(personality, HdBody.EARTH) ?: return null,
        gate(design, HdBody.SUN) ?: return null, gate(design, HdBody.EARTH) ?: return null,
        crossAngle(profilePersonalityLine, profileDesignLine),
    )
}

/** What each angle means for the person, English to Bulgarian as in the other Human Design texts. */
object HdCrossTexts {
    val angle: Map<HdCrossAngle, Pair<String, String>> = mapOf(
        HdCrossAngle.RIGHT to (
            "Your road is your own. What you came for shows itself through what happens to you, not through a task somebody hands you. The people beside you matter, but they do not decide where you turn." to
                "Пътят ви си е ваш. Онова, за което сте тук, се показва през това, което ви се случва, а не през задача, която някой ви възлага. Хората до вас имат значение, но не те решават накъде завивате."),
        HdCrossAngle.JUXTAPOSITION to (
            "You run on a narrow track, and it carries you far. You do one thing in your own way and it is hard to talk you out of it. Do not measure yourself by people who change direction easily: your strength is that you stay." to
                "Движите се по тясна линия и тя ви отвежда далеч. Правите едно нещо по свой начин и трудно някой ви разубеждава. Не се мерете с хора, които лесно сменят посоката — силата ви е, че оставате."),
        HdCrossAngle.LEFT to (
            "What you came for happens between you and other people. Someone you meet by chance turns a whole year around, and you do the same for them. Alone you only prepare; the real thing begins with the meeting." to
                "Онова, за което сте тук, се случва между вас и другите. Случайно срещнат човек обръща цяла година, а и вие правите същото за него. Сами само се подготвяте — истинското започва със срещата."),
    )
}
