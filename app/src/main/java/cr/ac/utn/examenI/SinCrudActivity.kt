package cr.ac.utn.examenI

import android.os.Bundle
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
import cr.ac.utn.examenI.domain.model.SinModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.SinViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class SinCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtOriginPhone: EditText
    private lateinit var txtRecipientPhone: EditText
    private lateinit var txtRecipientName: EditText
    private lateinit var txtAmount: EditText
    private lateinit var txtDescription: EditText
    private lateinit var txtDateTime: EditText
    private lateinit var spnBank: Spinner

    private val viewModel: SinViewModel by viewModels()
    private var currentId: String? = null
    private var dailyLimit: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sin_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)
        txtOriginPhone = findViewById(R.id.txtOriginPhone)
        txtRecipientPhone = findViewById(R.id.txtRecipientPhone)
        txtRecipientName = findViewById(R.id.txtRecipientName)
        txtAmount = findViewById(R.id.txtAmount)
        txtDescription = findViewById(R.id.txtDescription)
        txtDateTime = findViewById(R.id.txtDateTime)
        spnBank = findViewById(R.id.spnBank)

        lifecycleScope.launch {
            val banks = viewModel.fetchCatalog()
            val adapterBank = ArrayAdapter(this@SinCrudActivity, android.R.layout.simple_spinner_item, banks)
            adapterBank.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnBank.adapter = adapterBank
            dailyLimit = viewModel.getDailyLimit()
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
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
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtOriginPhone.setText(if (item.phone > 0) item.phone.toString() else "")
            txtRecipientPhone.setText(if (item.recipientPhone > 0) item.recipientPhone.toString() else "")
            txtRecipientName.setText(item.recipientName)
            txtAmount.setText(item.amount.toString())
            txtDescription.setText(item.description)
            txtDateTime.setText(item.dateTime)
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val originPhone = txtOriginPhone.text.toString().toIntOrNull() ?: 0
        val recipientPhone = txtRecipientPhone.text.toString().toIntOrNull() ?: 0
        val recipientName = txtRecipientName.text.toString().trim()
        val amountVal = txtAmount.text.toString().toDoubleOrNull() ?: 0.0
        val desc = txtDescription.text.toString().trim()
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || recipientName.isEmpty() || amountVal <= 0.0) {
            showMessage("Please fill in all required fields.")
            return
        }

        val originPhoneText = txtOriginPhone.text.toString().trim()
        val recipientPhoneText = txtRecipientPhone.text.toString().trim()
        val phoneRegex = Regex("^\\d{8}$")
        if (!phoneRegex.matches(originPhoneText) || !phoneRegex.matches(recipientPhoneText)) {
            showMessage("Phone numbers must have exactly 8 digits.")
            return
        }

        if (originPhoneText == recipientPhoneText) {
            showMessage("Origin and recipient phone numbers cannot be the same.")
            return
        }

        val parsedDateTime = util.parseStringToDateTimeModern(dateTimeStr)
        if (parsedDateTime == null) {
            showMessage("Invalid date and time. Use yyyy-MM-dd HH:mm.")
            return
        }
        if (parsedDateTime.isAfter(LocalDateTime.now())) {
            showMessage("Date and time cannot be later than the current date.")
            return
        }

        val limit = dailyLimit
        if (limit != null && amountVal > limit) {
            showMessage("Amount exceeds the daily limit of $limit.")
            return
        }

        val model = SinModel(
            recordId = currentId.orEmpty(),
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = originPhone,
            email = email,
            address = address,
            recipientPhone = recipientPhone,
            recipientName = recipientName,
            amount = amountVal,
            description = desc,
            dateTime = dateTimeStr
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@SinCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@SinCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun doDelete() {
        val id = currentId
        if (id.isNullOrEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(id)
                if (success) {
                    Toast.makeText(this@SinCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@SinCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
