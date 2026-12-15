package cr.ac.utn.citafacil

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import cr.ac.utn.citafacil.data.local.SqliteAppointmentRepository
import util.util
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var repository: SqliteAppointmentRepository
    private lateinit var tvGreeting: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvTodayCount: TextView
    private lateinit var tvNextTime: TextView
    private lateinit var tvNextClient: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        repository = SqliteAppointmentRepository(this)

        tvGreeting = findViewById(R.id.tvGreeting)
        tvDate = findViewById(R.id.tvDate)
        tvTodayCount = findViewById(R.id.tvTodayCount)
        tvNextTime = findViewById(R.id.tvNextTime)
        tvNextClient = findViewById(R.id.tvNextClient)

        val btnAgenda = findViewById<Button>(R.id.btnAgenda_main)
        val btnRegister = findViewById<Button>(R.id.btnRegister_main)
        val btnLocation = findViewById<Button>(R.id.btnLocation_main)

        btnAgenda.setOnClickListener {
            util.OpenActivity(this, AgendaActivity::class.java)
        }

        btnRegister.setOnClickListener {
            util.OpenActivity(this, RegisterAppointmentActivity::class.java)
        }

        btnLocation.setOnClickListener {
            util.OpenActivity(this, LocationActivity::class.java)
        }
    }

    override fun onResume() {
        super.onResume()
        updateDashboard()
    }

    private fun updateDashboard() {
        // Dynamic time-based greeting (Morning, Afternoon, Evening)
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        tvGreeting.text = when (hour) {
            in 0..11 -> getString(R.string.greeting_morning)
            in 12..17 -> getString(R.string.greeting_afternoon)
            else -> getString(R.string.greeting_evening)
        }

        // Dynamic current date in English
        val sdf = SimpleDateFormat("EEEE, MMMM d", Locale.ENGLISH)
        tvDate.text = sdf.format(Date())

        // Dynamic summary from SQLite database
        val appointments = repository.getAppointments()
        tvTodayCount.text = appointments.size.toString()

        if (appointments.isNotEmpty()) {
            val nextAppointment = appointments.first()
            val serviceName = nextAppointment.serviceType.name.replace("_", " ")
            tvNextTime.text = nextAppointment.appointmentTime
            tvNextClient.text = "${nextAppointment.clientName} ($serviceName)"
        } else {
            tvNextTime.text = "--:--"
            tvNextClient.text = getString(R.string.label_no_next_appointment)
        }
    }
}
