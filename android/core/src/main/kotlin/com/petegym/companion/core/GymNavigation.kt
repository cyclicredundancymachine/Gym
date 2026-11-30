package com.petegym.companion.core

/** Selected gym is a device navigation preference, not a change to training records. */
object GymNavigation {
    fun restore(state: GymState, preferredId: String?): GymState {
        if (preferredId == null || state.gyms.none { it.id == preferredId && !it.archived } ||
            (state.draft != null && state.draft.gymId != preferredId)) return state
        return GymDomain.selectGym(state, preferredId)
    }
}
