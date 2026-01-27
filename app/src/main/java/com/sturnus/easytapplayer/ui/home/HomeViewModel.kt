/*****************************************************
 *
 * HomeViewModel.kt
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

import javax.inject.Inject

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import dagger.hilt.android.lifecycle.HiltViewModel

import com.sturnus.easytapplayer.model.MusicPlayer
import com.sturnus.easytapplayer.model.AppDataRepository
import com.sturnus.easytapplayer.model.data.Track


///// Constants /////


///// Class Declaration /////

/*****************************************************
 *
 * The view model for the main screen
 *
 *****************************************************/
@HiltViewModel
class HomeViewModel @Inject constructor(
    appDataRepository       : AppDataRepository,
    private val musicPlayer : MusicPlayer
) : ViewModel() {


    ////////// Companion Object //////////

    companion object {

        const val LOG_TAG : String = "HomeViewModel"
    }


    ////////// Properties //////////

    private val _homeUIState = MutableStateFlow(
        value = HomeUIState(
            encouragementString = appDataRepository.encouragementString,
            trackSparseArray    = appDataRepository.trackSparseArray,
            playerState         = musicPlayer.playerStateFlow.value
        )
    )

    val homeUIState : StateFlow<HomeUIState> = _homeUIState.asStateFlow()


    ////////// Constructor(s) //////////

    init {

        // Start collecting music player updates

        viewModelScope.launch {

            musicPlayer.playerStateFlow.collect { playerState ->

                // Whenever we get a change to the player state - update the UI state

                launch ( context = Dispatchers.Main ) {

                    _homeUIState.update { homeUIState ->
                        homeUIState.copy( playerState = playerState )
                    }
                }
            }
        }
    }


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Called when a track is clicked
     *
     *****************************************************/
    fun onTrackClicked( track: Track ) {

        musicPlayer.ensurePlaying( track )
    }


    /*****************************************************
     *
     * Called when the stop button (on the Home screen) is clicked.
     *
     *****************************************************/
    fun onStopClicked() {

        musicPlayer.ensureStopped()
    }

}
