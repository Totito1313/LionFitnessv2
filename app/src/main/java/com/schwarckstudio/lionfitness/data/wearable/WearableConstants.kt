package com.schwarckstudio.lionfitness.data.wearable

object WearableConstants {
    /** La app del reloj dice que está con este nombre, en su `wear.xml`. */
    const val CAPABILITY_WATCH = "lionfitness_watch"

    // Paths
    const val PATH_ACTIVE_WORKOUT = "/active_workout"
    const val PATH_HEART_RATE = "/heart_rate"
    const val PATH_COMMAND = "/command"

    // Data Keys
    const val KEY_SESSION_ID = "session_id"
    const val KEY_ROUTINE_NAME = "routine_name"
    const val KEY_ELAPSED_SECONDS = "elapsed_seconds"
    const val KEY_CURRENT_HEART_RATE = "current_heart_rate"
    
    // Commands
    const val COMMAND_START = "start"
    const val COMMAND_PAUSE = "pause"
    const val COMMAND_RESUME = "resume"
    const val COMMAND_FINISH = "finish"
    const val COMMAND_KEY_ACTION = "action"
}
