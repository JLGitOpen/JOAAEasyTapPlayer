/*****************************************************
 *
 * MainViewModel.kt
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

package com.sturnus.easytapplayer.ui.main


///// Import(s) /////

import javax.inject.Inject

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

import androidx.lifecycle.ViewModel

import dagger.hilt.android.lifecycle.HiltViewModel


///// Constants /////


///// Class Declaration /////

/*****************************************************
 *
 * The view model for the main screen
 *
 *****************************************************/
@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {


    ////////// Companion Object //////////

    companion object {

        const val LOG_TAG = "MainViewModel"
    }


    ////////// Properties //////////

    private val _mainUIState = MutableStateFlow( value = MainUIState( contentScreen = ContentScreen.Home ) )

    val mainUIState : StateFlow<MainUIState> = _mainUIState.asStateFlow()


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Navigates back from the Set-up to the Home screen
     *
     *****************************************************/
    private fun navigateBack() {

        if ( _mainUIState.value.contentScreen == ContentScreen.Setup ) {

            _mainUIState.update { appUIState ->
                appUIState.copy( contentScreen = ContentScreen.Home )
            }
        }
    }


    /*****************************************************
     *
     * Called when the navigate up button (on the top app bar)
     * is clicked. This should only be called from the set-up
     * screen.
     *
     *****************************************************/
    fun onNavigateUpClicked() = navigateBack()


    /*****************************************************
     *
     * Called when the back navigation button is clicked. This
     * should only be called from the set-up screen.
     *
     *****************************************************/
    fun onNavigateBackClicked() = navigateBack()


    /*****************************************************
     *
     * Called when the set-up button (on the top app bar)
     * is clicked.
     *
     *****************************************************/
    fun onSetupClicked() {

        _mainUIState.update { appUIState ->
            appUIState.copy( contentScreen = ContentScreen.Setup )
        }
    }

}