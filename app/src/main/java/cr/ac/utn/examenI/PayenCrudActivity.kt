package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.local.entities.PayenInsurerCatalogEntity
import cr.ac.utn.examenI.domain.model.PayenModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.PayenViewModel
import kotlinx.coroutines.launch

class PayenCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtPolicyNum: EditText
    private lateinit var txtPremium: EditText
    private lateinit var txtCoverage: EditText
    private lateinit var spnInsurer: Spinner
    private var insurers = emptyList<PayenInsurerCatalogEntity>()

    private val viewModel: PayenViewModel by viewModels()
    private var currentId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payen_crud)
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
        txtPolicyNum = findViewById(R.id.txtPolicyNum)
        txtPremium = findViewById(R.id.txtPremium)
        txtCoverage = findViewById(R.id.txtCoverage)
        spnInsurer = findViewById(R.id.spnInsurer)

        currentId = intent.getStringExtra(EXTRA_ID)
        lifecycleScope.launch {
            viewModel.fetchCatalog()
            insurers = viewModel.getInsurers()
            val adapter = ArrayAdapter(this@PayenCrudActivity, android.R.layout.simple_spinner_item, insurers.map { it.name })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnInsurer.adapter = adapter
            if (!currentId.isNullOrEmpty()) loadExistingData(currentId!!)
        }
    }

    private suspend fun loadExistingData(id: String) {
        val item = viewModel.getById(id) ?: return
        txtId.setText(item.id)
        txtId.isEnabled = false
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtPolicyNum.setText(item.policyNumber)
        txtPremium.setText(item.premium.toString())
        txtCoverage.setText(item.coverage.toString())
        val pos = insurers.indexOfFirst { it.code.equals(item.insurer, ignoreCase = true) }
        if (pos >= 0) spnInsurer.setSelection(pos) else spnInsurer.setSelection(-1)
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().toIntOrNull() ?: 0
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val policyNum = txtPolicyNum.text.toString().trim()
        val amount = txtPremium.text.toString().toDoubleOrNull() ?: 0.0
        val coverage = txtCoverage.text.toString().toDoubleOrNull() ?: 0.0
        val insurer = insurers.getOrNull(spnInsurer.selectedItemPosition)?.code ?: ""

        if (id.isEmpty() || name.isEmpty() || policyNum.isEmpty() || insurer.isEmpty() || amount <= 0 || coverage <= 0 || !amount.isFinite() || !coverage.isFinite()) {
            Toast.makeText(this, "Por favor complete los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        val model = PayenModel(
            recordId = currentId ?: "",
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            policyNumber = policyNum,
            premium = amount,
            insurer = insurer,
            coverage = coverage
        )

        lifecycleScope.launch {
            val base = viewModel.getBaseCoverage(insurer)
            if (base == null || amount < base.minPremium || coverage < base.minCoverage) {
                Toast.makeText(this@PayenCrudActivity, "Verifique la prima y cobertura base de la aseguradora.", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@PayenCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@PayenCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@PayenCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@PayenCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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