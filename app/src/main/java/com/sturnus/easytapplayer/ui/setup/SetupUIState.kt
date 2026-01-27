/*****************************************************
 *
 * SetupUIState.kt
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

package com.sturnus.easytapplayer.ui.setup


///// Import(s) /////

import android.util.SparseArray

import com.sturnus.easytapplayer.model.data.Track


///// Class Declaration /////

/*****************************************************
 *
 * Holds the current UI state of the Set-up screen
 *
 *****************************************************/
data class SetupUIState (

    // An encouragement string
    val encouragementString         : String,

    // A sparse array of tracks
    val trackSparseArray            : SparseArray<Track>,

    // The available music files
    val availableMusicFileNames     : Collection<String> = ArrayList(),

    // Determines whether the edit encouragment dialog is shown
    val showEditEncouragementDialog : Boolean = false,

    // Determines whether the edit track dialog is shown
    val showEditTrackDialog         : Boolean = false,

    // The track that is currently being edited
    val trackToEdit                 : Track?  = null
)