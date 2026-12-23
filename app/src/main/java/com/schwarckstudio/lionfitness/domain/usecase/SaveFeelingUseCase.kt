package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.domain.logic.FeelingDraft
import com.schwarckstudio.lionfitness.domain.logic.over
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

/** Guarda cómo le fue a la persona: de un entreno, de un ejercicio o de un día. */
class SaveFeelingUseCase @Inject constructor(private val journal: JournalDao) {
    suspend operator fun invoke(draft: FeelingDraft, told: List<JournalEntryEntity>, sessionId: String?, exerciseId: String?, day: LocalDate) {
        val change = draft.over(told, sessionId, exerciseId, day, System.currentTimeMillis()) { UUID.randomUUID().toString() }
        journal.replace(change.save, change.delete)
    }

    /** «Ya no me molesta»: un día sin molestias cierra las de antes. */
    suspend fun painIsGone() = invoke(FeelingDraft(pain = 0), emptyList(), null, null, LocalDate.now())
}
