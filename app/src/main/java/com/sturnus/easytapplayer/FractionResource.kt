/*****************************************************
 *
 * FractionResource.kt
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

import androidx.annotation.FractionRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources


///// Import(s) /////


///// Extension Functions /////

/*****************************************************
 *
 * Returns a fraction resource
 *
 *****************************************************/
@Composable
fun fractionResource( @FractionRes id : Int ) : Float = LocalResources.current.getFraction( id, 1, 1 )
