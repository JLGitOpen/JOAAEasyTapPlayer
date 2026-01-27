/*****************************************************
 *
 * MainScreen.kt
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

import kotlinx.coroutines.launch

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.IntSize

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sturnus.easytapplayer.ui.data.ComponentDimensions

import com.sturnus.easytapplayer.R
import com.sturnus.easytapplayer.ui.home.HomeScreen
import com.sturnus.easytapplayer.ui.setup.SetupScreen


///// Constants /////

//private const val LOG_TAG = "MainScreen"


///// Composable Function(s) /////

/*****************************************************
 *
 * The main screen composable
 *
 *****************************************************/
@Composable
fun MainScreen(
    mainViewModel : MainViewModel     = hiltViewModel(),
    navController : NavHostController = rememberNavController()
) {


    val mainUIState by mainViewModel.mainUIState.collectAsState()

    val coroutineScope   = rememberCoroutineScope()

    val newContentScreen = mainUIState.contentScreen


    // If the content screen changes - perform any required navigation

    val currentContentScreen = remember { mutableStateOf( value = ContentScreen.Home ) }

    LaunchedEffect ( key1 = mainUIState.contentScreen ) {

        if ( newContentScreen != currentContentScreen.value ) {

            when ( newContentScreen ) {

                ContentScreen.Home  -> navController.popBackStack()

                ContentScreen.Setup -> navController.navigate( route = ContentScreen.Setup.name )
            }

            currentContentScreen.value = newContentScreen
        }
    }


    Scaffold(
        topBar = {
            AppTopBar(
                contentScreen       = mainUIState.contentScreen,
                onNavigateUpClicked = mainViewModel::onNavigateUpClicked,
                onSetupClicked      = mainViewModel::onSetupClicked
            )
        },
        contentColor = Color.White,
        modifier     = Modifier.fillMaxSize()
    ) { innerPadding ->

        // Keep track of the minimum content dimension (smallest of width or height)
        val contentSize = remember { mutableStateOf( value = IntSize.Zero ) }


        // Get the component dimensions
        val componentDimensions = ComponentDimensions(
            componentSpacingDp             = dimensionResource( id = R.dimen.component_spacing ),
            componentRoundedCornerRadiusDp = dimensionResource( id = R.dimen.component_rounded_corner_radius ),
            componentBorderThicknessDp     = dimensionResource( id = R.dimen.component_border_thickness )
        )


        NavHost(
            navController    = navController,
            startDestination = currentContentScreen.value.name,
            modifier         = Modifier
                .fillMaxSize()
                .padding( paddingValues = innerPadding )
                .onSizeChanged { size ->
                    contentSize.value = size
                }
        ) {

            ///// Home Screen /////

            composable( route = ContentScreen.Home.name ) {

                HomeScreen(
                    componentDimensions,
                    modifier = Modifier
                        .fillMaxSize()
                        .keepScreenOn()
                        .background( color = colorResource( id = R.color.content_background ) )
                )
            }


            ///// Set-up Screen /////

            composable( route = ContentScreen.Setup.name ) {

                SetupScreen(
                    componentDimensions,
                    modifier = Modifier
                        .fillMaxSize()
                        .background( color = colorResource( id = R.color.content_background ) )
                )
            }

        }


        // Intercept the back navigation when we're away from the Home screen (so we can handle it ourselves). Otherwise
        // let the system deal with it - i.e. exit the app.

        BackHandler ( enabled = newContentScreen != ContentScreen.Home ) {

            coroutineScope.launch { mainViewModel.onNavigateBackClicked() }
        }

    }

}
