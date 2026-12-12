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
import cr.ac.utn.examenI.domain.model.LicModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.LicViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class LicCrudActivity : AppCompatActivity() {

    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnLicenseType: Spinner
    private lateinit var txtMedicalCode: EditText
    private lateinit var txtScore: EditText
    private lateinit var txtDateTime: EditText

    private val viewModel: LicViewModel by viewModels()
    private var currentId: String? = null
    private val licenseTypes = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lic_crud)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtPhone = findViewById(R.id.txtPhone)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)
        spnLicenseType = findViewById(R.id.spnLicenseType)
        txtMedicalCode = findViewById(R.id.txtMedicalCode)
        txtScore = findViewById(R.id.txtScore)
        txtDateTime = findViewById(R.id.txtDateTime)

        currentId = intent.getStringExtra(EXTRA_ID)

        updateSpinner()

        lifecycleScope.launch {
            val fetched = viewModel.fetchCatalog()

            licenseTypes.clear()
            licenseTypes.addAll(fetched)
            updateSpinner()

            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            }
        }

        if (currentId.isNullOrEmpty()) {
            txtDateTime.setText(
                util.formatDateTime(LocalDateTime.now())
            )
        }
    }

    private fun updateSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            licenseTypes
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spnLicenseType.adapter = adapter
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id) ?: return@launch

            currentId = item.recordId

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

            val pos = licenseTypes.indexOf(item.licenseTypes)

            if (pos >= 0) {
                spnLicenseType.setSelection(pos)
            }

            txtMedicalCode.setText(item.medicalCode)
            txtScore.setText(item.points.toString())
            txtDateTime.setText(item.issueDate)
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

        val licenseType =
            spnLicenseType.selectedItem?.toString() ?: ""

        val medicalCode = txtMedicalCode.text.toString().trim()
        val points = txtScore.text.toString().toIntOrNull() ?: 0
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() ||
            name.isEmpty() ||
            firstName.isEmpty() ||
            lastName.isEmpty() ||
            phone <= 0 ||
            email.isEmpty() ||
            address.isEmpty() ||
            licenseType.isEmpty() ||
            medicalCode.isEmpty() ||
            dateTimeStr.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Please complete all required fields.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (!id.matches(Regex("[0-9]{9,12}"))) {
            txtId.error = "ID must contain 9 to 12 digits"
            return
        }

        if (points <= 65) {
            txtScore.error = "Score must be greater than 65"
            return
        }

        val model = LicModel(
            recordId = currentId ?: "",
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            licenseTypes = licenseType,
            medicalCode = medicalCode,
            issueDate = dateTimeStr,
            expirationDate = dateTimeStr,
            points = points,
            active = true
        )

        lifecycleScope.launch {

            val success = viewModel.save(
                model,
                currentId.isNullOrEmpty()
            )

            if (success) {
                Toast.makeText(
                    this@LicCrudActivity,
                    getString(R.string.TextSaveSuccess),
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {
                Toast.makeText(
                    this@LicCrudActivity,
                    getString(R.string.TextSaveError),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun doDelete() {

        val id = currentId ?: return

        util.showDialogCondition(
            this,
            getString(R.string.TextDeleteQuestion)
        ) {
            lifecycleScope.launch {

                val success = viewModel.delete(id)

                if (success) {
                    Toast.makeText(
                        this@LicCrudActivity,
                        getString(R.string.TextDeleteSuccess),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {
                    Toast.makeText(
                        this@LicCrudActivity,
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