package cr.ac.utn.examenI

import android.os.Bundle
import android.util.Patterns
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.InvModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.InvViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class InvCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtProductCode: EditText
    private lateinit var txtProductName: EditText
    private lateinit var txtQuantity: EditText
    private lateinit var spnSupplier: Spinner
    private lateinit var txtUnitCost: EditText
    private lateinit var txtDateTime: EditText

    private val viewModel: InvViewModel by viewModels()
    private var currentId: String? = null
    private var suppliers = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inv_crud)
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
        txtProductCode = findViewById(R.id.txtProductCode)
        txtProductName = findViewById(R.id.txtProductName)
        txtQuantity = findViewById(R.id.txtQuantity)
        spnSupplier = findViewById(R.id.spnSupplier)
        txtUnitCost = findViewById(R.id.txtUnitCost)
        txtDateTime = findViewById(R.id.txtDateTime)

        lifecycleScope.launch {
            val fetched = viewModel.getLocalSuppliers()

            suppliers.clear()
            suppliers.addAll(fetched)
            updateSupplierSpinner()

            currentId = intent.getStringExtra(EXTRA_ID)

            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            } else {
                txtDateTime.setText(
                    util.formatDateTime(LocalDateTime.now())
                )
            }
        }


    }

    private fun updateSupplierSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, suppliers)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnSupplier.adapter = adapter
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
            txtProductCode.setText(item.productCode)
            txtProductName.setText(item.productName)
            txtQuantity.setText(item.quantity.toString())
            val pos = suppliers.indexOf(item.supplier)
            if (pos >= 0) spnSupplier.setSelection(pos)
            txtUnitCost.setText(item.unitCost.toString())
            txtDateTime.setText(item.entryDateTime)
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().trim().toIntOrNull()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val productCode = txtProductCode.text.toString().trim()
        val productName = txtProductName.text.toString().trim()
        val quantity = txtQuantity.text.toString().toIntOrNull() ?: 0
        val supplier = spnSupplier.selectedItem?.toString() ?: ""
        val unitCost = txtUnitCost.text.toString().toDoubleOrNull() ?: 0.0
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || firstName.isEmpty() ||
            lastName.isEmpty() || email.isEmpty() ||
            productCode.isEmpty() || productName.isEmpty()) {

            Toast.makeText(this, "Por favor complete los campos obligatorios.", Toast.LENGTH_SHORT).show()
            return
        }

        if (id.length !in 9..12 || !id.all { it.isDigit() }) {
            Toast.makeText(this, "La cédula debe contener entre 9 y 12 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Ingrese un correo electrónico válido.", Toast.LENGTH_SHORT).show()
            return
        }

        if (phone == null || phone <= 0) {
            Toast.makeText(this, "Ingrese un número de teléfono válido.", Toast.LENGTH_SHORT).show()
            return
        }

        if (quantity <= 0) {
            Toast.makeText(this, "La cantidad debe ser mayor a 0.", Toast.LENGTH_SHORT).show()
            return
        }

        if (unitCost <= 0 || !unitCost.isFinite()) {
            Toast.makeText(
                this,
                "El costo unitario debe ser mayor a 0.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (supplier.isEmpty()) {
            Toast.makeText(
                this,
                "Debe seleccionar un proveedor.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val entryDate = util.parseStringToDateTimeModern(dateTimeStr)

        if (entryDate == null || entryDate.isAfter(LocalDateTime.now())) {
            Toast.makeText(
                this,
                "La fecha y hora deben ser válidas y no pueden ser mayores a la actual.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val model = InvModel(
            recordId = currentId ?: "",
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            productCode = productCode,
            productName = productName,
            quantity = quantity,
            supplier = supplier,
            unitCost = unitCost,
            entryDateTime = util.formatDateTime(entryDate)
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@InvCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@InvCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun doDelete() {
        val id = currentId ?: return
        if (id.isEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(id)
                if (success) {
                    Toast.makeText(this@InvCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@InvCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
