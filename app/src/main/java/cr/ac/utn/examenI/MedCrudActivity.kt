package cr.ac.utn.examenI

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import cr.ac.utn.examenI.domain.model.MedModel
import cr.ac.utn.examenI.domain.validation.MedField
import cr.ac.utn.examenI.domain.validation.MedValidator
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.MedViewModel
import cr.ac.utn.examenI.viewmodel.MedViewModelFactory
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class MedCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtBP: EditText
    private lateinit var txtWeight: EditText
    private lateinit var txtHeight: EditText
    private lateinit var txtOxygen: EditText
    private lateinit var txtDateTime: EditText
    private lateinit var lyMedications: LinearLayout
    private lateinit var txtMedicationsEmpty: TextView

    private val viewModel: MedViewModel by viewModels { MedViewModelFactory(application) }
    private val selectedMedications = linkedSetOf<String>()
    private var availableDrugs: List<String> = emptyList()
    private var currentId: String? = null
    private var isSaving = false

    private val fieldViews: Map<MedField, EditText> by lazy {
        mapOf(
            MedField.ID to txtId,
            MedField.NAME to txtName,
            MedField.FIRST_NAME to txtFirstName,
            MedField.LAST_NAME to txtLastName,
            MedField.PHONE to txtPhone,
            MedField.EMAIL to txtEmail,
            MedField.ADDRESS to txtAddress,
            MedField.BLOOD_PRESSURE to txtBP,
            MedField.WEIGHT to txtWeight,
            MedField.HEIGHT to txtHeight,
            MedField.OXYGEN to txtOxygen,
            MedField.DATE_TIME to txtDateTime
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_med_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        txtDateTime.setOnClickListener { pickDateTime() }

        observeDrugs()
        lifecycleScope.launch { viewModel.fetchCatalog() }

        currentId = intent.getStringExtra(EXTRA_ID)
        val recordId = currentId
        if (recordId.isNullOrEmpty()) {
            txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
        } else {
            loadExistingData(recordId)
        }
    }

    private fun bindViews() {
        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtPhone = findViewById(R.id.txtPhone)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)
        txtBP = findViewById(R.id.txtBP)
        txtWeight = findViewById(R.id.txtWeight)
        txtHeight = findViewById(R.id.txtHeight)
        txtOxygen = findViewById(R.id.txtOxygen)
        txtDateTime = findViewById(R.id.txtDateTime)
        lyMedications = findViewById(R.id.lyMedications)
        txtMedicationsEmpty = findViewById(R.id.txtMedicationsEmpty)
    }

    private fun observeDrugs() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.drugsFlow.collect { drugs ->
                    availableDrugs = drugs
                    renderMedications()
                }
            }
        }
    }

    private fun renderMedications() {
        lyMedications.removeAllViews()
        val names = (availableDrugs + selectedMedications).distinct()
        txtMedicationsEmpty.visibility = if (names.isEmpty()) TextView.VISIBLE else TextView.GONE
        names.forEach { name ->
            val checkBox = CheckBox(this).apply {
                text = name
                isChecked = name in selectedMedications
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedMedications.add(name) else selectedMedications.remove(name)
                }
            }
            lyMedications.addView(checkBox)
        }
    }

    private fun loadExistingData(recordId: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(recordId)
            if (item == null) {
                Toast.makeText(this@MedCrudActivity, getString(R.string.TextDataNoFound), Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            txtId.setText(item.id)
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(item.phoneNumber)
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtBP.setText(item.bloodPressure)
            txtWeight.setText(item.weight.toString())
            txtHeight.setText(item.height.toString())
            txtOxygen.setText(item.oxygen.toString())
            txtDateTime.setText(item.dateTime)
            selectedMedications.clear()
            selectedMedications.addAll(item.medications)
            renderMedications()
        }
    }

    private fun pickDateTime() {
        val base = util.parseStringToDateTimeModern(txtDateTime.text.toString()) ?: LocalDateTime.now()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                TimePickerDialog(
                    this,
                    { _, hour, minute ->
                        val picked = LocalDateTime.of(year, month + 1, day, hour, minute)
                        txtDateTime.setText(util.formatDateTime(picked))
                    },
                    base.hour,
                    base.minute,
                    true
                ).show()
            },
            base.year,
            base.monthValue - 1,
            base.dayOfMonth
        ).show()
    }

    private fun readForm(): MedModel {
        val rawDateTime = txtDateTime.text.toString().trim()
        val normalizedDateTime = util.parseStringToDateTimeModern(rawDateTime)
            ?.let { util.formatDateTime(it) }
            ?: rawDateTime
        return MedModel(
            recordId = currentId.orEmpty(),
            id = txtId.text.toString().trim(),
            name = txtName.text.toString().trim(),
            firstName = txtFirstName.text.toString().trim(),
            lastName = txtLastName.text.toString().trim(),
            phoneNumber = txtPhone.text.toString().trim(),
            email = txtEmail.text.toString().trim(),
            address = txtAddress.text.toString().trim(),
            medications = selectedMedications.toList(),
            bloodPressure = txtBP.text.toString().trim(),
            weight = parseDecimal(txtWeight),
            height = parseDecimal(txtHeight),
            oxygen = parseDecimal(txtOxygen),
            dateTime = normalizedDateTime
        )
    }

    private fun parseDecimal(field: EditText): Double =
        field.text.toString().trim().replace(',', '.').toDoubleOrNull() ?: 0.0

    private fun showErrors(errors: Map<MedField, String>) {
        errors.forEach { (field, message) -> fieldViews.getValue(field).error = message }
        fieldViews[errors.keys.first()]?.requestFocus()
    }

    private fun doSave() {
        if (isSaving) return
        fieldViews.values.forEach { it.error = null }
        val model = readForm()
        val errors = MedValidator.validate(model)
        if (errors.isNotEmpty()) {
            showErrors(errors)
            return
        }
        isSaving = true
        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            isSaving = false
            if (success) {
                Toast.makeText(this@MedCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                val message = viewModel.lastErrorMessage ?: getString(R.string.TextSaveError)
                Toast.makeText(this@MedCrudActivity, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun doDelete() {
        val recordId = currentId
        if (recordId.isNullOrEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(recordId)
                if (success) {
                    Toast.makeText(this@MedCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val message = viewModel.lastErrorMessage ?: getString(R.string.TextDeleteError)
                    Toast.makeText(this@MedCrudActivity, message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.mnu_delete)?.isVisible = !currentId.isNullOrEmpty()
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.mnu_save -> { doSave(); true }
            R.id.mnu_delete -> { doDelete(); true }
            R.id.mnu_cancel -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}