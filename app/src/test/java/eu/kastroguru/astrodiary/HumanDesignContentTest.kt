package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.domain.humandesign.*
import eu.kastroguru.astrodiary.ui.humandesign.HdPathView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

/**
 * Guards for the Human Design layers added on top of the bodygraph: the four arrows, hanging
 * gates, the connection chart and the daily gate transits.
 *
 * The content grids are small enough to be complete, so incompleteness is a failure rather than a
 * coverage percentage — a missing gate would show up in the app as a silently skipped row.
 */
class HumanDesignContentTest {

    // ── Coverage ──────────────────────────────────────────────────────────────

    @Test fun everyGateHasAHangingText() {
        val missing = (1..64).filter { it !in HdHangingGateTexts.seeking }
        assertTrue("Hanging-gate texts missing for $missing", missing.isEmpty())
    }

    @Test fun everyGateHasATransitText() {
        val missing = (1..64).filter { it !in HdGateTransitTexts.gate }
        assertTrue("Transit-gate texts missing for $missing", missing.isEmpty())
    }

    @Test fun everyTransitEffectHasAText() {
        val missing = HdTransitEffect.values().filter { it !in HdGateTransitTexts.effect }
        assertTrue("Transit effect texts missing for $missing", missing.isEmpty())
    }

    @Test fun everyCentreHasAConditioningText() {
        val missing = HdCenter.values().filter { it !in HdOpenCenterTexts.conditioning }
        assertTrue("Open-centre conditioning missing for $missing", missing.isEmpty())
    }

    @Test fun everyVariableValueHasAText() {
        assertTrue(HdDetermination.values().all { it in HdVariableTexts.determination })
        assertTrue(HdEnvironment.values().all { it in HdVariableTexts.environment })
        assertTrue(HdMotivation.values().all { it in HdVariableTexts.motivation })
        assertTrue(HdPerspective.values().all { it in HdVariableTexts.perspective })
        assertTrue(listOf("determination", "environment", "motivation", "perspective")
            .all { it in HdVariableTexts.intro })
    }

    @Test fun everyConnectionKindHasAText() {
        val missing = HdConnectionKind.values().filter { it !in HdConnectionTexts.state }
        assertTrue("Connection state texts missing for $missing", missing.isEmpty())
    }

    /**
     * Only 13 type/authority pairs can come out of the calculator: a defined Sacral (Generator,
     * Manifesting Generator) rules out Splenic, Ego, Self-Projected and Mental; a Reflector is
     * always Lunar. Every one of the 13 must have parenting text, and nothing else needs it.
     */
    @Test fun everyReachableTypeAuthorityPairHasParentingText() {
        val reachable = buildList {
            for (a in listOf(HdAuthority.SACRAL, HdAuthority.EMOTIONAL)) {
                add(HdType.GENERATOR to a); add(HdType.MANIFESTING_GENERATOR to a)
            }
            for (a in listOf(HdAuthority.EMOTIONAL, HdAuthority.SPLENIC, HdAuthority.EGO)) {
                add(HdType.MANIFESTOR to a)
            }
            for (a in listOf(HdAuthority.EMOTIONAL, HdAuthority.SPLENIC, HdAuthority.EGO,
                             HdAuthority.SELF_PROJECTED, HdAuthority.MENTAL)) {
                add(HdType.PROJECTOR to a)
            }
            add(HdType.REFLECTOR to HdAuthority.LUNAR)
        }
        assertEquals(13, reachable.size)
        val missing = reachable.filter { (t, a) -> HdParentingTexts.keyFor(t, a) !in HdParentingTexts.parenting }
        assertTrue("Parenting text missing for $missing", missing.isEmpty())
        assertEquals("No parenting text should exist for an unreachable pair",
            13, HdParentingTexts.parenting.size)
    }

    // ── Text hygiene ──────────────────────────────────────────────────────────

    private fun newContent(): List<Pair<String, Pair<String, String>>> = buildList {
        HdHangingGateTexts.seeking.forEach { (k, v) -> add("hanging $k" to v) }
        HdGateTransitTexts.gate.forEach { (k, v) -> add("transit $k" to v) }
        HdGateTransitTexts.effect.forEach { (k, v) -> add("effect $k" to v) }
        HdOpenCenterTexts.conditioning.forEach { (k, v) -> add("open $k" to v) }
        HdVariableTexts.determination.forEach { (k, v) -> add("determination $k" to v) }
        HdVariableTexts.environment.forEach { (k, v) -> add("environment $k" to v) }
        HdVariableTexts.motivation.forEach { (k, v) -> add("motivation $k" to v) }
        HdVariableTexts.perspective.forEach { (k, v) -> add("perspective $k" to v) }
        HdVariableTexts.intro.forEach { (k, v) -> add("intro $k" to v) }
        HdParentingTexts.parenting.forEach { (k, v) -> add("parenting $k" to v) }
        HdConnectionTexts.state.forEach { (k, v) -> add("connection $k" to v) }
        add("connection intro" to HdConnectionTexts.intro)
        add("connection conditioning" to HdConnectionTexts.conditioning)
        add("connection bothOpen" to HdConnectionTexts.bothOpen)
        HdTypeGuide.answers.forEach { (k, v) ->
            add("who $k" to v.who); add("resistance $k" to v.resistance); add("offTrack $k" to v.offTrack)
            add("secret $k" to v.secret); add("reward $k" to v.reward)
        }
        HdStories.type.forEach { (k, v) -> add("story $k" to v) }
        HdStories.authority.forEach { (k, v) -> add("story $k" to v) }
        HdStories.wound.forEach { (k, v) -> add("story wound $k" to v) }
        HdGiftTexts.gate.forEach { (k, v) -> add("shadow $k" to v.shadow); add("gift $k" to v.gift) }
        HdWoundTexts.wound.forEach { (k, v) ->
            add("hurt $k" to v.hurt); add("healing $k" to v.healing); add("questions $k" to v.questions)
        }
        HdWoundTexts.reaction.forEach { (k, v) -> add("reaction $k" to v.text) }
        HdArrowTexts.arrow.forEach { (k, v) -> add("arrow $k" to v.text) }
        HdArrowTexts.portrait.forEach { (k, v) -> add("portrait $k" to v) }
        add("path intro" to HdPathTexts.intro)
        for ((side, m) in crosses) m.forEach { (k, v) -> add("cross $side $k" to v.text) }
        HdPracticeTexts.decision.forEach { (k, v) ->
            add("before $k" to v.before); add("signal $k" to v.signal); add("trap $k" to v.trap); add("practice $k" to v.practice)
        }
        HdPracticeTexts.wave.forEach { (k, v) -> add("wave $k" to v) }
        HdPracticeTexts.experiment.forEach { (k, v) ->
            add("week $k" to v.week); add("months $k" to v.months); add("years $k" to v.years)
        }
        HdWorkTexts.type.forEach { (k, v) -> add("work $k" to v) }
        HdWorkTexts.heart.forEach { (k, v) -> add("price $k" to v) }
        HdWorkTexts.root.forEach { (k, v) -> add("deadline $k" to v) }
        HdWorkTexts.channel.forEach { (k, v) -> add("money $k" to v) }
        HdPathTexts.step.forEach { (k, v) -> add("step $k" to v.question) }
        HdPathTexts.way.forEach { (k, v) -> add("way $k" to v.question) }
        add("leap" to HdPathTexts.leap.question)
        HdPathTexts.line.forEach { (k, v) -> add("line $k" to v.question) }
    }

    private val crosses = mapOf("right" to HdCrossRightTexts.cross, "fixed" to HdCrossFixedTexts.cross, "left" to HdCrossLeftTexts.cross)

    @Test fun everyCrossHasItsOwnNameAndText() {
        for ((side, m) in crosses) assertEquals(side, (1..64).toSet(), m.keys)
        val names = crosses.values.flatMap { it.values }.map { it.name }
        fun twice(all: List<String>) = all.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
        assertTrue("English names used twice: ${twice(names.map { it.first })}", twice(names.map { it.first }).isEmpty())
        assertTrue("Bulgarian names used twice: ${twice(names.map { it.second })}", twice(names.map { it.second }).isEmpty())
    }

    /** The texts were written from the four gates, so the four gates must follow from Sun gate and angle alone. */
    @Test fun theSunGateAndTheAngleFixTheOtherThreeGates() {
        val seen = mutableMapOf<Pair<Int, HdCrossAngle>, MutableSet<List<Int>>>()
        var lon = 0.013
        while (lon < 360.0) {
            val (sun, line) = gateLineFor(lon)
            val (design, designLine) = gateLineFor((lon - 88.0 + 360.0) % 360.0)
            seen.getOrPut(sun to crossAngle(line, designLine)) { mutableSetOf() } +=
                listOf(gateLineFor((lon + 180) % 360).first, design, gateLineFor((lon + 92) % 360).first)
            lon += 0.05
        }
        assertEquals(192, seen.size)
        assertTrue("${seen.filter { it.value.size > 1 }}", seen.values.all { it.size == 1 })
        assertEquals(setOf(listOf(2, 7, 13)), seen[1 to HdCrossAngle.RIGHT]!!.toSet())
        assertEquals(setOf(listOf(2, 4, 49)), seen[1 to HdCrossAngle.LEFT]!!.toSet())
    }

    @Test fun decisionsWavesAndWorkAreComplete() {
        assertEquals(HdAuthority.values().toSet(), HdPracticeTexts.decision.keys)
        assertEquals(HdWave.values().toSet(), HdPracticeTexts.wave.keys)
        assertEquals(HdType.values().toSet(), HdPracticeTexts.experiment.keys)
        assertEquals(HdType.values().toSet(), HdWorkTexts.type.keys)
        assertEquals(setOf(true, false), HdWorkTexts.heart.keys)
        assertEquals(setOf(true, false), HdWorkTexts.root.keys)
        val all = CHANNELS.map { HdDescriptions.channelKey(it) }
        assertTrue(HdWorkTexts.channel.keys.all { it in all })
    }

    /** Every channel of the Solar Plexus gives exactly one kind of wave, and no other channel gives any. */
    @Test fun theWaveFollowsFromTheSolarPlexusChannel() {
        for (ch in CHANNELS) {
            val touches = centerOfGate(ch.a) == HdCenter.SOLAR_PLEXUS || centerOfGate(ch.b) == HdCenter.SOLAR_PLEXUS
            assertEquals(ch.name, if (touches) 1 else 0, chartWith(setOf(ch.a, ch.b)).copy(definedChannels = listOf(ch)).waves().size)
        }
        assertEquals(listOf(HdWave.COLLECTIVE), chartWith(setOf(35, 36)).waves())
        assertEquals(listOf(HdWave.TRIBAL, HdWave.INDIVIDUAL), chartWith(setOf(6, 59, 12, 22)).waves())
    }

    // ── The sliding menu: type answers, arrows, wounds, path ──────────────────

    @Test fun theNewGridsAreComplete() {
        assertEquals(HdType.values().toSet(), HdTypeGuide.answers.keys)
        assertEquals(HdType.values().toSet(), HdStories.type.keys)
        assertEquals(HdAuthority.values().toSet(), HdStories.authority.keys)
        assertEquals((1..64).toSet(), HdGiftTexts.gate.keys)
        for (m in listOf(HdWoundTexts.wound.keys, HdWoundTexts.reaction.keys, HdStories.wound.keys, HdPathTexts.line.keys))
            assertEquals((1..6).toSet(), m)
        assertEquals(HdStep.values().toSet(), HdPathTexts.step.keys)
        assertEquals(HdWay.values().filter { !it.isLeap }.toSet(), HdPathTexts.way.keys)
        assertEquals(HdPathPart.values().toSet(), HdPathTexts.part.keys)
        assertEquals(8, HdArrowTexts.arrow.size)
        val codes = listOf("L", "R").flatMap { a -> listOf("L", "R").flatMap { b -> listOf("L", "R").flatMap { c ->
            listOf("L", "R").map { d -> "P$a$b D$c$d" } } } }.toSet()
        assertEquals(codes, HdArrowTexts.portrait.keys)
    }

    /** Trial edits of the text workbook once shipped with the word TEST at the end. */
    @Test fun noTrialEditIsLeftBehind() {
        val bad = newContent().filter { (_, t) -> Regex("\\bTEST\\b").containsMatchIn(t.first) || "ПРОБА" in t.second }
        assertTrue("Trial edit left in: ${bad.map { it.first }}", bad.isEmpty())
    }

    /** A type's "off track" text once spoke about another type altogether. */
    @Test fun aTypeTextNeverSpeaksAboutAnotherType() {
        val names = mapOf(HdType.PROJECTOR to "Projector", HdType.MANIFESTOR to "Manifestor", HdType.REFLECTOR to "Reflector")
        for ((type, info) in HdDescriptions.typeInfo) for ((other, name) in names) if (other != type)
            assertFalse("$type speaks about $name", Regex("\\b$name\\b").containsMatchIn(info.notSelf.first))
    }

    /** P is mind then view, D is body then surroundings; turning one arrow turns one letter. */
    @Test fun theArrowCodeReadsInItsCustomaryOrder() {
        val left = subLineFor(0.0).copy(tone = 1)
        val right = left.copy(tone = 6)
        val v = HdVariables(HdDetermination.values()[0], HdEnvironment.values()[0], HdMotivation.values()[0],
            HdPerspective.values()[0], designSun = left, designNode = left, personalitySun = left, personalityNode = left)
        assertEquals("PLL DLL", v.code)
        assertEquals("PRL DLL", v.copy(personalitySun = right).code)
        assertEquals("PLR DLL", v.copy(personalityNode = right).code)
        assertEquals("PLL DRL", v.copy(designSun = right).code)
        assertEquals("PLL DLR", v.copy(designNode = right).code)
        assertEquals("PLR DLR", v.copy(personalityNode = right, designNode = right).code)
    }

    private fun activations(offset: Int) = HdBody.values().mapIndexed { i, b -> HdActivation(b, 0.0, i + offset, i % 6 + 1) }

    @Test fun thePathTakesEachStopFromItsOwnPlanetAndSide() {
        val chart = chartWith(emptySet()).copy(personality = activations(1), design = activations(31))
        val path = chart.path()
        assertEquals(11, path.size)
        fun gate(b: HdBody, design: Boolean) = b.ordinal + if (design) 31 else 1
        assertEquals(gate(HdBody.SUN, false), path[0].gate)
        assertEquals(gate(HdBody.EARTH, false), path[1].gate)
        assertEquals(gate(HdBody.MARS, false), path.first { it.step == HdStep.FEELINGS }.gate)
        assertEquals(gate(HdBody.MARS, true), path.first { it.step == HdStep.HURT }.gate)
        assertEquals(gate(HdBody.JUPITER, false), path.last().gate)
        assertEquals(11, path.map { it.step.body to it.step.isDesign }.toSet().size)
        assertTrue(chartWith(emptySet()).path().isEmpty())
    }

    /** The picture is only a path if every stop leads on and every stop but the first is led to. */
    @Test fun theWaysOfThePathJoinEveryStop() {
        val order = HdStep.values()
        for (i in 0 until 9) assertTrue("${order[i]}", HdWay.values().any { it.from == order[i] && it.to == order[i + 1] })
        assertEquals(setOf(HdStep.WORK, HdStep.HURT, HdStep.PEOPLE), HdWay.values().filter { it.isLeap }.map { it.to }.toSet())
        assertTrue(HdWay.values().filter { it.isLeap }.all { it.from == HdStep.PLENTY })
        assertEquals(order.toSet(), HdWay.values().map { it.from }.toSet())
        assertEquals("two ways join the same stops", HdWay.values().size, HdWay.values().map { setOf(it.from, it.to) }.toSet().size)
    }

    /** The places were found by a search; moving one circle a little can push a way through another. */
    @Test fun theMapOfThePathKeepsCirclesAndWaysApart() {
        val steps = HdStep.values(); val r = HdPathView.RADIUS
        fun gap(x: Float, y: Float, s: HdStep) = HdPathView.PLACE.getValue(s).let { (sx, sy) -> hypot(x - sx, y - sy) } - r
        assertEquals(steps.toSet(), HdPathView.PLACE.keys)
        for (a in steps) for (b in steps) if (a < b)
            assertTrue("$a and $b are too close", HdPathView.PLACE.getValue(a).let { (x, y) -> gap(x, y, b) } - r > 0.06f)
        for (w in HdWay.values()) {
            val (ax, ay) = HdPathView.PLACE.getValue(w.from); val (bx, by) = HdPathView.PLACE.getValue(w.to)
            val (cx, cy) = HdPathView.BOW[w] ?: ((ax + bx) / 2 to (ay + by) / 2)
            // The way through the middle passes behind SQ on purpose
            for (s in steps) if (s != w.from && s != w.to && !(w == HdWay.BREAKTHROUGH && s == HdStep.HEART)) for (i in 0..100) {
                val t = i / 100f; val u = 1 - t
                assertTrue("$w runs into $s", gap(u * u * ax + 2 * u * t * cx + t * t * bx, u * u * ay + 2 * u * t * cy + t * t * by, s) > 0.012f)
            }
        }
    }

    /** A Latin letter inside a Cyrillic word is a keyboard slip, and it shipped once already. */
    @Test fun bulgarianHasNoMixedScriptWords() {
        val mixed = Regex("[\\u0400-\\u04FF]+[a-zA-Z]+|[a-zA-Z]+[\\u0400-\\u04FF]+")
        val bad = allHdBulgarian().mapNotNull { (where, t) ->
            mixed.find(t)?.let { "$where: «${it.value}»" }
        }
        assertTrue("Mixed Latin/Cyrillic words:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /**
     * A gate is "гейт" in Bulgarian, never "врата" — the literal translation collides with the
     * metaphorical "отваря врати" used all over the astrological corpus. Only the plural and the
     * numbered singular are banned; a real door in an environment description is fine.
     */
    @Test fun bulgarianCallsAGateGeyt() {
        val banned = Regex("врати\\b|врата\\s+\\d|\\d\\s*-?\\s*та врата")
        val bad = newContent().mapNotNull { (where, t) ->
            banned.find(t.second)?.let { "$where: «${it.value}»" }
        }
        assertTrue("A gate must be called «гейт», not «врата»:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /** Every Bulgarian half of every HD text object, new files and HdDescriptions alike. */
    private fun allHdBulgarian(): List<Pair<String, String>> = buildList {
        newContent().forEach { (where, t) -> add(where to t.second) }
        HdDescriptions.typeInfo.forEach { (k, ti) ->
            add("type $k aura" to ti.aura.second); add("type $k desc" to ti.description.second)
            add("type $k strategy" to ti.strategy.second); add("type $k signature" to ti.signature.second)
            add("type $k notSelf" to ti.notSelf.second)
        }
        HdDescriptions.authorityInfo.forEach { (k, v) -> add("authority $k" to v.second) }
        HdDescriptions.profileInfo.forEach { (k, v) -> add("profile $k" to v.second) }
        HdDescriptions.definitionInfo.forEach { (k, v) -> add("definition $k" to v.second) }
        HdDescriptions.centerInfo.forEach { (k, v) ->
            add("centre $k defined" to v.defined.second); add("centre $k undefined" to v.undefined.second)
        }
        HdDescriptions.channelInfo.forEach { (k, v) -> add("channel $k" to v.second) }
    }

    /**
     * **The whole HD corpus** addresses the reader as "вие", matching the astrological corpus.
     * `profileInfo` and `channelInfo` were originally written in "ти" and were converted, which
     * mattered once the connection chart started printing channel texts next to new "вие" prose.
     *
     * Quoted speech is stripped first: the parenting texts put words in the parent's mouth to say
     * to a child ("искаш ли да отидем?"), and there the informal address is the correct one. Only
     * the prose around the quotes is checked.
     */
    @Test fun theWholeHdCorpusUsesTheFormalAddress() {
        val quoted = Regex("[\u201E\u201C\u0022][^\u201E\u201C\u0022]*[\u201C\u201D\u0022]")
        // -ш is the 2sg present ending; the pronouns and "теб" are the other giveaways.
        val singular = Regex("\\b(твой|твоя|твоят|твоята|твоите|твоето|теб|тебе|[а-я]{3,}(?:аш|еш|иш|яш|уваш))\\b")
        val notVerbs = setOf("сякаш")
        val bad = allHdBulgarian().mapNotNull { (where, t) ->
            singular.findAll(quoted.replace(t, " "))
                .firstOrNull { it.value !in notVerbs }?.let { "$where: «${it.value}»" }
        }
        assertTrue("HD content must use «вие» outside quoted speech:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun everyTextHasBothLanguagesAndIsSubstantial() {
        val bad = newContent().filter { (_, t) ->
            t.first.length < 60 || t.second.length < 60 || t.first == t.second
        }.map { it.first }
        assertTrue("Thin or untranslated texts: $bad", bad.isEmpty())
    }

    @Test fun noTextIsReusedAcrossTheCorpus() {
        val byBg = newContent().groupBy { it.second.second }.filterValues { it.size > 1 }
        assertTrue("Duplicated Bulgarian text: ${byBg.values.map { g -> g.map { it.first } }}", byBg.isEmpty())
        val byEn = newContent().groupBy { it.second.first }.filterValues { it.size > 1 }
        assertTrue("Duplicated English text: ${byEn.values.map { g -> g.map { it.first } }}", byEn.isEmpty())
    }

    // ── Sub-line maths ────────────────────────────────────────────────────────

    @Test fun subLineAgreesWithTheGateWheel() {
        var lon = 0.0
        while (lon < 360.0) {
            val (gate, line) = gateLineFor(lon)
            val sub = subLineFor(lon)
            assertEquals("gate at $lon", gate, sub.gate)
            assertEquals("line at $lon", line, sub.line)
            assertTrue("colour at $lon", sub.colour in 1..6)
            assertTrue("tone at $lon", sub.tone in 1..6)
            lon += 0.037
        }
    }

    /** Stepping one tone at a time from a gate's start must walk 1..6 colours × 1..6 tones. */
    @Test fun tonesAndColoursTileTheLine() {
        val start = WHEEL_START_DEG + 3 * GATE_ARC + 0.5 * TONE_ARC   // mid-first-tone of a gate
        val seen = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until 36) seen += subLineFor(start + i * TONE_ARC).let { it.colour to it.tone }
        val expected = (1..6).flatMap { c -> (1..6).map { t -> c to t } }
        assertEquals(expected, seen)
    }

    @Test fun arrowSplitsTheToneInHalf() {
        assertEquals(HdArrow.LEFT, arrowOf(1))
        assertEquals(HdArrow.LEFT, arrowOf(3))
        assertEquals(HdArrow.RIGHT, arrowOf(4))
        assertEquals(HdArrow.RIGHT, arrowOf(6))
    }

    @Test fun eachColourMapsToItsOwnDeterminationAndEnvironment() {
        val dets = (1..6).flatMap { c -> listOf(1, 4).map { t -> determinationFor(HdSubLine(1, 1, c, t)) } }
        assertEquals("all 12 determinations reachable", 12, dets.distinct().size)
        val envs = (1..6).flatMap { c -> listOf(1, 4).map { t -> environmentFor(HdSubLine(1, 1, c, t)) } }
        assertEquals("all 12 environments reachable", 12, envs.distinct().size)
    }

    @Test fun roundBirthTimesAreFlaggedAsImprecise() {
        assertTrue(needsExactBirthTime(14, 0))
        assertTrue(needsExactBirthTime(14, 30))
        assertTrue(!needsExactBirthTime(14, 17))
    }

    // ── Hanging gates ─────────────────────────────────────────────────────────

    @Test fun aGateHangsOnlyWhenItsPartnerIsMissing() {
        // Channel 3-60 (Mutation): hold 3, not 60.
        val hanging = hangingGatesOf(setOf(3), definedCentres = emptySet())
        val mutation = hanging.single { it.channel.a == 3 && it.channel.b == 60 }
        assertEquals(3, mutation.gate)
        assertEquals(60, mutation.seeks)
        assertTrue("60 sits in the Root, which is undefined here", mutation.opensNewCentre)

        // Holding both ends is a defined channel, not a hanging gate.
        assertTrue(hangingGatesOf(setOf(3, 60), emptySet()).none { it.channel.a == 3 && it.channel.b == 60 })
        // Holding neither end is nothing at all.
        assertTrue(hangingGatesOf(emptySet(), emptySet()).isEmpty())
    }

    @Test fun openingANewCentreIsFalseWhenTheFarCentreIsAlreadyDefined() {
        val hanging = hangingGatesOf(setOf(3), definedCentres = setOf(HdCenter.ROOT))
        assertTrue(hanging.single { it.seeks == 60 }.opensNewCentre.not())
    }

    // ── Connection ────────────────────────────────────────────────────────────

    private fun chartWith(gates: Set<Int>): HumanDesignChart {
        val channels = CHANNELS.filter { it.a in gates && it.b in gates }
        return HumanDesignChart(
            personality = emptyList(), design = emptyList(),
            activeGates = gates, definedChannels = channels,
            definedCenters = channels.flatMap { listOfNotNull(centerOfGate(it.a), centerOfGate(it.b)) }.toSet(),
            type = HdType.PROJECTOR, authority = HdAuthority.MENTAL,
            profilePersonalityLine = 1, profileDesignLine = 3, definition = HdDefinition.NONE
        )
    }

    @Test fun oneGateEachCreatesAnElectromagneticChannel() {
        val c = analyseConnection(chartWith(setOf(3)), chartWith(setOf(60)))
        val link = c.electromagnetic.single { it.channel.a == 3 }
        assertEquals(3, link.gateFromA)
        assertEquals(60, link.gateFromB)
        assertTrue("the channel exists only together", HdCenter.SACRAL in c.compositeCentres)
    }

    @Test fun theSameSingleGateTwiceBridgesNothing() {
        val c = analyseConnection(chartWith(setOf(3)), chartWith(setOf(3)))
        assertTrue(c.all.isEmpty())
    }

    @Test fun wholeChannelAgainstNothingIsDominance() {
        val c = analyseConnection(chartWith(setOf(3, 60)), chartWith(emptySet()))
        assertEquals(HdConnectionState.DOMINANCE_A, c.dominance.single { it.channel.a == 3 }.state)
        assertEquals(HdConnectionKind.DOMINANCE, c.dominance.single { it.channel.a == 3 }.state.kind)
    }

    @Test fun theOneHoldingASingleGateIsTheOneWhoCompromises() {
        val c = analyseConnection(chartWith(setOf(3, 60)), chartWith(setOf(60)))
        assertEquals(HdConnectionState.COMPROMISE_B, c.compromise.single { it.channel.a == 3 }.state)
    }

    @Test fun bothHoldingTheWholeChannelIsCompanionship() {
        val c = analyseConnection(chartWith(setOf(3, 60)), chartWith(setOf(3, 60)))
        assertEquals(HdConnectionKind.COMPANIONSHIP, c.companionship.single { it.channel.a == 3 }.state.kind)
    }

    @Test fun conditioningRunsFromTheDefinedSideOnly() {
        val a = chartWith(setOf(3, 60))          // defines Sacral + Root
        val b = chartWith(emptySet())            // defines nothing
        val c = analyseConnection(a, b)
        assertEquals(a.definedCenters, c.aConditionsB)
        assertTrue(c.bConditionsA.isEmpty())
        assertTrue("centres nobody defines are the shared blind spot",
            HdCenter.HEAD in c.bothOpenCentres)
    }

    // ── Daily transits ────────────────────────────────────────────────────────

    @Test fun transitEffectsAreClassifiedAgainstTheOwnChart() {
        val chart = chartWith(setOf(3))                       // 3 hangs, seeking 60
        fun lonOfGate(g: Int): Double {
            val idx = GATE_WHEEL.indexOf(g)
            return (WHEEL_START_DEG + idx * GATE_ARC + GATE_ARC / 2) % 360.0
        }
        val completes = transitGatesFor(chart, mapOf("sun" to lonOfGate(60))).single { it.body == HdBody.SUN }
        assertEquals(HdTransitEffect.COMPLETES, completes.effect)
        assertEquals(3, completes.yourGate)

        val amplifies = transitGatesFor(chart, mapOf("sun" to lonOfGate(3))).single { it.body == HdBody.SUN }
        assertEquals(HdTransitEffect.AMPLIFIES, amplifies.effect)

        val open = transitGatesFor(chart, mapOf("sun" to lonOfGate(25))).single { it.body == HdBody.SUN }
        assertEquals(HdTransitEffect.OPEN, open.effect)
    }
}
