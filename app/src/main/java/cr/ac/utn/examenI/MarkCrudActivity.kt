package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.MarkModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.MarkViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

class MarkCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtCampaignName: EditText
    private lateinit var txtBudget: EditText
    private lateinit var txtActualExpense: EditText
    private lateinit var spnChannel: Spinner
    private lateinit var chkActive: CheckBox
    private lateinit var txtStartDate: EditText
    private lateinit var txtEndDate: EditText

    private val viewModel: MarkViewModel by viewModels()

    private var currentId: String? = null
    private var channelNames = emptyList<String>()
    private var pendingChannel: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mark_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        observeCatalogs()
        syncCatalogs()

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            chkActive.isChecked = true
            txtStartDate.setText(util.formatDate(LocalDate.now()))
            txtEndDate.setText(util.formatDate(LocalDate.now().plusMonths(DEFAULT_DURATION_MONTHS)))
        }
    }

    private fun bindViews() {
        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtPhone = findViewById(R.id.txtPhone)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)
        txtCampaignName = findViewById(R.id.txtCampaignName)
        txtBudget = findViewById(R.id.txtBudget)
        txtActualExpense = findViewById(R.id.txtActualExpense)
        spnChannel = findViewById(R.id.spnChannel)
        chkActive = findViewById(R.id.chkActive)
        txtStartDate = findViewById(R.id.txtStartDate)
        txtEndDate = findViewById(R.id.txtEndDate)
    }

    private fun observeCatalogs() {
        lifecycleScope.launch {
            viewModel.channelsFlow.collectLatest { channels ->
                channelNames = channels
                refreshChannels()
            }
        }
    }

    private fun syncCatalogs() {
        lifecycleScope.launch {
            viewModel.fetchCatalog()
        }
    }

    private fun refreshChannels() {
        if (channelNames.isEmpty()) return
        fillSpinner(spnChannel, channelNames, pendingChannel ?: spnChannel.selectedItem?.toString())
        pendingChannel = null
    }

    private fun fillSpinner(spinner: Spinner, values: List<String>, selected: String?) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, values)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        val index = values.indexOf(selected)
        if (index >= 0) spinner.setSelection(index)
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
            txtCampaignName.setText(item.campaignName)
            txtBudget.setText(item.budget.toString())
            txtActualExpense.setText(item.actualExpense.toString())
            chkActive.isChecked = item.active
            txtStartDate.setText(item.startDate)
            txtEndDate.setText(item.endDate)
            pendingChannel = item.channel
            refreshChannels()
        }
    }

    private fun buildModel() = MarkModel(
        id = txtId.text.toString().trim(),
        recordId = currentId.orEmpty(),
        name = txtName.text.toString().trim(),
        firstName = txtFirstName.text.toString().trim(),
        lastName = txtLastName.text.toString().trim(),
        phone = txtPhone.text.toString().trim().toIntOrNull() ?: 0,
        email = txtEmail.text.toString().trim(),
        address = txtAddress.text.toString().trim(),
        campaignName = txtCampaignName.text.toString().trim(),
        channel = spnChannel.selectedItem?.toString() ?: "",
        budget = txtBudget.text.toString().trim().toDoubleOrNull() ?: 0.0,
        actualExpense = txtActualExpense.text.toString().trim().toDoubleOrNull() ?: 0.0,
        active = chkActive.isChecked,
        startDate = util.formatDate(util.parseStringToDateModern(txtStartDate.text.toString())),
        endDate = util.formatDate(util.parseStringToDateModern(txtEndDate.text.toString()))
    )

    private fun doSave() {
        val model = buildModel()
        val isNew = currentId.isNullOrEmpty()
        lifecycleScope.launch {
            val errorMessage = viewModel.validate(model)
            if (errorMessage != null) {
                showMessage(errorMessage)
                return@launch
            }
            if (viewModel.save(model, isNew)) {
                showMessage(R.string.TextSaveSuccess)
                finish()
            } else {
                showMessage(R.string.TextSaveError)
            }
        }
    }

    private fun doDelete() {
        val id = currentId
        if (id.isNullOrEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                if (viewModel.delete(id)) {
                    showMessage(R.string.TextDeleteSuccess)
                    finish()
                } else {
                    showMessage(R.string.TextDeleteError)
                }
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showMessage(@StringRes message: Int) {
        showMessage(getString(message))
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

    private companion object {
        const val DEFAULT_DURATION_MONTHS = 6L
    }
}