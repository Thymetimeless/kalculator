package app.platelog

import app.platelog.data.OffSent
import app.platelog.data.addSent
import app.platelog.data.readSent
import org.junit.Assert.assertEquals
import org.junit.Test

class OffSentTest {
    @Test fun newestFirstWithoutRepeats() {
        var s = addSent(null, OffSent("a", "1", "Milk", "X", "2026-12-30"))
        s = addSent(s, OffSent("a", "2", "Egg", "", "2026-12-30"))
        s = addSent(s, OffSent("A", "1", "Milk 2", "X", "2026-12-31"))
        assertEquals(listOf("Milk 2", "Egg"), readSent(s).map { it.name })
        assertEquals(emptyList<OffSent>(), readSent("not json"))
    }
}
