package cr.ac.utn.examenI

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import cr.ac.utn.examenI.data.repository.ExchResult
import cr.ac.utn.examenI.domain.validation.ExchField
import cr.ac.utn.examenI.domain.validation.ExchFormData
import cr.ac.utn.examenI.domain.validation.ExchValidationIssue
import cr.ac.utn.examenI.util.ExchConstants
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.toMessageRes
import cr.ac.utn.examenI.util.toUserMessage
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.ExchViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Locale

class ExchCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtExchangeRate: EditText
    private lateinit var txtAmountToExchange: EditText
    private lateinit var spnCurrencyType: Spinner
    private lateinit var spnBank: Spinner
    private lateinit var txtTotalAmountToPay: EditText
    private lateinit var txtDateTime: EditText

    private val viewModel: ExchViewModel by viewModels()

    /** recordId of the record being edited; null while creating a new one. */
    private var currentRecordId: String? = null
    private val isEditMode: Boolean
        get() = currentRecordId != null

    private var isBusy = false
    private var currencyCodes: List<String> = emptyList()
    private var bankNames: List<String> = emptyList()
    private var rates: Map<String, Double> = emptyMap()

    // Values waiting for the catalog lists (Room) to be available in the spinners.
    private var pendingCurrency: String? = null
    private var pendingBank: String? = null

    private val fieldViews: Map<ExchField, View> by lazy {
        mapOf(
            ExchField.ID to txtId,
            ExchField.NAME to txtName,
            ExchField.FIRST_NAME to txtFirstName,
            ExchField.LAST_NAME to txtLastName,
            ExchField.PHONE to txtPhone,
            ExchField.EMAIL to txtEmail,
            ExchField.ADDRESS to txtAddress,
            ExchField.AMOUNT to txtAmountToExchange,
            ExchField.CURRENCY to spnCurrencyType,
            ExchField.BANK to spnBank,
            ExchField.DATE_TIME to txtDateTime
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_exch_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.exch_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupListeners()
        observeCatalogs()

        currentRecordId = intent.getStringExtra(EXTRA_ID)?.takeIf { it.isNotBlank() }
        if (savedInstanceState != null) {
            pendingCurrency = savedInstanceState.getString(STATE_CURRENCY)
            pendingBank = savedInstanceState.getString(STATE_BANK)
        } else {
            val recordId = currentRecordId
            if (recordId != null) {
                loadExistingData(recordId)
            } else {
                txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
            }
        }

        lifecycleScope.launch { viewModel.syncCatalog() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_CURRENCY, spnCurrencyType.selectedItem as? String ?: pendingCurrency)
        outState.putString(STATE_BANK, spnBank.selectedItem as? String ?: pendingBank)
    }

    private fun bindViews() {
        txtId = findViewById(R.id.exch_txtId)
        txtName = findViewById(R.id.exch_txtName)
        txtFirstName = findViewById(R.id.exch_txtFirstName)
        txtLastName = findViewById(R.id.exch_txtLastName)
        txtPhone = findViewById(R.id.exch_txtPhone)
        txtEmail = findViewById(R.id.exch_txtEmail)
        txtAddress = findViewById(R.id.exch_txtAddress)
        txtExchangeRate = findViewById(R.id.exch_txtExchangeRate)
        txtAmountToExchange = findViewById(R.id.exch_txtAmountToExchange)
        spnCurrencyType = findViewById(R.id.exch_spnCurrencyType)
        spnBank = findViewById(R.id.exch_spnBank)
        txtTotalAmountToPay = findViewById(R.id.exch_txtTotalAmountToPay)
        txtDateTime = findViewById(R.id.exch_txtDateTime)
    }

    private fun setupListeners() {
        txtAmountToExchange.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateAmounts()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        spnCurrencyType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateAmounts()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                updateAmounts()
            }
        }

        txtDateTime.setOnClickListener { showDateTimePicker() }
    }

    private fun observeCatalogs() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.currencies.collect { list ->
                        val previous = spnCurrencyType.selectedItem as? String
                        currencyCodes = list.map { it.code }
                            .filter { !it.equals(ExchConstants.BASE_CURRENCY_CODE, ignoreCase = true) }
                        spnCurrencyType.adapter = buildAdapter(currencyCodes)
                        selectValue(spnCurrencyType, currencyCodes, previous)
                        applyPendingSelections()
                        updateAmounts()
                    }
                }
                launch {
                    viewModel.banks.collect { list ->
                        val previous = spnBank.selectedItem as? String
                        bankNames = list.map { it.name }
                        spnBank.adapter = buildAdapter(bankNames)
                        selectValue(spnBank, bankNames, previous)
                        applyPendingSelections()
                    }
                }
                launch {
                    viewModel.rates.collect { list ->
                        rates = list.associate { it.code to it.rate }
                        updateAmounts()
                    }
                }
            }
        }
    }

    private fun buildAdapter(values: List<String>): ArrayAdapter<String> =
        ArrayAdapter(this, android.R.layout.simple_spinner_item, values).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

    private fun selectValue(spinner: Spinner, values: List<String>, value: String?): Boolean {
        val index = values.indexOf(value)
        if (index >= 0) spinner.setSelection(index)
        return index >= 0
    }

    private fun applyPendingSelections() {
        pendingCurrency?.let { if (selectValue(spnCurrencyType, currencyCodes, it)) pendingCurrency = null }
        pendingBank?.let { if (selectValue(spnBank, bankNames, it)) pendingBank = null }
    }

    private fun updateAmounts() {
        val rate = (spnCurrencyType.selectedItem as? String)?.let { rates[it] }
        val amount = txtAmountToExchange.text.toString().trim().replace(',', '.').toDoubleOrNull()
        txtExchangeRate.setText(rate?.let { formatNumber(it) }.orEmpty())
        val total = if (rate != null && amount != null) formatNumber(rate * amount) else ""
        txtTotalAmountToPay.setText(total)
    }

    private fun formatNumber(value: Double): String = String.format(Locale.getDefault(), "%.2f", value)

    private fun showDateTimePicker() {
        val initial = util.parseStringToDateTimeModern(
            txtDateTime.text.toString().trim(),
            ExchConstants.DATE_TIME_PATTERN
        ) ?: LocalDateTime.now()

        val datePicker = DatePickerDialog(
            this,
            { _, year, month, day ->
                TimePickerDialog(
                    this,
                    { _, hour, minute ->
                        val selected = LocalDateTime.of(year, month + 1, day, hour, minute)
                        txtDateTime.setText(util.formatDateTime(selected))
                    },
                    initial.hour,
                    initial.minute,
                    true
                ).show()
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        )
        datePicker.datePicker.maxDate = System.currentTimeMillis()
        datePicker.show()
    }

    private fun loadExistingData(recordId: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(recordId)
            if (item == null) {
                Toast.makeText(this@ExchCrudActivity, getString(R.string.TextDataNoFound), Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }
            txtId.setText(item.id)
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtAmountToExchange.setText(item.amountToExchange.toString())
            txtDateTime.setText(item.exchangeDateTime)
            pendingCurrency = item.currencyType
            pendingBank = item.bank
            applyPendingSelections()
            invalidateOptionsMenu()
        }
    }

    private fun readForm() = ExchFormData(
        id = txtId.text.toString().trim(),
        name = txtName.text.toString().trim(),
        firstName = txtFirstName.text.toString().trim(),
        lastName = txtLastName.text.toString().trim(),
        phone = txtPhone.text.toString().trim(),
        email = txtEmail.text.toString().trim(),
        address = txtAddress.text.toString().trim(),
        amount = txtAmountToExchange.text.toString().trim(),
        currency = (spnCurrencyType.selectedItem as? String).orEmpty(),
        bank = (spnBank.selectedItem as? String).orEmpty(),
        dateTime = txtDateTime.text.toString().trim()
    )

    private fun onSaveClicked() {
        if (isBusy) return
        clearErrors()
        val form = readForm()
        lifecycleScope.launch {
            val issues = viewModel.validate(form, currentRecordId)
            if (issues.isNotEmpty()) {
                showIssues(issues)
                return@launch
            }
            util.showDialogCondition(this@ExchCrudActivity, getString(R.string.TextSaveQuestion)) {
                saveExchange(form)
            }
        }
    }

    private fun saveExchange(form: ExchFormData) {
        val model = form.toModel(currentRecordId.orEmpty()) ?: return
        runBusy {
            when (val result = viewModel.saveExchange(model, !isEditMode)) {
                is ExchResult.Success -> {
                    showMessage(getString(R.string.TextSaveSuccess))
                    finish()
                }
                is ExchResult.Failure ->
                    showMessage(result.toUserMessage(this, R.string.TextSaveError))
            }
        }
    }

    private fun onDeleteClicked() {
        val recordId = currentRecordId ?: return
        if (isBusy) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            runBusy {
                when (val result = viewModel.deleteExchange(recordId)) {
                    is ExchResult.Success -> {
                        showMessage(getString(R.string.TextDeleteSuccess))
                        finish()
                    }
                    is ExchResult.Failure ->
                        showMessage(result.toUserMessage(this, R.string.TextDeleteError))
                }
            }
        }
    }

    private fun runBusy(block: suspend () -> Unit) {
        if (isBusy) return
        isBusy = true
        val dialog = util.showProgressDialog(this, getString(R.string.exch_processing))
        lifecycleScope.launch {
            try {
                block()
            } finally {
                dialog.dismiss()
                isBusy = false
            }
        }
    }

    private fun showIssues(issues: List<ExchValidationIssue>) {
        issues.forEach { issue ->
            val message = getString(issue.error.toMessageRes())
            val view = fieldViews[issue.field]
            if (view is EditText) {
                view.error = message
            } else {
                showMessage(message)
            }
        }
        fieldViews[issues.first().field]?.requestFocus()
    }

    private fun clearErrors() {
        fieldViews.values.filterIsInstance<EditText>().forEach { it.error = null }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.findItem(R.id.mnu_delete)?.isVisible = isEditMode
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.mnu_save -> {
                onSaveClicked()
                true
            }
            R.id.mnu_delete -> {
                onDeleteClicked()
                true
            }
            R.id.mnu_cancel -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private companion object {
        const val STATE_CURRENCY = "exch_state_currency"
        const val STATE_BANK = "exch_state_bank"
    }
}
