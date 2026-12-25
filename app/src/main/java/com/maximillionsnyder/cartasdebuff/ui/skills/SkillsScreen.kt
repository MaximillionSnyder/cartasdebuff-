package com.maximillionsnyder.cartasdebuff.ui.skills

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.maximillionsnyder.cartasdebuff.domain.Modelo
import com.maximillionsnyder.cartasdebuff.domain.coincideFiltros
import com.maximillionsnyder.cartasdebuff.domain.etiquetaRareza
import com.maximillionsnyder.cartasdebuff.domain.ordenarPorPuntaje
import com.maximillionsnyder.cartasdebuff.domain.puntajeBusqueda
import com.maximillionsnyder.cartasdebuff.ui.components.COLADOR_ES
import com.maximillionsnyder.cartasdebuff.ui.components.CampoBusqueda
import com.maximillionsnyder.cartasdebuff.ui.components.ChipFiltro
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresAceleracion
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresDebuff
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresEscenario
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresFavorito
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresEventoApoyo
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresEventoPersonaje
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresEvolucion
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresHint
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresNormal
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresOcultar
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresOrden
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresPersonaje
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresRara
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresTodas
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresUnica
import com.maximillionsnyder.cartasdebuff.ui.components.ColoresVelocidad
import com.maximillionsnyder.cartasdebuff.ui.components.ContadorResultados
import com.maximillionsnyder.cartasdebuff.ui.components.EstadoVacioBusqueda
import com.maximillionsnyder.cartasdebuff.ui.components.EstadoVacio
import com.maximillionsnyder.cartasdebuff.ui.components.FilaChips
import com.maximillionsnyder.cartasdebuff.ui.components.FilaSkill
import com.maximillionsnyder.cartasdebuff.ui.components.GrupoFiltros
import com.maximillionsnyder.cartasdebuff.ui.components.ListaConArriba
import com.maximillionsnyder.cartasdebuff.ui.components.PanelFiltros
import com.maximillionsnyder.cartasdebuff.ui.components.SelectorIdioma
import com.maximillionsnyder.cartasdebuff.ui.i18n.TX_PANTALLAS
import com.maximillionsnyder.cartasdebuff.ui.i18n.t

/* Fuentes de una skill: el id filtra y la clave de texto da la etiqueta. La
   etiqueta no se guarda aquí porque depende del idioma elegido en la app. */
private val FUENTES = listOf(
    Triple("char", "fuente_personaje", ColoresPersonaje),
    Triple("char_e", "fuente_evento_personaje", ColoresEventoPersonaje),
    Triple("sup_hint", "fuente_hint_apoyo", ColoresHint),
    Triple("sup_e", "fuente_evento_apoyo", ColoresEventoApoyo),
    Triple("sce_e", "fuente_escenario", ColoresEscenario),
)

/* Rarezas de los chips: el id es el que guarda el filtro (no cambia) y el
   número es el que entiende el dominio para dar la etiqueta traducida. */
private val RAREZAS = listOf(
    Triple("normal", 1, ColoresNormal),
    Triple("rara", 2, ColoresRara),
    Triple("unica", 3, ColoresUnica),
    Triple("evolucion", 4, ColoresEvolucion),
)

/* Subtipos que se enseñan al activar un chip: el id es el que guarda el filtro
   y la clave da el texto en el idioma elegido. */
private val SUBTIPOS_DEBUFF = listOf(
    DEBUFF_VELOCIDAD to "chip_debuff_velocidad",
    DEBUFF_FATIGA to "chip_debuff_fatiga",
    DEBUFF_ACELERACION to "chip_debuff_aceleracion",
    DEBUFF_VISION to "chip_debuff_vision",
    DEBUFF_RUSHED to "chip_debuff_rushed",
    DEBUFF_VELOCIDAD_PROPIA to "chip_debuff_velocidad_propia",
    DEBUFF_ACELERACION_PROPIA to "chip_debuff_aceleracion_propia",
)

private val SUBTIPOS_VELOCIDAD = listOf(
    EFECTO_SUBIR to "chip_velocidad_subir",
    EFECTO_BAJAR to "chip_velocidad_bajar",
)

private val SUBTIPOS_ACELERACION = listOf(
    EFECTO_SUBIR to "chip_aceleracion_subir",
    EFECTO_BAJAR to "chip_aceleracion_bajar",
)

@Composable
fun SkillsScreen(
    modelo: Modelo,
    idioma: String,
    compacta: Boolean,
    favoritos: Set<String>,
    onIdioma: (String) -> Unit,
    onAbrirSkill: (Int) -> Unit,
    onAgrupar: (List<Int>) -> Unit,
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var rarezaFiltro by rememberSaveable { mutableStateOf("todas") }
    var soloDebuff by rememberSaveable { mutableStateOf(false) }
    var tiposDebuff by rememberSaveable { mutableStateOf(listOf<String>()) }
    var soloVelocidad by rememberSaveable { mutableStateOf(false) }
    var tiposVelocidad by rememberSaveable { mutableStateOf(listOf<String>()) }
    var soloAceleracion by rememberSaveable { mutableStateOf(false) }
    var tiposAceleracion by rememberSaveable { mutableStateOf(listOf<String>()) }
    var ocultarSinEn by rememberSaveable { mutableStateOf(false) }
    var fuentes by rememberSaveable { mutableStateOf(listOf<String>()) }
    var alfabetico by rememberSaveable { mutableStateOf(false) }
    var soloFavoritos by rememberSaveable { mutableStateOf(false) }
    /* Los filtros arrancan plegados: la lista tiene más sitio de entrada y quien
       los use abre el panel con un toque. El estado se recuerda mientras se
       navega, así que al volver de una ficha sigue como lo dejó el usuario. */
    var filtrosAbiertos by rememberSaveable { mutableStateOf(false) }

    val consulta = busqueda.trim()
    /* Se aplican los filtros de chips y, si hay texto, la búsqueda tolerante.
       El puntaje se calcula una sola vez por skill y se conserva para ordenar
       por relevancia. Los subtipos solo cuentan con su chip padre encendido. */
    val filtro = FiltroSkills(
        rareza = rarezaFiltro,
        soloDebuff = soloDebuff,
        tiposDebuff = if (soloDebuff) tiposDebuff else emptyList(),
        soloVelocidad = soloVelocidad,
        tiposVelocidad = if (soloVelocidad) tiposVelocidad else emptyList(),
        soloAceleracion = soloAceleracion,
        tiposAceleracion = if (soloAceleracion) tiposAceleracion else emptyList(),
        ocultarSinEn = ocultarSinEn,
        fuentes = fuentes,
    )
    val resultados = modelo.skills.mapNotNull { skill ->
        if (!coincideFiltros(skill, filtro)) return@mapNotNull null
        val coincideFavorito = !soloFavoritos || skill.id.toString() in favoritos
        if (!coincideFavorito) return@mapNotNull null
        val puntaje = when {
            consulta.isBlank() -> 0
            /* El id exacto sigue funcionando como atajo y encabeza el resultado. */
            skill.id.toString() == consulta -> Int.MAX_VALUE
            else -> puntajeBusqueda(consulta, skill.name.values) ?: return@mapNotNull null
        }
        skill to puntaje
    }

    /* El orden de los datos originales no dice nada al usuario: poder ponerlo
       alfabético (respetando acentos y ñ) ayuda a encontrar una skill. Si no
       está alfabético y hay búsqueda, manda la relevancia y el id desempata. */
    val ordenadas = when {
        alfabetico -> resultados.map { it.first }
            .sortedWith(compareBy(COLADOR_ES, { it.nombre(idioma) }))
        consulta.isNotBlank() -> ordenarPorPuntaje(resultados, compareBy { it.id })
        else -> resultados.map { it.first }
    }

    /* Cuántos filtros hay puestos: lo que muestra la pastilla del panel. */
    val filtrosActivos = filtro.activos

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                t(TX_PANTALLAS, "titulo_skills"),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            SelectorIdioma(idioma, onIdioma)
        }
        CampoBusqueda(
            valor = busqueda,
            onValor = { busqueda = it },
            placeholder = t(TX_PANTALLAS, "buscar_por_nombre"),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        PanelFiltros(
            activos = filtrosActivos,
            abierto = filtrosAbiertos,
            onAlternar = { filtrosAbiertos = !filtrosAbiertos },
            onLimpiar = {
                rarezaFiltro = "todas"
                soloDebuff = false
                tiposDebuff = emptyList()
                soloVelocidad = false
                tiposVelocidad = emptyList()
                soloAceleracion = false
                tiposAceleracion = emptyList()
                ocultarSinEn = false
                fuentes = emptyList()
            },
        ) {
            FilaChips {
                ChipFiltro(
                    texto = t(TX_PANTALLAS, "todas"),
                    seleccionado = rarezaFiltro == "todas",
                    colores = ColoresTodas,
                    onClick = { rarezaFiltro = "todas" },
                )
                for ((id, rareza, colores) in RAREZAS) {
                    ChipFiltro(
                        texto = etiquetaRareza(rareza, idioma),
                        seleccionado = rarezaFiltro == id,
                        colores = colores,
                        onClick = { rarezaFiltro = if (rarezaFiltro == id) "todas" else id },
                    )
                }
                ChipFiltro(
                    texto = t(TX_PANTALLAS, "chip_debuff"),
                    seleccionado = soloDebuff,
                    colores = ColoresDebuff,
                    onClick = {
                        soloDebuff = !soloDebuff
                        if (!soloDebuff) tiposDebuff = emptyList()
                    },
                )
                ChipFiltro(
                    texto = t(TX_PANTALLAS, "chip_velocidad"),
                    seleccionado = soloVelocidad,
                    colores = ColoresVelocidad,
                    onClick = {
                        soloVelocidad = !soloVelocidad
                        if (!soloVelocidad) tiposVelocidad = emptyList()
                    },
                )
                ChipFiltro(
                    texto = t(TX_PANTALLAS, "chip_aceleracion"),
                    seleccionado = soloAceleracion,
                    colores = ColoresAceleracion,
                    onClick = {
                        soloAceleracion = !soloAceleracion
                        if (!soloAceleracion) tiposAceleracion = emptyList()
                    },
                )
            }
            /* Al activar un chip de estos, debajo salen sus subtipos. Son chips
               multiselección con OR: con dos marcados quedan las skills que
               tengan cualquiera de los dos efectos. */
            if (soloDebuff) {
                GrupoFiltros(t(TX_PANTALLAS, "grupo_tipo_debuff")) {
                    FilaChips {
                        for ((id, clave) in SUBTIPOS_DEBUFF) {
                            ChipFiltro(
                                texto = t(TX_PANTALLAS, clave),
                                seleccionado = id in tiposDebuff,
                                colores = ColoresDebuff,
                                onClick = {
                                    tiposDebuff = if (id in tiposDebuff) {
                                        tiposDebuff - id
                                    } else {
                                        tiposDebuff + id
                                    }
                                },
                            )
                        }
                    }
                }
            }
            if (soloVelocidad) {
                GrupoFiltros(t(TX_PANTALLAS, "grupo_tipo_velocidad")) {
                    FilaChips {
                        for ((id, clave) in SUBTIPOS_VELOCIDAD) {
                            ChipFiltro(
                                texto = t(TX_PANTALLAS, clave),
                                seleccionado = id in tiposVelocidad,
                                colores = ColoresVelocidad,
                                onClick = {
                                    tiposVelocidad = if (id in tiposVelocidad) {
                                        tiposVelocidad - id
                                    } else {
                                        tiposVelocidad + id
                                    }
                                },
                            )
                        }
                    }
                }
            }
            if (soloAceleracion) {
                GrupoFiltros(t(TX_PANTALLAS, "grupo_tipo_aceleracion")) {
                    FilaChips {
                        for ((id, clave) in SUBTIPOS_ACELERACION) {
                            ChipFiltro(
                                texto = t(TX_PANTALLAS, clave),
                                seleccionado = id in tiposAceleracion,
                                colores = ColoresAceleracion,
                                onClick = {
                                    tiposAceleracion = if (id in tiposAceleracion) {
                                        tiposAceleracion - id
                                    } else {
                                        tiposAceleracion + id
                                    }
                                },
                            )
                        }
                    }
                }
            }
            FilaChips {
                for ((id, clave, colores) in FUENTES) {
                    ChipFiltro(
                        texto = t(TX_PANTALLAS, clave),
                        seleccionado = id in fuentes,
                        colores = colores,
                        onClick = { fuentes = if (id in fuentes) fuentes - id else fuentes + id },
                    )
                }
                ChipFiltro(
                    texto = t(TX_PANTALLAS, "chip_ocultar_sin_en"),
                    seleccionado = ocultarSinEn,
                    colores = ColoresOcultar,
                    onClick = { ocultarSinEn = !ocultarSinEn },
                )
            }
            FilaChips {
                ChipFiltro(
                    texto = t(TX_PANTALLAS, "chip_favoritas"),
                    seleccionado = soloFavoritos,
                    colores = ColoresFavorito,
                    onClick = { soloFavoritos = !soloFavoritos },
                )
                ChipFiltro(
                    texto = t(TX_PANTALLAS, "chip_orden_az"),
                    seleccionado = alfabetico,
                    colores = ColoresOrden,
                    onClick = { alfabetico = !alfabetico },
                )
                /* Acción, no filtro: lleva las skills que quedan en la lista a
                   Support en modo agrupado. No suma a filtrosActivos ni la toca
                   «Limpiar»; con la lista vacía no se navega. */
                ChipFiltro(
                    texto = t(TX_PANTALLAS, "chip_agrupar"),
                    seleccionado = false,
                    colores = ColoresHint,
                    onClick = {
                        if (ordenadas.isNotEmpty()) onAgrupar(ordenadas.map { it.id })
                    },
                )
            }
        }
        ContadorResultados(
            t(TX_PANTALLAS, "contador_skills", "${ordenadas.size} / ${modelo.skills.size}"),
        )
        if (ordenadas.isEmpty()) {
            /* Si el filtro que deja la lista vacía es el de favoritas, el mensaje
               genérico no ayuda: hay que explicar cómo marcar una. */
            if (soloFavoritos && favoritos.isEmpty()) {
                EstadoVacio(
                    t(TX_PANTALLAS, "sin_favoritas_titulo"),
                    t(TX_PANTALLAS, "sin_favoritas_detalle"),
                    Icons.Filled.Star,
                )
            } else {
                EstadoVacioBusqueda()
            }
        } else {
            ListaConArriba(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            ) {
                items(ordenadas, key = { it.id }) { skill ->
                    FilaSkill(
                        skill = skill,
                        idioma = idioma,
                        compacta = compacta,
                        favorito = skill.id.toString() in favoritos,
                        onClick = { onAbrirSkill(skill.id) },
                    )
                }
            }
        }
    }
}
