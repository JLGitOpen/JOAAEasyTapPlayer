/*****************************************************
 *
 * SetupViewModel.kt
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

import javax.inject.Inject

import kotlin.String

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

import androidx.lifecycle.ViewModel

import dagger.hilt.android.lifecycle.HiltViewModel

import com.sturnus.easytapplayer.extension.getOrNull
import com.sturnus.easytapplayer.model.MusicPlayer
import com.sturnus.easytapplayer.model.AppDataRepository
import com.sturnus.easytapplayer.model.data.Track


///// Constants /////


///// Class Declaration /////

/*****************************************************
 *
 * The view model for the Set-up screen
 *
 *****************************************************/
@HiltViewModel
class SetupViewModel @Inject constructor(
    private val appDataRepository : AppDataRepository,
    private val musicPlayer       : MusicPlayer
) : ViewModel() {


    ////////// Companion Object //////////

    companion object {

        const val LOG_TAG : String = "SetupViewModel"
    }


    ////////// Properties //////////

    private val _setupUIState = MutableStateFlow(
        value = SetupUIState(
            encouragementString = appDataRepository.encouragementString,
            trackSparseArray    = appDataRepository.trackSparseArray
        )
    )

    val setupUIState : StateFlow<SetupUIState> = _setupUIState.asStateFlow()


    var trackBeingEditedIndex : Int? = null


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Called when the encouragement box is clicked
     *
     *****************************************************/
    fun onEncouragementClicked() {

        _setupUIState.update { previousSetupUIState ->

            previousSetupUIState.copy(
                showEditEncouragementDialog = true
            )
        }
    }


    /*****************************************************
     *
     * Ensure that the edit encouragement dialog is closed
     *
     *****************************************************/
    private fun ensureEditEncouragementDismissed() {

        _setupUIState.update { previousSetupUIState ->

            previousSetupUIState.copy( showEditEncouragementDialog = false )
        }
    }


    /*****************************************************
     *
     * Called when cancel is clicked on the edit encouragement dialog
     *
     *****************************************************/
    fun onEditEncouragementCancelClicked() {

        // Close the dialog without saving
        ensureEditEncouragementDismissed()
    }


    /*****************************************************
     *
     * Called when update is clicked on the edit encouragement dialog
     *
     *****************************************************/
    fun onEditEncouragementUpdateClicked( encouragementString : String ) {

        appDataRepository.updateEncouragement( encouragementString )

        // Save the tracks in the state and update the screen
        _setupUIState.update { previousSetupUIState ->
            previousSetupUIState.copy(
                encouragementString = encouragementString
            )
        }

        ensureEditEncouragementDismissed()
    }


    /*****************************************************
     *
     * Called when a track is clicked
     *
     *****************************************************/
    fun onTrackClicked( trackIndex : Int ) {

        // Get a list of available music files
        val availableMusicFiles = musicPlayer.getAvailableFiles()

        // Save the track being edited
        trackBeingEditedIndex = trackIndex


        // Open the edit track dialog

        _setupUIState.update { previousSetupUIState ->

            previousSetupUIState.copy(
                availableMusicFileNames = availableMusicFiles,
                showEditTrackDialog     = true,
                trackToEdit             = previousSetupUIState.trackSparseArray.getOrNull( trackIndex )
            )
        }
    }


    /*****************************************************
     *
     * Called when a track is moved (by dragging and dropping)
     *
     *****************************************************/
    fun onTrackMoved( sourceTrackIndex: Int, targetTrackIndex: Int ) {

        // Get the track repository to perform the move. It will only return a new sparse array of tracks
        // if they were actually changed.

        appDataRepository.updatedTracksOrNullAfterMove( sourceTrackIndex, targetTrackIndex )?.let { updatedTrackSparseArray ->

            // Save the tracks in the state and update the screen
            _setupUIState.update { setupUIState ->
                setupUIState.copy(
                    trackSparseArray = updatedTrackSparseArray
                )
            }
        }
    }


    /*****************************************************
     *
     * Ensure that the edit track dialog is closed
     *
     *****************************************************/
    private fun ensureEditTrackDismissed() {

        trackBeingEditedIndex = null

        _setupUIState.update { setupUIState ->

            setupUIState.copy(
                showEditTrackDialog = false,
                trackToEdit         = null )
        }
    }


    /*****************************************************
     *
     * Called when cancel is clicked on the edit track dialog
     *
     *****************************************************/
    fun onEditTrackCancelClicked() {

        // Close the edit track dialog without saving
        ensureEditTrackDismissed()
    }


    /*****************************************************
     *
     * Called when save is clicked on the edit track dialog
     *
     *****************************************************/
    fun onEditTrackSaveClicked( track: Track ) {

        trackBeingEditedIndex?.let { trackIndex ->

            appDataRepository.updatedTracksAfterSave( trackIndex, track ).let { updatedTrackSparseArray ->

                // Save the tracks in the state and update the screen
                _setupUIState.update { setupUIState ->
                    setupUIState.copy(
                        trackSparseArray = updatedTrackSparseArray
                    )
                }
            }
        }

        ensureEditTrackDismissed()
    }


    /*****************************************************
     *
     * Called when delete is clicked on the edit track dialog
     *
     *****************************************************/
    fun onEditTrackDeleteClicked() {

        trackBeingEditedIndex?.let { trackIndex ->

            appDataRepository.updatedTracksAfterDeletion( trackIndex ).let { updatedTrackSparseArray ->

                // Save the tracks in the state and update the screen
                _setupUIState.update { setupUIState ->
                    setupUIState.copy(
                        trackSparseArray = updatedTrackSparseArray
                    )
                }
            }
        }

        ensureEditTrackDismissed()
    }

}
