package cl.duocuc.cimuc

import cl.duocuc.cimuc.data.remote.CrossrefAuthor
import cl.duocuc.cimuc.data.remote.CrossrefDate
import cl.duocuc.cimuc.data.remote.CrossrefWork
import cl.duocuc.cimuc.data.remote.toExternalPublication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemoteDtoTest {
    @Test
    fun convierteMetadatosCrossrefAlModeloDePublicacion() {
        val publication = CrossrefWork(
            title = listOf("Wood construction research"),
            doi = "10.1234/demo.2026",
            author = listOf(CrossrefAuthor(given = "Ana", family = "Pérez")),
            published = CrossrefDate(dateParts = listOf(listOf(2026, 4, 2))),
            url = "https://doi.org/10.1234/demo.2026"
        ).toExternalPublication()

        assertEquals("Wood construction research", publication?.title)
        assertEquals("Ana Pérez", publication?.authors)
        assertEquals(2026, publication?.year)
        assertEquals("10.1234/demo.2026", publication?.doi)
        assertEquals("https://doi.org/10.1234/demo.2026", publication?.url)
    }

    @Test
    fun descartaResultadosSinTitulo() {
        assertNull(CrossrefWork(title = emptyList()).toExternalPublication())
    }
}
