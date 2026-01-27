/*****************************************************
 *
 * HomeUIState.kt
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

package com.sturnus.easytapplayer.ui.home


///// Import(s) /////

import android.util.SparseArray
import com.sturnus.easytapplayer.model.data.PlayerState
import com.sturnus.easytapplayer.model.data.Track


///// Class Declaration /////


/*****************************************************
 *
 * Holds the current UI state of the Homme screen
 *
 *****************************************************/
data class HomeUIState (

    // An encouragement string
    val encouragementString : String,

    // A sparse array of tracks
    val trackSparseArray   : SparseArray<Track>,

    // The current state of the player
    val playerState        : PlayerState
)
