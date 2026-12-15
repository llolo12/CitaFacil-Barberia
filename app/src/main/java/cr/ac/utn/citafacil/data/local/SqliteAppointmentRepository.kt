package cr.ac.utn.citafacil.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import cr.ac.utn.citafacil.domain.model.Appointment
import cr.ac.utn.citafacil.domain.model.AppointmentStatus
import cr.ac.utn.citafacil.domain.model.ServiceType
import cr.ac.utn.citafacil.domain.repository.IAppointmentRepository

class SqliteAppointmentRepository(context: Context) : IAppointmentRepository {

    private val dbHelper = SqliteAppointmentHelper(context)

    fun getNextAppointmentId(): String {
        val db = dbHelper.readableDatabase
        var maxId = 0
        val cursor = db.rawQuery(
            "SELECT MAX(CAST(${SqliteAppointmentHelper.COLUMN_ID} AS INTEGER)) FROM ${SqliteAppointmentHelper.TABLE_APPOINTMENTS}",
            null
        )
        cursor.use {
            if (it.moveToFirst() && !it.isNull(0)) {
                maxId = it.getInt(0)
            }
        }
        return (maxId + 1).toString()
    }

    fun isTimeSlotBooked(date: String, time: String, excludeId: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            SqliteAppointmentHelper.TABLE_APPOINTMENTS,
            null,
            "${SqliteAppointmentHelper.COLUMN_APPOINTMENT_DATE} = ? AND ${SqliteAppointmentHelper.COLUMN_APPOINTMENT_TIME} = ? AND ${SqliteAppointmentHelper.COLUMN_ID} != ?",
            arrayOf(date.trim(), time.trim(), excludeId.trim()),
            null,
            null,
            null
        )
        return cursor.use { it.count > 0 }
    }

    override fun addAppointment(appointment: Appointment) {
        val db = dbHelper.writableDatabase
        val finalId = if (appointment.id.trim().isEmpty()) getNextAppointmentId() else appointment.id.trim()
        val values = ContentValues().apply {
            put(SqliteAppointmentHelper.COLUMN_ID, finalId)
            put(SqliteAppointmentHelper.COLUMN_CLIENT_NAME, appointment.clientName)
            put(SqliteAppointmentHelper.COLUMN_SERVICE_TYPE, appointment.serviceType.name)
            put(SqliteAppointmentHelper.COLUMN_APPOINTMENT_DATE, appointment.appointmentDate)
            put(SqliteAppointmentHelper.COLUMN_APPOINTMENT_TIME, appointment.appointmentTime)
            put(SqliteAppointmentHelper.COLUMN_STATUS, appointment.status.name)
            put(SqliteAppointmentHelper.COLUMN_BARBER_NAME, appointment.barberName)
            put(SqliteAppointmentHelper.COLUMN_NOTES, appointment.notes)
        }
        db.insertWithOnConflict(
            SqliteAppointmentHelper.TABLE_APPOINTMENTS,
            null,
            values,
            android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    override fun updateAppointment(appointment: Appointment) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(SqliteAppointmentHelper.COLUMN_CLIENT_NAME, appointment.clientName)
            put(SqliteAppointmentHelper.COLUMN_SERVICE_TYPE, appointment.serviceType.name)
            put(SqliteAppointmentHelper.COLUMN_APPOINTMENT_DATE, appointment.appointmentDate)
            put(SqliteAppointmentHelper.COLUMN_APPOINTMENT_TIME, appointment.appointmentTime)
            put(SqliteAppointmentHelper.COLUMN_STATUS, appointment.status.name)
            put(SqliteAppointmentHelper.COLUMN_BARBER_NAME, appointment.barberName)
            put(SqliteAppointmentHelper.COLUMN_NOTES, appointment.notes)
        }
        db.update(
            SqliteAppointmentHelper.TABLE_APPOINTMENTS,
            values,
            "${SqliteAppointmentHelper.COLUMN_ID} = ?",
            arrayOf(appointment.id.trim())
        )
    }

    override fun deleteAppointment(id: String) {
        val db = dbHelper.writableDatabase
        db.delete(
            SqliteAppointmentHelper.TABLE_APPOINTMENTS,
            "${SqliteAppointmentHelper.COLUMN_ID} = ?",
            arrayOf(id.trim())
        )
    }

    override fun getAppointments(): List<Appointment> {
        val list = mutableListOf<Appointment>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            SqliteAppointmentHelper.TABLE_APPOINTMENTS,
            null,
            null,
            null,
            null,
            null,
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToAppointment(it))
            }
        }
        return list
    }

    override fun getById(id: String): Appointment? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            SqliteAppointmentHelper.TABLE_APPOINTMENTS,
            null,
            "${SqliteAppointmentHelper.COLUMN_ID} = ?",
            arrayOf(id.trim()),
            null,
            null,
            null
        )
        return cursor.use {
            if (it.moveToFirst()) {
                cursorToAppointment(it)
            } else {
                null
            }
        }
    }

    private fun cursorToAppointment(cursor: Cursor): Appointment {
        val idIndex = cursor.getColumnIndexOrThrow(SqliteAppointmentHelper.COLUMN_ID)
        val nameIndex = cursor.getColumnIndexOrThrow(SqliteAppointmentHelper.COLUMN_CLIENT_NAME)
        val serviceIndex = cursor.getColumnIndexOrThrow(SqliteAppointmentHelper.COLUMN_SERVICE_TYPE)
        val dateIndex = cursor.getColumnIndexOrThrow(SqliteAppointmentHelper.COLUMN_APPOINTMENT_DATE)
        val timeIndex = cursor.getColumnIndexOrThrow(SqliteAppointmentHelper.COLUMN_APPOINTMENT_TIME)
        val statusIndex = cursor.getColumnIndexOrThrow(SqliteAppointmentHelper.COLUMN_STATUS)
        val barberIndex = cursor.getColumnIndexOrThrow(SqliteAppointmentHelper.COLUMN_BARBER_NAME)
        val notesIndex = cursor.getColumnIndexOrThrow(SqliteAppointmentHelper.COLUMN_NOTES)

        val serviceStr = cursor.getString(serviceIndex)
        val statusStr = cursor.getString(statusIndex)

        val serviceType = try {
            ServiceType.valueOf(serviceStr)
        } catch (_: Exception) {
            ServiceType.HAIRCUT
        }

        val status = try {
            AppointmentStatus.valueOf(statusStr)
        } catch (_: Exception) {
            AppointmentStatus.CONFIRMED
        }

        return Appointment(
            id = cursor.getString(idIndex),
            clientName = cursor.getString(nameIndex),
            serviceType = serviceType,
            appointmentDate = cursor.getString(dateIndex),
            appointmentTime = cursor.getString(timeIndex),
            status = status,
            barberName = cursor.getString(barberIndex),
            notes = cursor.getString(notesIndex) ?: ""
        )
    }
}
