package io.github.rabehx.securify

import android.app.Application

/** Work to run when the app process starts. Flavors contribute these to a Hilt set. */
fun interface AppInitializer {
    fun initialize(application: Application)
}
