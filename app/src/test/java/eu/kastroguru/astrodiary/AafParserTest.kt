package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.data.aaf.AafEntry
import eu.kastroguru.astrodiary.data.aaf.AafParser
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** The text copied from Astro.com: every record becomes the right chart, or is named as refused. */
class AafParserTest {

    /** The sample published with the Stellium project, an actual Astro.com export. */
    private val kate = "#A93:Louie,Kate,f,6.1.1994,11:47,Mountain View (Santa Clara County),CA (US)\n" +
        "#B93:2449359.32431,37n23,122w05,8hw00,0\n"

    /** The Julian day of a moment in UT, as Astro.com writes it. */
    private fun jd(year: Int, month: Int, day: Int, hour: Int, minute: Int): String {
        val moment = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { clear(); set(year, month - 1, day, hour, minute) }
        return "%.5f".format(Locale.ROOT, moment.timeInMillis / 86_400_000.0 + 2440587.5)
    }

    private fun one(text: String): AafEntry = AafParser.parse(text).run {
        assertEquals("refused", emptyList<String>(), refused)
        entries.single()
    }

    @Test fun anActualRecord() {
        val e = one(kate)
        assertEquals("Kate Louie", e.name)
        assertEquals(listOf(1994, 1, 6, 11, 47), listOf(e.year, e.month, e.day, e.hour, e.minute))
        assertEquals(37 + 23 / 60.0, e.latitude, 1e-9)
        assertEquals(-(122 + 5 / 60.0), e.longitude, 1e-9)
        assertEquals("GMT-08:00", e.timezoneId)
        assertEquals("Mountain View (Santa Clara County)" to "CA (US)", e.city to e.country)
    }

    /** The name of the zone is for Java, not for people: with Arabic digits Java would read it as GMT. */
    @Test fun aPhoneWithOtherDigits() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG-u-nu-arab"))
            assertEquals("the phone writes other digits", "\u0668", "%d".format(8))
            assertEquals("GMT-08:00", one(kate).timezoneId)
        } finally {
            Locale.setDefault(before)
        }
    }

    /** `0hw00` with summer time used to become "GMT--1:00", which Java reads as GMT. */
    @Test fun londonInSummer() {
        for (day in listOf(jd(1980, 7, 1, 11, 0), "*"))
            assertEquals("Julian day $day", "GMT+01:00",
                one("#A93:Doe,Jane,f,1.7.1980,12:00,London,ENG (UK)\n#B93:$day,51n30,0w10,0hw00,1").timezoneId)
    }

    @Test fun oddZones() {
        fun zone(date: String, day: String, field: String, summer: Int) =
            one("#A93:*,X,m,$date,12:00,Place,XX\n#B93:$day,10n00,10e00,$field,$summer").timezoneId
        for (known in listOf(true, false)) {
            fun day(value: String) = if (known) value else ""
            assertEquals("India", "GMT+05:30", zone("1.7.1980", day(jd(1980, 7, 1, 6, 30)), "5he30", 0))
            assertEquals("Newfoundland, summer", "GMT-02:30", zone("1.7.1980", day(jd(1980, 7, 1, 14, 30)), "3hw30", 1))
            assertEquals("Adelaide, summer", "GMT+10:30", zone("1.1.1980", day(jd(1980, 1, 1, 1, 30)), "9he30", 1))
            assertEquals("London, double summer time", "GMT+02:00", zone("1.7.1944", day(jd(1944, 7, 1, 10, 0)), "0hw00", 2))
        }
        // The zone in words says 1 h 33 min; the moment settles it
        assertEquals("Sofia, local mean time", "GMT+01:33", zone("1.7.1870", jd(1870, 7, 1, 10, 27), "1he33:16", 0))
    }

    /** Our instructions allow copying the whole page, so the last record is followed by the page's own text. */
    @Test fun textAfterTheLastRecordDoesNotHideItsSummerTime() {
        for (day in listOf(jd(1980, 7, 1, 9, 0), "*")) {
            val e = one("My Astro\n#A93:Doe,John,m,1.7.1980,12:00,Sofia,BULG\n#B93:$day,42n41,23e19,2he00,1\nLog out | Help, 24 h\n")
            assertEquals("GMT+03:00", e.timezoneId)
        }
    }

    @Test fun aRecordWithoutItsPlaceIsRefusedAndTakesNobodyElses() {
        val text = "#A93:Doe,Jane,f,1.7.1980,12:00,London,ENG (UK)\n" + kate + "#A93:Doe,John,m,1.7.1980,12:00,Sofia,BULG\n"
        val parsed = AafParser.parse(text)
        assertEquals(listOf("Kate Louie"), parsed.entries.map { it.name })
        assertEquals(37 + 23 / 60.0, parsed.entries.single().latitude, 1e-9)
        assertEquals(listOf("Jane Doe", "John Doe"), parsed.refused)
    }

    @Test fun whatWouldBeAWrongChartIsRefused() {
        val day = jd(1980, 7, 1, 9, 0)
        fun refused(person: String, place: String = "$day,42n41,23e19,2he00,1") =
            AafParser.parse("#A93:Doe,John,m,$person\n#B93:$place").run { entries.isEmpty() && refused == listOf("John Doe") }
        assertTrue("no such day", refused("31.2.1980,12:00,Sofia,BULG"))
        assertTrue("no time", refused("1.7.1980,*,Sofia,BULG"))
        assertTrue("no date", refused("*,12:00,Sofia,BULG"))
        assertTrue("no latitude", refused("1.7.1980,12:00,Sofia,BULG", "$day,*,23e19,2he00,1"))
        assertTrue("no zone and no Julian day", refused("1.7.1980,12:00,Sofia,BULG", "*,42n41,23e19,*,1"))
        assertTrue("the day in the two lines differs", refused("1.7.1980,12:00,Sofia,BULG", "${jd(1980, 7, 13, 9, 0)},42n41,23e19,2he00,1"))
        assertTrue("before the Gregorian calendar", refused("1.7.1452,12:00,Vinci,ITALY", "${jd(1452, 7, 1, 11, 0)},43n47,10e55,0he44,0"))
    }

    @Test fun lineBreaksAndCommentsDoNotMatter() {
        val second = "#A93:*,Anna,f,1.7.1980,12:00,Sofia, Lozenets,BULG\n#:a remark\n#B93:${jd(1980, 7, 1, 9, 0)},42n41,23e19,2he00,1\n"
        for (text in listOf(kate + second, (kate + second).replace("\n", "\r\n"), (kate + second).replace("\n", ""))) {
            val parsed = AafParser.parse(text)
            assertEquals(listOf("Kate Louie", "Anna"), parsed.entries.map { it.name })
            assertEquals("Sofia, Lozenets" to "BULG", parsed.entries[1].run { city to country })
        }
        assertEquals(0, AafParser.parse("nothing here").run { entries.size + refused.size })
    }

    @Test fun importingAgainAddsNothing() {
        val entries = AafParser.parse(kate + kate.replace("Kate", "Ann")).entries
        val saved = entries.map {
            row(BirthDataEntity::class).copy(name = it.name, year = it.year, month = it.month, day = it.day, hour = it.hour,
                minutes = it.minute, timezone = it.timezoneId, latitude = it.latitude, longitude = it.longitude)
        }
        assertEquals("an empty phone", entries, AafParser.notOnPhone(entries, emptyList()))
        assertEquals("one of the two is there", listOf("Ann Louie"), AafParser.notOnPhone(entries, saved.take(1)).map { it.name })
        assertEquals("both are there", emptyList<AafEntry>(), AafParser.notOnPhone(entries, saved))
    }
}
