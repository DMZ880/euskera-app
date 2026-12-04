package eu.euskera.prototype

import eu.euskera.prototype.content.EventStamp
import kotlinx.serialization.json.*
import org.junit.Test
import java.time.*
import java.nio.file.Files
import kotlin.test.*

class CardReviewTests {
    private val t = Instant.parse("2026-03-28T12:00:00Z")
    private val device = "00000000-0000-4000-8000-000000000015"
    private fun stamp(at: Instant = t, logical: Long = 1) = EventStamp(uuid(),uuid(),device,logical,at.toString(),at.toString())
    private fun card(id: String = uuid()) = VocabularyCard(id,"fixture.b15","1","hash","unit","1","step","word",
        "forma de prueba",null,"sense","acepción de prueba",null,"contexto de prueba","original e\u0301","nota ñ")
    private fun event(card: String, grade: Int, s: EventStamp = stamp()) = LearningEvent(s.eventId,s.entityId,s.deviceId,
        s.logicalTime,s.recordedAt,s.occurredAt,"review_recorded",obj("card_id" to str(card),"attempt_id" to JsonNull,
            "grade" to JsonPrimitive(grade),"grade_origin" to str("user"),"algorithm_version" to str(ReviewConfiguration.algorithm),
            "parameters_version" to str(ReviewConfiguration.json)))

    @Test fun allFiveOfficialLongTermVectors() {
        val raw = requireNotNull(javaClass.getResourceAsStream("/fsrs5-official-vectors.json")).bufferedReader().use { it.readText() }
        val data = Json.parseToJsonElement(raw).jsonObject
        val f = Fsrs5(data.getValue("weights").jsonArray.map { it.jsonPrimitive.double })
        for (vector in data.getValue("vectors").jsonArray.map { it.jsonObject }) {
            var state: MemoryState? = null
            var at = Instant.parse("2022-12-29T12:30:00Z")
            vector.getValue("grades").jsonArray.forEachIndexed { i,g ->
                val next = f.review(state,g.jsonPrimitive.int,at)
                val label = "${vector.string("name")}[$i]"
                assertEquals(vector.getValue("days").jsonArray[i].jsonPrimitive.int,next.intervalDays,label)
                assertEquals(vector.getValue("stability").jsonArray[i].jsonPrimitive.double,next.stability,1e-8,label)
                assertEquals(vector.getValue("difficulty").jsonArray[i].jsonPrimitive.double,next.difficulty,1e-8,label)
                assertEquals(at.plusSeconds(next.intervalDays*86400L),next.due)
                state = next; at = next.due
            }
        }
    }
    @Test fun firstReviewAllGradesAndLateForgetting() {
        val f = Fsrs5()
        (1..4).forEach { g ->
            val s = f.review(null,g,t)
            assertEquals(ReviewConfiguration.weights[g-1],s.stability)
            assertEquals(listOf(1,2,3,15)[g-1],s.intervalDays)
            assertEquals(1,s.reps); assertEquals(0,s.lapses)
        }
        val easy = f.review(null,4,t)
        val forgotten = f.review(easy,1,t.plusSeconds(60*86400L))
        assertTrue(forgotten.stability < easy.stability); assertEquals(1,forgotten.lapses)
        assertFails { f.review(easy,3,t.minusSeconds(1)) }
        assertFails { f.review(null,0,t) }
    }
    @Test fun replayDuplicatesTimestampTiesAndArrivalOrder() {
        val id = uuid()
        val a = event(id,3,stamp(t,1)); val b = event(id,2,stamp(t,2))
        val c = event(id,1,stamp(t.plusSeconds(7*86400),3))
        val expected = CardReviewReplay.rebuild(listOf(a,b,c))
        listOf(listOf(c,a,b,a),listOf(b,c,a),listOf(c,b,a)).forEach { assertEquals(expected,CardReviewReplay.rebuild(it)) }
        assertEquals(3,expected.cards.getValue(id).memory!!.reps)
        assertFails { CardReviewReplay.rebuild(listOf(a,a.copy(payload=b.payload))) }
        // Duplicated review entity under another event ID: B10 selects first logical event.
        val retryEntity = a.copy(id=uuid(),logicalTime=9)
        assertEquals(1,CardReviewReplay.rebuild(listOf(retryEntity,a)).cards.getValue(id).memory!!.reps)
    }
    @Test fun unsupportedVersionsAndUnknownTimeBlockRatherThanInventDates() {
        val id = uuid(); val a = event(id,3)
        val badConfig = a.copy(payload=JsonObject(a.payload + ("parameters_version" to str("unknown"))))
        for (bad in listOf(badConfig,a.copy(occurredAt=null),a.copy(schemaVersion=2))) {
            val p = CardReviewReplay.rebuild(listOf(bad))
            assertTrue(id in p.blockedCards); assertTrue(p.issues.isNotEmpty()); assertNull(p.cards[id]?.memory)
        }
        val old = a.copy(payload=JsonObject(a.payload + ("algorithm_version" to str("old-b10"))))
        assertTrue(CardReviewReplay.rebuild(listOf(old)).cards.isEmpty())
    }
    @Test fun dstHasExplicitCivilDaysAndFixedFsrsElapsedTime() {
        for ((instant,hours) in listOf("2026-03-29T10:00:00Z" to 23L,"2026-10-25T10:00:00Z" to 25L)) {
            val at = Instant.parse(instant)
            assertEquals(hours,Duration.between(ReviewCalendar.dayStart(at),ReviewCalendar.nextDayStart(at)).toHours())
        }
        val f = Fsrs5()
        val s = f.review(null,1,t)
        assertEquals(86400,Duration.between(t,s.due).seconds)
        assertEquals(14,s.due.atZone(ReviewCalendar.zone).hour) // CET -> CEST
        val a = event(uuid(),3)
        val prior = java.util.TimeZone.getDefault()
        try {
            val before = CardReviewReplay.rebuild(listOf(a))
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Pacific/Honolulu"))
            assertEquals(before,CardReviewReplay.rebuild(listOf(a)))
        } finally { java.util.TimeZone.setDefault(prior) }
    }
    @Test fun sqliteOfflineReopenPoliciesLoadLimitAndB10B14Preservation() {
        val dir = Files.createTempDirectory("b15-offline-").toFile()
        val card = card(); val s = stamp()
        try {
            var memory: MemoryState? = null
            Store(dir).use { store ->
                store.save("B07 intacto ñ")
                val vocab = SqliteVocabularyRepository(store); vocab.add(card); vocab.add(card().copy(senseId="second"))
                val progress = SqliteProgressRepository(store)
                val old = LearningEvent(uuid(),uuid(),device,0,t.toString(),null,"fixture_b10",obj("original" to str("historial ñ")))
                progress.append(old)
                val service = CardReviewService(vocab,progress)
                assertEquals(1,service.session(t,1).cards.size); assertEquals(2,service.session(t,1).pending)
                assertFails { service.session(t,0) }
                assertTrue(service.rate(card.id,3,s)); assertFalse(service.rate(card.id,3,s))
                assertFails { service.rate(card.id,1,s) }
                memory = service.projection().cards.getValue(card.id).memory
                service.policy(card.id,"postpone",t.plusSeconds(10*86400),stamp(t.plusSeconds(1),2))
                assertEquals(memory,service.projection().cards.getValue(card.id).memory)
                service.policy(card.id,"pause",null,stamp(t.plusSeconds(2),3))
                assertTrue(service.session(t.plusSeconds(20*86400),10).cards.none { it.id == card.id })
                service.policy(card.id,"resume",null,stamp(t.plusSeconds(3),4))
                assertEquals(1,service.session(t.plusSeconds(5*86400),10).pending)
                assertEquals(2,service.session(t.plusSeconds(11*86400),10).pending)
                assertEquals(1,progress.state().reviews.size)
                assertTrue(progress.state().reviews.single().issues.isEmpty())
                assertTrue(progress.events().any { it == old }); assertEquals("3",store.scalar("PRAGMA user_version"))
                assertFails { Backup.export(store,java.io.File(dir,"incomplete.zip"),false) }
            }
            Store(dir).use { store ->
                val vocab = SqliteVocabularyRepository(store); val progress = SqliteProgressRepository(store)
                val service = CardReviewService(vocab,progress)
                assertEquals(card,vocab.cards().single { it.id==card.id })
                assertEquals(memory,service.projection().cards.getValue(card.id).memory)
                assertEquals(t.plusSeconds(10*86400),service.projection().cards.getValue(card.id).due)
                assertEquals("B07 intacto ñ",store.attempts().single()[1])
                val history = progress.events()
                // Force cache failure: event and B10 projection must roll back together.
                store.exec("CREATE TRIGGER b15_fail BEFORE UPDATE ON learning_state BEGIN SELECT RAISE(ABORT,'b15-test'); END")
                assertFails { service.rate(card.id,1,stamp(t.plusSeconds(11*86400),5)) }
                assertEquals(history,progress.events())
                assertEquals(memory,service.projection().cards.getValue(card.id).memory)
                store.exec("DROP TRIGGER b15_fail")
                service.rate(card.id,1,stamp(t.plusSeconds(11*86400),5))
                assertEquals(2,progress.state().reviews.size)
                assertNull(service.projection().cards.getValue(card.id).postponedUntil)
            }
        } finally { dir.deleteRecursively() }
    }
}
