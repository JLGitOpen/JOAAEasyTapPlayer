/*****************************************************
 *
 * SetupScreen.kt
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

package com.sturnus.easytapplayer.ui.setup


///// Import(s) /////

import android.util.Log

import androidx.core.util.containsKey

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import com.sturnus.easytapplayer.R
import com.sturnus.easytapplayer.AppConstants
import com.sturnus.easytapplayer.extension.getOrNull
import com.sturnus.easytapplayer.extension.multipliedBy
import com.sturnus.easytapplayer.extension.textString
import com.sturnus.easytapplayer.model.data.Track
import com.sturnus.easytapplayer.model.data.detailsAreComplete
import com.sturnus.easytapplayer.ui.composable.TrackTitleArtist
import com.sturnus.easytapplayer.ui.data.ComponentDimensions
import com.sturnus.easytapplayer.ui.data.TrackCardDimensions


///// Constants /////

private const val LOG_TAG                          = "SetupScreen"

private const val DEBUGGING_ENABLED                = false

private const val DRAGGING_OFFSET_COORDINATE_NONE  = 0f
private const val DRAGGING_TRACK_ITEM_INDEX_NONE   = -1

private       val DRAGGING_OFFSET_NONE             = Offset( DRAGGING_OFFSET_COORDINATE_NONE, DRAGGING_OFFSET_COORDINATE_NONE )


///// Type Aliases /////

typealias OnTrackClickedFunction = (Int) -> Unit
typealias OnTrackMovedFunction   = (Int, Int) -> Unit


///// Composable Function(s) /////

/*****************************************************
 *
 * Displays the set-up screen
 *
 *****************************************************/
@Composable
fun SetupScreen(
    componentDimensions : ComponentDimensions,
    modifier         : Modifier       = Modifier,
    setupViewModel   : SetupViewModel = hiltViewModel()
) {


    val setupUIState by setupViewModel.setupUIState.collectAsState()


    // Display the encouragement editing dialog if required

    if ( setupUIState.showEditEncouragementDialog ) {

        EditEncouragementkDialog(
            componentDimensions,
            setupUIState.encouragementString,
            onCancelClicked = setupViewModel::onEditEncouragementCancelClicked,
            onUpdateClicked = setupViewModel::onEditEncouragementUpdateClicked
        )
    }


    // Display the track editing dialog if required

    else if ( setupUIState.showEditTrackDialog ) {

        EditTrackDialog(
            componentDimensions,
            track                   = setupUIState.trackToEdit,
            availableMusicFileNames = setupUIState.availableMusicFileNames,
            onCancelClicked         = setupViewModel::onEditTrackCancelClicked,
            onSaveClicked           = setupViewModel::onEditTrackSaveClicked,
            onDeleteClicked         = setupViewModel::onEditTrackDeleteClicked
        )
    }


    // Pick the appropriate layout for the orientation; default to landscape.

    val adjustedModifier = modifier
        .fillMaxWidth()
        .padding( all = componentDimensions.componentSpacingDp )

    SetupScreenContent(
        componentDimensions,
        setupUIState,
        adjustedModifier,
        setupViewModel::onEncouragementClicked,
        setupViewModel::onTrackClicked,
        setupViewModel::onTrackMoved
    )

}


/*****************************************************
 *
 * Displays the content of the set-up screen
 *
 *****************************************************/
@Composable
private fun SetupScreenContent(
    componentDimensions    : ComponentDimensions,
    setupUIState           : SetupUIState,
    modifier               : Modifier = Modifier,
    onEncouragementClicked : () -> Unit,
    onTrackClicked         : OnTrackClickedFunction,
    onTrackMoved           : OnTrackMovedFunction ) {


    val encouragmentCardHeightDp = dimensionResource( id = R.dimen.setup_encouragement_height )

    val trackCardDimensions      = TrackCardDimensions(
        cardHeightDp          = dimensionResource( id = R.dimen.setup_track_card_height ),
        cardInternalSpacingDp = dimensionResource( id = R.dimen.card_internal_spacing ),
        largeFontSizeSp       = dimensionResource( id = R.dimen.setup_track_large_font_size ).value.sp,
        mediumFontSizeSp      = dimensionResource( id = R.dimen.setup_track_medium_font_size ).value.sp,
        smallFontSizeSp       = dimensionResource( id = R.dimen.setup_track_small_font_size ).value.sp,
        iconSizeDp            = dimensionResource( id = R.dimen.setup_track_card_icon_size )
    )


    val lazyGridState            = rememberLazyGridState()

    var draggingPointerOffset : Offset by remember { mutableStateOf( DRAGGING_OFFSET_NONE ) }
    var draggingTrackIndex    : Int    by remember { mutableIntStateOf( DRAGGING_TRACK_ITEM_INDEX_NONE ) }
    var draggingTrackOffset   : Offset by remember { mutableStateOf( DRAGGING_OFFSET_NONE ) }


    Column (
        verticalArrangement = Arrangement.spacedBy( componentDimensions.componentSpacingDp ),
        modifier            = modifier
    ) {

        /// Encouragement Text ///

        Card (
            colors   = CardDefaults.cardColors( containerColor = colorResource( id = R.color.track_card_container_available ) ),
            shape    = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp ),
            modifier = Modifier
                .height( height = encouragmentCardHeightDp )
                .border(
                    width = componentDimensions.componentBorderThicknessDp,
                    color = colorResource( id = R.color.track_card_border_available ),
                    shape = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp )
                )
                .clickable( onClick = onEncouragementClicked )
        ) {

            Row (
                verticalAlignment = Alignment.CenterVertically,
                modifier          = Modifier
                    .fillMaxSize()
                    .padding( horizontal = dimensionResource( id = R.dimen.card_internal_spacing ) )
            ) {

                Text(
                    text      = setupUIState.encouragementString,
                    color     = colorResource( id = R.color.track_label ),
                    fontSize  = encouragmentCardHeightDp.multipliedBy( fractionResourceId = R.fraction.setup_encouragement_font_size_card_height_ratio ).sp,
                    textAlign = TextAlign.Left,
                    modifier  = Modifier
                        .weight( weight = AppConstants.WEIGHT_SINGLE )
                )

                Icon(
                    imageVector        = Icons.Filled.Edit,
                    tint               = colorResource( id = R.color.track_icon ),
                    contentDescription = stringResource( id = R.string.content_description_add )
                )
            }
        }


        /// Track Grid ///

        LazyVerticalGrid (
            state                 = lazyGridState,
            columns               = GridCells.Fixed ( count = integerResource( R.integer.track_grid_column_count ) ),
            verticalArrangement   = Arrangement.spacedBy( space = componentDimensions.componentSpacingDp ),
            horizontalArrangement = Arrangement.spacedBy( space = componentDimensions.componentSpacingDp ),
            modifier              = Modifier
                .weight( weight = AppConstants.WEIGHT_SINGLE )
                .pointerInput( lazyGridState ) {

                    detectDragGesturesAfterLongPress(

                        onDragStart = { draggingOffset ->

                            if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "onDragStart : offset = $draggingOffset" )


                            // Determine which track is being dragged, and save it.

                            lazyGridState.layoutInfo.visibleItemsInfo.firstOrNull { lazyGridItemInfoItem ->
                                draggingOffset.x.toInt() in lazyGridItemInfoItem.offset.x..( lazyGridItemInfoItem.offset.x + lazyGridItemInfoItem.size.width ) &&
                                draggingOffset.y.toInt() in lazyGridItemInfoItem.offset.y..( lazyGridItemInfoItem.offset.y + lazyGridItemInfoItem.size.height )
                            }?.also { lazyGridItemInfo ->

                                (lazyGridItemInfo.contentType as? Int)?.let {

                                    if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "  Starting drag for track index #${lazyGridItemInfo.index}" )

                                    draggingPointerOffset = draggingOffset
                                    draggingTrackIndex    = lazyGridItemInfo.index
                                }
                            }
                        },
                        onDrag = { change, dragAmount ->

                            if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "onDrag : change = $change, dragAmount = $dragAmount" )

                            change.consume()

                            draggingPointerOffset = change.position

                            draggingTrackOffset += dragAmount

                            if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "  draggingTrackOffset = $draggingTrackOffset" )
                        },
                        onDragEnd = {

                            if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "onDragEnd" )


                            // Determine which track slot the track item was dropped on top of, and call the view model with the details.

                            lazyGridState.layoutInfo.visibleItemsInfo.firstOrNull { lazyGridItemInfoItem ->
                                draggingPointerOffset.x.toInt() in lazyGridItemInfoItem.offset.x..( lazyGridItemInfoItem.offset.x + lazyGridItemInfoItem.size.width ) &&
                                draggingPointerOffset.y.toInt() in lazyGridItemInfoItem.offset.y..( lazyGridItemInfoItem.offset.y + lazyGridItemInfoItem.size.height )
                            }?.also { lazyGridItemInfo ->

                                if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "  Dropped onto track index #${lazyGridItemInfo.index}" )

                                if ( lazyGridItemInfo.index >= 0 ) onTrackMoved( draggingTrackIndex, lazyGridItemInfo.index )
                            }


                            draggingPointerOffset = DRAGGING_OFFSET_NONE
                            draggingTrackIndex    = DRAGGING_TRACK_ITEM_INDEX_NONE
                            draggingTrackOffset   = DRAGGING_OFFSET_NONE
                        },
                        onDragCancel = {

                            if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "onDragCancel" )

                            draggingPointerOffset = DRAGGING_OFFSET_NONE
                            draggingTrackIndex    = DRAGGING_TRACK_ITEM_INDEX_NONE
                            draggingTrackOffset   = DRAGGING_OFFSET_NONE
                        }
                    )
                }
        ) {

            // Show a slot for every available track, whether occupied or not.

            items (
                count       = AppConstants.MAX_TRACK_COUNT,
                key         = { trackIndex -> trackIndex },
                contentType = { trackIndex -> if ( setupUIState.trackSparseArray.containsKey( trackIndex ) ) trackIndex else null } ) { trackIndex ->

                val isDragging = trackIndex == draggingTrackIndex

                TrackSlot(
                    componentDimensions,
                    trackCardDimensions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height( height = trackCardDimensions.cardHeightDp ),
                    trackIndex,
                    track = setupUIState.trackSparseArray.getOrNull( trackIndex ),
                    isDragging,
                    translation = if ( isDragging ) draggingTrackOffset else DRAGGING_OFFSET_NONE,
                    onTrackClicked
                )
            }
        }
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
    trackIndex          : Int,
    track               : Track?,
    isDragging          : Boolean,
    translation         : Offset,
    onTrackClicked      : OnTrackClickedFunction
) {

    if ( track != null ) {

        if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "Adding track : ${track.title}" )

        OccupiedTrackCard(
            componentDimensions,
            trackCardDimensions,
            modifier,
            trackIndex,
            track,
            isDragging,
            translation,
            onTrackClicked
        )

    } else {

        EmptyTrackCard(
            componentDimensions,
            trackCardDimensions,
            trackIndex,
            modifier,
            onTrackClicked )
    }
}


/*****************************************************
 *
 * Displays an occupied track slot
 *
 *****************************************************/
@Composable
private fun OccupiedTrackCard(
    componentDimensions : ComponentDimensions,
    trackCardDimensions : TrackCardDimensions,
    modifier            : Modifier = Modifier,
    trackIndex          : Int,
    track               : Track,
    isDragging          : Boolean,
    translation         : Offset,
    onTrackClicked      : OnTrackClickedFunction
) {


    Card (
        colors   = CardDefaults.cardColors( containerColor = colorResource( id = if ( isDragging ) R.color.track_card_container_highlighted else R.color.track_card_container_available ) ),
        shape    = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp ),
        modifier = modifier
            .let { originalModifier ->
                if ( isDragging ) {
                    originalModifier
                        // When a track card is being dragged - it gets drawn above everything else, and shifted according to the drag position.
                        .zIndex( zIndex = AppConstants.ZINDEX_ABOVE )
                        .graphicsLayer {
                            translationX = translation.x
                            translationY = translation.y
                        }
                } else originalModifier
            }
            .border(
                width = componentDimensions.componentBorderThicknessDp,
                color = colorResource( id = if ( isDragging ) R.color.track_card_border_highlighted else R.color.track_card_border_available ),
                shape = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp )
            )
    ) {

        Row (
            horizontalArrangement = Arrangement.spacedBy( space = trackCardDimensions.cardInternalSpacingDp ),
            modifier = Modifier
                .fillMaxSize()
                .padding( all = trackCardDimensions.cardInternalSpacingDp )
                .clickable( onClick = { onTrackClicked( trackIndex ) } )
        ) {

            /// Track details ///

            Column (
                verticalArrangement = Arrangement.spacedBy( space = trackCardDimensions.cardInternalSpacingDp ),
                modifier            = Modifier.weight( weight = AppConstants.WEIGHT_SINGLE )
            ) {

                /// Title & artist ///

                TrackTitleArtist(
                    trackCardDimensions,
                    modifier = Modifier
                        .weight( weight = AppConstants.WEIGHT_DOUBLE )
                        .fillMaxWidth(),
                    track
                )


                /// Music file ///

                Box(
                    modifier = Modifier
                        .weight( weight = AppConstants.WEIGHT_SINGLE )
                        .fillMaxWidth()
                ) {

                    Row (
                        horizontalArrangement = Arrangement.spacedBy( space = trackCardDimensions.cardInternalSpacingDp ),
                        verticalAlignment     = Alignment.CenterVertically,
                        modifier              = Modifier.fillMaxWidth()
                    ) {

                        Icon(
                            imageVector        = Icons.Filled.AudioFile,
                            tint               = colorResource( id = R.color.track_icon ),
                            contentDescription = stringResource( R.string.content_description_file_name )
                        )

                        Text(
                            text     = track.fileName,
                            fontSize = trackCardDimensions.smallFontSizeSp,
                            color    = colorResource( id = R.color.track_label ),
                            maxLines = 1
                        )
                    }

                }


                /// Volume ///

                Box(
                    modifier = Modifier
                        .weight( weight = AppConstants.WEIGHT_SINGLE )
                        .fillMaxWidth()
                ) {

                    Slider(
                        value      = track.volumeMultiplier,
                        valueRange = AppConstants.VOLUME_MULTIPLIER_RANGE,
                        enabled    = false,
                        modifier   = Modifier
                            .fillMaxWidth()
                            .align( alignment = Alignment.Center ),
                        onValueChange = {}
                    )

                }


            }


            /// Edit icon ///

            Box(
                modifier = Modifier
                    .fillMaxHeight()
            ) {

                Icon(
                    imageVector        = Icons.Filled.Edit,
                    contentDescription = stringResource( id = R.string.content_description_add ),
                    tint               = colorResource( id = R.color.track_icon ),
                    modifier           = Modifier
                        .size( size = trackCardDimensions.iconSizeDp )
                        .align( Alignment.TopCenter )
                )

            }
        }

    }

}


/*****************************************************
 *
 * Displays an empty track slot: an empty card with a
 * plus ('+') icon (to add a new track).
 *
 *****************************************************/
@Composable
private fun EmptyTrackCard(
    componentDimensions : ComponentDimensions,
    trackCardDimensions : TrackCardDimensions,
    trackIndex          : Int,
    modifier            : Modifier = Modifier,
    onTrackClicked      : OnTrackClickedFunction
) {

    Card (
        colors   = CardDefaults.cardColors( containerColor = colorResource( id = R.color.track_card_container_empty ) ),
        shape    = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp ),
        modifier = modifier
            .border(
                width = componentDimensions.componentBorderThicknessDp,
                color = colorResource( id = R.color.track_card_border_empty ),
                shape = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp )
            ),
        onClick = { onTrackClicked( trackIndex ) }
    ) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            Icon(
                imageVector        = Icons.Filled.Add,
                contentDescription = stringResource( id = R.string.content_description_add ),
                tint               = colorResource( id = R.color.track_add_icon_foreground ),
                modifier           = Modifier
                    .size( trackCardDimensions.iconSizeDp )
                    .align( alignment = Alignment.Center )
            )
        }
    }

}


/*****************************************************
 *
 * Displays the dialog for editing the encouragement
 *
 *****************************************************/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditEncouragementkDialog(
    componentDimensions : ComponentDimensions,
    encouragementString : String,
    onCancelClicked     : () -> Unit,
    onUpdateClicked     : (String) -> Unit
) {


    // Remember the states of the various form values, until we save the changes.

    val encouragementTextFieldState = rememberTextFieldState( initialText = encouragementString )

    Dialog ( onDismissRequest = {} ) {

        // Draw a rectangle shape with rounded corners inside the dialog

        Card(
            modifier = Modifier
                .height( height = dimensionResource( id = R.dimen.edit_encouragement_dialog_height ) )
                .fillMaxWidth()
                .wrapContentSize(),
            shape = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy( space = dimensionResource( id = R.dimen.dialog_internal_spacing ) ),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier
                    .fillMaxSize()
                    .padding( all = dimensionResource( id = R.dimen.dialog_padding ) )
            ) {

                /// Encouragement text field ///

                OutlinedTextField(
                    state               = encouragementTextFieldState,
                    label               = { Text( text = stringResource( id = R.string.Encouragement ) ) },
                    lineLimits          = TextFieldLineLimits.SingleLine,
                    keyboardOptions     = KeyboardOptions( capitalization = KeyboardCapitalization.Sentences ),
                    modifier            = Modifier.fillMaxWidth(),
                )


                // Push the buttons down to the bottom
                Spacer( modifier = Modifier.weight( weight = AppConstants.WEIGHT_SINGLE ) )


                /// Buttons ///

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment     = Alignment.CenterVertically,
                    modifier              = Modifier.fillMaxWidth()
                ) {

                    // Push the buttons over to the right
                    Spacer( modifier = Modifier.weight( weight = AppConstants.WEIGHT_SINGLE ) )

                    TextButton( onClick = onCancelClicked ) {
                        Text( text = stringResource( id = R.string.Cancel ) )
                    }

                    TextButton( onClick = { onUpdateClicked( encouragementTextFieldState.text.toString() ) } ) {
                        Text( text = stringResource( id = R.string.Update ) )
                    }

                }

            }
        }
    }
}


/*****************************************************
 *
 * Displays the dialog for editing a track
 *
 *****************************************************/
@OptIn(ExperimentalMaterial3Api::class )
@Composable
private fun EditTrackDialog(
    componentDimensions     : ComponentDimensions,
    track                   : Track?,
    availableMusicFileNames : Collection<String>,
    onCancelClicked         : () -> Unit,
    onSaveClicked           : (Track) -> Unit,
    onDeleteClicked         : () -> Unit
) {


    // Remember the states of the various form values, until we save the changes.

    val titleTextFieldState              = rememberTextFieldState( initialText = track?.title ?: "" )
    val artistTextFieldState             = rememberTextFieldState( initialText = track?.artist ?: "" )
    val fileNameMutableState             = remember { mutableStateOf( value = track?.fileName ?: "" ) }
    val volumeMultiplierSliderState      = rememberSliderState( value = track?.volumeMultiplier ?: Track.DEFAULT_VOLUME_MULTIPLIER, valueRange = AppConstants.VOLUME_MULTIPLIER_RANGE )

    val fileNameMenuExpandedMutableState = remember { mutableStateOf( value = false ) }
    val saveEnabledMutableState          = remember { mutableStateOf( value = track.detailsAreComplete ) }

    Dialog ( onDismissRequest = {} ) {

        // Draw a rectangle shape with rounded corners inside the dialog

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .height( height = dimensionResource( id = R.dimen.edit_track_dialog_height ) ),
            shape = RoundedCornerShape( size = componentDimensions.componentRoundedCornerRadiusDp )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(  dimensionResource( id = R.dimen.dialog_internal_spacing ) ),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier
                    .fillMaxSize()
                    .padding( all = dimensionResource( id = R.dimen.dialog_padding ) )
            ) {

                OutlinedTextField(
                    state               = titleTextFieldState,
                    label               = { Text( text = stringResource( id = R.string.Title ) ) },
                    lineLimits          = TextFieldLineLimits.SingleLine,
                    keyboardOptions     = KeyboardOptions( capitalization = KeyboardCapitalization.Words ),
                    modifier            = Modifier.fillMaxWidth(),
                    inputTransformation = {
                        saveEnabledMutableState.value = Track.detailsAreComplete( title = toString(), fileName = fileNameMutableState.value )
                    }
                )

                OutlinedTextField(
                    state               = artistTextFieldState,
                    label               = { Text( text = stringResource( id = R.string.Artist ) ) },
                    lineLimits          = TextFieldLineLimits.SingleLine,
                    keyboardOptions     = KeyboardOptions( capitalization = KeyboardCapitalization.Words ),
                    modifier            = Modifier.fillMaxWidth(),
                    inputTransformation = {
                        saveEnabledMutableState.value = Track.detailsAreComplete( title = titleTextFieldState.textString, fileName = fileNameMutableState.value )
                    }
                )

                ExposedDropdownMenuBox(
                    expanded         = fileNameMenuExpandedMutableState.value,
                    onExpandedChange = { fileNameMenuExpandedMutableState.value = !fileNameMenuExpandedMutableState.value },
                    modifier         = Modifier.fillMaxWidth()
                ) {

                    OutlinedTextField(
                        value         = fileNameMutableState.value,
                        onValueChange = {},
                        label         = { Text( text = stringResource( id = R.string.File_Name ) ) },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon( expanded = false ) },
                        readOnly      = true,
                        maxLines      = 1,
                        modifier      = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                    )

                    ExposedDropdownMenu(
                        expanded         = fileNameMenuExpandedMutableState.value,
                        onDismissRequest = { fileNameMenuExpandedMutableState.value = false }
                    ) {

                        for ( musicFileName in availableMusicFileNames ) {

                            DropdownMenuItem(
                                text    = { Text( text = musicFileName, maxLines = 1 ) },
                                onClick = {

                                    // Save the picked music file name
                                    fileNameMutableState.value = musicFileName

                                    // Close the drop-down menu
                                    fileNameMenuExpandedMutableState.value = false

                                    // Update the state of the save button
                                    saveEnabledMutableState.value = Track.detailsAreComplete( title = titleTextFieldState.textString, fileName = fileNameMutableState.value )
                                }
                            )
                        }
                    }
                }

                Row (
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy( space = dimensionResource( id = R.dimen.dialog_internal_spacing ) ),
                    modifier              = Modifier.fillMaxWidth()
                ) {

                    Slider(
                        state    = volumeMultiplierSliderState,
                        modifier = Modifier.weight( weight = AppConstants.WEIGHT_SINGLE )
                    )

                    IconButton(
                        onClick = { volumeMultiplierSliderState.value = Track.DEFAULT_VOLUME_MULTIPLIER }
                    ) {

                        Icon(
                            imageVector        = Icons.Filled.Refresh,
                            contentDescription = stringResource( id = R.string.content_description_reset )
                        )
                    }
                }


                // Push the buttons down to the bottom
                Spacer( modifier = Modifier.weight( weight = AppConstants.WEIGHT_SINGLE ) )


                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment     = Alignment.CenterVertically,
                    modifier              = Modifier.fillMaxWidth()
                ) {

                    // We can only delete an existing track

                    if ( track != null ) {

                        TextButton( onClick = onDeleteClicked ) {
                            Text( text = stringResource( id = R.string.Delete ) )
                        }
                    }


                    // Push the remaining buttons over to the right
                    Spacer( modifier = Modifier.weight( weight = AppConstants.WEIGHT_SINGLE ) )


                    TextButton( onClick = onCancelClicked ) {
                        Text( text = stringResource( id = R.string.Cancel ) )
                    }

                    TextButton(
                        enabled = saveEnabledMutableState.value,
                        onClick = {

                            // Create a new track with the values from the form, and pass it to the view model.

                            onSaveClicked(
                                Track(
                                    title            = titleTextFieldState.text.toString().trim(),
                                    artist           = artistTextFieldState.text.toString().trim(),
                                    fileName         = fileNameMutableState.value,
                                    volumeMultiplier = volumeMultiplierSliderState.value
                                )
                            )
                        }
                    ) {
                        Text( text = stringResource( id = R.string.Save ) )
                    }

                }
            }
        }
    }
}


///// Associated Classes /////


///// Extension Functions /////
