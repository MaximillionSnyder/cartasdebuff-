package com.maximillionsnyder.cartasdebuff

import com.maximillionsnyder.cartasdebuff.domain.compactarBusqueda
import com.maximillionsnyder.cartasdebuff.domain.distanciaLevenshtein
import com.maximillionsnyder.cartasdebuff.domain.normalizarBusqueda
import com.maximillionsnyder.cartasdebuff.domain.ordenarPorPuntaje
import com.maximillionsnyder.cartasdebuff.domain.puntajeBusqueda
import com.maximillionsnyder.cartasdebuff.domain.tokensBusqueda
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/* Búsqueda tolerante compartida por las tres listas: normalización, tokens en
   otro orden, nombres compactos, erratas acotadas y relevancia. */
class BusquedaTest {

    @Test
    fun normalizaMayusculasTildesYPuntuacion() {
        assertEquals("pokemon", normalizarBusqueda("Pokémon"))
        assertEquals("pokemon", normalizarBusqueda("POKÉMON"))
        assertEquals("nino", normalizarBusqueda("Niño"))
        assertEquals("t m opera o", normalizarBusqueda("T.M. Opera O"))
        assertEquals("gold ship", normalizarBusqueda("  ¡Gold---Ship!  "))
        /* Las letras de ancho completo también se pliegan a ASCII. */
        assertEquals("tm", normalizarBusqueda("ＴＭ"))
    }

    @Test
    fun separaTokensYComponeLaFormaCompacta() {
        assertEquals(listOf("gold", "ship"), tokensBusqueda("Gold Ship"))
        assertEquals(listOf("t", "m", "opera", "o"), tokensBusqueda("T.M. Opera O"))
        assertEquals("goldship", compactarBusqueda("  Gold-Ship! "))
        assertTrue(tokensBusqueda("...").isEmpty())
    }

    @Test
    fun ignoraTildesYMayusculasAlBuscar() {
        assertNotNull(puntajeBusqueda("pokemon", listOf("Pokémon")))
        assertNotNull(puntajeBusqueda("POKÉMON", listOf("pokemon")))
        assertNotNull(puntajeBusqueda("nino", listOf("Niño")))
    }

    @Test
    fun ignoraPuntuacionYEspaciosRaros() {
        assertNotNull(puntajeBusqueda("tm opera", listOf("T.M. Opera O")))
        assertNotNull(puntajeBusqueda("t.m. opera o", listOf("TM Opera O")))
        assertNotNull(puntajeBusqueda("allalba vincero", listOf("[All'alba Vincerò!]")))
    }

    @Test
    fun aceptaTokensEnOtroOrden() {
        assertNotNull(puntajeBusqueda("ship gold", listOf("Gold Ship")))
        assertNotNull(puntajeBusqueda("teio tokai", listOf("Tokai Teio")))
        /* La frase en el orden exacto puntúa más que las mismas palabras sueltas. */
        val enOrden = puntajeBusqueda("gold ship", listOf("Gold Ship"))
        val desordenada = puntajeBusqueda("ship gold", listOf("Gold Ship"))
        assertTrue(enOrden!! > desordenada!!)
    }

    @Test
    fun encuentraNombresCompactosSinEspacios() {
        assertNotNull(puntajeBusqueda("tokaiteio", listOf("Tokai Teio")))
        assertNotNull(puntajeBusqueda("goldship", listOf("Gold Ship")))
        val exacto = puntajeBusqueda("tokaiteio", listOf("Tokai Teio"))
        val parcial = puntajeBusqueda("tokai", listOf("Tokai Teio"))
        assertTrue(exacto!! > parcial!!)
    }

    @Test
    fun japonesCoreanoYChinoFuncionanPorSubcadena() {
        assertNotNull(puntajeBusqueda("スペシャル", listOf("スペシャルウィーク")))
        assertNotNull(puntajeBusqueda("スペシャルウィーク", listOf("スペシャルウィーク")))
        assertNotNull(puntajeBusqueda("스페셜위크", listOf("스페셜 위크")))
        assertNotNull(puntajeBusqueda("特別", listOf("特別週")))
    }

    @Test
    fun toleraErratasPequeñas() {
        assertNotNull(puntajeBusqueda("gld ship", listOf("Gold Ship")))
        assertNotNull(puntajeBusqueda("gold shp", listOf("Gold Ship")))
        assertNotNull(puntajeBusqueda("golshp", listOf("Gold Ship")))
        assertNotNull(puntajeBusqueda("tokaiteo", listOf("Tokai Teio")))
        assertNotNull(puntajeBusqueda("silense suzuka", listOf("Silence Suzuka")))
        val exacto = puntajeBusqueda("gold ship", listOf("Gold Ship"))
        val errata = puntajeBusqueda("gld ship", listOf("Gold Ship"))
        assertTrue(exacto!! > errata!!)
    }

    @Test
    fun lasConsultasCortasNoSonComodin() {
        /* Una o dos letras solo valen si aparecen literalmente; no se les
           aplica tolerancia de erratas. */
        assertNotNull(puntajeBusqueda("g", listOf("Gold Ship")))
        assertNotNull(puntajeBusqueda("go", listOf("Gold Ship")))
        assertNull(puntajeBusqueda("gd", listOf("Gold Ship")))
        assertNull(puntajeBusqueda("x", listOf("Gold Ship", "Tokai Teio", "Special Week")))
        assertNull(puntajeBusqueda("zz", listOf("Gold Ship", "Tokai Teio")))
    }

    @Test
    fun sinCoincidenciaDevuelveNull() {
        assertNull(puntajeBusqueda("no existe", listOf("Gold Ship", "[Tracen Academy]")))
        assertNull(puntajeBusqueda("zzzz", listOf("Gold Ship", "Tokai Teio")))
        assertNull(puntajeBusqueda("...", listOf("Gold Ship")))
        assertNull(puntajeBusqueda("gold", emptyList()))
    }

    @Test
    fun unaConsultaVaciaCoincideConTodo() {
        assertEquals(0, puntajeBusqueda("", listOf("Gold Ship"))!!)
        assertEquals(0, puntajeBusqueda("   ", emptyList())!!)
    }

    @Test
    fun elPuntajeFavoreceLaCoincidenciaMasExacta() {
        val exacto = puntajeBusqueda("gold", listOf("Gold"))!!
        val prefijo = puntajeBusqueda("gold", listOf("Gold Ship"))!!
        val interior = puntajeBusqueda("gold", listOf("The Gold Ship"))!!
        assertTrue(exacto > prefijo)
        assertTrue(prefijo > interior)
    }

    @Test
    fun ordenarPorPuntajeUsaElDesempate() {
        val resultados = listOf("b" to 10, "a" to 30, "c" to 10)
        assertEquals(
            listOf("a", "b", "c"),
            ordenarPorPuntaje(resultados, compareBy { it }),
        )
    }

    @Test
    fun distanciaLevenshteinBasica() {
        assertEquals(0, distanciaLevenshtein("gold", "gold"))
        assertEquals(1, distanciaLevenshtein("gold", "gld"))
        assertEquals(3, distanciaLevenshtein("kitten", "sitting"))
        assertEquals(3, distanciaLevenshtein("", "abc"))
    }
}
