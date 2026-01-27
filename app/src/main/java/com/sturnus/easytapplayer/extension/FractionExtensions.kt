/*****************************************************
 *
 * FractionExtensions.kt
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

import androidx.annotation.FractionRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableIntState
import androidx.compose.ui.unit.Dp
import com.sturnus.easytapplayer.fractionResource


///// Extension Functions /////

/*****************************************************
 *
 * Returns the result of an integer value multiplied by a resource fraction
 *
 *****************************************************/
@Composable
fun Int.multipliedBy( @FractionRes fractionResourceId : Int ) : Float =
    this * fractionResource( fractionResourceId )


/*****************************************************
 *
 * Returns the result of a float value multiplied by a resource fraction
 *
 *****************************************************/
@Composable
fun Float.multipliedBy( @FractionRes fractionResourceId : Int ) : Float =
    this * fractionResource( fractionResourceId )


/*****************************************************
 *
 * Returns the result of a Dp value multiplied by a resource fraction
 *
 *****************************************************/
@Composable
fun Dp.multipliedBy( @FractionRes fractionResourceId : Int ) : Float =
    value * fractionResource( fractionResourceId )


/*****************************************************
 *
 * Returns an int mutable state value multiplied by a resource fraction
 *
 *****************************************************/
@Composable
fun MutableIntState.multipliedBy( @FractionRes fractionResourceId : Int ) : Float =
    intValue * fractionResource( fractionResourceId )


/*****************************************************
 *
 * Returns a float mutable state value multiplied by a resource fraction
 *
 *****************************************************/
@Composable
fun MutableFloatState.multipliedBy( @FractionRes fractionResourceId : Int ) : Float =
    floatValue * fractionResource( fractionResourceId )
