package cl.duocuc.cimuc

import android.app.Application
import cl.duocuc.cimuc.data.local.AppDatabase
import cl.duocuc.cimuc.data.remote.ApiFactory
import cl.duocuc.cimuc.data.remote.UserSessionStore
import cl.duocuc.cimuc.data.repository.AccountRepository
import cl.duocuc.cimuc.data.repository.CimRepository
import cl.duocuc.cimuc.data.repository.ContactoRepository
import cl.duocuc.cimuc.data.repository.ExternalPublicationsRepository

// Punto único de composición de la capa de datos (N1 / arquitectura MVVM)
class CimApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.get(this) }
    val userSession: UserSessionStore by lazy { UserSessionStore() }
    private val cimApi by lazy { ApiFactory.cimApi() }
    val cimRepository: CimRepository by lazy { CimRepository(database, cimApi) }
    val contactoRepository: ContactoRepository by lazy { ContactoRepository(database, cimApi, userSession) }
    val accountRepository: AccountRepository by lazy { AccountRepository(cimApi, userSession) }
    val externalPublicationsRepository by lazy {
        ExternalPublicationsRepository(ApiFactory.crossrefApi())
    }
}
