/*****************************************************
 *
 * AppDataRepository.kt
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

import javax.inject.Inject
import javax.inject.Singleton

import android.util.SparseArray

import androidx.core.util.containsKey

import com.sturnus.easytapplayer.model.data.Track


///// Class Declaration /////

/*****************************************************
 *
 * Repository for app data: tracks and encouragement text.
 *
 *****************************************************/
@Singleton
class AppDataRepository @Inject constructor( private val preferencesProvider : PreferencesProvider ) {


    ////////// Companion Object //////////

    companion object {

        const val LOG_TAG                      = "TrackRepository"

        const val PREFERENCE_KEY_ENCOURAGEMENT = "encouragement"
        const val PREFERENCE_KEY_TRACK_SET     = "track_set"
    }


    ////////// Properties //////////

    private var _encouragementString : String? = null

    val encouragementString : String
        get() =

            // If we haven't loaded the encouragement string yet - do so before returning it

            _encouragementString ?: let {

                val encouragementString = preferencesProvider.getString( preferenceKey = PREFERENCE_KEY_ENCOURAGEMENT ).also { encouragementString ->
                    _encouragementString = encouragementString
                }

                encouragementString
            }


    val trackSparseArray : SparseArray<Track> by lazy {

        preferencesProvider.getStringSet( preferenceKey = PREFERENCE_KEY_TRACK_SET ).let { trackJSONStringSet ->

            // Convert the set of JSON strings into a sparse array of tracks and return it
            TrackJSONConvertor.trackSparseArrayFrom( trackJSONStringSet )
        }
    }


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Saves the encouragement string
     *
     *****************************************************/
    fun updateEncouragement( encouragementString : String ) {

        // Save the updated string to shared preferences
        preferencesProvider.putString( preferenceKey = PREFERENCE_KEY_ENCOURAGEMENT, stringValue = encouragementString )

        _encouragementString = encouragementString
    }


    /*****************************************************
     *
     * Saves the current tracks to preferences
     *
     *****************************************************/
    private fun saveTracks() {

        // Convert the sparse array of tracks into a set of JSON strings and then save them to shared preferences

        val trackJSONStringSet = TrackJSONConvertor.trackJSONStringSetFrom( trackSparseArray )

        preferencesProvider.putStringSet( preferenceKey = PREFERENCE_KEY_TRACK_SET, trackJSONStringSet )
    }


    /*****************************************************
     *
     * Deletes a track and returns the updated array
     *
     *****************************************************/
    fun updatedTracksAfterDeletion( trackIndex : Int ) : SparseArray<Track> {

        // Remove the requested track from memory
        trackSparseArray.remove( trackIndex )

        // Save the updated tracks to shared preferences
        saveTracks()

        // Return the updated track array
        return ( trackSparseArray )
    }


    /*****************************************************
     *
     * Saves a track and returns the updated array
     *
     *****************************************************/
    fun updatedTracksAfterSave( trackIndex : Int, track : Track ) : SparseArray<Track> {

        // Insert the track into memory
        trackSparseArray.put( trackIndex, track )

        // Save the updated tracks to shared preferences
        saveTracks()

        // Return the updated track array
        return ( trackSparseArray )
    }


    /*****************************************************
     *
     * Moves a track and returns the updated array. If no update
     * was required - returns null.
     *
     *****************************************************/
    fun updatedTracksOrNullAfterMove( sourceTrackIndex: Int, targetTrackIndex: Int ) : SparseArray<Track>? {

        // Do nothing if the track was dropped on itself
        if ( targetTrackIndex == sourceTrackIndex ) return ( null )


        // Remove the track being moved

        val movingTrack = trackSparseArray.get( sourceTrackIndex )

        trackSparseArray.remove( sourceTrackIndex )


        // Check if the target slot is already occupied

        if ( trackSparseArray.containsKey( targetTrackIndex ) ) {

            // If the track is being moved down the 'list' (i.e. to a higher index), tracks in the way get shifted up the 'list' (i.e. to a lower index) out of the way.

            if ( targetTrackIndex > sourceTrackIndex ) {

                // Find the first empty slot above (before) the target position

                var targetSlotIndex = targetTrackIndex - 1

                while ( trackSparseArray.containsKey( targetSlotIndex ) ) targetSlotIndex --


                // Move everything down by one slot

                for ( targetSlotIndex in targetSlotIndex until targetTrackIndex ) {

                    trackSparseArray.put( targetSlotIndex, trackSparseArray.get( targetSlotIndex + 1 ) )
                }
            }


            else {

                // The track is being moved up the 'list' (i.e. to a lower index); tracks in the way get shifted down the 'list' (i.e. to a higher index) out of the way.


                // Find the first empty slot below (after) the target position

                var targetSlotIndex = targetTrackIndex + 1

                while ( trackSparseArray.containsKey( targetSlotIndex ) ) targetSlotIndex ++


                // Move everything up by one slot

                for ( targetSlotIndex in targetSlotIndex downTo targetTrackIndex + 1 ) {

                    trackSparseArray.put( targetSlotIndex, trackSparseArray.get( targetSlotIndex - 1 ) )
                }
            }
        }


        // Put the track being moved in its target position
        trackSparseArray.put( targetTrackIndex, movingTrack )


        // Save the updated tracks and return them

        saveTracks()

        return ( trackSparseArray )
    }


}
