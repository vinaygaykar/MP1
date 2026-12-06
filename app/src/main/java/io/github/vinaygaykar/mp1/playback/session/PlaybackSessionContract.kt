package io.github.vinaygaykar.mp1.playback.session

import android.os.Bundle
import androidx.media3.session.SessionCommand

/** Single source of truth for the custom protocol between app UI and [PlaybackService]. */
object PlaybackSessionContract {
    val PlayListCommand = SessionCommand("ACTION_PLAY_LIST", Bundle.EMPTY)
    val ToggleRepeatCommand = SessionCommand("ACTION_TOGGLE_REPEAT", Bundle.EMPTY)

    /** Adds the songs in [EXTRA_SONG_IDS] to the end of the queue (starts playing if the queue is empty). */
    val AddToQueueCommand = SessionCommand("ACTION_ADD_TO_QUEUE", Bundle.EMPTY)

    /** Adds the songs in [EXTRA_SONG_IDS], in order, right after the current song (starts playing if the queue is empty). */
    val PlayNextCommand = SessionCommand("ACTION_PLAY_NEXT", Bundle.EMPTY)

    val StartSleepTimerCommand = SessionCommand("ACTION_START_SLEEP_TIMER", Bundle.EMPTY)
    val CancelSleepTimerCommand = SessionCommand("ACTION_CANCEL_SLEEP_TIMER", Bundle.EMPTY)

    const val EXTRA_SONG_IDS = "song_ids"
    const val EXTRA_START_INDEX = "start_index"
    const val EXTRA_ALBUM_ID = "album_id"

    /** Unique id of one queue entry (the same song can be queued twice). Stamped by the service. */
    const val EXTRA_QUEUE_UID = "queue_uid"

    /** PlayList command: whether to switch shuffle on/off as part of starting the list. */
    const val EXTRA_SHUFFLE_MODE = "shuffle_mode"
    const val SHUFFLE_KEEP = -1
    const val SHUFFLE_OFF = 0
    const val SHUFFLE_ON = 1

    /** Sleep Timer extras */
    const val EXTRA_SLEEP_TIMER_DURATION_MS = "sleep_timer_duration_ms"
    const val EXTRA_SLEEP_TIMER_IS_END_OF_TRACK = "sleep_timer_is_end_of_track"
    const val EXTRA_SLEEP_TIMER_TRACK_COUNT = "sleep_timer_track_count"
}
