package cr.ac.utn.examenI

import android.os.Bundle
import android.util.Patterns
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
import cr.ac.utn.examenI.data.local.entities.ShipContainerTypeCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ShipTransportProductCatalogEntity
import cr.ac.utn.examenI.domain.model.ShipModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.ShipViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ShipCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtContainerNum: EditText
    private lateinit var spnContainerType: Spinner
    private lateinit var txtTemp: EditText
    private lateinit var txtWeight: EditText
    private lateinit var spnProduct: Spinner
    private lateinit var txtDateTime: EditText

    private val viewModel: ShipViewModel by viewModels()
    private var currentId: String? = null   // recordId of the shipment being edited (null = new one)
    private var containerTypes = listOf<ShipContainerTypeCatalogEntity>()
    private var products = listOf<ShipTransportProductCatalogEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ship_crud)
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
        txtContainerNum = findViewById(R.id.txtContainerNum)
        spnContainerType = findViewById(R.id.spnContainerType)
        txtTemp = findViewById(R.id.txtTemp)
        txtWeight = findViewById(R.id.txtWeight)
        spnProduct = findViewById(R.id.spnProduct)
        txtDateTime = findViewById(R.id.txtDateTime)

        currentId = intent.getStringExtra(EXTRA_ID)
        if (currentId.isNullOrEmpty()) {
            txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
        }

        lifecycleScope.launch {
            viewModel.fetchCatalog()                        // catalog: API -> Room
            containerTypes = viewModel.getContainerTypes()  // the spinners are filled from Room
            products = viewModel.getProducts()
            fillSpinners()
            if (!currentId.isNullOrEmpty()) loadExistingData(currentId!!)
        }
    }

    private fun fillSpinners() {
        val adapterType = ArrayAdapter(this, android.R.layout.simple_spinner_item, containerTypes.map { it.name })
        adapterType.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnContainerType.adapter = adapterType

        val adapterProd = ArrayAdapter(this, android.R.layout.simple_spinner_item, products.map { it.name })
        adapterProd.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnProduct.adapter = adapterProd
    }

    private suspend fun loadExistingData(recordId: String) {
        val item = viewModel.getById(recordId)
        if (item == null) {
            Toast.makeText(this, getString(R.string.TextDataNoFound), Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        txtId.setText(item.id)
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtContainerNum.setText(item.containerNum)
        txtTemp.setText(item.temp.toString())
        txtWeight.setText(item.weight.toString())
        txtDateTime.setText(item.dateTime)

        val posType = containerTypes.indexOfFirst { it.name == item.containerType }
        if (posType >= 0) spnContainerType.setSelection(posType)
        val posProduct = products.indexOfFirst { it.name == item.product }
        if (posProduct >= 0) spnProduct.setSelection(posProduct)
    }

    private fun showError(field: EditText, message: String) {
        field.error = message
        field.requestFocus()
    }

    private fun doSave() {
        val required = listOf(
            txtId, txtName, txtFirstName, txtLastName, txtPhone, txtEmail,
            txtAddress, txtContainerNum, txtTemp, txtWeight, txtDateTime
        )
        for (field in required) {
            if (field.text.toString().trim().isEmpty()) {
                showError(field, "Este campo es obligatorio.")
                return
            }
        }

        val phone = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val containerNum = txtContainerNum.text.toString().trim().uppercase()
        val containerType = containerTypes.getOrNull(spnContainerType.selectedItemPosition)
        val product = products.getOrNull(spnProduct.selectedItemPosition)

        if (phone.length != 8 || phone.toIntOrNull() == null) {
            showError(txtPhone, "El teléfono debe tener 8 dígitos.")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(txtEmail, "El correo electrónico no es válido.")
            return
        }
        if (!containerNum.all { it.isLetterOrDigit() || it == '-' }) {
            showError(txtContainerNum, "Use solo letras, números y guiones.")
            return
        }
        if (containerType == null || product == null) {
            Toast.makeText(this, "Seleccione el tipo de contenedor y el producto.", Toast.LENGTH_SHORT).show()
            return
        }

        val temp = txtTemp.text.toString().trim().toDoubleOrNull()
        if (temp == null) {
            showError(txtTemp, "La temperatura no es válida.")
            return
        }
        if (containerType.refrigerated && (temp < containerType.minTemp || temp > containerType.maxTemp)) {
            showError(txtTemp, "La temperatura debe estar entre ${containerType.minTemp} y ${containerType.maxTemp} °C.")
            return
        }

        val weight = txtWeight.text.toString().trim().toDoubleOrNull()
        if (weight == null || weight <= 0) {
            showError(txtWeight, "El peso debe ser mayor que cero.")
            return
        }
        if (weight > containerType.maxWeightKg) {
            showError(txtWeight, "El peso máximo para este contenedor es ${containerType.maxWeightKg} kg.")
            return
        }

        if (product.requiresRefrigeration && !containerType.refrigerated) {
            Toast.makeText(this, "Este producto requiere un contenedor refrigerado.", Toast.LENGTH_SHORT).show()
            return
        }

        // 4. Date: yyyy-MM-dd HH:mm and not in the future
        val dateTime = util.parseStringToDateTimeModern(txtDateTime.text.toString())
        if (dateTime == null) {
            showError(txtDateTime, "Fecha inválida. Use el formato yyyy-MM-dd HH:mm.")
            return
        }
        if (dateTime.isAfter(LocalDateTime.now())) {
            showError(txtDateTime, "La fecha no puede ser futura.")
            return
        }

        val model = ShipModel(
            recordId = currentId.orEmpty(),
            id = txtId.text.toString().trim(),
            name = txtName.text.toString().trim(),
            firstName = txtFirstName.text.toString().trim(),
            lastName = txtLastName.text.toString().trim(),
            phone = phone.toInt(),
            email = email,
            address = txtAddress.text.toString().trim(),
            containerNum = containerNum,
            containerType = containerType.name,
            temp = temp,
            weight = weight,
            product = product.name,
            dateTime = util.formatDateTime(dateTime)
        )

        lifecycleScope.launch {
            // 5. The container number must be unique
            if (viewModel.containerExists(containerNum, currentId.orEmpty())) {
                showError(txtContainerNum, getString(R.string.TextDuplicateData))
                return@launch
            }
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@ShipCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@ShipCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@ShipCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@ShipCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
    }

    // A new record cannot be deleted, so the "Delete" icon is hidden.
    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.findItem(R.id.mnu_delete)?.isVisible = !currentId.isNullOrEmpty()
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