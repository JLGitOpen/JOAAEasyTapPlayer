/*****************************************************
 *
 * TrackCardDimensions.kt
 *
 * Copyright (c) 2026, JL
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

package com.sturnus.easytapplayer.ui.data


///// Import(s) /////

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit


///// Constants /////


///// Type Aliases /////


///// Class Declaration /////

/*****************************************************
 *
 * Holds dimensions specific to a track item
 *
 *****************************************************/
class TrackCardDimensions (
    val cardHeightDp          : Dp,
    val cardInternalSpacingDp : Dp,
    val largeFontSizeSp       : TextUnit,
    val mediumFontSizeSp      : TextUnit,
    val smallFontSizeSp       : TextUnit,
    val iconSizeDp            : Dp
    )


///// Associated Classes /////


///// Extension Functions /////
