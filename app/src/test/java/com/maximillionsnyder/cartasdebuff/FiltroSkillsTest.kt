package com.maximillionsnyder.cartasdebuff

import com.maximillionsnyder.cartasdebuff.data.SkillDto
import com.maximillionsnyder.cartasdebuff.data.jsonParser
import com.maximillionsnyder.cartasdebuff.data.toDomain
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_ACELERACION
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_ACELERACION_PROPIA
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_FATIGA
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_RUSHED
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_VELOCIDAD
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_VELOCIDAD_PROPIA
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_VISION
import com.maximillionsnyder.cartasdebuff.domain.EFECTO_BAJAR
import com.maximillionsnyder.cartasdebuff.domain.EFECTO_SUBIR
import com.maximillionsnyder.cartasdebuff.domain.FiltroSkills
import com.maximillionsnyder.cartasdebuff.domain.Skill
import com.maximillionsnyder.cartasdebuff.domain.TIPOS_DEBUFF
import com.maximillionsnyder.cartasdebuff.domain.filtrarSkills
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/* Filtros de la lista de skills con el dato real: los subtipos de Debuff,
   Velocidad y Aceleración se cuentan y se combinan con OR, y el chip padre
   apagado ignora sus subtipos. */
class FiltroSkillsTest {

    private val skills: List<Skill> = cargar()

    private fun cargar(): List<Skill> {
        val texto = checkNotNull(javaClass.classLoader?.getResourceAsStream("data/skills.json")) {
            "Falta data/skills.json en el classpath"
        }.bufferedReader().use { it.readText() }
        return jsonParser.decodeFromString<List<SkillDto>>(texto).map { it.toDomain() }
    }

    private fun ids(filtro: FiltroSkills): Set<Int> =
        filtrarSkills(skills, filtro).map { it.id }.toSet()

    @Test
    fun sinFiltrosEstanTodas() {
        assertEquals(1921, ids(FiltroSkills()).size)
    }

    @Test
    fun cadaSubtipoDeDebuffFiltraSuEfecto() {
        val casos = mapOf(
            DEBUFF_VELOCIDAD to 35,
            DEBUFF_FATIGA to 29,
            DEBUFF_ACELERACION to 6,
            DEBUFF_VISION to 5,
            DEBUFF_RUSHED to 4,
            DEBUFF_VELOCIDAD_PROPIA to 1,
            DEBUFF_ACELERACION_PROPIA to 1,
        )
        for ((tipo, esperado) in casos) {
            val filtro = FiltroSkills(soloDebuff = true, tiposDebuff = listOf(tipo))
            assertEquals("subtipo $tipo", esperado, ids(filtro).size)
            assertTrue("subtipo $tipo deja fuera skills con la etiqueta dbf", ids(filtro).all { id ->
                "dbf" in skills.first { it.id == id }.types
            })
        }
        assertEquals(79, ids(FiltroSkills(soloDebuff = true)).size)
        assertEquals(setOf(300151), ids(FiltroSkills(soloDebuff = true, tiposDebuff = listOf(DEBUFF_VELOCIDAD_PROPIA))))
        assertEquals(setOf(300161), ids(FiltroSkills(soloDebuff = true, tiposDebuff = listOf(DEBUFF_ACELERACION_PROPIA))))
        /* Los dos debuffs propios no se cuelan en los subtipos de rivales. */
        assertTrue(300151 !in ids(FiltroSkills(soloDebuff = true, tiposDebuff = listOf(DEBUFF_VELOCIDAD))))
        assertTrue(300161 !in ids(FiltroSkills(soloDebuff = true, tiposDebuff = listOf(DEBUFF_ACELERACION))))
    }

    @Test
    fun variosSubtiposDeDebuffSeUnenConOr() {
        val velocidadYFatiga = FiltroSkills(
            soloDebuff = true,
            tiposDebuff = listOf(DEBUFF_VELOCIDAD, DEBUFF_FATIGA),
        )
        /* 35 + 29 = 64: no hay ninguna que amenace la velocidad y aumente la
           fatiga a la vez. */
        assertEquals(64, ids(velocidadYFatiga).size)
        /* 29 + 6 - 2 (201021 y 201022): esas dos van en los dos subtipos. */
        val fatigaYAceleracion = FiltroSkills(
            soloDebuff = true,
            tiposDebuff = listOf(DEBUFF_FATIGA, DEBUFF_ACELERACION),
        )
        assertEquals(33, ids(fatigaYAceleracion).size)
        assertEquals(79, ids(FiltroSkills(soloDebuff = true, tiposDebuff = TIPOS_DEBUFF)).size)
        assertEquals(0, ids(FiltroSkills(soloDebuff = true, tiposDebuff = listOf("no_existe"))).size)
    }

    @Test
    fun subtiposDeDebuffNoCuentanSiElChipPadreEstaApagado() {
        val filtro = FiltroSkills(tiposDebuff = listOf(DEBUFF_FATIGA))
        assertEquals(1921, ids(filtro).size)
    }

    @Test
    fun velocidadSeparaSubirDeBajar() {
        /* El chip padre acepta las dos direcciones: 1301 que suben, 54 que
           bajan y 27 que hacen las dos cosas (robar velocidad), 1328 en total. */
        assertEquals(1328, ids(FiltroSkills(soloVelocidad = true)).size)
        assertEquals(1301, ids(FiltroSkills(soloVelocidad = true, tiposVelocidad = listOf(EFECTO_SUBIR))).size)
        assertEquals(54, ids(FiltroSkills(soloVelocidad = true, tiposVelocidad = listOf(EFECTO_BAJAR))).size)
        assertEquals(
            1328,
            ids(FiltroSkills(soloVelocidad = true, tiposVelocidad = listOf(EFECTO_SUBIR, EFECTO_BAJAR))).size,
        )
        assertEquals(0, ids(FiltroSkills(soloVelocidad = true, tiposVelocidad = listOf("no_existe"))).size)
        assertEquals(1921, ids(FiltroSkills(tiposVelocidad = listOf(EFECTO_BAJAR))).size)
    }

    @Test
    fun aceleracionSeparaSubirDeBajar() {
        /* 389 que suben, 9 que bajan y ninguna que haga las dos cosas. */
        assertEquals(398, ids(FiltroSkills(soloAceleracion = true)).size)
        assertEquals(389, ids(FiltroSkills(soloAceleracion = true, tiposAceleracion = listOf(EFECTO_SUBIR))).size)
        assertEquals(9, ids(FiltroSkills(soloAceleracion = true, tiposAceleracion = listOf(EFECTO_BAJAR))).size)
        assertEquals(
            398,
            ids(FiltroSkills(soloAceleracion = true, tiposAceleracion = listOf(EFECTO_SUBIR, EFECTO_BAJAR))).size,
        )
        assertEquals(0, ids(FiltroSkills(soloAceleracion = true, tiposAceleracion = listOf("no_existe"))).size)
        assertEquals(1921, ids(FiltroSkills(tiposAceleracion = listOf(EFECTO_BAJAR))).size)
    }

    @Test
    fun losFiltrosSeCombinanEntreSi() {
        /* Rareza normal + Debuff: 38 de las 79 con la etiqueta son normales. */
        assertEquals(38, ids(FiltroSkills(rareza = "normal", soloDebuff = true)).size)
        /* Debuff + ocultar sin EN: 53 de las 79 ya tienen inglés. */
        assertEquals(53, ids(FiltroSkills(soloDebuff = true, ocultarSinEn = true)).size)
        /* Debuff + fuente Personaje: 63 de las 79 salen en alguna carta. */
        assertEquals(63, ids(FiltroSkills(soloDebuff = true, fuentes = listOf("char"))).size)
        /* Aumentar fatiga + bajar aceleración (OR dentro de cada chip, AND entre
           chips): las dos skills que hacen ambas cosas. */
        val combinado = FiltroSkills(
            soloDebuff = true,
            tiposDebuff = listOf(DEBUFF_FATIGA),
            soloAceleracion = true,
            tiposAceleracion = listOf(EFECTO_BAJAR),
        )
        assertEquals(29, ids(FiltroSkills(soloDebuff = true, tiposDebuff = listOf(DEBUFF_FATIGA))).size)
        assertEquals(9, ids(FiltroSkills(soloAceleracion = true, tiposAceleracion = listOf(EFECTO_BAJAR))).size)
        assertEquals(2, ids(combinado).size)
    }

    @Test
    fun activosCuentaChipsYSubtipos() {
        assertEquals(0, FiltroSkills().activos)
        assertEquals(1, FiltroSkills(soloDebuff = true).activos)
        assertEquals(2, FiltroSkills(soloDebuff = true, tiposDebuff = listOf(DEBUFF_FATIGA)).activos)
        assertEquals(
            8,
            FiltroSkills(
                rareza = "rara",
                soloDebuff = true,
                tiposDebuff = listOf(DEBUFF_FATIGA, DEBUFF_ACELERACION),
                soloVelocidad = true,
                tiposVelocidad = listOf(EFECTO_BAJAR),
                ocultarSinEn = true,
                fuentes = listOf("char"),
            ).activos,
        )
    }
}
