package com.example.skillswap.ui.viewmodel

import android.content.Context
import com.example.skillswap.state.SkillSwapAppState

class SkillSwapViewModel(
    context: Context,
    val state: SkillSwapAppState = SkillSwapAppState(context)
) {
    val user get() = state.user
    val loading get() = state.loading
    val message get() = state.message
    val skills get() = state.skills
    val requests get() = state.requests
    val categories get() = state.categories
    val sessions get() = state.sessions
    val progress get() = state.progress
    val notifications get() = state.notifications
    val users get() = state.users
    val bookmarks get() = state.bookmarks
}
