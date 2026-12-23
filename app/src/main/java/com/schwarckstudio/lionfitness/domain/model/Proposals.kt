package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.domain.logic.CoachFacts
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.CoachWish
import com.schwarckstudio.lionfitness.domain.logic.Gap
import com.schwarckstudio.lionfitness.domain.logic.ReadyRoutine
import com.schwarckstudio.lionfitness.domain.logic.RoutineDraft
import com.schwarckstudio.lionfitness.domain.logic.RoutineFocus
import com.schwarckstudio.lionfitness.domain.logic.draft
import com.schwarckstudio.lionfitness.domain.logic.gaps
import com.schwarckstudio.lionfitness.domain.logic.recommendRoutine

/** Una prearmada con los pesos de la persona. [savedAs]: la suya, si ya la guardó. */
data class ReadyItem(val routine: ReadyRoutine, val draft: RoutineDraft, val look: RoutineLook, val savedAs: String? = null)

/** Las que vienen con la app. Vacío mientras no llegue el catálogo. */
fun readyItems(facts: CoachFacts, rules: CoachRules, mine: Collection<RoutineLook>): List<ReadyItem> = ReadyRoutine.entries.mapNotNull { routine ->
    val draft = routine.draft(facts, rules.load) ?: return@mapNotNull null
    val ids = draft.exercises.map { it.exercise.id }
    ReadyItem(routine, draft, draft.toLook(routine.name), mine.find { look -> look.exercises.map { it.exerciseId } == ids }?.id)
}

/** Una rutina que aún no está guardada, hecha para lo que falta esta semana. */
data class Suggestion(val draft: RoutineDraft, val look: RoutineLook, val gaps: List<Gap>)

/** Null si no hay nada por debajo de su meta, o si aún no se ha entrenado: sin saber nada de la persona no se puede decir que algo le conviene. */
fun suggestionFor(facts: CoachFacts, wish: CoachWish, rules: CoachRules, seen: Set<String> = emptySet()): Suggestion? {
    if (!rules.enabled || !rules.routines || facts.reports.isEmpty()) return null
    val asked = wish.copy(focus = RoutineFocus.Needed, muscle = null)
    // Cuando ya se han visto todas, se vuelve a empezar
    val plan = recommendRoutine(facts, asked, rules, seen) ?: recommendRoutine(facts, asked, rules) ?: return null
    return plan.gaps.takeIf { it.isNotEmpty() }?.let { Suggestion(plan.draft, plan.draft.toLook(SUGGESTION), it) }
}

/** Con qué nombre se la reconoce en una lista donde las demás llevan su id. */
const val SUGGESTION = "suggestion"
