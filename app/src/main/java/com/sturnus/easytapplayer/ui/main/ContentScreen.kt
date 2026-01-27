/*****************************************************
 *
 * ContentScreen.kt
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

import com.sturnus.easytapplayer.R


///// Class Declaration /////

/*****************************************************
 *
 * Defines the content screens
 *
 *****************************************************/
enum class ContentScreen ( val titleResourceId: Int, val canNavigateBack : Boolean, val canGoToSetup : Boolean ){

    Home   ( R.string.content_screen_title_home,  canNavigateBack = false, canGoToSetup = true ),
    Setup  ( R.string.content_screen_title_setup, canNavigateBack = true, canGoToSetup = false )
    ;


    ////////// Companion Object //////////

//    companion object {
//
//        const val LOG_TAG : String = "ContentScreen"
//    }


    ////////// Properties //////////


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * ...
     *
     *****************************************************/

}