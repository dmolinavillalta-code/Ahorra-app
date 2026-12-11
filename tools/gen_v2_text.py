#!/usr/bin/env python3
"""Genera, desde una única tabla, los textos ES/EN de logros, recompensas y categorías de GOMV v2:
  - app/src/main/res/values/strings_v2.xml y values-en/strings_v2.xml
  - app/src/main/kotlin/es/ahorra/app/ui/GeneratedText.kt (mapas id -> R.string, compatibles con R8/shrinkResources)
  - docs/ACHIEVEMENT_CATALOG.md y docs/REWARD_CATALOG.md
Comprueba además que los ids de la tabla coinciden EXACTAMENTE con los del núcleo Kotlin. Salida != 0 si no."""
import re, sys, pathlib
from xml.sax.saxutils import escape

root = pathlib.Path(__file__).resolve().parent.parent

# id: (es_titulo, es_desc, en_title, en_desc)
ACH = {
 "first_goal": ("Primer objetivo", "Creaste tu primer objetivo.", "First goal", "You created your first goal."),
 "first_contribution": ("Primera aportación", "Registraste tu primera aportación.", "First contribution", "You logged your first contribution."),
 "name_your_pet": ("Un nombre propio", "Pusiste nombre a una compañera.", "A name of its own", "You named a companion."),
 "say_your_name": ("Encantados", "Le dijiste a GOMV cómo llamarte.", "Nice to meet you", "You told GOMV what to call you."),
 "streak_2": ("Dos meses seguidos", "Registraste aportaciones dos meses seguidos.", "Two months in a row", "You logged contributions two months running."),
 "streak_3": ("Tres meses seguidos", "Tres meses seguidos con alguna aportación.", "Three months in a row", "Three months running with a contribution."),
 "streak_6": ("Medio año constante", "Seis meses seguidos de seguimiento.", "Half a year steady", "Six months running."),
 "streak_12": ("Un año constante", "Doce meses seguidos de seguimiento.", "A steady year", "Twelve months running."),
 "streak_24": ("Dos años de constancia", "Veinticuatro meses seguidos. Los descansos no restan.", "Two steady years", "Twenty-four months running. Breaks never count against you."),
 "contribs_10": ("Diez registros", "Anotaste 10 aportaciones.", "Ten entries", "You logged 10 contributions."),
 "contribs_50": ("Cincuenta registros", "Anotaste 50 aportaciones.", "Fifty entries", "You logged 50 contributions."),
 "contribs_100": ("Cien registros", "Anotaste 100 aportaciones.", "A hundred entries", "You logged 100 contributions."),
 "days_30": ("Treinta días con actividad", "Registraste aportaciones en 30 días distintos.", "Thirty active days", "You logged contributions on 30 different days."),
 "goal_25": ("Primer cuarto", "Un objetivo llegó al 25 por ciento.", "First quarter", "A goal reached 25 percent."),
 "goal_50": ("Mitad del camino", "Un objetivo llegó al 50 por ciento.", "Halfway there", "A goal reached 50 percent."),
 "goal_75": ("Recta final", "Un objetivo llegó al 75 por ciento.", "Home stretch", "A goal reached 75 percent."),
 "goal_done": ("Objetivo cumplido", "Completaste un objetivo.", "Goal complete", "You completed a goal."),
 "goals_done_3": ("Tres objetivos cumplidos", "Completaste tres objetivos.", "Three goals complete", "You completed three goals."),
 "goals_done_5": ("Cinco objetivos cumplidos", "Completaste cinco objetivos.", "Five goals complete", "You completed five goals."),
 "extra_contribution": ("Un extra", "Registraste una aportación extra.", "An extra", "You logged an extra contribution."),
 "note_added": ("Con nota", "Añadiste una nota a una aportación.", "With a note", "You added a note to a contribution."),
 "early_bird": ("A principios de mes", "Registraste una aportación en los 10 primeros días del mes.", "Early in the month", "You logged a contribution in the first 10 days of a month."),
 "three_in_a_month": ("Tres en un mes", "Tres aportaciones en el mismo mes.", "Three in a month", "Three contributions in the same month."),
 "two_goals": ("Dos objetivos", "Tienes dos objetivos a la vez.", "Two goals", "You have two goals at once."),
 "own_icon": ("Con estilo propio", "Elegiste un icono para un objetivo.", "Your own style", "You picked an icon for a goal."),
 "describe_goal": ("Con descripción", "Describiste un objetivo con tus palabras.", "In your own words", "You described a goal in your own words."),
 "three_categories": ("Tres categorías", "Tienes objetivos en tres categorías distintas.", "Three categories", "You have goals in three different categories."),
 "add_friend": ("Primer amigo", "Añadiste la tarjeta de un amigo.", "First friend", "You added a friend's card."),
 "custom_milestones": ("Hitos a tu medida", "Personalizaste los hitos de un objetivo.", "Milestones your way", "You customised a goal's milestones."),
 "collect_5": ("Cinco descubiertas", "Descubriste 5 criaturas.", "Five discovered", "You discovered 5 creatures."),
 "collect_15": ("Quince descubiertas", "Descubriste 15 criaturas.", "Fifteen discovered", "You discovered 15 creatures."),
 "collect_40": ("Cuarenta descubiertas", "Descubriste 40 criaturas.", "Forty discovered", "You discovered 40 creatures."),
 "collect_80": ("Ochenta descubiertas", "Descubriste 80 criaturas.", "Eighty discovered", "You discovered 80 creatures."),
 "collect_120": ("Colección completa", "Descubriste las 120 formas.", "Complete collection", "You discovered all 120 forms."),
 "first_scout": ("Primera evolución", "Una compañera evolucionó a Vigía.", "First evolution", "A companion evolved into a Scout."),
 "first_guardian": ("Primer Guardián", "Una compañera llegó a su forma final.", "First Guardian", "A companion reached its final form."),
 "family_complete": ("Familia completa", "Descubriste las tres formas de una familia.", "Family complete", "You discovered all three forms of a family."),
 "guardians_3": ("Tres Guardianes", "Tres criaturas en su forma final.", "Three Guardians", "Three creatures in their final form."),
 "families_complete_5": ("Cinco familias completas", "Completaste cinco familias.", "Five families complete", "You completed five families."),
 "challenge_accepted": ("Reto aceptado", "Aceptaste un reto voluntario.", "Challenge accepted", "You accepted a voluntary challenge."),
 "challenge_done": ("Reto cumplido", "Cumpliste un reto.", "Challenge done", "You completed a challenge."),
 "challenges_done_3": ("Tres retos", "Cumpliste tres retos.", "Three challenges", "You completed three challenges."),
 "challenges_done_10": ("Diez retos", "Cumpliste diez retos.", "Ten challenges", "You completed ten challenges."),
 "level_3": ("Nivel 3", "Llegaste al nivel 3.", "Level 3", "You reached level 3."),
 "level_5": ("Nivel 5", "Llegaste al nivel 5.", "Level 5", "You reached level 5."),
 "level_8": ("Nivel máximo", "Llegaste al nivel 8.", "Top level", "You reached level 8."),
 "rest_is_progress": ("Descansar también es avanzar", "Pausaste un objetivo. Sin penalización.", "Rest is progress too", "You paused a goal. No penalty."),
 "year_together": ("Un año juntos", "Pasó un año desde tu primera aportación.", "A year together", "A year has passed since your first contribution."),
 "leap_day": ("Día extra", "Registraste una aportación un 29 de febrero.", "Bonus day", "You logged a contribution on a leap day."),
 "new_year": ("Año nuevo, hábito nuevo", "Registraste una aportación un 1 de enero.", "New year, new habit", "You logged a contribution on January 1st."),
 "comeback": ("Siempre se puede volver", "Volviste tras al menos un mes sin registrar.", "You can always come back", "You came back after at least a month without entries."),
 "tidy_up": ("Orden", "Archivaste un objetivo.", "Tidy up", "You archived a goal."),
 "first_milestone": ("Primer hito", "Un objetivo alcanzó su primer hito del 5 por ciento.", "First Milestone", "A goal reached its first 5 percent milestone."),
 "discipline": ("Disciplina", "25 aportaciones repartidas en al menos tres meses distintos.", "Discipline", "25 contributions spread over at least three different months."),
 "achievement": ("Logro", "Completaste dos objetivos.", "Achievement", "You completed two goals."),
 "growth": ("Crecimiento", "Seis meses distintos con seguimiento.", "Growth", "Six different months of tracking."),
 "consistency": ("Constancia", "Cuatro meses seguidos y al menos 12 aportaciones.", "Consistency", "Four months running and at least 12 contributions."),
 "prestige": ("Prestigio", "Nivel máximo, tres objetivos cumplidos y doce meses seguidos.", "Prestige", "Top level, three goals complete and twelve months running."),
}
CATS = {
 "FIRST_STEPS": ("Primeros pasos", "First steps"), "CONSISTENCY": ("Constancia", "Consistency"),
 "DISCIPLINE": ("Disciplina", "Discipline"), "BIG_GOALS": ("Grandes objetivos", "Big goals"),
 "SMALL_WINS": ("Pequeñas victorias", "Small wins"), "EXPLORATION": ("Exploración", "Exploration"),
 "COLLECTING": ("Coleccionismo", "Collecting"), "EVOLUTION": ("Evolución", "Evolution"),
 "SPECIAL_CHALLENGES": ("Retos especiales", "Special challenges"), "PERSONAL_MILESTONES": ("Hitos personales", "Personal milestones"),
 "SECRET": ("Secretos", "Secrets"),
}
TCATS = {
 "FIRST_STEPS": ("Primeros pasos", "First steps"), "CONSISTENCY": ("Constancia", "Consistency"), "DISCIPLINE": ("Disciplina", "Discipline"),
 "GOALS": ("Objetivos", "Goals"), "GROWTH": ("Crecimiento", "Growth"), "PLANNING": ("Planificación", "Planning"),
 "SPECIAL_COLLECTIONS": ("Colecciones especiales", "Special collections"), "MONTHLY_CHALLENGES": ("Desafíos mensuales", "Monthly challenges"),
}
METALS = {"GRAPHITE": ("Grafito", "Graphite"), "SILVER": ("Plata", "Silver"), "GOLD": ("Oro", "Gold"), "PLATINUM": ("Platino", "Platinum")}
RARITY = {"COMMON": ("Común", "Common"), "UNCOMMON": ("Poco común", "Uncommon"), "RARE": ("Raro", "Rare"),
          "EPIC": ("Épico", "Epic"), "LEGENDARY": ("Legendario", "Legendary")}
SLOTS = {"THEME": ("Temas", "Themes"), "FRAME": ("Marcos", "Frames"), "SCENE": ("Escenarios", "Scenes"),
         "EFFECT": ("Efectos", "Effects"), "ACCESSORY": ("Accesorios", "Accessories")}
REW = {
 "theme_aurora": ("Tema Aurora", "Aurora theme"), "theme_graphite": ("Tema Grafito", "Graphite theme"), "theme_dusk": ("Tema Crepúsculo", "Dusk theme"),
 "frame_thin": ("Marco fino", "Thin frame"), "frame_double": ("Marco doble", "Double frame"), "frame_emerald": ("Marco esmeralda", "Emerald frame"), "frame_halo": ("Marco halo", "Halo frame"),
 "scene_meadow": ("Escenario pradera", "Meadow scene"), "scene_night": ("Escenario noche", "Night scene"), "scene_dunes": ("Escenario dunas", "Dunes scene"),
 "scene_reef": ("Escenario arrecife", "Reef scene"), "scene_peak": ("Escenario cumbre", "Peak scene"), "scene_aurora": ("Escenario aurora", "Aurora scene"),
 "fx_soft_confetti": ("Confeti suave", "Soft confetti"), "fx_sparkle": ("Destellos", "Sparkles"), "fx_glow": ("Resplandor", "Glow"),
 "acc_scarf": ("Bufanda", "Scarf"), "acc_glasses": ("Gafas", "Glasses"), "acc_hat": ("Sombrero", "Hat"), "acc_cape": ("Capa", "Cape"), "acc_crown": ("Corona", "Crown"),
}
UI = {  # claves de interfaz nuevas (es, en)
 "tab_goals": ("Objetivos", "Goals"), "tab_insights": ("Análisis", "Insights"), "tab_collection": ("Colección", "Collection"), "tab_profile": ("Perfil", "Profile"),
 "goals_title": ("Objetivos", "Goals"), "goals_filter_active": ("Activos", "Active"), "goals_filter_completed": ("Completados", "Completed"),
 "goals_filter_paused": ("Pausados", "Paused"), "goals_filter_archived": ("Archivados", "Archived"), "goals_filter_all_categories": ("Todas", "All"),
 "goals_sort_priority": ("Prioridad", "Priority"), "goals_sort_progress": ("Progreso", "Progress"), "goals_sort_name": ("Nombre", "Name"),
 "goals_empty": ("No hay objetivos en esta vista.", "No goals in this view."), "goals_near_done": ("Próximos a completarse", "Almost there"),
 "goal_edit_details": ("Detalles", "Details"), "goal_archive": ("Archivar", "Archive"), "goal_unarchive": ("Desarchivar", "Unarchive"),
 "goal_details_title": ("Detalles del objetivo", "Goal details"), "goal_details_description": ("Descripción", "Description"),
 "goal_details_notes": ("Notas", "Notes"), "goal_details_priority": ("Prioridad", "Priority"), "goal_details_category": ("Categoría", "Category"),
 "goal_details_save": ("Guardar", "Save"),
 "priority_low": ("Baja", "Low"), "priority_normal": ("Normal", "Normal"), "priority_high": ("Alta", "High"),
 "category_tech": ("Tecnología", "Technology"), "category_travel": ("Viajes", "Travel"), "category_studies": ("Estudios", "Studies"),
 "category_housing": ("Vivienda", "Housing"), "category_emergency": ("Emergencias", "Emergencies"), "category_transport": ("Transporte", "Transport"),
 "category_health": ("Salud y bienestar", "Health and wellbeing"), "category_leisure": ("Ocio", "Leisure"), "category_family": ("Familia", "Family"),
 "category_personal": ("Proyectos personales", "Personal projects"), "category_other": ("Otros", "Other"),
 "insights_title": ("Análisis", "Insights"), "insights_empty": ("Aún no hay aportaciones registradas.", "No contributions logged yet."),
 "insights_monthly": ("Aportado cada mes", "Logged each month"), "insights_yearly": ("Por año", "By year"),
 "insights_plan_vs_actual": ("Plan y progreso real", "Plan vs. actual"), "insights_planned": ("Previsto hasta hoy: %1$s", "Planned to date: %1$s"),
 "insights_actual": ("Registrado: %1$s", "Logged: %1$s"), "insights_ahead": ("Por delante del plan: %1$s", "Ahead of plan: %1$s"),
 "insights_behind": ("Por detrás del plan: %1$s. Puedes reajustar el plan cuando quieras.", "Behind plan: %1$s. You can adjust the plan whenever you like."),
 "insights_on_plan": ("Justo en el plan.", "Right on plan."),
 "insights_trend_up": ("Tendencia: al alza frente a los 3 meses anteriores.", "Trend: up versus the previous 3 months."),
 "insights_trend_flat": ("Tendencia: estable frente a los 3 meses anteriores.", "Trend: steady versus the previous 3 months."),
 "insights_trend_down": ("Tendencia: a la baja frente a los 3 meses anteriores.", "Trend: down versus the previous 3 months."),
 "insights_trend_none": ("Tendencia: aún no hay datos suficientes.", "Trend: not enough data yet."),
 "insights_milestones": ("Hitos conseguidos", "Milestones reached"),
 "insights_note": ("Cifras registradas por ti; no son un saldo bancario. Cada moneda se muestra por separado, sin conversión.", "Figures you logged yourself; not a bank balance. Each currency is shown separately, with no conversion."),
 "profile_title": ("Perfil", "Profile"), "profile_progress_center": ("Centro de progreso", "Progress Center"),
 "profile_financial": ("Progreso financiero", "Financial progress"), "profile_consistency": ("Constancia", "Consistency"),
 "profile_personal": ("Progreso personal", "Personal progress"), "profile_collection": ("Colección", "Collection"),
 "profile_registered_note": ("Importes registrados por ti, no saldo verificado.", "Amounts you logged, not a verified balance."),
 "profile_virtual_points": ("Puntos virtuales: %1$d", "Virtual points: %1$d"),
 "profile_virtual_note": ("Los puntos son virtuales: no son dinero ni se pueden retirar.", "Points are virtual: they are not money and cannot be withdrawn."),
 "profile_completed_goals": ("Objetivos completados: %1$d", "Completed goals: %1$d"), "profile_milestones": ("Hitos alcanzados: %1$d", "Milestones reached: %1$d"),
 "profile_active_days": ("Días con actividad: %1$d", "Active days: %1$d"), "profile_weeks": ("Semanas con seguimiento: %1$d", "Weeks tracked: %1$d"),
 "profile_months": ("Meses con seguimiento: %1$d", "Months tracked: %1$d"), "profile_streak": ("Racha: %1$d (mejor: %2$d)", "Streak: %1$d (best: %2$d)"),
 "profile_challenges": ("Retos completados: %1$d", "Challenges completed: %1$d"),
 "profile_categories": ("Categorías exploradas: %1$d", "Categories explored: %1$d"), "profile_achievements": ("Logros: %1$d de %2$d", "Achievements: %1$d of %2$d"),
 "profile_forms": ("Formas descubiertas: %1$d de %2$d", "Forms discovered: %1$d of %2$d"), "profile_families": ("Familias completas: %1$d de %2$d", "Families complete: %1$d of %2$d"),
 "profile_evolved": ("Evoluciones descubiertas: %1$d", "Evolutions discovered: %1$d"),
 "profile_link_achievements": ("Logros", "Achievements"), "profile_link_levels": ("Nivel y retos", "Level and challenges"),
 "profile_link_rewards": ("Tienda de recompensas", "Reward store"), "profile_link_friends": ("Amigos", "Friends"), "profile_link_settings": ("Ajustes y seguridad", "Settings and security"),
 "catalog_title": ("Logros", "Achievements"), "catalog_locked": ("Bloqueado", "Locked"), "catalog_secret": ("Logro secreto", "Secret achievement"),
 "catalog_unlocked_on": ("Conseguido el %1$s", "Unlocked on %1$s"), "catalog_count": ("%1$d de %2$d conseguidos", "%1$d of %2$d unlocked"),
 "rewards_title": ("Tienda de recompensas", "Reward store"), "rewards_balance": ("Saldo: %1$d puntos", "Balance: %1$d points"),
 "rewards_note": ("Solo elementos cosméticos. Sin azar ni compras con dinero real.", "Cosmetic items only. No chance, no real-money purchases."),
 "rewards_cost": ("%1$d puntos", "%1$d points"), "rewards_buy": ("Canjear", "Redeem"), "rewards_owned": ("Tuyo", "Owned"),
 "rewards_equip": ("Equipar", "Equip"), "rewards_unequip": ("Quitar", "Remove"), "rewards_equipped": ("Equipado", "Equipped"),
 "rewards_confirm_title": ("¿Canjear?", "Redeem?"), "rewards_confirm_body": ("Se descontarán %1$d puntos virtuales.", "%1$d virtual points will be deducted."),
 "rewards_not_enough": ("No tienes puntos suficientes.", "Not enough points."), "rewards_history": ("Historial de canjes", "Redemption history"),
 "rewards_history_empty": ("Aún no has canjeado nada.", "Nothing redeemed yet."),

 "collection_title": ("Colección", "Collection"), "collection_progress": ("%1$d de %2$d trofeos", "%1$d of %2$d trophies"),
 "collection_flagships": ("Trofeos insignia", "Flagship trophies"), "trophy_locked": ("Por conseguir", "To be earned"),
 "trophy_unlock_title": ("Trofeo desbloqueado", "Trophy unlocked"), "trophy_continue": ("Continuar", "Continue"),
 "trophy_metal": ("Acabado: %1$s", "Finish: %1$s"), "trophy_secret_desc": ("Se revela al conseguirlo.", "Revealed once earned."),
 "profile_link_creatures": ("Criaturas", "Creatures"),
 "profile_xp": ("Experiencia: %1$d XP", "Experience: %1$d XP"),
 "profile_xp_note": ("La experiencia refleja tu constancia. No es dinero ni se puede retirar.", "Experience reflects your consistency. It is not money and cannot be withdrawn."),
 "settings_feedback": ("Sonido y vibración", "Sound and haptics"), "settings_sound": ("Sonidos", "Sounds"), "settings_haptics": ("Vibración", "Vibration"),
 "settings_reduced_motion": ("Reducir movimiento", "Reduce motion"),
 "settings_feedback_note": ("Los sonidos respetan el modo silencio del móvil. Reducir movimiento acorta las animaciones.", "Sounds respect your phone's silent mode. Reduce motion shortens animations."),
 "milestone_reached": ("¡Hito alcanzado: %1$d %%!", "Milestone reached: %1$d%%!"),
}

def ids_in_kotlin():
    k = (root/"core/src/main/kotlin/es/ahorra/core/AchievementCatalog.kt").read_text(encoding="utf-8")
    r = (root/"core/src/main/kotlin/es/ahorra/core/Rewards.kt").read_text(encoding="utf-8")
    return re.findall(r'\ba\("([a-z_0-9]+)"', k), re.findall(r'RewardItem\("([a-z_0-9]+)"', r), re.findall(r'RewardItem\("([a-z_0-9]+)", RewardSlot\.(\w+), (\d+)\)', r), re.findall(r'a\("([a-z_0-9]+)", cat\("(\w+)"\), AchievementRarity\.(\w+)(, secret = true)?', k)

def main():
    a_ids, r_ids, r_full, a_full = ids_in_kotlin()
    bad = []
    if set(a_ids) != set(ACH): bad.append(f"logros: núcleo-tabla = {set(a_ids) ^ set(ACH)}")
    if set(r_ids) != set(REW): bad.append(f"recompensas: núcleo-tabla = {set(r_ids) ^ set(REW)}")
    if bad: print("\n".join(bad)); sys.exit(1)
    def xml(idx):
        out = ['<?xml version="1.0" encoding="utf-8"?>', "<!-- GENERADO por tools/gen_v2_text.py. No editar a mano. -->", "<resources>"]
        def s(name, text): out.append(f'    <string name="{name}">{escape(text).replace(chr(39), chr(92)+chr(39))}</string>')
        for k, v in ACH.items(): s(f"ach2_{k}_title", v[idx*2]); s(f"ach2_{k}_desc", v[idx*2+1])
        for k, v in CATS.items(): s(f"achcat_{k.lower()}", v[idx])
        for k, v in RARITY.items(): s(f"achrar_{k.lower()}", v[idx])
        for k, v in TCATS.items(): s(f"tcat_{k.lower()}", v[idx])
        for k, v in METALS.items(): s(f"metal_{k.lower()}", v[idx])
        for k, v in SLOTS.items(): s(f"slot_{k.lower()}", v[idx])
        for k, v in REW.items(): s(f"reward_{k}", v[idx])
        for k, v in UI.items(): s(k, v[idx])
        out.append("</resources>"); return "\n".join(out) + "\n"
    (root/"app/src/main/res/values/strings_v2.xml").write_text(xml(0), encoding="utf-8")
    (root/"app/src/main/res/values-en/strings_v2.xml").write_text(xml(1), encoding="utf-8")
    kt = ["// GENERADO por tools/gen_v2_text.py. No editar a mano.", "package es.ahorra.app.ui", "",
          "import androidx.annotation.StringRes", "import es.ahorra.app.R", "import es.ahorra.core.AchievementCategory",
          "import es.ahorra.core.AchievementRarity", "import es.ahorra.core.GoalCategory", "import es.ahorra.core.GoalPriority", "import es.ahorra.core.RewardSlot", "import es.ahorra.core.TrophyCategory", "import es.ahorra.core.Metal", ""]
    def fn(name, recv, keys, fmt, default_ok=False):
        kt.append("@StringRes")
        kt.append(f"fun {recv}.{name}(): Int = when (this) {{")
        for k in keys: kt.append(f"    {recv}.{k.upper() if recv!='String' else k} -> R.string.{fmt.format(k.lower())}")
        kt.append("}\n")
    fn("labelRes", "AchievementCategory", CATS.keys(), "achcat_{}")
    fn("labelRes", "AchievementRarity", RARITY.keys(), "achrar_{}")
    fn("labelRes", "RewardSlot", SLOTS.keys(), "slot_{}")
    fn("labelRes", "TrophyCategory", TCATS.keys(), "tcat_{}")
    fn("labelRes", "Metal", METALS.keys(), "metal_{}")
    fn("labelRes", "GoalCategory", [k for k in ["TECH","TRAVEL","STUDIES","HOUSING","EMERGENCY","TRANSPORT","HEALTH","LEISURE","FAMILY","PERSONAL","OTHER"]], "category_{}")
    kt.append("@StringRes\nfun GoalPriority.labelRes(): Int = when (this) {\n    GoalPriority.LOW -> R.string.priority_low\n    GoalPriority.NORMAL -> R.string.priority_normal\n    GoalPriority.HIGH -> R.string.priority_high\n}\n")
    kt.append("/** Título de un logro del catálogo v2 (0 si el id no existe). */\n@StringRes\nfun achievementTitleRes(id: String): Int = when (id) {")
    for k in ACH: kt.append(f'    "{k}" -> R.string.ach2_{k}_title')
    kt.append("    else -> 0\n}\n")
    kt.append("@StringRes\nfun achievementDescRes(id: String): Int = when (id) {")
    for k in ACH: kt.append(f'    "{k}" -> R.string.ach2_{k}_desc')
    kt.append("    else -> 0\n}\n")
    kt.append("@androidx.annotation.DrawableRes\nfun trophyDrawableRes(id: String): Int = when (id) {")
    for k in ACH: kt.append(f'    "{k}" -> R.drawable.trophy_{k}')
    kt.append("    else -> 0\n}\n")
    kt.append("@StringRes\nfun rewardNameRes(id: String): Int = when (id) {")
    for k in REW: kt.append(f'    "{k}" -> R.string.reward_{k}')
    kt.append("    else -> 0\n}")
    (root/"app/src/main/kotlin/es/ahorra/app/ui/GeneratedText.kt").write_text("\n".join(kt) + "\n", encoding="utf-8")
    # Documentación
    pts = {"COMMON":10,"UNCOMMON":20,"RARE":40,"EPIC":80,"LEGENDARY":150}
    d = ["# Catálogo de logros GOMV (v2)", "", f"{len(ACH)} logros en 11 categorías internas (agrupadas en 8 categorías visibles, ver `Trophies.kt`). Generado por `tools/gen_v2_text.py`; las condiciones están en `core/.../AchievementCatalog.kt` y se prueban en `GomvV2Test`.",
         "Reglas: ninguna condición exige una cantidad de dinero concreta, ninguna penaliza descansos y ninguna depende de una compra. Los secretos no se muestran hasta desbloquearlos.", ""]
    by = {}
    for i, c, r, sec in a_full: by.setdefault(c, []).append((i, r, bool(sec)))
    for c in CATS:
        d += [f"## {CATS[c][0]}", "", "| Id | Nombre | Condición | Rareza | Puntos |", "|---|---|---|---|---|"]
        for i, r, sec in by.get(c, []): d.append(f"| `{i}` | {ACH[i][0]}{' (secreto)' if sec else ''} | {ACH[i][1]} | {RARITY[r][0]} | {pts[r]} |")
        d.append("")
    (root/"docs/ACHIEVEMENT_CATALOG.md").write_text("\n".join(d), encoding="utf-8")
    w = ["# Catálogo de recompensas GOMV (v2)", "", "Elementos puramente cosméticos canjeables con puntos virtuales (no son dinero, no se retiran, no se compran con dinero real). Sin azar ni cajas de botín.", "",
         "| Id | Nombre | Tipo | Coste (puntos) |", "|---|---|---|---|"]
    for i, s, c in r_full: w.append(f"| `{i}` | {REW[i][0]} | {SLOTS[s][0]} | {c} |")
    (root/"docs/REWARD_CATALOG.md").write_text("\n".join(w) + "\n", encoding="utf-8")
    print(f"OK: {len(ACH)} logros, {len(REW)} recompensas, {len(UI)} textos de interfaz")
main()
