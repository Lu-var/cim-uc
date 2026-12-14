package cl.duocuc.cimuc.data.repository

import cl.duocuc.cimuc.data.local.AppDatabase
import cl.duocuc.cimuc.data.local.entity.SolicitudContactoEntity
import cl.duocuc.cimuc.data.local.relation.SolicitudConProyecto
import cl.duocuc.cimuc.data.remote.CimApi
import cl.duocuc.cimuc.data.remote.SaveContactRequestDto
import cl.duocuc.cimuc.data.remote.UserSessionStore
import cl.duocuc.cimuc.domain.model.SolicitudContacto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

open class ContactoRepository(
    private val database: AppDatabase? = null,
    private val api: CimApi? = null,
    private val sessionStore: UserSessionStore? = null
) {

    open suspend fun guardarSolicitud(
        nombre: String,
        correo: String,
        mensaje: String,
        idProyectoReferido: Int,
        fecha: String? = null,
        organizacion: String = "",
        motivo: String = ""
    ): Long {
        val db = database ?: return -1L
        val fechaRegistro = fecha ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val service = api
        val session = sessionStore?.current()
        if (service != null && session != null) {
            service.createContactRequest(
                authorization = session.authorization,
                request = SaveContactRequestDto(
                    projectId = idProyectoReferido.toLong(),
                    contactName = nombre.trim(),
                    contactEmail = correo.trim(),
                    organization = organizacion.trim(),
                    reason = motivo.trim(),
                    message = mensaje.trim()
                )
            )
        }
        val entity = SolicitudContactoEntity(
            nombreContacto = nombre.trim(),
            correoFicticio = correo.trim(),
            organizacion = organizacion.trim(),
            motivo = motivo.trim(),
            mensaje = mensaje.trim(),
            fecha = fechaRegistro,
            idContenidoReferido = idProyectoReferido
        )
        return db.solicitudContactoDao().insert(entity)
    }

    open suspend fun getRemoteSolicitudes(): List<cl.duocuc.cimuc.data.remote.ContactRequestDto> {
        val service = api ?: return emptyList()
        val session = sessionStore?.current() ?: return emptyList()
        return service.getContactRequests(session.authorization)
    }

    open suspend fun actualizarSolicitudRemota(
        id: Long,
        solicitud: SaveContactRequestDto
    ): cl.duocuc.cimuc.data.remote.ContactRequestDto {
        val service = api ?: error("El servicio remoto no está configurado.")
        val session = sessionStore?.current() ?: error("Inicia sesión para continuar.")
        return service.updateContactRequest(session.authorization, id, solicitud)
    }

    open suspend fun eliminarSolicitudRemota(id: Long) {
        val service = api ?: error("El servicio remoto no está configurado.")
        val session = sessionStore?.current() ?: error("Inicia sesión para continuar.")
        service.deleteContactRequest(session.authorization, id)
    }

    open fun getSolicitudById(id: Int): Flow<SolicitudContacto?> {
        val db = database ?: return emptyFlow()
        return db.solicitudContactoDao().getWithProyectoById(id).map { it?.toDomain() }
    }

    open fun getAllSolicitudes(): Flow<List<SolicitudContacto>> {
        val db = database ?: return emptyFlow()
        return db.solicitudContactoDao().getAll().map { list ->
            list.map {
                SolicitudContacto(
                    id = it.idSolicitud,
                    nombreContacto = it.nombreContacto,
                    correoFicticio = it.correoFicticio,
                    organizacion = it.organizacion,
                    motivo = it.motivo,
                    mensaje = it.mensaje,
                    fecha = it.fecha,
                    idContenidoReferido = it.idContenidoReferido
                )
            }
        }
    }

    private fun SolicitudConProyecto.toDomain(): SolicitudContacto {
        return SolicitudContacto(
            id = solicitud.idSolicitud,
            nombreContacto = solicitud.nombreContacto,
            correoFicticio = solicitud.correoFicticio,
            organizacion = solicitud.organizacion,
            motivo = solicitud.motivo,
            mensaje = solicitud.mensaje,
            fecha = solicitud.fecha,
            idContenidoReferido = solicitud.idContenidoReferido,
            proyectoReferidoTitulo = proyectoReferido?.titulo.orEmpty()
        )
    }
}
