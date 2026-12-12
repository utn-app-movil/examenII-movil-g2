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
import cr.ac.utn.examenI.domain.model.LibModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.LibViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class LibCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var chkBook1: CheckBox
    private lateinit var chkBook2: CheckBox
    private lateinit var chkBook3: CheckBox
    private lateinit var spnBranch: Spinner
    private lateinit var txtResDate: EditText
    private lateinit var txtRetDate: EditText

    private val viewModel: LibViewModel by viewModels()
    private var currentId: String? = null
    private var branches = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lib_crud)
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
        chkBook1 = findViewById(R.id.chkBook1)
        chkBook2 = findViewById(R.id.chkBook2)
        chkBook3 = findViewById(R.id.chkBook3)
        spnBranch = findViewById(R.id.spnBranch)
        txtResDate = findViewById(R.id.txtResDate)
        txtRetDate = findViewById(R.id.txtRetDate)

        lifecycleScope.launch {
            val fetched = viewModel.fetchCatalog()
            if (fetched.isNotEmpty()) {
                branches.clear()
                branches.addAll(fetched)
                updateSpinner()
            }
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtResDate.setText(util.formatDateTime(LocalDateTime.now()))
            txtRetDate.setText(util.formatDateTime(LocalDateTime.now().plusDays(7)))
        }
    }

    private fun updateSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, branches)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnBranch.adapter = adapter
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id) ?: return@launch
            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(item.phone)
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            chkBook1.isChecked = item.reservedBooks.contains("Don Quijote")
            chkBook2.isChecked = item.reservedBooks.contains("Cien Años")
            chkBook3.isChecked = item.reservedBooks.contains("El Principito")
            val pos = branches.indexOf(item.branch)
            if (pos >= 0) spnBranch.setSelection(pos)
            txtResDate.setText(item.resDate)
            txtRetDate.setText(item.retDate)
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val branch = spnBranch.selectedItem?.toString() ?: ""
        val resDateStr = txtResDate.text.toString().trim()
        val retDateStr = txtRetDate.text.toString().trim()

        if (id.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Please complete required fields.", Toast.LENGTH_SHORT).show()
            return
        }

        val resDt = util.parseStringToDateTimeModern(resDateStr)
        val retDt = util.parseStringToDateTimeModern(retDateStr)
        if (resDt == null || retDt == null) {
            Toast.makeText(this, "Invalid date format (yyyy-MM-dd HH:mm)", Toast.LENGTH_SHORT).show()
            return
        }

        if (!retDt.isAfter(resDt)) {
            Toast.makeText(this, "Return date must be after reservation date.", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedBooks = mutableListOf<String>()
        if (chkBook1.isChecked) selectedBooks.add("Don Quijote")
        if (chkBook2.isChecked) selectedBooks.add("Cien Años de Soledad")
        if (chkBook3.isChecked) selectedBooks.add("El Principito")

        val model = LibModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            reservedBooks = selectedBooks,
            branch = branch,
            resDate = resDateStr,
            retDate = retDateStr
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@LibCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@LibCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@LibCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@LibCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
