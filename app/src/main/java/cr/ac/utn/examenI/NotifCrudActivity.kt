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
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.NotifModel
import cr.ac.utn.examenI.domain.validation.NotifValidator
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.NotifViewModel
import kotlinx.coroutines.launch

class NotifCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtTitle: EditText
    private lateinit var txtMessage: EditText
    private lateinit var spnPriority: Spinner
    private lateinit var chkRead: CheckBox

    private val viewModel: NotifViewModel by viewModels()
    private var currentId: String? = null
    private var priorities: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notif_crud)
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
        txtTitle = findViewById(R.id.txtTitle)
        txtMessage = findViewById(R.id.txtMessage)
        spnPriority = findViewById(R.id.spnPriority)
        chkRead = findViewById(R.id.chkRead)

        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            loadPriorities()
            if (!currentId.isNullOrEmpty()) loadExistingData(currentId!!)
        }
    }

    // Gets the catalog from the API, stores it in Room and fills the dropdown from Room.
    private suspend fun loadPriorities() {
        priorities = viewModel.fetchCatalog()
        if (priorities.isEmpty()) {
            Toast.makeText(this, NotifValidator.MSG_CATALOG, Toast.LENGTH_SHORT).show()
        }
        spnPriority.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, priorities)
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
        txtTitle.setText(item.title)
        txtMessage.setText(item.message)
        chkRead.isChecked = item.read
        val position = priorities.indexOf(item.priority)
        if (position >= 0) spnPriority.setSelection(position)
    }

    private fun buildModel() = NotifModel(
        id = txtId.text.toString().trim(),
        name = txtName.text.toString().trim(),
        firstName = txtFirstName.text.toString().trim(),
        lastName = txtLastName.text.toString().trim(),
        phone = txtPhone.text.toString().trim().toIntOrNull() ?: 0,
        email = txtEmail.text.toString().trim(),
        address = txtAddress.text.toString().trim(),
        title = txtTitle.text.toString().trim(),
        message = txtMessage.text.toString().trim(),
        priority = spnPriority.selectedItem?.toString().orEmpty(),
        read = chkRead.isChecked
    )

    private fun doSave() {
        val model = buildModel()
        val error = NotifValidator.validate(model)
        if (error != null) {
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            return
        }

        val isNew = currentId.isNullOrEmpty()
        lifecycleScope.launch {
            if (isNew && viewModel.existsDuplicate(model)) {
                Toast.makeText(this@NotifCrudActivity, NotifValidator.MSG_DUPLICATE, Toast.LENGTH_SHORT).show()
                return@launch
            }
            val success = viewModel.save(model, isNew)
            if (success) {
                Toast.makeText(this@NotifCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@NotifCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@NotifCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@NotifCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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