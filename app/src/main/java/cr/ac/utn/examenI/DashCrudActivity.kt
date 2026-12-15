package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.DashModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.DashViewModel
import kotlinx.coroutines.launch
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import cr.ac.utn.examenI.data.local.AppDatabase
import kotlinx.coroutines.flow.firstOrNull

class DashCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var dashSpnContributionType: Spinner
    private lateinit var txtContributionsTotal: EditText
    private lateinit var txtMonth: EditText
    private lateinit var txtYear: EditText
    private lateinit var dashLblActiveFiscalYear: TextView

    private val viewModel: DashViewModel by viewModels()
    private var currentId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dash_crud)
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
        dashSpnContributionType = findViewById(R.id.dash_spnContributionType)
        txtContributionsTotal = findViewById(R.id.txtContributionsTotal)
        txtMonth = findViewById(R.id.txtMonth)
        txtYear = findViewById(R.id.txtYear)
        dashLblActiveFiscalYear = findViewById(R.id.dash_lblActiveFiscalYear)

        lifecycleScope.launch {
            val catalogList = viewModel.fetchCatalog()
            if (catalogList.isNotEmpty()) {
                val adapter = ArrayAdapter(this@DashCrudActivity, android.R.layout.simple_spinner_item, catalogList)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                dashSpnContributionType.adapter = adapter
            }
            val db = AppDatabase.getInstance(application)
            val activeYearEntity = db.dashCatalogDao().getActiveFiscalYear()
            if (activeYearEntity != null) {
                dashLblActiveFiscalYear.text = "Año Fiscal Activo: ${activeYearEntity.year}"
                if (txtYear.text.isEmpty()) {
                    txtYear.setText(activeYearEntity.year.toString())
                }
            }
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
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
            txtContributionsTotal.setText(item.contributionsTotal.toString())
            txtMonth.setText(item.month.toString())
            txtYear.setText(item.year.toString())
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
        val total = txtContributionsTotal.text.toString().toDoubleOrNull() ?: 0.0
        val monthVal = txtMonth.text.toString().toIntOrNull() ?: 1
        val yearVal = txtYear.text.toString().toIntOrNull() ?: 2025

        if (id.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Por favor complete la información requerida.", Toast.LENGTH_SHORT).show()
            return
        }

        if (monthVal < 1 || monthVal > 12) {
            Toast.makeText(this, "El mes debe estar entre 1 y 12.", Toast.LENGTH_SHORT).show()
            return
        }

        if (total < 0) {
            Toast.makeText(this, "El total de contribuciones no puede ser negativo.", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val allItems = viewModel.itemsFlow.firstOrNull() ?: emptyList()
            val duplicateExists = allItems.any { item ->
                item.id.equals(id, ignoreCase = true) &&
                        item.month == monthVal &&
                        item.year == yearVal &&
                        (currentId.isNullOrEmpty() || (item.recordId != currentId && item.id != currentId))
            }

            if (duplicateExists) {
                Toast.makeText(this@DashCrudActivity, "No se permite registrar a la misma persona en el mismo mes y año.", Toast.LENGTH_LONG).show()
                return@launch
            }
            val model = DashModel(
                recordId = currentId ?: "",
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phone = phone,
                email = email,
                address = address,
                contributionsTotal = total,
                month = monthVal,
                year = yearVal
            )

            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@DashCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@DashCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun doDelete() {
        val id = txtId.text.toString().trim()
        if (id.isEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val targetId = currentId ?: id
                val success = viewModel.delete(targetId)
                if (success) {
                    Toast.makeText(this@DashCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@DashCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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