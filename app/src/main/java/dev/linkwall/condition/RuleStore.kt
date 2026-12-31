package dev.linkwall.condition

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 목록 순서가 우선순위다. 조건이 겹치면 앞에 있는(나중에 만든) 규칙이 이긴다. */
class RuleStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val _rules = MutableStateFlow(preferences.getString(KEY_RULES, null)?.let(PlayRuleJson::decode).orEmpty())
    val rules: StateFlow<List<PlayRule>> = _rules.asStateFlow()

    fun save(rule: PlayRule) = change { rules ->
        if (rules.any { it.id == rule.id }) rules.map { if (it.id == rule.id) rule else it } else listOf(rule) + rules
    }

    fun remove(ruleId: String) = change { rules -> rules.filter { it.id != ruleId } }

    /** 삭제를 취소할 때 우선순위까지 돌아오도록 원래 자리에 넣는다. */
    fun restore(rule: PlayRule, position: Int) = change { rules ->
        rules.toMutableList().apply { add(position.coerceAtMost(size), rule) }
    }

    fun removeVideo(videoName: String) = change { rules -> rules.filter { it.videoName != videoName } }

    private fun change(transform: (List<PlayRule>) -> List<PlayRule>) {
        _rules.update(transform)
        preferences.edit { putString(KEY_RULES, PlayRuleJson.encode(_rules.value)) }
    }

    private companion object {
        const val FILE_NAME = "play_rules"
        const val KEY_RULES = "rules"
    }
}
