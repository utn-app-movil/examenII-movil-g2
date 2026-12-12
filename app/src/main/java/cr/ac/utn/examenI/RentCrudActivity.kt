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
import cr.ac.utn.examenI.data.local.entities.CantonEntity
import cr.ac.utn.examenI.data.local.entities.DistrictEntity
import cr.ac.utn.examenI.data.local.entities.ProvinceEntity
import cr.ac.utn.examenI.domain.model.RentModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.RentViewModel
import cr.ac.utn.examenI.viewmodel.TerritoryViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

class RentCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnProvince: Spinner
    private lateinit var spnCanton: Spinner
    private lateinit var spnDistrict: Spinner
    private lateinit var spnPropertyCode: Spinner
    private lateinit var txtMonthlyRent: EditText
    private lateinit var txtDeposit: EditText
    private lateinit var txtStartDate: EditText
    private lateinit var txtEndDate: EditText

    private val viewModel: RentViewModel by viewModels()
    private val territoryViewModel: TerritoryViewModel by viewModels()
    private var currentId: String? = null
    private val propertyCodes = mutableListOf("DEP-101", "DEP-102", "DEP-201", "DEP-202", "CASA-301")

    private var provincesList = emptyList<ProvinceEntity>()
    private var cantonsList = emptyList<CantonEntity>()
    private var districtsList = emptyList<DistrictEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_rent_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtPhone = findViewById(R.id.txtPhone)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)
        spnProvince = findViewById(R.id.spnProvince)
        spnCanton = findViewById(R.id.spnCanton)
        spnDistrict = findViewById(R.id.spnDistrict)
        spnPropertyCode = findViewById(R.id.spnPropertyCode)
        txtMonthlyRent = findViewById(R.id.txtMonthlyRent)
        txtDeposit = findViewById(R.id.txtDeposit)
        txtStartDate = findViewById(R.id.txtStartDate)
        txtEndDate = findViewById(R.id.txtEndDate)

        updatePropertySpinner()
        setupTerritorySpinners()

        lifecycleScope.launch {
            val fetched = viewModel.fetchCatalog()
            if (fetched.isNotEmpty()) {
                propertyCodes.clear()
                propertyCodes.addAll(fetched)
                updatePropertySpinner()
            }
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            val now = LocalDate.now()
            txtStartDate.setText(util.formatDate(now))
            txtEndDate.setText(util.formatDate(now.plusYears(1)))
        }
    }

    private fun updatePropertySpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, propertyCodes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnPropertyCode.adapter = adapter
    }

    private fun setupTerritorySpinners() {
        lifecycleScope.launch {
            territoryViewModel.syncTerritory()
        }

        lifecycleScope.launch {
            territoryViewModel.getProvinces().collect { list ->
                provincesList = list
                val adapter = ArrayAdapter(this@RentCrudActivity, android.R.layout.simple_spinner_item, list.map { it.name })
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spnProvince.adapter = adapter
            }
        }

        spnProvince.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedName = spnProvince.selectedItem?.toString() ?: return
                val prov = provincesList.find { it.name == selectedName } ?: return
                lifecycleScope.launch {
                    territoryViewModel.getCantons(prov.id).collect { list ->
                        cantonsList = list
                        val adapter = ArrayAdapter(this@RentCrudActivity, android.R.layout.simple_spinner_item, list.map { it.name })
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spnCanton.adapter = adapter
                    }
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        spnCanton.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedName = spnCanton.selectedItem?.toString() ?: return
                val canton = cantonsList.find { it.name == selectedName } ?: return
                lifecycleScope.launch {
                    territoryViewModel.getDistricts(canton.id).collect { list ->
                        districtsList = list
                        val adapter = ArrayAdapter(this@RentCrudActivity, android.R.layout.simple_spinner_item, list.map { it.name })
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spnDistrict.adapter = adapter
                    }
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id) ?: return@launch
            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtMonthlyRent.setText(item.monthlyRent.toString())
            txtDeposit.setText(item.deposit.toString())
            txtStartDate.setText(item.startDate)
            txtEndDate.setText(item.endDate)

            val propPos = propertyCodes.indexOf(item.propertyCode)
            if (propPos >= 0) spnPropertyCode.setSelection(propPos)
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().toIntOrNull() ?: 0
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val province = spnProvince.selectedItem?.toString() ?: ""
        val canton = spnCanton.selectedItem?.toString() ?: ""
        val district = spnDistrict.selectedItem?.toString() ?: ""
        val propertyCode = spnPropertyCode.selectedItem?.toString() ?: ""
        val monthlyRent = txtMonthlyRent.text.toString().toDoubleOrNull() ?: 0.0
        val deposit = txtDeposit.text.toString().toDoubleOrNull() ?: 0.0
        val startDate = txtStartDate.text.toString().trim()
        val endDate = txtEndDate.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || propertyCode.isEmpty()) {
            Toast.makeText(this, "Por favor complete los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        val model = RentModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            propertyCode = propertyCode,
            province = province,
            canton = canton,
            district = district,
            monthlyRent = monthlyRent,
            deposit = deposit,
            contractMonths = 12,
            startDate = startDate,
            endDate = endDate
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@RentCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@RentCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun doDelete() {
        val id = txtId.text.toString().trim()
        if (id.isEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(id)
                if (success) {
                    Toast.makeText(this@RentCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@RentCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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