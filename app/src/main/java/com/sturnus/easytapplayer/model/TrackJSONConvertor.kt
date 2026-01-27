/*****************************************************
 *
 * TrackJSONConvertor.kt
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

package com.sturnus.easytapplayer.model


///// Import(s) /////

import android.util.Log
import android.util.SparseArray
import androidx.core.util.forEach

import org.json.JSONObject

import com.sturnus.easytapplayer.model.data.Track


///// Class Declaration /////

/*****************************************************
 *
 * Converts tracks to and from JSON
 *
 *****************************************************/
object TrackJSONConvertor {


    ////////// Companion Object //////////

    const val LOG_TAG                    = "TrackJSONConvertor"

    const val JSON_KEY_INDEX             = "index"
    const val JSON_KEY_TITLE             = "title"
    const val JSON_KEY_ARTIST            = "artist"
    const val JSON_KEY_FILE_NAME         = "fileName"
    const val JSON_KEY_VOLUME_MULTIPLIER = "volumeMultiplier"


    ////////// Properties //////////


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Converts a track into its JSON representation
     *
     *****************************************************/
    fun trackJSONStringFrom( trackIndex: Int, track: Track ) =

        // Create a JSON object and populate it, then convert into a string.

        JSONObject().apply {
            put( JSON_KEY_INDEX, trackIndex )
            put( JSON_KEY_TITLE, track.title )
            put( JSON_KEY_ARTIST, track.artist )
            put( JSON_KEY_FILE_NAME, track.fileName )
            put( JSON_KEY_VOLUME_MULTIPLIER, track.volumeMultiplier.toDouble() )
        }.toString()


    /*****************************************************
     *
     * Converts a track sparse array into a set of JSON string
     * representations.
     *
     *****************************************************/
    fun trackJSONStringSetFrom( trackSparseArray: SparseArray<Track> ) =

        HashSet<String>().also { trackJSONStringSet ->

            trackSparseArray.forEach { trackIndex, track ->

                trackJSONStringSet.add( trackJSONStringFrom( trackIndex, track ) )
            }
        }


    /*****************************************************
     *
     * Converts a JSON string into an index / track pair
     *
     *****************************************************/
    fun indexTrackPairOrNullFrom( trackJSONString: String ) : Pair<Int, Track>? =

        try {

            val trackJSONObject       = JSONObject( trackJSONString )

            val trackIndex            = trackJSONObject.getInt( JSON_KEY_INDEX )
            val trackTitle            = trackJSONObject.getString( JSON_KEY_TITLE )
            val trackArtist           = trackJSONObject.getString( JSON_KEY_ARTIST )
            val trackFileName         = trackJSONObject.getString( JSON_KEY_FILE_NAME )
            val trackVolumeMultiplier = trackJSONObject.getDouble( JSON_KEY_VOLUME_MULTIPLIER ).toFloat()

            val track = Track( trackTitle, trackArtist, trackFileName, trackVolumeMultiplier )

            Pair( trackIndex, track )

        } catch ( throwable: Throwable ) {

            Log.e( LOG_TAG, "Unable to decode track JSON : trackJSONString", throwable )

            null
        }


    /*****************************************************
     *
     * Converts a set of JSON strings into tracks
     *
     *****************************************************/
    fun trackSparseArrayFrom( trackJSONStringSet: Set<String> ) =

        SparseArray<Track>().also { trackSparseArray ->

            // Go through every (JSON) string in the set, and try and convert them to tracks.

            for ( trackJSONString in trackJSONStringSet ) {

                indexTrackPairOrNullFrom( trackJSONString )?.let { ( trackIndex, track ) ->

                    // Add the track to the sparse array at the appropriate index. We need to use an index because the tracks are stored in shared preferences as a string set,
                    // which is un-ordered.
                    trackSparseArray.put( trackIndex, track )
                }
            }
        }

}


///// Composable Function(s) /////

