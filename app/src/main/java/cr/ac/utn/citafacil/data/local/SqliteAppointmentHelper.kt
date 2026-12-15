package cr.ac.utn.citafacil.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SqliteAppointmentHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "citafacil.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_APPOINTMENTS = "appointments"
        const val COLUMN_ID = "id"
        const val COLUMN_CLIENT_NAME = "client_name"
        const val COLUMN_SERVICE_TYPE = "service_type"
        const val COLUMN_APPOINTMENT_DATE = "appointment_date"
        const val COLUMN_APPOINTMENT_TIME = "appointment_time"
        const val COLUMN_STATUS = "status"
        const val COLUMN_BARBER_NAME = "barber_name"
        const val COLUMN_NOTES = "notes"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_APPOINTMENTS (
                $COLUMN_ID TEXT PRIMARY KEY,
                $COLUMN_CLIENT_NAME TEXT NOT NULL,
                $COLUMN_SERVICE_TYPE TEXT NOT NULL,
                $COLUMN_APPOINTMENT_DATE TEXT NOT NULL,
                $COLUMN_APPOINTMENT_TIME TEXT NOT NULL,
                $COLUMN_STATUS TEXT NOT NULL,
                $COLUMN_BARBER_NAME TEXT NOT NULL,
                $COLUMN_NOTES TEXT
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_APPOINTMENTS")
        onCreate(db)
    }
}
