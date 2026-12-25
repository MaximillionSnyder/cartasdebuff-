package com.maximillionsnyder.cartasdebuff.domain

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val IDIOMAS = listOf("en", "ja", "ko", "tw")

fun etiquetaIdioma(idioma: String): String = when (idioma) {
    "en" -> "EN"
    "ja" -> "日本語"
    "ko" -> "한국어"
    "tw", "zh_tw" -> "中文"
    else -> idioma.uppercase()
}

fun Map<String, String?>.texto(idioma: String): String? =
    this[idioma]?.takeIf { it.isNotBlank() }
        ?: this["en"]?.takeIf { it.isNotBlank() }
        ?: this["ja"]?.takeIf { it.isNotBlank() }

/* `target` es a quién afecta el efecto: nulo cuando es al propio corredor y un
   código de objetivo (los rivales de delante, de detrás, todos...) cuando es a
   otros. Se guarda para separar los debuffs propios de los de rivales. */
data class Efecto(val type: Int, val value: Int, val target: Int? = null)

data class GrupoCondicion(
    val baseTime: Long?,
    val condition: String?,
    val precondition: String?,
    val effects: List<Efecto>,
)

data class VersionGen(
    val id: Int?,
    val iconId: Int?,
    val cost: Int?,
    val name: Map<String, String?>,
    val desc: Map<String, String?>,
)

data class EvoOrigen(
    val cardId: Int?,
    val scenarioId: Int?,
    val old: Int?,
    val evos: List<Int>,
)

data class Evolution(val evo: List<EvoOrigen>, val preEvo: EvoOrigen?)

data class FuentePersonaje(val cardId: Int, val kinds: List<String>)

data class Fuentes(
    val characterCards: List<FuentePersonaje>,
    val characterEvents: List<Int>,
    val supportHints: List<Int>,
    val supportEvents: List<Int>,
    val scenarioEvents: List<Int>,
)

data class Skill(
    val id: Int,
    val iconId: Int?,
    val rarity: Int?,
    val types: List<String>,
    val cost: Int?,
    val activation: Int?,
    val name: Map<String, String?>,
    val desc: Map<String, String?>,
    val unreleased: List<String>,
    val conditions: List<GrupoCondicion>,
    val geneVersion: VersionGen?,
    val evolution: Evolution,
    val sources: Fuentes,
) {
    fun nombre(idioma: String): String = name.texto(idioma) ?: "?"
    fun descripcion(idioma: String): String = desc.texto(idioma).orEmpty()

    val urlIcono: String? = iconId?.let { "https://media.gametora.com/umamusume/skills/icon/$it.png" }

    /* Mismo criterio que GameTora: velocidad actual (22) + velocidad objetivo (27),
       aceleración (31) + aceleración zenkai (48); solo efectos positivos. */
    val daVelocidad: Boolean = conditions.any { grupo ->
        grupo.effects.any { it.value > 0 && (it.type == 22 || it.type == 27) }
    }

    val daAceleracion: Boolean = conditions.any { grupo ->
        grupo.effects.any { it.value > 0 && (it.type == 31 || it.type == 48) }
    }

    /* Efectos que quitan velocidad (21) o aceleración (31), sea a un rival o al
       propio corredor. Son la base de los subtipos de los filtros Velocidad y
       Aceleración; el chip padre enseña las dos direcciones y los subtipos
       eligen una. */
    val bajaVelocidad: Boolean = conditions.any { grupo ->
        grupo.effects.any { it.type == 21 && it.value < 0 }
    }

    val bajaAceleracion: Boolean = conditions.any { grupo ->
        grupo.effects.any { it.type == 31 && it.value < 0 }
    }

    /* Qué tipos de debuff aplica la skill según sus efectos. Los códigos son
       los de GameTora: 21 baja velocidad, 9 aumenta la fatiga (valor negativo),
       31 baja aceleración, 8 reduce el campo de visión, 13 alarga el estado
       «rushed» y 1 baja la estadística de velocidad. El `target` separa lo que
       cae sobre rivales de lo que cae sobre uno mismo; los subtipos de la
       pantalla se apoyan en estos ids. */
    val tiposDebuff: Set<String> = buildSet {
        for (grupo in conditions) {
            for (efecto in grupo.effects) {
                val tipo = efecto.type
                val valor = efecto.value
                val aRival = efecto.target != null
                when {
                    tipo == 21 && valor < 0 && aRival -> add(DEBUFF_VELOCIDAD)
                    tipo == 9 && valor < 0 && aRival -> add(DEBUFF_FATIGA)
                    tipo == 31 && valor < 0 && aRival -> add(DEBUFF_ACELERACION)
                    tipo == 8 && valor < 0 && aRival -> add(DEBUFF_VISION)
                    tipo == 13 && valor > 0 && aRival -> add(DEBUFF_RUSHED)
                    (tipo == 1 && valor < 0) || (tipo == 21 && valor < 0) ->
                        add(DEBUFF_VELOCIDAD_PROPIA)
                    tipo == 31 && valor < 0 -> add(DEBUFF_ACELERACION_PROPIA)
                }
            }
        }
    }
}

data class CartaPersonaje(
    val cardId: Int,
    val charId: Int,
    val rarity: Int?,
    val obtained: String?,
    val urlName: String?,
    val name: Map<String, String?>,
    val title: Map<String, String?>,
    val image: String,
) {
    fun nombre(idioma: String): String = name.texto(idioma) ?: "?"
    fun titulo(idioma: String): String = title.texto(idioma).orEmpty()
}

data class CartaApoyo(
    val supportId: Int,
    val charId: Int,
    val type: String?,
    val rarity: Int?,
    val obtained: String?,
    val urlName: String?,
    val name: Map<String, String?>,
    val title: Map<String, String?>,
    val image: String,
    /* Fechas de salida en ISO (aaaa-mm-dd) tal como las da GameTora: la de
       Japón y la del servidor global (el de inglés). `releaseGlobal` viene
       nulo mientras la carta solo existe en Japón. */
    val releaseJp: String? = null,
    val releaseGlobal: String? = null,
) {
    fun nombre(idioma: String): String = name.texto(idioma) ?: "?"
    fun titulo(idioma: String): String = title.texto(idioma).orEmpty()

    /* Una fecha de global en el futuro todavía no es una carta lanzada; hoy
       todas las que trae el dato ya han salido, pero así el día que GameTora
       adelante una fecha la app no la da por disponible antes de tiempo. */
    fun lanzadaEnGlobal(hoy: String = hoyIso()): Boolean {
        val fecha = releaseGlobal?.takeIf { it.isNotBlank() } ?: return false
        return fecha <= hoy
    }
}

/* Fecha de hoy en ISO (aaaa-mm-dd), la misma forma que usa GameTora. Con
   SimpleDateFormat a propósito: la app llega a minSdk 24 y java.time pide 26. */
private fun hoyIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

/* Los escenarios casi siempre traen nombre; si falta, el hueco se explica en el
   idioma elegido (hallazgo del orquestador al revisar la integración: era el
   único texto visible en español que quedaba fuera de las tablas). */
private val TEXTOS_MODELO = Textos(
    mapOf(
        "escenario_sin_nombre" to mapOf(
            "en" to "Unnamed scenario",
            "ja" to "名称未設定のシナリオ",
            "ko" to "이름 없는 시나리오",
            "tw" to "未命名劇本",
        ),
    ),
)

data class Escenario(
    val id: Int,
    val name: Map<String, String?>,
    val urlName: String?,
) {
    fun nombre(idioma: String): String =
        name.texto(idioma) ?: TEXTOS_MODELO["escenario_sin_nombre", idioma]
}

class Modelo(
    val skills: List<Skill>,
    val cartasPersonaje: List<CartaPersonaje>,
    val cartasApoyo: List<CartaApoyo>,
    val escenarios: List<Escenario>,
    val skillsPorCarta: Map<Int, List<Skill>>,
    val skillsPorApoyo: Map<Int, List<Skill>>,
) {
    private val skillPorId = skills.associateBy { it.id }
    private val personajePorId = cartasPersonaje.associateBy { it.cardId }
    private val apoyoPorId = cartasApoyo.associateBy { it.supportId }
    private val escenarioPorId = escenarios.associateBy { it.id }

    fun skill(id: Int): Skill? = skillPorId[id]
    fun cartaPersonaje(id: Int): CartaPersonaje? = personajePorId[id]
    fun cartaApoyo(id: Int): CartaApoyo? = apoyoPorId[id]
    fun escenario(id: Int): Escenario? = escenarioPorId[id]
}
