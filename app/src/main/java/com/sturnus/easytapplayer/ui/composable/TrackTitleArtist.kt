/*****************************************************
 *
 * TrackTitleArtist.kt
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

package com.sturnus.easytapplayer.ui.composable


///// Import(s) /////

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

import com.sturnus.easytapplayer.R
import com.sturnus.easytapplayer.AppConstants
import com.sturnus.easytapplayer.model.data.Track
import com.sturnus.easytapplayer.ui.data.TrackCardDimensions


///// Composable Function(s) /////

/*****************************************************
 *
 * Displays a track title and artist
 *
 *****************************************************/
@Composable
fun TrackTitleArtist (
    trackCardDimensions : TrackCardDimensions,
    modifier            : Modifier = Modifier,
    track               : Track
) {

    Column( modifier = modifier ) {

        Box(
            modifier = Modifier
                .weight( weight = AppConstants.WEIGHT_SINGLE )
                .fillMaxWidth()
        ) {

            Text(
                text      = track.title,
                textAlign = TextAlign.Left,
                fontSize  = trackCardDimensions.largeFontSizeSp,
                color     = colorResource( id = R.color.track_label ),
                style     = TextStyle( fontWeight = FontWeight.Bold ),
                maxLines  = 1,
                overflow  = TextOverflow.Ellipsis,
                modifier  = Modifier.align( alignment = Alignment.CenterStart )
            )
        }

        Box(
            modifier = Modifier
                .weight( weight = AppConstants.WEIGHT_SINGLE )
                .fillMaxWidth()
        ) {

            Text(
                text      = track.artist,
                textAlign = TextAlign.Left,
                fontSize  = trackCardDimensions.mediumFontSizeSp,
                color     = colorResource( id = R.color.track_label ),
                maxLines  = 1,
                overflow  = TextOverflow.Ellipsis,
                modifier  = Modifier.align( alignment = Alignment.TopStart )
            )
        }

    }
}
