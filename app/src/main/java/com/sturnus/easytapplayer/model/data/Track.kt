/*****************************************************
 *
 * Track.kt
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
 * A track that may be played
 *
 *****************************************************/
class Track (
    var title            : String,
    var artist           : String,
    var fileName         : String,
    var volumeMultiplier : Float = DEFAULT_VOLUME_MULTIPLIER
) {


    ////////// Companion Object //////////

    companion object {

        const val LOG_TAG : String          = "Track"

        const val DEFAULT_VOLUME_MULTIPLIER = 1f


        /*****************************************************
         *
         * Returns true if the track details are complete
         *
         *****************************************************/
        fun detailsAreComplete( title: String, fileName: String ) =
            title.isNotBlank() && fileName.isNotBlank()
    }


    ////////// Properties //////////


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Returns true if the file UIDs match
     *
     *****************************************************/
    fun matchesFileName( otherTrack : Track? ) : Boolean =
        fileName == otherTrack?.fileName

}


///// Extensions /////

/*****************************************************
 *
 * Returns true if the file UIDs match
 *
 *****************************************************/
val Track?.detailsAreComplete : Boolean
    get() = if ( this != null ) Track.detailsAreComplete( title, fileName ) else false
