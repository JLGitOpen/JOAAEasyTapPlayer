/*****************************************************
 *
 * Template.kt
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

package com.sturnus.easytapplayer


///// Import(s) /////

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import dagger.hilt.android.AndroidEntryPoint

import com.sturnus.easytapplayer.ui.main.MainScreen
import com.sturnus.easytapplayer.ui.theme.AppTheme


///// Class Declaration /////

/*****************************************************
 *
 * The main activity for the Easy Tap Player app
 *
 *****************************************************/
@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    ////////// Companion Object //////////

    companion object {

        //const val LOG_TAG : String = "MainActivity"
    }


    ////////// Properties //////////


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Called when the activity is created
     *
     *****************************************************/
    override fun onCreate( savedInstanceState: Bundle? ) {
        super.onCreate( savedInstanceState )

        enableEdgeToEdge()

        setContent {

            AppTheme {

                MainScreen()
            }
        }
    }

}


///// Composable Function(s) /////
