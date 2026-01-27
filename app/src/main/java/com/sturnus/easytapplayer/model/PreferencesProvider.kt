/*****************************************************
 *
 * PreferencesProvider.kt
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

import android.content.Context
import android.util.Log

import androidx.core.content.edit

import dagger.hilt.android.qualifiers.ApplicationContext


///// Class Declaration /////

/*****************************************************
 *
 * Handles access to shared preferences
 *
 *****************************************************/
@Singleton
class PreferencesProvider @Inject constructor( @param:ApplicationContext private val context : Context ) {


    ////////// Companion Object //////////

    companion object {

        const val LOG_TAG                      = "PreferencesProvider"

        const val PREFERENCES_NAME             = "EasyTapPlayer.prefs"
    }


    ////////// Properties //////////


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Saves a strings
     *
     *****************************************************/
    fun putString( preferenceKey : String, stringValue : String ) =

        try {

            context.getSharedPreferences( PREFERENCES_NAME, Context.MODE_PRIVATE )
                .edit {
                    putString( preferenceKey, stringValue )
                }

        } catch ( throwable: Throwable ) {

            Log.e( LOG_TAG, "Unable to put string", throwable )
        }


    /*****************************************************
     *
     * Saves a set of strings
     *
     *****************************************************/
    fun putStringSet(preferenceKey : String, stringSet : Set<String> ) =

        try {

            context.getSharedPreferences( PREFERENCES_NAME, Context.MODE_PRIVATE )
                .edit {
                    putStringSet( preferenceKey, stringSet )
                }

        } catch ( throwable: Throwable ) {

            Log.e( LOG_TAG, "Unable to put string set", throwable )
        }


    /*****************************************************
     *
     * Loads a string
     *
     *****************************************************/
    fun getString( preferenceKey : String ) : String =

        try {

            val sharedPreferences = context.getSharedPreferences( PREFERENCES_NAME, Context.MODE_PRIVATE )

            sharedPreferences.getString( preferenceKey, null ) ?: ""

        } catch ( throwable: Throwable ) {

            Log.e( LOG_TAG, "Unable to get track list", throwable )

            ""
        }


    /*****************************************************
     *
     * Loads a set of strings
     *
     *****************************************************/
    fun getStringSet( preferenceKey : String ) : Set<String> =

        try {

            val sharedPreferences = context.getSharedPreferences( PREFERENCES_NAME, Context.MODE_PRIVATE )

            sharedPreferences.getStringSet( preferenceKey, null ) ?: setOf()

        } catch ( throwable: Throwable ) {

            Log.e( LOG_TAG, "Unable to get track list", throwable )

            setOf()
        }

}


///// Composable Function(s) /////

