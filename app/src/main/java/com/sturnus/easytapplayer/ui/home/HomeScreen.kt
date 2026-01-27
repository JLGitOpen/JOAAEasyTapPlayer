/*****************************************************
 *
 * HomeScreen.kt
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

package com.sturnus.easytapplayer.ui.home


///// Import(s) /////

import android.util.Log

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import com.sturnus.easytapplayer.R
import com.sturnus.easytapplayer.extension.getOrNull
import com.sturnus.easytapplayer.extension.lastTrackNumber
import com.sturnus.easytapplayer.model.data.Track
import com.sturnus.easytapplayer.model.data.PlayerState
import com.sturnus.easytapplayer.model.data.trackIsPlaying
import com.sturnus.easytapplayer.model.data.currentTrackProgressFraction
import com.sturnus.easytapplayer.model.data.trackWasCompletedRecently
import com.sturnus.easytapplayer.AppConstants
import com.sturnus.easytapplayer.extension.multipliedBy
import com.sturnus.easytapplayer.model.data.aTrackWasCompletedRecently
import com.sturnus.easytapplayer.ui.composable.TrackTitleArtist
import com.sturnus.easytapplayer.ui.data.ComponentDimensions
import com.sturnus.easytapplayer.ui.data.TrackCardDimensions


///// Constants /////

private const val LOG_TAG           = "HomeScreen"

private const val DEBUGGING_ENABLED = true


///// Composable Functions /////

/*****************************************************
 *
 * Displays the home screen
 *
 *****************************************************/
@Composable
fun HomeScreen(
    componentDimensions : ComponentDimensions,
    modifier            : Modifier      = Modifier,
    homeViewModel       : HomeViewModel = hiltViewModel()
) {


    val homeUIState by homeViewModel.homeUIState.collectAsState()

    val playerState     = homeUIState.playerState
    val aTrackIsPlaying = ( playerState.currentlyPlayingTrack != null )


    val trackCardDimensions = TrackCardDimensions(
        cardHeightDp          = dimensionResource( id = R.dimen.home_track_card_height ),
        cardInternalSpacingDp = dimensionResource( id = R.dimen.card_internal_spacing ),
        largeFontSizeSp       = dimensionResource( id = R.dimen.home_track_large_font_size ).value.sp,
        mediumFontSizeSp      = dimensionResource( id = R.dimen.home_track_medium_font_size ).value.sp,
        smallFontSizeSp       = dimensionResource( id = R.dimen.home_track_small_font_size ).value.sp,
        iconSizeDp            = dimensionResource( id = R.dimen.home_track_card_icon_size )
    )

    val stopButtonContentColourResourceId = if ( aTrackIsPlaying ) R.color.stop_button_content_available else R.color.stop_button_content_stopped


    val onTrackClicked                    = homeViewModel::onTrackClicked
    val onStopClicked                     = homeViewModel::onStopClicked


    Column (
        modifier = modifier.padding( all = componentDimensions.componentSpacingDp )
    ) {


        /// Encouragement text ///

        val encouragementIsVisible       = remember { mutableStateOf( value = false ) }

        val encouragementShouldBeVisible = homeUIState.encouragementString.isNotBlank() && ( ! playerState.aTrackWasCompletedRecently )

        if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "encouragementIsVisible = ${encouragementIsVisible.value}, encouragementShouldBeVisible = $encouragementShouldBeVisible" )

        if ( encouragementIsVisible.value != encouragementShouldBeVisible ) encouragementIsVisible.value  = encouragementShouldBeVisible

        AnimatedVisibility(
            visible = encouragementIsVisible.value,
            enter   = expandVertically() + fadeIn(),
            exit    = shrinkVertically() + fadeOut()
        ) {

            Column ( modifier = Modifier.fillMaxWidth() ) {

                EncouragementBox(
                    trackCardDimensions,
                    modifier          = Modifier
                        .fillMaxWidth()
                        .height( height = trackCardDimensions.cardHeightDp ),
                    text              = homeUIState.encouragementString
                )

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height( height = componentDimensions.componentSpacingDp )
                )
            }
        }


        Row (
            horizontalArrangement = Arrangement.spacedBy( space = componentDimensions.componentSpacingDp ),
            modifier              = modifier.weight( weight = AppConstants.WEIGHT_SINGLE )
        ) {

            /// Track grid ///

            // The tracks are displayed in a grid, and the number of columns varies according to the width in the current orientation. For small widths, we set the number of columns to one,
            // effectively making it a list. We don't change to a LazyColumn because we don't need to have two separate routes depending on the screen size. Another advantage is that list re-ordering
            // doesn't seem to work as well as for a grid - the dragging gets cancelled if we drag a track too quickly after the drag starts.

            LazyVerticalGrid (
                columns               = GridCells.Fixed ( count = integerResource( id = R.integer.track_grid_column_count ) ),
                verticalArrangement   = Arrangement.spacedBy( space = componentDimensions.componentSpacingDp ),
                horizontalArrangement = Arrangement.spacedBy( space = componentDimensions.componentSpacingDp ),
                modifier              = Modifier
                    .fillMaxHeight()
                    .weight( weight = AppConstants.WEIGHT_SINGLE )
            ) {

                // There should be an empty slot for any missing tracks, up to the last occupied slot.
                items ( count = homeUIState.trackSparseArray.lastTrackNumber ) { trackIndex ->

                    TrackSlot(
                        componentDimensions,
                        trackCardDimensions,
                        modifier    = Modifier
                            .fillMaxWidth()
                            .height( height = trackCardDimensions.cardHeightDp ),
                        track       = homeUIState.trackSparseArray.getOrNull( trackIndex ),
                        playerState = homeUIState.playerState,
                        onTrackClicked
                    )
                }
            }


            /// Right-hand stop button ///

            val rightStopButtonWidth = dimensionResource( id = R.dimen.right_stop_button_width )

            if ( rightStopButtonWidth.value > 0 ) {

                Button(
                    shape = RoundedCornerShape( componentDimensions.componentRoundedCornerRadiusDp ),
                    colors = ButtonColors(
                        containerColor         = colorResource( id = R.color.stop_button_background ),
                        contentColor           = colorResource( id = stopButtonContentColourResourceId ),
                        disabledContainerColor = colorResource( id = R.color.stop_button_background ),
                        disabledContentColor   = colorResource( id = stopButtonContentColourResourceId ),
                    ),
                    modifier = Modifier
                        .fillMaxHeight()
                        .width( rightStopButtonWidth )
                        .border(
                            width = componentDimensions.componentBorderThicknessDp,
                            color = colorResource( id = R.color.stop_button_border ),
                            shape = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp )
                        ),
                    onClick = onStopClicked
                ) {

                    Column (
                        verticalArrangement = Arrangement.spacedBy( space = rightStopButtonWidth.multipliedBy( fractionResourceId = R.fraction.stop_icon_text_spacing_min_button_dimension_ratio ).dp, Alignment.CenterVertically ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier            = Modifier.align( Alignment.CenterVertically )
                    ) {

                        Icon (
                            imageVector        = Icons.Filled.Stop,
                            contentDescription = stringResource( id = R.string.content_description_stop ),
                            modifier           = Modifier.size( size = rightStopButtonWidth.multipliedBy( fractionResourceId = R.fraction.stop_icon_size_min_button_dimension_ratio ).dp )
                        )

                        Text(
                            text     = stringResource( id = R.string.STOP ),
                            fontSize = rightStopButtonWidth.multipliedBy( fractionResourceId = R.fraction.stop_font_size_min_button_dimension_ratio ).sp,
                            style    = TextStyle( fontWeight = FontWeight.Bold )
                        )
                    }
                }

            }
        }


        Spacer( modifier = Modifier
            .fillMaxWidth()
            .height( height = componentDimensions.componentSpacingDp )
        )


        /// Bottom stop button ///

        val bottomStopButtonHeight = dimensionResource( id = R.dimen.bottom_stop_button_height )

        if ( bottomStopButtonHeight.value > 0 ) {

            Button(
                shape  = RoundedCornerShape(componentDimensions.componentRoundedCornerRadiusDp ),
                colors = ButtonColors(
                    containerColor         = colorResource( id = R.color.stop_button_background ),
                    contentColor           = colorResource( id = stopButtonContentColourResourceId ),
                    disabledContainerColor = colorResource( id = R.color.stop_button_background ),
                    disabledContentColor   = colorResource( id = stopButtonContentColourResourceId ),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height( bottomStopButtonHeight )
                    .border(
                        width = componentDimensions.componentBorderThicknessDp,
                        color = colorResource( id = R.color.stop_button_border ),
                        shape = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp )
                    ),
                onClick = onStopClicked
            ) {

                Row (
                    horizontalArrangement = Arrangement.spacedBy( space = bottomStopButtonHeight.multipliedBy( fractionResourceId = R.fraction.stop_icon_text_spacing_min_button_dimension_ratio ).dp, Alignment.CenterHorizontally ),
                    verticalAlignment     = Alignment.CenterVertically,
                    modifier              = Modifier.align( Alignment.CenterVertically )
                ) {

                    Icon (
                        imageVector        = Icons.Filled.Stop,
                        contentDescription = stringResource( id = R.string.content_description_stop ),
                        modifier           = Modifier.size( size = bottomStopButtonHeight.multipliedBy( fractionResourceId = R.fraction.stop_icon_size_min_button_dimension_ratio ).dp )
                    )

                    Text(
                        text     = stringResource( id = R.string.STOP ),
                        fontSize = bottomStopButtonHeight.multipliedBy( fractionResourceId = R.fraction.stop_font_size_min_button_dimension_ratio ).sp,
                        style    = TextStyle( fontWeight = FontWeight.Bold )
                    )
                }
            }

        }
    }
}


/*****************************************************
 *
 * Displays the encouragement box
 *
 *****************************************************/
@Composable
private fun EncouragementBox(
    trackCardDimensions : TrackCardDimensions,
    modifier            : Modifier = Modifier,
    text                : String
) {

    Box ( modifier = modifier ) {
        Text(
            text      = text,
            fontSize  = trackCardDimensions.cardHeightDp.multipliedBy( fractionResourceId = R.fraction.encouragement_font_size_card_height_ratio ).sp,
            color     = colorResource( id = R.color.encouragement_text ),
            modifier  = Modifier.align( Alignment.Center )
        )
    }
}


/*****************************************************
 *
 * Displays a track slot
 *
 *****************************************************/
@Composable
private fun TrackSlot(
    componentDimensions : ComponentDimensions,
    trackCardDimensions : TrackCardDimensions,
    modifier            : Modifier = Modifier,
    track               : Track?,
    playerState         : PlayerState?,
    onTrackClicked      : (Track) -> Unit ) {

    if ( track != null ) {

        if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "Adding track : ${track.title}" )

        val thisTrackIsPlaying    = playerState.trackIsPlaying( track )

        val trackCardInternalSpacingDp = dimensionResource( id = R.dimen.card_internal_spacing )


        Card (
            colors   = CardDefaults.cardColors( containerColor = colorResource( id = if ( thisTrackIsPlaying ) R.color.track_card_container_highlighted else R.color.track_card_container_available ) ),
            shape    = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp ),
            modifier = modifier
                .border(
                    width = componentDimensions.componentBorderThicknessDp,
                    color = colorResource( id = if ( thisTrackIsPlaying ) R.color.track_card_border_highlighted else R.color.track_card_border_available ),
                    shape = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp )
                )
                .clickable { onTrackClicked( track ) }
            ) {

            Row (
                horizontalArrangement = Arrangement.spacedBy( space = trackCardInternalSpacingDp ),
                modifier              = Modifier
                    .fillMaxSize()
                    .padding( all = trackCardInternalSpacingDp )
            ) {

                Column (
                    modifier = Modifier
                        .weight( weight = AppConstants.WEIGHT_SINGLE )
                        .fillMaxHeight()
                ) {

                    /// Track title and artist ///

                    TrackTitleArtist(
                        trackCardDimensions,
                        modifier = Modifier
                            .weight( weight = AppConstants.WEIGHT_DOUBLE )
                            .fillMaxWidth(),
                        track
                    )


                    /// Playback progress bar ///

                    // Always display the box, so everything stays in the same place, but only show
                    // a progress indicator if this track is currently playing.

                    Box(
                        modifier = Modifier
                            .weight( weight = AppConstants.WEIGHT_SINGLE )
                            .fillMaxWidth()
                    ) {

                        if ( playerState.trackIsPlaying( track ) ) {

                            LinearProgressIndicator(
                                color      = colorResource( id = R.color.track_progress_foreground ),
                                trackColor = colorResource( id = R.color.track_progress_background ),
                                progress   = { playerState.currentTrackProgressFraction() },
                                modifier   = Modifier
                                    .fillMaxWidth()
                                    .align ( Alignment.Center )
                            )

                        }

                    }

                }


                // Track icons include the play icon plus any completed tick

                TrackIcons(
                    trackCardDimensions,
                    modifier = Modifier.fillMaxHeight(),
                    track,
                    playerState,
                    thisTrackIsPlaying
                )
            }
        }

    } else {

        // Display an empty space if there is no track in this slot

        Box ( modifier = modifier )
    }
}


/*****************************************************
 *
 * Displays the icons for an occupied track slot
 *
 *****************************************************/
@Composable
private fun TrackIcons(
    trackCardDimensions : TrackCardDimensions,
    modifier            : Modifier = Modifier,
    track               : Track?,
    playerState         : PlayerState?,
    thisTrackIsPlaying  : Boolean
) {


    val thisTrackWasCompletedRecently = playerState.trackWasCompletedRecently( track )


    Column (
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier            = modifier
            // Always specify a width, so even if no icons are visible, the remaining contents
            // stay where they should be.
            .width( width = trackCardDimensions.iconSizeDp )
    ) {

        /// Play icon ///

        if ( ! thisTrackIsPlaying ) {

                Box(
                    modifier = Modifier
                        .size( size = trackCardDimensions.iconSizeDp )
                        .aspectRatio( ratio = AppConstants.ASPECT_RATIO_SQUARE )
                        .clip( CircleShape )
                        .background( colorResource( id = R.color.track_play_icon_background ) )
                ) {

                    Icon(
                        imageVector        = Icons.Filled.PlayArrow,
                        contentDescription = stringResource( id = R.string.content_description_play ),
                        tint               = colorResource( id = R.color.track_play_icon_foreground ),
                        modifier            = Modifier
                            .size( trackCardDimensions.iconSizeDp.multipliedBy( fractionResourceId = R.fraction.play_icon_icon_size_ratio ).dp )
                            .align( alignment = Alignment.Center )
                    )
                }
        }


        /// Completed recently icon ///

        if ( thisTrackWasCompletedRecently ) {

                Icon(
                    imageVector        = Icons.Filled.Done,
                    contentDescription = stringResource( id = R.string.content_description_done ),
                    tint               = colorResource( id = R.color.track_complete_icon_foreground ),
                    modifier           = Modifier
                        .size( size = trackCardDimensions.iconSizeDp )
                )
        }

    }

}
