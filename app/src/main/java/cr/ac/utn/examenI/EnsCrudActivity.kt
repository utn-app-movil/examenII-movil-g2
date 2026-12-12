package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.local.entities.EnsCompanyCatalogEntity
import cr.ac.utn.examenI.data.local.entities.EnsInsuranceTypeCatalogEntity
import cr.ac.utn.examenI.domain.model.EnsModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.EnsViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

class EnsCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtPolicyNum: EditText
    private lateinit var spnCompany: Spinner
    private lateinit var spnInsuranceType: Spinner
    private lateinit var txtPremium: EditText
    private lateinit var txtStartDate: EditText
    private lateinit var txtExpirationDate: EditText

    private val viewModel: EnsViewModel by viewModels()
    private var currentRecordId: String? = null
    private var companies = emptyList<EnsCompanyCatalogEntity>()
    private var insuranceTypes = emptyList<EnsInsuranceTypeCatalogEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ens_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ens_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtEmail = findViewById(R.id.ens_txtEmail)
        txtId = findViewById(R.id.ens_txtId)
        txtName = findViewById(R.id.ens_txtName)
        txtFirstName = findViewById(R.id.ens_txtFirstName)
        txtLastName = findViewById(R.id.ens_txtLastName)
        txtPhone = findViewById(R.id.ens_txtPhone)
        txtAddress = findViewById(R.id.ens_txtAddress)
        txtPolicyNum = findViewById(R.id.ens_txtPolicyNum)
        spnCompany = findViewById(R.id.ens_spnCompany)
        spnInsuranceType = findViewById(R.id.ens_spnInsuranceType)
        txtPremium = findViewById(R.id.ens_txtPremium)
        txtStartDate = findViewById(R.id.ens_txtStartDate)
        txtExpirationDate = findViewById(R.id.ens_txtExpirationDate)

        currentRecordId = intent.getStringExtra(EXTRA_ID)
        if (currentRecordId.isNullOrEmpty()) {
            txtStartDate.setText(util.formatDate(LocalDate.now()))
            txtExpirationDate.setText(util.formatDate(LocalDate.now().plusYears(1)))
        }

        lifecycleScope.launch {
            viewModel.fetchCatalog()
            loadCatalogs()
            currentRecordId?.takeIf { it.isNotEmpty() }?.let { loadExistingData(it) }
        }
    }

    private suspend fun loadCatalogs() {
        companies = viewModel.getCompanies()
        insuranceTypes = viewModel.getInsuranceTypes()
        spnCompany.adapter = createSpinnerAdapter(companies.map { it.name })
        spnInsuranceType.adapter = createSpinnerAdapter(insuranceTypes.map { it.name })

        if (companies.isEmpty() || insuranceTypes.isEmpty()) {
            Toast.makeText(this, viewModel.lastMessage ?: getString(R.string.TextDataNoFound), Toast.LENGTH_LONG).show()
        }
    }

    private fun createSpinnerAdapter(items: List<String>): ArrayAdapter<String> {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        return adapter
    }

    private suspend fun loadExistingData(recordId: String) {
        val item = viewModel.getById(recordId)
        if (item == null) {
            Toast.makeText(this, viewModel.lastMessage ?: getString(R.string.TextDataNoFound), Toast.LENGTH_LONG).show()
            return
        }
        txtId.setText(item.id)
        txtId.isEnabled = false
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtPolicyNum.setText(item.policyNum)
        val posCompany = companies.indexOfFirst {
            it.name.equals(item.company, ignoreCase = true) || it.code.equals(item.company, ignoreCase = true)
        }
        if (posCompany >= 0) spnCompany.setSelection(posCompany)
        val posType = insuranceTypes.indexOfFirst { it.name.equals(item.insuranceType, ignoreCase = true) }
        if (posType >= 0) spnInsuranceType.setSelection(posType)
        txtPremium.setText(item.premium.toString())
        txtStartDate.setText(item.startDate)
        txtExpirationDate.setText(item.expirationDate)
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phoneText = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val policyNum = txtPolicyNum.text.toString().trim()
        val premiumText = txtPremium.text.toString().trim()
        val startDateText = txtStartDate.text.toString().trim()
        val expirationDateText = txtExpirationDate.text.toString().trim()
        val company = companies.getOrNull(spnCompany.selectedItemPosition)
        val insuranceType = insuranceTypes.getOrNull(spnInsuranceType.selectedItemPosition)

        val requiredFields = listOf(id, name, firstName, lastName, phoneText, email, address,
            policyNum, premiumText, startDateText, expirationDateText)
        if (requiredFields.any { it.isEmpty() } || company == null || insuranceType == null) {
            Toast.makeText(this, "Por favor complete todos los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!phoneText.matches(Regex("\\d{8}"))) {
            Toast.makeText(this, "El teléfono debe tener 8 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        val premium = premiumText.toDoubleOrNull()
        if (premium == null || premium <= 0.0) {
            Toast.makeText(this, "La prima debe ser un monto mayor a 0.", Toast.LENGTH_SHORT).show()
            return
        }

        val startDate = util.parseStringToDateModern(startDateText)
        val expirationDate = util.parseStringToDateModern(expirationDateText)
        if (startDate == null || expirationDate == null) {
            Toast.makeText(this, "Formato de fecha inválido (yyyy-MM-dd).", Toast.LENGTH_SHORT).show()
            return
        }

        if (!expirationDate.isAfter(startDate)) {
            Toast.makeText(this, "La fecha de vencimiento debe ser posterior a la fecha de inicio.", Toast.LENGTH_SHORT).show()
            return
        }

        val model = EnsModel(
            recordId = currentRecordId.orEmpty(),
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phoneText.toInt(),
            email = email,
            address = address,
            policyNum = policyNum,
            company = company.name,
            insuranceType = insuranceType.name,
            premium = premium,
            startDate = util.formatDate(startDate),
            expirationDate = util.formatDate(expirationDate)
        )

        lifecycleScope.launch {
            if (viewModel.isPolicyNumDuplicated(model.policyNum, model.recordId)) {
                Toast.makeText(this@EnsCrudActivity, "${getString(R.string.TextDuplicateData)} (${model.policyNum})", Toast.LENGTH_LONG).show()
                return@launch
            }

            val success = viewModel.save(model, currentRecordId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@EnsCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                val message = listOfNotNull(getString(R.string.TextSaveError), viewModel.lastMessage).joinToString("\n")
                Toast.makeText(this@EnsCrudActivity, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun doDelete() {
        val recordId = currentRecordId
        if (recordId.isNullOrEmpty()) {
            Toast.makeText(this, getString(R.string.TextDataNoFound), Toast.LENGTH_SHORT).show()
            return
        }
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(recordId)
                if (success) {
                    Toast.makeText(this@EnsCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val message = listOfNotNull(getString(R.string.TextDeleteError), viewModel.lastMessage).joinToString("\n")
                    Toast.makeText(this@EnsCrudActivity, message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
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
