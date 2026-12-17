package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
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
import cr.ac.utn.examenI.domain.model.BidModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.BidViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import android.view.View
import android.widget.AdapterView
import android.widget.TextView
import cr.ac.utn.examenI.data.local.entities.BidArticleCatalogEntity

class BidCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnArticleCode: Spinner
    private lateinit var txtDescription: EditText
    private lateinit var txtBidAmount: EditText
    private lateinit var chkAwarded: CheckBox
    private lateinit var txtDateTime: EditText

    private val viewModel: BidViewModel by viewModels()
    private var currentId: String? = null
    private var articleCodes = mutableListOf<String>()

    private lateinit var txtArticleInfo: TextView

    private var articles = emptyList<BidArticleCatalogEntity>()

    private var increments = emptyMap<String, Double>()

    private var original: BidModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bid_crud)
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
        spnArticleCode = findViewById(R.id.spnArticleCode)
        txtDescription = findViewById(R.id.txtDescription)
        txtBidAmount = findViewById(R.id.txtBidAmount)
        chkAwarded = findViewById(R.id.chkAwarded)
        txtDateTime = findViewById(R.id.txtDateTime)
        txtArticleInfo = findViewById(R.id.bidTxtArticleInfo)

        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            articles = viewModel.bidGetArticles()

            increments = viewModel.bidGetIncrements()
                .associate { it.articleCode to it.minIncrement }

            articleCodes.clear()
            articleCodes.addAll(articles.map { it.code })

            if (articleCodes.isEmpty()) {
                toast("Sin catálogo. Vuelva a la lista con internet.")
            }

            updateSpinner()

            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            } else {
                txtDateTime.setText(
                    util.formatDateTime(LocalDateTime.now())
                )
            }
        }

    }

    private fun updateSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, articleCodes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnArticleCode.adapter = adapter

        spnArticleCode.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    p: AdapterView<*>?,
                    v: View?,
                    pos: Int,
                    id: Long
                ) {
                    showArticleInfo()
                }

                override fun onNothingSelected(
                    p: AdapterView<*>?
                ) {}
            }
    }

    private fun showArticleInfo() {

        val a = articles.getOrNull(
            spnArticleCode.selectedItemPosition
        ) ?: return

        txtArticleInfo.text =
            "%s | Precio base: %.2f | Incremento mínimo: %.2f"
                .format(
                    a.name,
                    a.basePrice,
                    increments[a.code] ?: 0.0
                )
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id)

            if (item == null) {toast(viewModel.bidError ?: "No se encontró la oferta")
                return@launch  }

            original = item
            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            val pos = articleCodes.indexOf(item.articleCode)
            if (pos >= 0) spnArticleCode.setSelection(pos)
            txtDescription.setText(item.description)
            txtBidAmount.setText(item.bidAmount.toBigDecimal().toPlainString())
            chkAwarded.isChecked = item.awarded
            txtDateTime.setText(item.bidDateTime.replace('T', ' ').take(16))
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
        val article = spnArticleCode.selectedItem?.toString() ?: ""
        val description = txtDescription.text.toString().trim()
        val bidAmt = txtBidAmount.text.toString().toDoubleOrNull() ?: 0.0
        val awarded = chkAwarded.isChecked
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || article.isEmpty()) {
            Toast.makeText(this, "Por favor complete los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!id.matches(Regex("\\d{9,12}"))) {
            txtId.error = "Debe tener de 9 a 12 dígitos, sin guiones"
            return
        }

        if (bidAmt <= 0.0) {
            Toast.makeText(this, "El monto de la oferta debe ser mayor a 0.", Toast.LENGTH_SHORT).show()
            return
        }

        val dt = util.parseStringToDateTimeModern(dateTimeStr)
        if (dt == null) {
            Toast.makeText(this, "Formato de fecha y hora inválido (yyyy-MM-dd HH:mm)", Toast.LENGTH_SHORT).show()
            return
        }

        val model = BidModel(
            recordId = currentId.orEmpty(),
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            articleCode = article,
            description = description,
            bidAmount = bidAmt,
            awarded = awarded,
            bidDateTime = dateTimeStr
        )

        lifecycleScope.launch {
            val prev = original

            if (prev == null || prev.articleCode != model.articleCode || prev.bidAmount != model.bidAmount) {
                val all = viewModel.bidGetAll()

                if (all == null) {
                    toast(viewModel.bidError ?: "Error al consultar ofertas")
                    return@launch
                }

                val max = all.filter {
                    it.articleCode == model.articleCode && it.recordId != currentId
                }.maxOfOrNull { it.bidAmount }

                if (max != null && model.bidAmount <= max) {
                    txtBidAmount.error = "Debe superar la oferta máxima: $max"
                    return@launch
                }
            }

            val success = viewModel.save(model, currentId.isNullOrEmpty())

            if (success) {
                toast(getString(R.string.TextSaveSuccess))
                finish()
            } else {
                toast("${getString(R.string.TextSaveError)} ${viewModel.bidError.orEmpty()}")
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
                    Toast.makeText(this@BidCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@BidCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
