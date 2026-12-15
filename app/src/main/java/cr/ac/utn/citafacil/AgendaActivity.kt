package cr.ac.utn.citafacil

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import cr.ac.utn.citafacil.data.local.SqliteAppointmentRepository
import cr.ac.utn.citafacil.domain.model.Appointment

class AgendaActivity : AppCompatActivity() {

    private lateinit var repository: SqliteAppointmentRepository
    private lateinit var listView: ListView
    private lateinit var tvEmpty: TextView
    private var appointmentsList: List<Appointment> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agenda)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        repository = SqliteAppointmentRepository(this)
        listView = findViewById(R.id.lvAppointments_Agenda)
        tvEmpty = findViewById(R.id.tvEmptyAgenda)

        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddAppointment)
        fabAdd.setOnClickListener {
            val intent = Intent(this, RegisterAppointmentActivity::class.java)
            startActivity(intent)
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            if (position in appointmentsList.indices) {
                val selected = appointmentsList[position]
                val intent = Intent(this, RegisterAppointmentActivity::class.java).apply {
                    putExtra("appointment_id", selected.id)
                }
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadAppointments()
    }

    private fun loadAppointments() {
        appointmentsList = repository.getAppointments()
        if (appointmentsList.isEmpty()) {
            listView.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            listView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE

            val adapter = object : ArrayAdapter<Appointment>(
                this,
                R.layout.item_appointment_agenda,
                appointmentsList
            ) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = convertView ?: LayoutInflater.from(context).inflate(
                        R.layout.item_appointment_agenda,
                        parent,
                        false
                    )
                    val appointment = getItem(position)
                    val tvTitle = view.findViewById<TextView>(R.id.tvItemTitle)
                    val tvDetails = view.findViewById<TextView>(R.id.tvItemDetails)

                    if (appointment != null) {
                        val serviceName = appointment.serviceType.name.replace("_", " ")
                        tvTitle.text = "${appointment.clientName} - $serviceName"
                        tvDetails.text = "ID: ${appointment.id} | Date: ${appointment.appointmentDate} at ${appointment.appointmentTime}"
                    }
                    return view
                }
            }
            listView.adapter = adapter
        }
    }
}
