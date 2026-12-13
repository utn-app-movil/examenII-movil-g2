package cr.ac.utn.examenI

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.data.repository.ExchResult
import cr.ac.utn.examenI.domain.model.ExchModel
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.toUserMessage
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.ExchViewModel
import kotlinx.coroutines.launch

class ExchListActivity : AppCompatActivity(), OnItemClickListener {
    private lateinit var rvList: RecyclerView
    private lateinit var txtSearch: EditText
    private val viewModel: ExchViewModel by viewModels()

    private var allItems: List<ExchModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_exch_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.exch_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvList = findViewById(R.id.exch_rvList)
        rvList.layoutManager = LinearLayoutManager(this)
        txtSearch = findViewById(R.id.exch_txtSearch)

        findViewById<Button>(R.id.exch_btnAdd).setOnClickListener {
            util.openActivity(this, ExchCrudActivity::class.java)
        }

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        observeItems()
    }

    override fun onResume() {
        super.onResume()
        syncData()
    }

    private fun observeItems() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.itemsFlow.collect { list ->
                    allItems = list
                    filterList(txtSearch.text.toString())
                }
            }
        }
    }

    private fun syncData() {
        lifecycleScope.launch {
            val failure = listOf(viewModel.syncCatalog(), viewModel.syncExchanges())
                .filterIsInstance<ExchResult.Failure>()
                .firstOrNull()
            if (failure != null) {
                Toast.makeText(
                    this@ExchListActivity,
                    failure.toUserMessage(this@ExchListActivity, R.string.exch_error_sync),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun filterList(query: String) {
        val filtered = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter { item ->
                listOf(
                    item.fullName,
                    item.id,
                    item.recordId,
                    item.currencyType,
                    item.bank,
                    item.exchangeDateTime
                ).any { it.contains(query, ignoreCase = true) }
            }
        }
        rvList.adapter = ListAdapter(filtered, this)
    }

    override fun onItemClick(obj: Identifier) {
        val item = obj as? ExchModel ?: return
        util.openActivity(this, ExchCrudActivity::class.java, EXTRA_ID, item.recordId)
    }
}
