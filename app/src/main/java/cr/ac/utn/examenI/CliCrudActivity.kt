package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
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
import cr.ac.utn.examenI.domain.model.CliModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.CliViewModel
import cr.ac.utn.examenI.viewmodel.TerritoryViewModel
import kotlinx.coroutines.launch

class CliCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtCompanyName: EditText
    private lateinit var txtCorporateId: EditText
    private lateinit var spnProvince: Spinner
    private lateinit var spnCanton: Spinner
    private lateinit var spnDistrict: Spinner
    private lateinit var chkConsulting: CheckBox
    private lateinit var chkSupport: CheckBox
    private lateinit var chkDev: CheckBox
    private lateinit var chkMaint: CheckBox

    private val viewModel: CliViewModel by viewModels()
    private val territoryViewModel: TerritoryViewModel by viewModels()
    private var currentId: String? = null
    private var currentRecordId: String? = null

    private var provinces: List<ProvinceEntity> = emptyList()
    private var cantons: List<CantonEntity> = emptyList()
    private var districts: List<DistrictEntity> = emptyList()

    private var pendingProvinceName: String? = null
    private var pendingCantonName: String? = null
    private var pendingDistrictName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cli_crud)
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
        txtCompanyName = findViewById(R.id.txtCompanyName)
        txtCorporateId = findViewById(R.id.txtCorporateId)
        spnProvince = findViewById(R.id.spnProvince)
        spnCanton = findViewById(R.id.spnCanton)
        spnDistrict = findViewById(R.id.spnDistrict)
        chkConsulting = findViewById(R.id.chkConsulting)
        chkSupport = findViewById(R.id.chkSupport)
        chkDev = findViewById(R.id.chkDev)
        chkMaint = findViewById(R.id.chkMaint)

        setupCascadingSpinners()

        lifecycleScope.launch {
            viewModel.fetchCatalog()
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        }


    }

    private fun setupCascadingSpinners() {
        lifecycleScope.launch {
            territoryViewModel.getProvinces().collect { list ->
                provinces = list
                spnProvince.adapter = ArrayAdapter(
                    this@CliCrudActivity, android.R.layout.simple_spinner_dropdown_item, list.map { it.name }
                )
                selectPendingProvinceIfNeeded()
            }
        }

        spnProvince.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (position < 0 || position >= provinces.size) return
                loadCantons(provinces[position].id)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })

        spnCanton.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (position < 0 || position >= cantons.size) return
                loadDistricts(cantons[position].id)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    private fun loadCantons(provinceId: String) {
        lifecycleScope.launch {
            territoryViewModel.getCantons(provinceId).collect { list ->
                cantons = list
                spnCanton.adapter = ArrayAdapter(
                    this@CliCrudActivity, android.R.layout.simple_spinner_dropdown_item, list.map { it.name }
                )
                selectPendingCantonIfNeeded()
            }
        }
    }

    private fun loadDistricts(cantonId: String) {
        lifecycleScope.launch {
            territoryViewModel.getDistricts(cantonId).collect { list ->
                districts = list
                spnDistrict.adapter = ArrayAdapter(
                    this@CliCrudActivity, android.R.layout.simple_spinner_dropdown_item, list.map { it.name }
                )
                selectPendingDistrictIfNeeded()
            }
        }
    }

    private fun selectPendingProvinceIfNeeded() {
        val targetName = pendingProvinceName ?: return
        val index = provinces.indexOfFirst { it.name == targetName }
        if (index >= 0) spnProvince.setSelection(index)
    }

    private fun selectPendingCantonIfNeeded() {
        val targetName = pendingCantonName ?: return
        val index = cantons.indexOfFirst { it.name == targetName }
        if (index >= 0) spnCanton.setSelection(index)
    }

    private fun selectPendingDistrictIfNeeded() {
        val targetName = pendingDistrictName ?: return
        val index = districts.indexOfFirst { it.name == targetName }
        if (index >= 0) {
            spnDistrict.setSelection(index)
            pendingProvinceName = null
            pendingCantonName = null
            pendingDistrictName = null
        }
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id) ?: return@launch
            currentRecordId = item.recordId
            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtCompanyName.setText(item.companyName)
            txtCorporateId.setText(item.corporateId)

            pendingProvinceName = item.province
            pendingCantonName = item.canton
            pendingDistrictName = item.district
            selectPendingProvinceIfNeeded()

            chkConsulting.isChecked = item.services.contains("Consultoría") || item.services.contains("Consultoria")
            chkSupport.isChecked = item.services.contains("Soporte")
            chkDev.isChecked = item.services.contains("Desarrollo")
            chkMaint.isChecked = item.services.contains("Mantenimiento")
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
        val companyName = txtCompanyName.text.toString().trim()
        val corpId = txtCorporateId.text.toString().trim()
        val province = provinces.getOrNull(spnProvince.selectedItemPosition)?.name ?: ""
        val canton = cantons.getOrNull(spnCanton.selectedItemPosition)?.name ?: ""
        val district = districts.getOrNull(spnDistrict.selectedItemPosition)?.name ?: ""

        val selectedServices = mutableListOf<String>()
        if (chkConsulting.isChecked) selectedServices.add("Consultoría")
        if (chkSupport.isChecked) selectedServices.add("Soporte")
        if (chkDev.isChecked) selectedServices.add("Desarrollo")
        if (chkMaint.isChecked) selectedServices.add("Mantenimiento")

        if (id.isEmpty() || companyName.isEmpty() || corpId.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese Cédula, Nombre de Empresa y Cédula Jurídica.", Toast.LENGTH_SHORT).show()
            return
        }

        if (corpId.length != 10) {
            Toast.makeText(this, "La Cédula Jurídica debe tener 10 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (province.isEmpty() || canton.isEmpty() || district.isEmpty()) {
            Toast.makeText(this, "Debe seleccionar Provincia, Cantón y Distrito.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedServices.isEmpty()) {
            Toast.makeText(this, "Debe seleccionar al menos un servicio contratado.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val isNew = currentId.isNullOrEmpty()
            if (viewModel.isCorporateIdDuplicated(corpId, currentRecordId)) {
                Toast.makeText(this@CliCrudActivity, "Ya existe un cliente con esa Cédula Jurídica.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val model = CliModel(
                recordId = currentRecordId ?: "",
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phone = phone,
                email = email,
                address = address,
                companyName = companyName,
                corporateId = corpId,
                province = province,
                canton = canton,
                district = district,
                services = selectedServices.joinToString(", ")
            )

            val success = viewModel.save(model, isNew)
            if (success) {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@CliCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@CliCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
