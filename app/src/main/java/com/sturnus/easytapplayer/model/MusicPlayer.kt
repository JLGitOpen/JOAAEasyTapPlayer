/*****************************************************
 *
 * MusicPlayer.kt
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

import java.io.File

import javax.inject.Inject
import javax.inject.Singleton

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

import android.content.Context
import android.media.MediaPlayer
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.sturnus.easytapplayer.AppConstants

import dagger.hilt.android.qualifiers.ApplicationContext

import com.sturnus.easytapplayer.model.data.Track
import com.sturnus.easytapplayer.model.data.PlayerState


///// Class Declaration /////

/*****************************************************
 *
 * Manages playback of music
 *
 *****************************************************/
@Singleton
class MusicPlayer @Inject constructor( @param:ApplicationContext private val context : Context ) {


    ////////// Companion Object //////////

    companion object {

        const val LOG_TAG                      = "MusicPlayer"

        const val DEBUGGING_ENABLED            = false

        const val STATE_UPDATE_INTERVAL_MILLIS = 1000L  // 1 second
    }


    ////////// Properties //////////

    private var mediaPlayer         : MediaPlayer? = null

    private val handler             : Handler  by lazy { Handler( Looper.myLooper()!! ) }

    private val stateUpdateRunnable : Runnable = Runnable {

        // Get the playback state and update it

        mediaPlayer?.let { mediaPlayer ->

            val currentPosition  = mediaPlayer.currentPosition
            val duration         = mediaPlayer.duration

            val progressFraction = currentPosition.toFloat() / duration.toFloat().coerceAtLeast( 1f )

            playerStateFlow.update { playerStateFlow ->

                playerStateFlow.copy( currentlyPlayingTrack = currentTrack, currentTrackProgressFraction = progressFraction )
            }

            if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "Track progress : $progressFraction" )
        }


        // Re-post ourselves after a delay
        handler.postDelayed( stateUpdateRunnable, STATE_UPDATE_INTERVAL_MILLIS )
    }


    var currentTrack : Track? = null


    val playerStateFlow = MutableStateFlow( value = PlayerState() )


    // The absolute path of the app's private music directory on the (emulated) sdcard
    private val musicFileDirectoryPath : String
        get() = context.getExternalFilesDir( Environment.DIRECTORY_MUSIC )!!.absolutePath


    ////////// Constructor(s) //////////


    ////////// Function(s) //////////

    /*****************************************************
     *
     * Stops playback
     *
     *****************************************************/
    fun ensureStopped() {

        try {

            // Stop any state updates
            handler.removeCallbacks( stateUpdateRunnable )


            // Stop the media player, if it is running, and get rid of it.

            mediaPlayer?.apply {

                stop()

                mediaPlayer  = null
                currentTrack = null
            }

        } catch ( throwable: Throwable ) {

            Log.e( LOG_TAG, "Error stopping playback", throwable )
        }


        // Do a final state update to clear any currently playing track

        playerStateFlow.update { playerStateFlow ->

            playerStateFlow.copy( currentlyPlayingTrack = null, currentTrackProgressFraction = 0f )
        }
    }


    /*****************************************************
     *
     * Ensures that a track is playing. If nothing is currently
     * playing, the track is started. If a different track is playing,
     * it is stopped first before this one is started.
     *
     *****************************************************/
    fun ensurePlaying( track: Track ) {

        // See what state we're currently in

        when {

            mediaPlayer != null && currentTrack?.matchesFileName( track ) == true -> {
                // The requested track is already playing - do nothing
            }

            else -> {

                ensureStopped()

                play( track )
            }
        }
    }


    /*****************************************************
     *
     * Starts playing a track.
     *
     *****************************************************/
    private fun play( track : Track ) {

        // Generate the path of the music file to play. It should be stored in the app's private music directory on the (emulated) sdcard.
        val musicFilePath = musicFileDirectoryPath + "/" + track.fileName


        // Try and start playback

        try {

            if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "Attempting to create media player for $musicFilePath" )

            mediaPlayer = MediaPlayer().apply {

                // When playback is complete - clean up

                setOnCompletionListener {

                    // Save the completed time of the track

                    currentTrack?.let { track ->

                        playerStateFlow.update { playerStateFlow ->

                            playerStateFlow.copy( trackLastCompletedUTCMillisByFileName = playerStateFlow.trackLastCompletedUTCMillisByFileName.apply { put( track.fileName, System.currentTimeMillis() ) } )
                        }
                    }

                    ensureStopped()
                }

                setDataSource( musicFilePath )

                prepare()


                // If the volume fraction is something other that 1.0, we need to set a new volume for the media player.
                // Do this now, before playback is started.

                if ( track.volumeFraction < AppConstants.UNITY_VOLUME_FRACTION ) {

                    setVolume( track.volumeFraction, track.volumeFraction )
                }


                start()

                currentTrack = track

                // Start updating the state immediately
                handler.post( stateUpdateRunnable )
            }

        } catch ( throwable: Throwable ) {

            Log.e( LOG_TAG, "Unable to play $musicFilePath", throwable )

            ensureStopped()
        }
    }


    /*****************************************************
     *
     * Returns true if a file path is that of a playable music files
     *
     *****************************************************/
    private fun isPlayableMusicFile( filePath: String ) : Boolean =

        MediaPlayer().let { mediaPlayer ->

            try {

                mediaPlayer.setDataSource( filePath )

                mediaPlayer.prepare()

                true

            } catch ( throwable : Throwable ) {

                if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "Error preparing $filePath", throwable )

                false

            } finally {

                mediaPlayer.release()
            }
        }


    /*****************************************************
     *
     * Returns a list of available music files
     *
     *****************************************************/
    fun getAvailableFiles() : Collection<String> =

        ArrayList<String>().also { fileNameArrayList ->

            // Find the app's private music directory

            val musicDirectory = File( musicFileDirectoryPath )

            if ( musicDirectory.isDirectory ) {

                // Get all the files, go through each one, and check if it's a playable music file.

                val fileList = musicDirectory.listFiles()

                fileList?.forEach { candidateFile ->

                    if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "Checking file : ${candidateFile.name}" )

                    if ( isPlayableMusicFile( candidateFile.absolutePath ) ) {

                        if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "  - playable" )

                        fileNameArrayList.add( candidateFile.name )

                    } else {

                        if ( DEBUGGING_ENABLED ) Log.d( LOG_TAG, "  - unplayable" )
                    }
                }
            }
        }

}


///// Composable Function(s) /////
