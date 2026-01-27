/*****************************************************
 *
 * SparseArrayExtensions.kt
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

package com.sturnus.easytapplayer.extension


///// Import(s) /////

import android.util.SparseArray

import androidx.core.util.containsKey
import androidx.core.util.isNotEmpty
import androidx.core.util.size

import com.sturnus.easytapplayer.model.data.Track


///// Extension Functions /////

/*****************************************************
 *
 * Returns the sparse array entry at the supplied index,
 * or null if there is none.
 *
 *****************************************************/
fun <T> SparseArray<T>.getOrNull( index: Int ) : T? =
    if ( containsKey( index ) ) get( index ) else null


/*****************************************************
 *
 * Returns the last track number for a sparse array of
 * tracks, or 0 if there are no tracks.
 *
 *****************************************************/
val SparseArray<Track>.lastTrackNumber : Int
    get() = if ( isNotEmpty() ) keyAt(size - 1 ) + 1 else 0
