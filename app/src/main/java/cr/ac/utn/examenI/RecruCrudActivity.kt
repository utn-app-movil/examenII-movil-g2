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
import cr.ac.utn.examenI.domain.model.RecruModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.RecruViewModel
import kotlinx.coroutines.launch

class RecruCrudActivity : AppCompatActivity() {

    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnPosition: Spinner
    private lateinit var spnAcademicDegree: Spinner
    private lateinit var txtExpYears: EditText
    private lateinit var txtStatus: EditText

    private val viewModel: RecruViewModel by viewModels()

    private var currentId: String? = null
    private var recordId: String = ""

    private var positions = emptyList<String>()
    private var degrees = emptyList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recru_crud)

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
        spnPosition = findViewById(R.id.spnPosition)
        spnAcademicDegree = findViewById(R.id.spnAcademicDegree)
        txtExpYears = findViewById(R.id.txtExpYears)
        txtStatus = findViewById(R.id.txtStatus)

        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {

            positions = viewModel.fetchCatalog()
            degrees = viewModel.getAcademicDegrees()

            val positionAdapter = ArrayAdapter(
                this@RecruCrudActivity,
                android.R.layout.simple_spinner_item,
                positions
            )

            positionAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spnPosition.adapter = positionAdapter

            val degreeAdapter = ArrayAdapter(
                this@RecruCrudActivity,
                android.R.layout.simple_spinner_item,
                degrees
            )

            degreeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spnAcademicDegree.adapter = degreeAdapter

            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            } else {
                txtStatus.setText("ENTREVISTADO")

                val index = degrees.indexOfFirst {
                    it.equals("BACHILLER", ignoreCase = true)
                }

                if (index >= 0) {
                    spnAcademicDegree.setSelection(index)
                }
            }
        }
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {

            val item = viewModel.getById(id) ?: return@launch

            recordId = item.recordId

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
            txtExpYears.setText(item.yearsExperience.toString())
            txtStatus.setText(item.status)

            val positionIndex = positions.indexOf(item.positionApplied)

            if (positionIndex >= 0) {
                spnPosition.setSelection(positionIndex)
            } else {
                spnPosition.setSelection(-1)
            }

            val degreeIndex = degrees.indexOfFirst {
                it.equals(item.degree, ignoreCase = true)
            }

            if (degreeIndex >= 0) {
                spnAcademicDegree.setSelection(degreeIndex)
            } else {
                spnAcademicDegree.setSelection(-1)
            }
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
        val position = spnPosition.selectedItem?.toString() ?: ""
        val degree = spnAcademicDegree.selectedItem?.toString() ?: ""
        val expYears = txtExpYears.text.toString().toIntOrNull()
        val status = txtStatus.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() ||
            position.isEmpty() || degree.isEmpty() ||
            firstName.isEmpty() || lastName.isEmpty() ||
            email.isEmpty() || address.isEmpty() ||
            status.isEmpty()) {

            Toast.makeText(
                this,
                "Por favor complete los campos requeridos.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (!id.matches(Regex("[0-9]{9,12}"))) {
            txtId.error = "La cédula debe contener entre 9 y 12 dígitos."
            return
        }

        if (phone <= 0) {
            txtPhone.error = "Ingrese un teléfono válido."
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            txtEmail.error = "Ingrese un correo válido."
            return
        }

        if (expYears == null || expYears < 0) {
            txtExpYears.error = "Ingrese los años de experiencia."
            return
        }

        val model = RecruModel(
            recordId = recordId,
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            positionApplied = position,
            yearsExperience = expYears,
            degree = degree,
            status = status
        )

        lifecycleScope.launch {

            val success = viewModel.save(
                model,
                currentId.isNullOrEmpty()
            )

            if (success) {

                Toast.makeText(
                    this@RecruCrudActivity,
                    getString(R.string.TextSaveSuccess),
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {

                val message = viewModel.getErrorMessage()

                Toast.makeText(
                    this@RecruCrudActivity,
                    message.ifEmpty {
                        getString(R.string.TextSaveError)
                    },
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun doDelete() {

        if (currentId.isNullOrEmpty()) return

        if (recordId.isEmpty()) return

        util.showDialogCondition(
            this,
            getString(R.string.TextDeleteQuestion)
        ) {

            lifecycleScope.launch {

                val success = viewModel.delete(recordId)

                if (success) {

                    Toast.makeText(
                        this@RecruCrudActivity,
                        getString(R.string.TextDeleteSuccess),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this@RecruCrudActivity,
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