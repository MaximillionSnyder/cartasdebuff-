package com.maximillionsnyder.cartasdebuff.ui.i18n

import com.maximillionsnyder.cartasdebuff.domain.Textos

/* Textos propios de las pantallas de listas y fichas (skills, cartas de
   personaje y cartas de apoyo). Van en su tabla y no en la de dominio ni en la
   del chrome para que cada frente añada sus claves sin pisar las del resto: la
   pantalla lee su tabla y `t()` pone el idioma elegido en la app.

   Convenciones de las claves:
   - snake_case y en español, como el resto del código.
   - `titulo_*` para encabezados de pantalla, `seccion_*` para los de una ficha,
     `grupo_*` para los títulos de los grupos de filtros, `fuente_*`/`chip_*`
     para filtros y `contador_*` para los contadores.
   - Las plantillas usan marcadores posicionales tipo %1$s (el dólar va escapado
     en el código, que si no Kotlin abre plantilla) y siempre reciben texto ya
     convertido, números incluidos: así el mismo texto sirve para `t()` y para
     cualquier otra vía de formateo.

   TextosPantallasTest vigila que las cuatro lenguas estén completas y que los
   marcadores de una plantilla coincidan entre lenguas. */
val TX_PANTALLAS = Textos(
    mapOf(
        /* ---- Lista de skills ---- */
        "titulo_skills" to mapOf(
            "en" to "Skills",
            "ja" to "スキル",
            "ko" to "스킬",
            "tw" to "技能",
        ),
        "buscar_por_nombre" to mapOf(
            "en" to "Search by name",
            "ja" to "名前で検索",
            "ko" to "이름으로 검색",
            "tw" to "依名稱搜尋",
        ),
        "buscar_por_nombre_o_titulo" to mapOf(
            "en" to "Search by name or title",
            "ja" to "名前・タイトルで検索",
            "ko" to "이름 또는 타이틀로 검색",
            "tw" to "依名稱或稱號搜尋",
        ),
        "todas" to mapOf(
            "en" to "All",
            "ja" to "すべて",
            "ko" to "전체",
            "tw" to "全部",
        ),
        "chip_debuff" to mapOf(
            "en" to "Debuff",
            "ja" to "デバフ",
            "ko" to "디버프",
            "tw" to "減益",
        ),
        "chip_velocidad" to mapOf(
            "en" to "Velocity",
            "ja" to "速度",
            "ko" to "속도",
            "tw" to "速度",
        ),
        "chip_aceleracion" to mapOf(
            "en" to "Acceleration",
            "ja" to "加速",
            "ko" to "가속",
            "tw" to "加速",
        ),
        /* Subtipos de los chips de efecto: solo se enseñan cuando su chip padre
           está activo. En Debuff, «propia» distingue los que caen sobre el
           propio corredor; los demás son debuffs sobre rivales. */
        "grupo_tipo_debuff" to mapOf(
            "en" to "Debuff type",
            "ja" to "デバフの種類",
            "ko" to "디버프 종류",
            "tw" to "減益類型",
        ),
        "chip_debuff_velocidad" to mapOf(
            "en" to "Lower velocity",
            "ja" to "速度を下げる",
            "ko" to "속도 감소",
            "tw" to "降低速度",
        ),
        "chip_debuff_fatiga" to mapOf(
            "en" to "Increase fatigue",
            "ja" to "持久力を減らす",
            "ko" to "지구력 감소",
            "tw" to "降低持久力",
        ),
        "chip_debuff_aceleracion" to mapOf(
            "en" to "Lower acceleration",
            "ja" to "加速力を下げる",
            "ko" to "가속력 감소",
            "tw" to "降低加速力",
        ),
        "chip_debuff_vision" to mapOf(
            "en" to "Narrow field of view",
            "ja" to "視野を狭める",
            "ko" to "시야 좁히기",
            "tw" to "縮小視野",
        ),
        "chip_debuff_rushed" to mapOf(
            "en" to "Prolong rushed",
            "ja" to "掛かりを長引かせる",
            "ko" to "흥분 상태 연장",
            "tw" to "延長暴衝狀態",
        ),
        "chip_debuff_velocidad_propia" to mapOf(
            "en" to "Lower own speed",
            "ja" to "自分のスピードを下げる",
            "ko" to "자신의 스피드 감소",
            "tw" to "降低自身速度",
        ),
        "chip_debuff_aceleracion_propia" to mapOf(
            "en" to "Lower own acceleration",
            "ja" to "自分の加速力を下げる",
            "ko" to "자신의 가속력 감소",
            "tw" to "降低自身加速力",
        ),
        "grupo_tipo_velocidad" to mapOf(
            "en" to "Velocity type",
            "ja" to "速度の種類",
            "ko" to "속도 종류",
            "tw" to "速度類型",
        ),
        "chip_velocidad_subir" to mapOf(
            "en" to "Increase velocity",
            "ja" to "速度を上げる",
            "ko" to "속도 증가",
            "tw" to "提高速度",
        ),
        "chip_velocidad_bajar" to mapOf(
            "en" to "Lower velocity",
            "ja" to "速度を下げる",
            "ko" to "속도 감소",
            "tw" to "降低速度",
        ),
        "grupo_tipo_aceleracion" to mapOf(
            "en" to "Acceleration type",
            "ja" to "加速の種類",
            "ko" to "가속 종류",
            "tw" to "加速類型",
        ),
        "chip_aceleracion_subir" to mapOf(
            "en" to "Increase acceleration",
            "ja" to "加速力を上げる",
            "ko" to "가속력 증가",
            "tw" to "提高加速力",
        ),
        "chip_aceleracion_bajar" to mapOf(
            "en" to "Lower acceleration",
            "ja" to "加速力を下げる",
            "ko" to "가속력 감소",
            "tw" to "降低加速力",
        ),
        "fuente_personaje" to mapOf(
            "en" to "Character",
            "ja" to "キャラクター",
            "ko" to "캐릭터",
            "tw" to "角色",
        ),
        "fuente_evento_personaje" to mapOf(
            "en" to "Character event",
            "ja" to "キャラクターイベント",
            "ko" to "캐릭터 이벤트",
            "tw" to "角色活動",
        ),
        "fuente_hint_apoyo" to mapOf(
            "en" to "Support hint",
            "ja" to "サポートヒント",
            "ko" to "서포트 힌트",
            "tw" to "支援提示",
        ),
        "fuente_evento_apoyo" to mapOf(
            "en" to "Support event",
            "ja" to "サポートイベント",
            "ko" to "서포트 이벤트",
            "tw" to "支援活動",
        ),
        "fuente_escenario" to mapOf(
            "en" to "Scenario",
            "ja" to "シナリオ",
            "ko" to "시나리오",
            "tw" to "劇本",
        ),
        "chip_ocultar_sin_en" to mapOf(
            "en" to "Hide without EN",
            "ja" to "EN未実装を隠す",
            "ko" to "EN 미지원 숨기기",
            "tw" to "隱藏無EN",
        ),
        "chip_favoritas" to mapOf(
            "en" to "Favorites",
            "ja" to "お気に入り",
            "ko" to "즐겨찾기",
            "tw" to "收藏",
        ),
        "chip_orden_az" to mapOf(
            "en" to "A-Z order",
            "ja" to "A-Z順",
            "ko" to "A-Z 정렬",
            "tw" to "A-Z 排序",
        ),
        "contador_skills" to mapOf(
            "en" to "%1\$s skills",
            "ja" to "スキル %1\$s",
            "ko" to "스킬 %1\$s",
            "tw" to "技能 %1\$s",
        ),
        "contador_cartas" to mapOf(
            "en" to "%1\$s cards",
            "ja" to "カード %1\$s",
            "ko" to "카드 %1\$s",
            "tw" to "卡片 %1\$s",
        ),
        "sin_favoritas_titulo" to mapOf(
            "en" to "No favorites yet",
            "ja" to "お気に入りはまだありません",
            "ko" to "즐겨찾기가 없습니다",
            "tw" to "尚無收藏",
        ),
        "sin_favoritas_detalle" to mapOf(
            "en" to "Open a skill and tap the star at the top to save it here.",
            "ja" to "スキルを開いて上の星をタップすると、ここに保存されます。",
            "ko" to "스킬을 열고 위쪽 별을 눌러 저장하세요.",
            "tw" to "開啟技能並點擊上方的星星即可收藏。",
        ),

        /* ---- Lista y ficha de cartas de personaje ---- */
        "titulo_personajes" to mapOf(
            "en" to "Character cards",
            "ja" to "キャラクターカード",
            "ko" to "캐릭터 카드",
            "tw" to "角色卡片",
        ),
        "titulo_carta_personaje" to mapOf(
            "en" to "Character card",
            "ja" to "キャラクターカード",
            "ko" to "캐릭터 카드",
            "tw" to "角色卡片",
        ),
        "carta_no_encontrada" to mapOf(
            "en" to "Card not found",
            "ja" to "カードが見つかりません",
            "ko" to "카드를 찾을 수 없습니다",
            "tw" to "找不到卡片",
        ),
        "seccion_eventos_personaje" to mapOf(
            "en" to "Character events",
            "ja" to "キャラクターイベント",
            "ko" to "캐릭터 이벤트",
            "tw" to "角色活動",
        ),
        "sin_skills_carta" to mapOf(
            "en" to "No skills registered for this card",
            "ja" to "このカードのスキルは登録されていません",
            "ko" to "이 카드에 등록된 스킬이 없습니다",
            "tw" to "此卡片尚無登錄技能",
        ),
        "una_skill" to mapOf(
            "en" to "1 skill",
            "ja" to "スキル 1",
            "ko" to "스킬 1개",
            "tw" to "1 個技能",
        ),
        "n_skills" to mapOf(
            "en" to "%1\$s skills",
            "ja" to "スキル %1\$s",
            "ko" to "스킬 %1\$s개",
            "tw" to "%1\$s 個技能",
        ),

        /* ---- Lista y ficha de cartas de apoyo ---- */
        "titulo_apoyos" to mapOf(
            "en" to "Support cards",
            "ja" to "サポートカード",
            "ko" to "서포트 카드",
            "tw" to "支援卡片",
        ),
        "titulo_carta_apoyo" to mapOf(
            "en" to "Support card",
            "ja" to "サポートカード",
            "ko" to "서포트 카드",
            "tw" to "支援卡片",
        ),
        /* Títulos de los grupos del panel de filtros de apoyos: ordenan los
           chips por bloques (tipo, rareza, obtención, servidor y orden). */
        "grupo_tipo" to mapOf(
            "en" to "Type",
            "ja" to "タイプ",
            "ko" to "타입",
            "tw" to "類型",
        ),
        "grupo_rareza" to mapOf(
            "en" to "Rarity",
            "ja" to "レア度",
            "ko" to "희귀도",
            "tw" to "稀有度",
        ),
        "grupo_obtencion" to mapOf(
            "en" to "Acquisition",
            "ja" to "入手方法",
            "ko" to "획득 방법",
            "tw" to "取得方式",
        ),
        "grupo_servidor" to mapOf(
            "en" to "Server",
            "ja" to "サーバー",
            "ko" to "서버",
            "tw" to "伺服器",
        ),
        "grupo_orden" to mapOf(
            "en" to "Order",
            "ja" to "並び順",
            "ko" to "정렬",
            "tw" to "排序",
        ),
        "chip_sin_gacha" to mapOf(
            "en" to "No gacha",
            "ja" to "ガチャなし",
            "ko" to "가챠 제외",
            "tw" to "無轉蛋",
        ),
        /* Estado en el servidor global: la pastilla de la lista y las líneas de
           la ficha. "Global" es el servidor de inglés; "JP only" es que la carta
           aún no ha salido fuera de Japón. */
        "chip_solo_global" to mapOf(
            "en" to "Global only",
            "ja" to "グローバルのみ",
            "ko" to "글로벌만",
            "tw" to "僅國際服",
        ),
        "insignia_global" to mapOf(
            "en" to "Global",
            "ja" to "グローバル",
            "ko" to "글로벌",
            "tw" to "國際服",
        ),
        "insignia_solo_jp" to mapOf(
            "en" to "JP only",
            "ja" to "JPのみ",
            "ko" to "JP 전용",
            "tw" to "僅日服",
        ),
        "lanzada_global" to mapOf(
            "en" to "Released on global: %1\$s",
            "ja" to "グローバル実装: %1\$s",
            "ko" to "글로벌 출시: %1\$s",
            "tw" to "國際服推出：%1\$s",
        ),
        "sin_global" to mapOf(
            "en" to "Not released on global yet",
            "ja" to "グローバル未実装",
            "ko" to "글로벌 미출시",
            "tw" to "尚未於國際服推出",
        ),
        "lanzada_jp" to mapOf(
            "en" to "Released in JP: %1\$s",
            "ja" to "日本実装: %1\$s",
            "ko" to "일본 출시: %1\$s",
            "tw" to "日服推出：%1\$s",
        ),
        "seccion_skills_hint" to mapOf(
            "en" to "Skills by hint",
            "ja" to "ヒントスキル",
            "ko" to "힌트 스킬",
            "tw" to "提示技能",
        ),
        "seccion_skills_evento" to mapOf(
            "en" to "Skills by event",
            "ja" to "イベントスキル",
            "ko" to "이벤트 스킬",
            "tw" to "活動技能",
        ),
        /* Agrupación desde Skills: Support muestra las cartas que dan alguna de
           las habilidades filtradas. */
        "chip_agrupar" to mapOf(
            "en" to "Group",
            "ja" to "グループ化",
            "ko" to "그룹화",
            "tw" to "分組",
        ),
        "agrupado_por" to mapOf(
            "en" to "Grouped by: %1\$s",
            "ja" to "グループ化: %1\$s",
            "ko" to "그룹화: %1\$s",
            "tw" to "分組：%1\$s",
        ),
        "quitar_agrupacion" to mapOf(
            "en" to "Clear grouping",
            "ja" to "グループ化を解除",
            "ko" to "그룹화 해제",
            "tw" to "取消分組",
        ),
        "sin_apoyos_agrupados" to mapOf(
            "en" to "No support cards for these skills",
            "ja" to "これらのスキルを持つサポートカードはありません",
            "ko" to "이 스킬을 가진 서포트 카드가 없습니다",
            "tw" to "沒有持有這些技能的支援卡片",
        ),
        "sin_apoyos_agrupados_detalle" to mapOf(
            "en" to "Support cards only give hint or event skills; most skills do not appear on any support card.",
            "ja" to "サポートカードが持つのはヒントかイベントのスキルだけです。多くのスキルはどのサポートカードにも付いていません。",
            "ko" to "서포트 카드는 힌트 또는 이벤트 스킬만 가집니다. 대부분의 스킬은 어떤 서포트 카드에도 없습니다.",
            "tw" to "支援卡片只提供提示或活動技能；大多數技能不會出現在任何支援卡片上。",
        ),

        /* ---- Ficha de skill ---- */
        "titulo_skill" to mapOf(
            "en" to "Skill",
            "ja" to "スキル",
            "ko" to "스킬",
            "tw" to "技能",
        ),
        "skill_no_encontrada" to mapOf(
            "en" to "Skill not found",
            "ja" to "スキルが見つかりません",
            "ko" to "스킬을 찾을 수 없습니다",
            "tw" to "找不到技能",
        ),
        "quitar_favorita" to mapOf(
            "en" to "Remove from favorites",
            "ja" to "お気に入りから外す",
            "ko" to "즐겨찾기 해제",
            "tw" to "取消收藏",
        ),
        "marcar_favorita" to mapOf(
            "en" to "Add to favorites",
            "ja" to "お気に入りに追加",
            "ko" to "즐겨찾기 추가",
            "tw" to "加入收藏",
        ),
        "seccion_descripciones" to mapOf(
            "en" to "Descriptions",
            "ja" to "説明",
            "ko" to "설명",
            "tw" to "說明",
        ),
        "seccion_condiciones" to mapOf(
            "en" to "Conditions",
            "ja" to "条件",
            "ko" to "조건",
            "tw" to "條件",
        ),
        "seccion_version_gen" to mapOf(
            "en" to "Gene version",
            "ja" to "因子版",
            "ko" to "인자 버전",
            "tw" to "因子版",
        ),
        "seccion_evolucion" to mapOf(
            "en" to "Evolution",
            "ja" to "進化",
            "ko" to "진화",
            "tw" to "進化",
        ),
        "seccion_hints_apoyo" to mapOf(
            "en" to "Support card hints",
            "ja" to "サポートカードのヒント",
            "ko" to "서포트 카드 힌트",
            "tw" to "支援卡提示",
        ),
        "insignia_hint" to mapOf(
            "en" to "Hint",
            "ja" to "ヒント",
            "ko" to "힌트",
            "tw" to "提示",
        ),
        "seccion_eventos_apoyo" to mapOf(
            "en" to "Support card events",
            "ja" to "サポートカードイベント",
            "ko" to "서포트 카드 이벤트",
            "tw" to "支援卡活動",
        ),
        "insignia_evento" to mapOf(
            "en" to "Event",
            "ja" to "イベント",
            "ko" to "이벤트",
            "tw" to "活動",
        ),
        "seccion_eventos_escenario" to mapOf(
            "en" to "Scenario events",
            "ja" to "シナリオイベント",
            "ko" to "시나리오 이벤트",
            "tw" to "劇本活動",
        ),
        "requisito" to mapOf(
            "en" to "Requirement",
            "ja" to "前提条件",
            "ko" to "전제 조건",
            "tw" to "前置條件",
        ),
        "condicion" to mapOf(
            "en" to "Condition",
            "ja" to "発動条件",
            "ko" to "발동 조건",
            "tw" to "發動條件",
        ),
        "duracion_base" to mapOf(
            "en" to "Base duration: %1\$s",
            "ja" to "基本持続時間: %1\$s",
            "ko" to "기본 지속 시간: %1\$s",
            "tw" to "基礎持續時間：%1\$s",
        ),
        "efectos" to mapOf(
            "en" to "Effects",
            "ja" to "効果",
            "ko" to "효과",
            "tw" to "效果",
        ),
        "tipo_efecto" to mapOf(
            "en" to "type %1\$s",
            "ja" to "タイプ %1\$s",
            "ko" to "유형 %1\$s",
            "tw" to "類型 %1\$s",
        ),
        "coste" to mapOf(
            "en" to "Cost %1\$s",
            "ja" to "コスト %1\$s",
            "ko" to "코스트 %1\$s",
            "tw" to "消耗 %1\$s",
        ),
        "sin_idioma" to mapOf(
            "en" to "no %1\$s",
            "ja" to "%1\$sなし",
            "ko" to "%1\$s 없음",
            "tw" to "無%1\$s",
        ),
        "ver_mas_idiomas" to mapOf(
            "en" to "More languages (%1\$s)",
            "ja" to "他の言語 (%1\$s)",
            "ko" to "다른 언어 (%1\$s)",
            "tw" to "更多語言（%1\$s）",
        ),
        "ocultar_otros_idiomas" to mapOf(
            "en" to "Hide other languages",
            "ja" to "他の言語を閉じる",
            "ko" to "다른 언어 숨기기",
            "tw" to "隱藏其他語言",
        ),
        "sin_descripcion_idioma" to mapOf(
            "en" to "No description in %1\$s.",
            "ja" to "%1\$sの説明はありません。",
            "ko" to "%1\$s 설명이 없습니다.",
            "tw" to "沒有%1\$s的說明。",
        ),
        "evoluciona_desde" to mapOf(
            "en" to "Evolves from: %1\$s",
            "ja" to "進化元: %1\$s",
            "ko" to "진화 전: %1\$s",
            "tw" to "進化來源：%1\$s",
        ),
        "origen_carta" to mapOf(
            "en" to "Card: %1\$s",
            "ja" to "カード: %1\$s",
            "ko" to "카드: %1\$s",
            "tw" to "卡片：%1\$s",
        ),
        "origen_escenario" to mapOf(
            "en" to "Scenario: %1\$s",
            "ja" to "シナリオ: %1\$s",
            "ko" to "시나리오: %1\$s",
            "tw" to "劇本：%1\$s",
        ),
        "sin_datos" to mapOf(
            "en" to "no data",
            "ja" to "データなし",
            "ko" to "데이터 없음",
            "tw" to "無資料",
        ),
        "skill_sin_datos" to mapOf(
            "en" to "Skill not found",
            "ja" to "スキル不明",
            "ko" to "스킬 정보 없음",
            "tw" to "技能不明",
        ),
        "carta_personaje_sin_datos" to mapOf(
            "en" to "Character card not found",
            "ja" to "キャラクターカードが見つかりません",
            "ko" to "캐릭터 카드 없음",
            "tw" to "找不到角色卡片",
        ),
        "carta_apoyo_sin_datos" to mapOf(
            "en" to "Support card not found",
            "ja" to "サポートカードが見つかりません",
            "ko" to "서포트 카드 없음",
            "tw" to "找不到支援卡片",
        ),
        "escenario_sin_datos" to mapOf(
            "en" to "Scenario not found",
            "ja" to "シナリオが見つかりません",
            "ko" to "시나리오 없음",
            "tw" to "找不到劇本",
        ),
    ),
)
