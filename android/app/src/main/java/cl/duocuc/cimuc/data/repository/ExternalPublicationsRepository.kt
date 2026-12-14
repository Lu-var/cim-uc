package cl.duocuc.cimuc.data.repository

import cl.duocuc.cimuc.data.remote.CrossrefApi
import cl.duocuc.cimuc.data.remote.ExternalPublication
import cl.duocuc.cimuc.data.remote.toExternalPublication

open class ExternalPublicationsRepository(private val api: CrossrefApi) {
    open suspend fun search(query: String): List<ExternalPublication> =
        api.searchWorks(query.trim(), rows = 10)
            .message?.items.orEmpty()
            .mapNotNull { it.toExternalPublication() }
}
