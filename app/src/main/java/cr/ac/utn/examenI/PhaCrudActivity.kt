package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.PhaModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.PhaViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class PhaCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var chkCrema: CheckBox
    private lateinit var chkPastillas: CheckBox
    private lateinit var chkJarabe: CheckBox
    private lateinit var txtTotalAmount: EditText
    private lateinit var txtDateTime: EditText

    private val viewModel: PhaViewModel by viewModels()
    private var currentId: String? = null

    private var catalogMedications = emptyList<String>()
    private var formReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pha_crud)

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
        chkCrema = findViewById(R.id.chkCrema)
        chkPastillas = findViewById(R.id.chkPastillas)
        chkJarabe = findViewById(R.id.chkJarabe)
        txtTotalAmount = findViewById(R.id.txtTotalAmount)
        txtDateTime = findViewById(R.id.txtDateTime)

        chkCrema.visibility = View.GONE
        chkPastillas.visibility = View.GONE
        chkJarabe.visibility = View.GONE

        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            loadCatalog()

            if (!currentId.isNullOrEmpty()) {
                formReady = loadExistingData(currentId!!)
            } else {
                txtDateTime.setText(
                    util.formatDateTime(LocalDateTime.now())
                )
                formReady = true
            }
        }
    }

    private suspend fun loadCatalog() {
        catalogMedications = viewModel.fetchCatalog()

        configureCheckBox(chkCrema, "Crema")
        configureCheckBox(chkPastillas, "Pastillas")
        configureCheckBox(chkJarabe, "Jarabe")

        if (catalogMedications.isEmpty()) {
            Toast.makeText(
                this,
                "No se pudo cargar el catalogo de medicamentos.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun configureCheckBox(
        checkBox: CheckBox,
        medication: String
    ) {
        val catalogName = catalogMedications.firstOrNull {
            it.equals(medication, ignoreCase = true)
        }

        if (catalogName != null) {
            checkBox.text = catalogName
            checkBox.visibility = View.VISIBLE
            checkBox.isEnabled = true
        } else {
            checkBox.isChecked = false
            checkBox.visibility = View.GONE
            checkBox.isEnabled = false
        }
    }

    private suspend fun loadExistingData(id: String): Boolean {
        val item = viewModel.getById(id)

        if (item == null) {
            Toast.makeText(
                this,
                "No se pudo cargar el registro.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        txtId.setText(item.id)
        txtId.isEnabled = false
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(
            if (item.phone > 0) item.phone.toString() else ""
        )
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)

        val selectedMeds = item.medicineName
            .split(",")
            .map { it.trim() }

        listOf(chkCrema, chkPastillas, chkJarabe).forEach { checkBox ->
            checkBox.isChecked =
                checkBox.visibility == View.VISIBLE &&
                        selectedMeds.any {
                            it.equals(
                                checkBox.text.toString(),
                                ignoreCase = true
                            )
                        }
        }

        txtTotalAmount.setText(item.totalPrice.toString())
        txtDateTime.setText(item.saleDateTime)

        return true
    }

    private fun doSave() {
        if (!formReady) return

        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().toIntOrNull() ?: 0
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val totalAmt = txtTotalAmount.text.toString().toDoubleOrNull() ?: 0.0
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty()) {
            Toast.makeText(
                this,
                "Por favor complete los campos requeridos.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val selectedMeds = listOf(
            chkCrema,
            chkPastillas,
            chkJarabe
        ).filter {
            it.isChecked && it.visibility == View.VISIBLE
        }.map {
            it.text.toString()
        }

        if (selectedMeds.isEmpty()) {
            Toast.makeText(
                this,
                "Seleccione al menos un medicamento.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val model = PhaModel(
            recordId = currentId.orEmpty(),
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            medicineCode = "MED-001",
            medicineName = selectedMeds.joinToString(", "),
            quantity = 1,
            unitPrice = totalAmt,
            totalPrice = totalAmt,
            saleDateTime = dateTimeStr
        )

        lifecycleScope.launch {
            val success = viewModel.save(
                model,
                currentId.isNullOrEmpty()
            )

            if (success) {
                Toast.makeText(
                    this@PhaCrudActivity,
                    getString(R.string.TextSaveSuccess),
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            } else {
                Toast.makeText(
                    this@PhaCrudActivity,
                    getString(R.string.TextSaveError),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun doDelete() {
        if (!formReady) return

        val id = currentId ?: return

        util.showDialogCondition(
            this,
            getString(R.string.TextDeleteQuestion)
        ) {
            lifecycleScope.launch {
                val success = viewModel.delete(id)

                if (success) {
                    Toast.makeText(
                        this@PhaCrudActivity,
                        getString(R.string.TextDeleteSuccess),
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@PhaCrudActivity,
                        getString(R.string.TextDeleteError),
                        Toast.LENGTH_SHORT
                    ).show()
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
            R.id.mnu_save -> {
                doSave()
                true
            }

            R.id.mnu_delete -> {
                doDelete()
                true
            }

            R.id.mnu_cancel -> {
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}