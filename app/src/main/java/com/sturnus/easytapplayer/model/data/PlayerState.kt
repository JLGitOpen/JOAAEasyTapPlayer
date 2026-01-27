/*****************************************************
 *
 * PlayerState.kt
 *
 * Copyright (c) 2025, JL
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 *****************************************************/

///// Package Declaration /////

package com.sturnus.easytapplayer.model.data


///// Import(s) /////



///// Class Declaration /////

/*****************************************************
 *
 * Contains the current state of the player
 *
 *****************************************************/
data class PlayerState (
    val currentlyPlayingTrack                 : Track?                = null,
    val currentTrackProgressFraction          : Float                 = 0f,
    val trackLastCompletedUTCMillisByFileName : HashMap<String, Long> = HashMap()
) {


    ////////// Companion Object //////////

    companion object {

        //const val LOG_TAG = "PlayerState"

        const val RECENT_COMPLETION_TIMEOUT_MILLIS = 60L * 60L * 1000L  // A track is deemed to have been completed "recently" if it was in the last hour
    }


    ////////// Properties //////////



    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * ...
     *
     *****************************************************/

}


///// Extension Functions /////

/*****************************************************
 *
 * Returns true if the supplied track is the track that
 * is currently playing.
 *
 *****************************************************/
fun PlayerState?.trackIsPlaying( track : Track? ) : Boolean =
    ( this?.currentlyPlayingTrack?.matchesFileName( track ) == true )


/*****************************************************
 *
 * Returns true if the supplied track was completed
 * recently.
 *
 *****************************************************/
fun PlayerState?.trackWasCompletedRecently( track : Track? ) : Boolean {

    val currentUTCMillis                 = System.currentTimeMillis()
    val trackLastCompletedUTCMillis      = this?.trackLastCompletedUTCMillisByFileName?.get( track?.fileName ) ?: 0L
    val trackLastCompletedIntervalMillis = currentUTCMillis - trackLastCompletedUTCMillis

    return ( trackLastCompletedIntervalMillis < PlayerState.RECENT_COMPLETION_TIMEOUT_MILLIS )
}


/*****************************************************
 *
 * Returns true if any track has completed recently
 *
 *****************************************************/
val PlayerState?.aTrackWasCompletedRecently : Boolean
    get() = this?.trackLastCompletedUTCMillisByFileName?.isNotEmpty() ?: false


/*****************************************************
 *
 * Returns the current track progress fraction
 *
 *****************************************************/
fun PlayerState?.currentTrackProgressFraction() : Float =
    this?.currentTrackProgressFraction ?: 0.0f
