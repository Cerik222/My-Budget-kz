package kz.qarjyflow

import android.app.Application
import kz.qarjyflow.di.AppContainer

/**
 * Application класы. AppContainer осында бір рет жасалады.
 * Кейін мұнда қосылады: WorkManager-ді іске қосу (Нұрасыл), StrictMode (Нұрдаулет).
 */
class QarjyApp : Application() {

    /** lateinit: onCreate-те міндетті түрде толтырылады, сондықтан nullable емес. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
