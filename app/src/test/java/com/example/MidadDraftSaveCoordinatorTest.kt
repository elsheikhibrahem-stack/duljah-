package com.example

import com.example.midad.MidadDraftSaveCoordinator
import com.example.midad.ReflectionEntry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MidadDraftSaveCoordinatorTest {
    @Test
    fun `older revision is rejected after a newer edit`() = runTest {
        val saved = mutableListOf<String>()
        val coordinator = MidadDraftSaveCoordinator { draft ->
            saved += draft.content
            saved.size.toLong()
        }
        val session = coordinator.beginSession()
        val firstRevision = coordinator.nextRevision(session)
        val secondRevision = coordinator.nextRevision(session)

        assertNull(coordinator.save(session, firstRevision, draft("old"), terminal = false))
        assertEquals(1L, coordinator.save(session, secondRevision, draft("new"), terminal = false))
        assertEquals(listOf("new"), saved)
    }

    @Test
    fun `closing a session saves its last draft but stale autosave cannot write afterward`() = runTest {
        val saved = mutableListOf<String>()
        val coordinator = MidadDraftSaveCoordinator { draft ->
            saved += draft.content
            saved.size.toLong()
        }
        val session = coordinator.beginSession()
        val revision = coordinator.nextRevision(session)
        coordinator.close(session)

        assertEquals(1L, coordinator.save(session, revision, draft("final"), terminal = true))
        assertNull(coordinator.save(session, revision, draft("stale-autosave"), terminal = false))
        assertEquals(listOf("final"), saved)
    }

    @Test
    fun `rapidly opened editor gets a distinct session and cannot receive old save result`() = runTest {
        val saved = mutableListOf<String>()
        val coordinator = MidadDraftSaveCoordinator { draft ->
            saved += draft.content
            saved.size.toLong()
        }
        val oldSession = coordinator.beginSession()
        val oldRevision = coordinator.nextRevision(oldSession)
        val newSession = coordinator.beginSession()
        val newRevision = coordinator.nextRevision(newSession)

        assertNull(coordinator.save(oldSession, oldRevision, draft("old"), terminal = false))
        assertEquals(1L, coordinator.save(newSession, newRevision, draft("new"), terminal = false))
        assertEquals(listOf("new"), saved)
    }

    @Test
    fun `writes are serialized and only the current revision is accepted`() = runTest {
        val inFlight = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val saved = mutableListOf<String>()
        val coordinator = MidadDraftSaveCoordinator { draft ->
            if (draft.content == "first") {
                inFlight.complete(Unit)
                release.await()
            }
            saved += draft.content
            saved.size.toLong()
        }
        val session = coordinator.beginSession()
        val firstRevision = coordinator.nextRevision(session)
        val first = async { coordinator.save(session, firstRevision, draft("first"), terminal = false) }
        inFlight.await()
        val secondRevision = coordinator.nextRevision(session)
        val second = async { coordinator.save(session, secondRevision, draft("second"), terminal = false) }
        release.complete(Unit)

        assertEquals(listOf(1L, 2L), awaitAll(first, second))
        assertEquals(listOf("first", "second"), saved)
    }

    @Test
    fun `in flight new draft id is reused by terminal save after close and session switch`() = runTest {
        val inFlight = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val records = linkedMapOf<Long, String>()
        var nextId = 41L
        val coordinator = MidadDraftSaveCoordinator { draft ->
            if (draft.content == "first") {
                inFlight.complete(Unit)
                release.await()
            }
            val id = if (draft.id == 0L) nextId++ else draft.id
            records[id] = draft.content
            id
        }
        val oldSession = coordinator.beginSession()
        val firstRevision = coordinator.nextRevision(oldSession)
        val first = async {
            coordinator.save(oldSession, firstRevision, draft("first"), terminal = false)
        }
        inFlight.await()

        coordinator.nextRevision(oldSession)
        coordinator.close(oldSession)
        val terminal = async {
            coordinator.save(oldSession, firstRevision + 1L, draft("final"), terminal = true)
        }
        coordinator.beginSession()
        release.complete(Unit)

        assertEquals(listOf(41L, 41L), awaitAll(first, terminal))
        assertEquals(mapOf(41L to "final"), records)
    }

    @Test
    fun `createdAt is assigned once and preserved across autosave and terminal save`() = runTest {
        val savedDrafts = mutableListOf<ReflectionEntry>()
        var nextId = 7L
        val coordinator = MidadDraftSaveCoordinator { draft ->
            savedDrafts += draft
            if (draft.id == 0L) nextId++ else draft.id
        }
        val session = coordinator.beginSession()
        val firstRevision = coordinator.nextRevision(session)
        assertEquals(7L, coordinator.save(session, firstRevision, draft("first"), terminal = false))

        val secondRevision = coordinator.nextRevision(session)
        assertEquals(7L, coordinator.save(session, secondRevision, draft("second"), terminal = false))
        coordinator.close(session)
        assertEquals(7L, coordinator.save(session, secondRevision, draft("final"), terminal = true))

        val creationTimes = savedDrafts.map { it.createdAt }
        assertTrue(creationTimes.first() > 0L)
        assertEquals(listOf(creationTimes.first(), creationTimes.first(), creationTimes.first()), creationTimes)
        assertEquals(listOf(0L, 7L, 7L), savedDrafts.map { it.id })
    }

    @Test
    fun `delete waits for an in-flight save and prevents later saves from restoring the draft`() = runTest {
        val inFlight = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val events = mutableListOf<String>()
        val coordinator = MidadDraftSaveCoordinator { draft ->
            inFlight.complete(Unit)
            release.await()
            events += "save:${draft.content}"
            12L
        }
        val session = coordinator.beginSession()
        val revision = coordinator.nextRevision(session)
        val save = async { coordinator.save(session, revision, draft("draft"), terminal = false) }
        inFlight.await()

        val delete = async {
            coordinator.delete(session) { events += "delete" }
        }
        release.complete(Unit)

        assertEquals(12L, save.await())
        delete.await()
        assertNull(coordinator.save(session, revision, draft("stale"), terminal = false))
        assertEquals(listOf("save:draft", "delete"), events)
    }

    private fun draft(content: String) = ReflectionEntry(content = content)
}
