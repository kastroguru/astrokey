package eu.kastroguru.astrodiary.domain.humandesign

/** The text of a cross. The angle picks the table, the gate of the Personality Sun the row. */
fun HdIncarnationCross.reading(): HdCross = when (angle) {
    HdCrossAngle.RIGHT -> HdCrossRightTexts.cross
    HdCrossAngle.JUXTAPOSITION -> HdCrossFixedTexts.cross
    HdCrossAngle.LEFT -> HdCrossLeftTexts.cross
}.getValue(personalitySun)
