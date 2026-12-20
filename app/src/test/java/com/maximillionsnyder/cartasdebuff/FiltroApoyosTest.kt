package com.maximillionsnyder.cartasdebuff

import com.maximillionsnyder.cartasdebuff.domain.CartaApoyo
import com.maximillionsnyder.cartasdebuff.ui.cards.FiltroApoyos
import com.maximillionsnyder.cartasdebuff.ui.cards.filtrarApoyos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FiltroApoyosTest {

    private fun carta(
        supportId: Int,
        type: String,
        rarity: Int,
        nombre: String,
        titulo: String = "",
        obtained: String = "gacha",
        releaseJp: String? = null,
        releaseGlobal: String? = null,
    ) = CartaApoyo(
        supportId = supportId,
        charId = supportId / 10,
        type = type,
        rarity = rarity,
        obtained = obtained,
        urlName = "$supportId-x",
        name = mapOf("en" to nombre, "ja" to "$nombre-jp"),
        title = mapOf("en" to titulo),
        image = "https://example.invalid/$supportId.png",
        releaseJp = releaseJp,
        releaseGlobal = releaseGlobal,
    )

    /* Lista desordenada a propósito: 2★, 3★, 1★, 3★, 1★. */
    private val cartas = listOf(
        carta(10002, "speed", 2, "Silence Suzuka", "[Tracen Academy]"),
        carta(10003, "stamina", 3, "Tokai Teio", "[Miracle Runner]"),
        carta(10001, "guts", 1, "Special Week", "[Tracen Academy]"),
        carta(20001, "speed", 3, "Gold Ship", "[Festival]"),
        carta(20002, "intelligence", 1, "Mejiro McQueen", "[Wit]"),
    )

    @Test
    fun estrellasCeroNoFiltra() {
        val resultado = filtrarApoyos(cartas, FiltroApoyos(estrellas = 0))
        assertEquals(5, resultado.size)
    }

    @Test
    fun filtraPorCadaCantidadDeEstrellas() {
        assertEquals(
            listOf(10001, 20002),
            filtrarApoyos(cartas, FiltroApoyos(estrellas = 1)).map { it.supportId },
        )
        assertEquals(
            listOf(10002),
            filtrarApoyos(cartas, FiltroApoyos(estrellas = 2)).map { it.supportId },
        )
        assertEquals(
            listOf(10003, 20001),
            filtrarApoyos(cartas, FiltroApoyos(estrellas = 3)).map { it.supportId },
        )
    }

    @Test
    fun ordenAscendenteVaDeUnaATresEstrellasConDesempatePorId() {
        val ids = filtrarApoyos(cartas, FiltroApoyos(descendente = false)).map { it.supportId }
        assertEquals(listOf(10001, 20002, 10002, 10003, 20001), ids)
    }

    @Test
    fun ordenDescendenteVaDeTresAUnaEstrellaConDesempatePorId() {
        val ids = filtrarApoyos(cartas, FiltroApoyos(descendente = true)).map { it.supportId }
        assertEquals(listOf(10003, 20001, 10002, 10001, 20002), ids)
    }

    @Test
    fun filtraPorTipo() {
        val ids = filtrarApoyos(cartas, FiltroApoyos(tipo = "speed")).map { it.supportId }
        assertEquals(listOf(10002, 20001), ids)
    }

    @Test
    fun buscaEnNombreSinImportarMayusculas() {
        val ids = filtrarApoyos(cartas, FiltroApoyos(consulta = "  teio ")).map { it.supportId }
        assertEquals(listOf(10003), ids)
    }

    @Test
    fun buscaEnTitulo() {
        val ids = filtrarApoyos(cartas, FiltroApoyos(consulta = "tracen")).map { it.supportId }
        assertEquals(listOf(10001, 10002), ids)
    }

    @Test
    fun combinaTipoEstrellasYBusqueda() {
        val filtro = FiltroApoyos(consulta = "g", tipo = "speed", estrellas = 3, descendente = true)
        assertEquals(listOf(20001), filtrarApoyos(cartas, filtro).map { it.supportId })
    }

    @Test
    fun sinCoincidenciasDevuelveListaVacia() {
        val filtro = FiltroApoyos(consulta = "no existe", tipo = "friend", estrellas = 2)
        assertEquals(emptyList<Int>(), filtrarApoyos(cartas, filtro).map { it.supportId })
    }

    @Test
    fun buscaIgnorandoTildesYMayusculas() {
        val lista = listOf(
            carta(1, "speed", 3, "Pokémon Trainer"),
            carta(2, "speed", 3, "Gold Ship"),
        )
        assertEquals(
            listOf(1),
            filtrarApoyos(lista, FiltroApoyos(consulta = "pokemon")).map { it.supportId },
        )
        assertEquals(
            listOf(1),
            filtrarApoyos(lista, FiltroApoyos(consulta = "POKÉMON")).map { it.supportId },
        )
    }

    @Test
    fun buscaIgnorandoPuntuacionYConTokensEnOtroOrden() {
        val lista = listOf(
            carta(1, "speed", 3, "T.M. Opera O", "[Festival]"),
            carta(2, "speed", 3, "Gold Ship", "[Festival]"),
        )
        assertEquals(
            listOf(1),
            filtrarApoyos(lista, FiltroApoyos(consulta = "tm opera")).map { it.supportId },
        )
        assertEquals(
            listOf(2),
            filtrarApoyos(lista, FiltroApoyos(consulta = "ship gold")).map { it.supportId },
        )
    }

    @Test
    fun buscaNombresCompactosYConErratas() {
        assertEquals(
            listOf(10003),
            filtrarApoyos(cartas, FiltroApoyos(consulta = "tokaiteio")).map { it.supportId },
        )
        assertEquals(
            listOf(20001),
            filtrarApoyos(cartas, FiltroApoyos(consulta = "goldship")).map { it.supportId },
        )
        assertEquals(
            listOf(20001),
            filtrarApoyos(cartas, FiltroApoyos(consulta = "gld ship")).map { it.supportId },
        )
    }

    @Test
    fun buscaJaponesSinEspacios() {
        val japonesa = carta(1, "speed", 3, "Special Week").copy(
            name = mapOf("ja" to "スペシャルウィーク"),
        )
        assertEquals(
            listOf(1),
            filtrarApoyos(listOf(japonesa), FiltroApoyos(consulta = "スペシャル")).map { it.supportId },
        )
    }

    @Test
    fun conConsultaLaRelevanciaMandaSobreLasEstrellas() {
        /* La coincidencia exacta del nombre (3★) va antes que una parcial (1★)
           aunque el orden de estrellas pondría primero la de 1★. */
        val lista = listOf(
            carta(2, "speed", 1, "Golden Ship"),
            carta(1, "speed", 3, "Gold Ship"),
        )
        assertEquals(
            listOf(2, 1),
            filtrarApoyos(lista, FiltroApoyos()).map { it.supportId },
        )
        assertEquals(
            listOf(1, 2),
            filtrarApoyos(lista, FiltroApoyos(consulta = "gold ship")).map { it.supportId },
        )
    }

    @Test
    fun conLaMismaRelevanciaDesempataElOrdenDeSiempre() {
        val lista = listOf(
            carta(1, "speed", 3, "Gold Ship"),
            carta(2, "speed", 1, "Golden Ship"),
        )
        assertEquals(
            listOf(2, 1),
            filtrarApoyos(lista, FiltroApoyos(consulta = "ship")).map { it.supportId },
        )
        assertEquals(
            listOf(1, 2),
            filtrarApoyos(lista, FiltroApoyos(consulta = "ship", descendente = true))
                .map { it.supportId },
        )
    }

    @Test
    fun elFiltroSinGachaEscondeSoloLasDeGacha() {
        /* Misma rareza a propósito: así el orden es por id y el test no depende
           del orden por estrellas. */
        val lista = listOf(
            carta(1, "speed", 3, "De gacha", obtained = "gacha"),
            carta(2, "speed", 3, "De evento", obtained = "story_event"),
            carta(3, "speed", 3, "De promoción", obtained = "promo"),
        )
        assertEquals(listOf(1, 2, 3), filtrarApoyos(lista, FiltroApoyos()).map { it.supportId })
        assertEquals(
            listOf(2, 3),
            filtrarApoyos(lista, FiltroApoyos(sinGacha = true)).map { it.supportId },
        )
    }

    @Test
    fun elFiltroSoloGlobalEscondeLasQueNoHanSalidoEnGlobal() {
        /* Misma rareza a propósito: así el orden es por id y el test no depende
           del orden por estrellas. La tercera tiene fecha de global futura: aún
           no está lanzada y tampoco debe colarse. */
        val lista = listOf(
            carta(1, "speed", 3, "Global", releaseJp = "2021-01-01", releaseGlobal = "2025-06-26"),
            carta(2, "speed", 3, "Solo JP", releaseJp = "2026-10-26"),
            carta(3, "speed", 3, "Global futura", releaseJp = "2021-01-01", releaseGlobal = "2999-01-01"),
        )
        assertEquals(listOf(1, 2, 3), filtrarApoyos(lista, FiltroApoyos()).map { it.supportId })
        assertEquals(
            listOf(1),
            filtrarApoyos(lista, FiltroApoyos(soloGlobal = true)).map { it.supportId },
        )
    }

    @Test
    fun lanzadaEnGlobalComparaLaFechaConHoy() {
        val carta = carta(1, "speed", 3, "Global", releaseJp = "2022-01-01", releaseGlobal = "2026-12-20")
        assertTrue(carta.lanzadaEnGlobal("2026-12-20"))
        assertTrue(carta.lanzadaEnGlobal("2026-12-21"))
        assertFalse(carta.lanzadaEnGlobal("2026-12-19"))

        val soloJp = carta(2, "speed", 3, "Solo JP", releaseJp = "2026-10-26")
        assertFalse(soloJp.lanzadaEnGlobal())
        assertFalse(soloJp.lanzadaEnGlobal("2999-01-01"))

        val fechaVacia = carta(3, "speed", 3, "Vacía", releaseGlobal = "  ")
        assertFalse(fechaVacia.lanzadaEnGlobal("2999-01-01"))
    }
}
