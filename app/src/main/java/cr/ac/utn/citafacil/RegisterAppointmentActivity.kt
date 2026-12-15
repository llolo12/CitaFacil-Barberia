package cr.ac.utn.citafacil

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import cr.ac.utn.citafacil.data.local.SqliteAppointmentRepository
import cr.ac.utn.citafacil.domain.model.Appointment
import cr.ac.utn.citafacil.domain.model.AppointmentStatus
import cr.ac.utn.citafacil.domain.model.ServiceType
import cr.ac.utn.citafacil.viewmodel.AppointmentViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegisterAppointmentActivity : AppCompatActivity() {

    private lateinit var viewModel: AppointmentViewModel
    private lateinit var repository: SqliteAppointmentRepository
    private lateinit var etId: EditText
    private lateinit var etClientName: EditText
    private lateinit var etPhone: EditText
    private lateinit var spinnerService: Spinner
    private lateinit var etDate: EditText
    private lateinit var etTime: EditText

    private lateinit var btnSearch: Button
    private lateinit var btnSave: Button
    private lateinit var btnRemove: Button

    private var selectedYear: Int = -1
    private var selectedMonth: Int = -1
    private var selectedDay: Int = -1
    private var selectedHourOfDay: Int = -1
    private var selectedMinuteOfDay: Int = -1
    private var isEditMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        repository = SqliteAppointmentRepository(this)
        viewModel = AppointmentViewModel(repository)

        etId = findViewById(R.id.etId_Register)
        etClientName = findViewById(R.id.etClientName_Register)
        etPhone = findViewById(R.id.etPhone_Register)
        spinnerService = findViewById(R.id.spinnerService_Register)
        etDate = findViewById(R.id.etDate_Register)
        etTime = findViewById(R.id.etTime_Register)

        btnSearch = findViewById(R.id.btnSearch_Register)
        btnSave = findViewById(R.id.btnSave_Register)
        btnRemove = findViewById(R.id.btnRemove_Register)

        // Setup Spinner Adapter for services
        val services = listOf("Classic Haircut", "Beard Trim", "Haircut & Beard", "Hair Coloring")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, services)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerService.adapter = adapter

        // Setup DatePicker Dialog for Date field (Prevents selecting past dates)
        etDate.isFocusable = false
        etDate.isClickable = true
        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                this,
                { _, sYear, sMonth, sDay ->
                    selectedYear = sYear
                    selectedMonth = sMonth
                    selectedDay = sDay
                    val selectedCalendar = Calendar.getInstance().apply {
                        set(sYear, sMonth, sDay)
                    }
                    val sdf = SimpleDateFormat("EEE, MMM d, yyyy", Locale.ENGLISH)
                    etDate.setText(sdf.format(selectedCalendar.time))
                },
                year,
                month,
                day
            )
            // Restrict calendar so user cannot select dates in the past
            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
            datePickerDialog.show()
        }

        // Setup TimePicker Dialog for Time field (Validates 8:00 AM to 8:00 PM operating hours)
        etTime.isFocusable = false
        etTime.isClickable = true
        etTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePickerDialog = TimePickerDialog(
                this,
                { _, selectedHour, selectedMinute ->
                    // Barbershop operating hours: 8:00 AM (8) to 8:00 PM (20)
                    if (selectedHour < 8 || selectedHour >= 20) {
                        Toast.makeText(this, getString(R.string.msg_opening_hours_error), Toast.LENGTH_LONG).show()
                    } else {
                        selectedHourOfDay = selectedHour
                        selectedMinuteOfDay = selectedMinute
                        val amPm = if (selectedHour >= 12) "PM" else "AM"
                        val hour12 = if (selectedHour % 12 == 0) 12 else selectedHour % 12
                        val formattedTime = String.format(Locale.ENGLISH, "%02d:%02d %s", hour12, selectedMinute, amPm)
                        etTime.setText(formattedTime)
                    }
                },
                hour,
                minute,
                false
            )
            timePickerDialog.show()
        }

        // Check intent extras for edit mode from other activities
        val extraId = intent.getStringExtra("appointment_id") ?: intent.getStringExtra("cr.ac.utn.citafacil.id")
        if (!extraId.isNullOrBlank()) {
            etId.setText(extraId)
            searchAppointment(extraId)
        } else {
            // Auto-assign next ticket number (1, 2, 3...)
            etId.setText(repository.getNextAppointmentId())
        }

        // Search action for CRUD Edit mode
        btnSearch.setOnClickListener {
            val id = etId.text.toString().trim()
            if (id.isNotEmpty()) {
                searchAppointment(id)
            } else {
                Toast.makeText(this, getString(R.string.msg_enter_id_search), Toast.LENGTH_SHORT).show()
            }
        }

        // Save / Update action
        btnSave.setOnClickListener {
            val name = etClientName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val dateStr = etDate.text.toString().trim()
            val timeStr = etTime.text.toString().trim()
            val idInput = etId.text.toString().trim()
            val selectedServiceIndex = spinnerService.selectedItemPosition

            if (name.isEmpty() || dateStr.isEmpty() || timeStr.isEmpty()) {
                Toast.makeText(this, R.string.msg_fill_fields, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validation: Check operating hours (8:00 AM - 8:00 PM)
            if (selectedHourOfDay in 0..7 || selectedHourOfDay >= 20) {
                Toast.makeText(this, getString(R.string.msg_opening_hours_error), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Validation: Check if selected date + time has already passed today
            if (selectedYear > 0 && selectedMonth >= 0 && selectedDay > 0 && selectedHourOfDay >= 0) {
                val now = Calendar.getInstance()
                val selectedCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, selectedYear)
                    set(Calendar.MONTH, selectedMonth)
                    set(Calendar.DAY_OF_MONTH, selectedDay)
                    set(Calendar.HOUR_OF_DAY, selectedHourOfDay)
                    set(Calendar.MINUTE, selectedMinuteOfDay)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                if (selectedCal.before(now)) {
                    Toast.makeText(this, getString(R.string.msg_past_time_error), Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
            }

            val appointmentId = if (idInput.isNotEmpty()) idInput else repository.getNextAppointmentId()

            // Validation: Check if time slot is already booked for another appointment on the same date/time
            if (repository.isTimeSlotBooked(dateStr, timeStr, appointmentId)) {
                Toast.makeText(this, getString(R.string.msg_time_slot_occupied), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val serviceType = when (selectedServiceIndex) {
                0 -> ServiceType.HAIRCUT
                1 -> ServiceType.BEARD_TRIM
                2 -> ServiceType.HAIRCUT_AND_BEARD
                else -> ServiceType.HAIR_COLORING
            }

            val appointment = Appointment(
                id = appointmentId,
                clientName = name,
                serviceType = serviceType,
                appointmentDate = dateStr,
                appointmentTime = timeStr,
                status = AppointmentStatus.CONFIRMED,
                barberName = phone.ifEmpty { "Barber 1" },
                notes = "Reference photo attached"
            )

            if (isEditMode || (idInput.isNotEmpty() && viewModel.getAppointmentById(idInput) != null)) {
                // Confirmation dialog for Update operation
                AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_update_title)
                    .setMessage(R.string.dialog_update_message)
                    .setPositiveButton(R.string.btn_yes) { _, _ ->
                        viewModel.updateAppointment(appointment)
                        Toast.makeText(this, R.string.msg_appointment_updated, Toast.LENGTH_SHORT).show()
                        cleanScreen()
                        finish()
                    }
                    .setNegativeButton(R.string.btn_no, null)
                    .show()
            } else {
                viewModel.saveAppointment(appointment)
                Toast.makeText(this, R.string.msg_appointment_saved, Toast.LENGTH_SHORT).show()
                cleanScreen()
                finish()
            }
        }

        // Delete action with confirmation dialog
        btnRemove.setOnClickListener {
            val id = etId.text.toString().trim()
            if (id.isNotEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_message)
                    .setPositiveButton(R.string.btn_yes) { _, _ ->
                        viewModel.removeAppointment(id)
                        Toast.makeText(this, R.string.msg_appointment_deleted, Toast.LENGTH_SHORT).show()
                        cleanScreen()
                        finish()
                    }
                    .setNegativeButton(R.string.btn_no, null)
                    .show()
            } else {
                Toast.makeText(this, getString(R.string.msg_enter_id_delete), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun searchAppointment(id: String) {
        val appointment = viewModel.getAppointmentById(id)
        if (appointment != null) {
            isEditMode = true
            etId.isEnabled = false
            etClientName.setText(appointment.clientName)
            etPhone.setText(appointment.barberName)
            etDate.setText(appointment.appointmentDate)
            etTime.setText(appointment.appointmentTime)

            val serviceIndex = when (appointment.serviceType) {
                ServiceType.HAIRCUT -> 0
                ServiceType.BEARD_TRIM -> 1
                ServiceType.HAIRCUT_AND_BEARD -> 2
                ServiceType.HAIR_COLORING -> 3
            }
            spinnerService.setSelection(serviceIndex)
            Toast.makeText(this, getString(R.string.msg_appointment_found), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, getString(R.string.msg_appointment_not_found), Toast.LENGTH_SHORT).show()
        }
    }

    private fun cleanScreen() {
        isEditMode = false
        selectedYear = -1
        selectedMonth = -1
        selectedDay = -1
        selectedHourOfDay = -1
        selectedMinuteOfDay = -1
        etId.isEnabled = true
        etId.setText(repository.getNextAppointmentId())
        etClientName.setText("")
        etPhone.setText("")
        etDate.setText("")
        etTime.setText("")
        spinnerService.setSelection(0)
    }
}
