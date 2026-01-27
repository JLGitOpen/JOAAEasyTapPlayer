/*****************************************************
 *
 * AppTopBar.kt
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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

import com.sturnus.easytapplayer.R


///// Class Declaration /////

/*****************************************************
 *
 * Displays the top app bar
 *
 *****************************************************/
@OptIn(ExperimentalMaterial3Api::class )
@Composable
fun AppTopBar(
    contentScreen         : ContentScreen,
    modifier              : Modifier = Modifier,
    onNavigateUpClicked   : () -> Unit,
    onSetupClicked        : () -> Unit
) {

    TopAppBar(
        title = { Text(stringResource( contentScreen.titleResourceId ) ) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        navigationIcon = {
            if ( contentScreen.canNavigateBack ) {
                IconButton( onClick = onNavigateUpClicked ) {
                    Icon(
                        imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource( R.string.content_description_back )
                    )
                }
            }
        },
        actions = {
            if ( contentScreen.canGoToSetup ) {
                IconButton( onClick = onSetupClicked ) {
                    Icon(
                        imageVector        = Icons.Filled.Settings,
                        contentDescription = stringResource( R.string.content_description_setup )
                    )
                }
            }
        },
        modifier = modifier
    )
}
