package cr.ac.utn.examenI

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.domain.model.MedModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.MedViewModel
import cr.ac.utn.examenI.viewmodel.MedViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MedListActivity : AppCompatActivity() {
    private lateinit var rvList: RecyclerView
    private lateinit var txtSearch: EditText

    private val viewModel: MedViewModel by viewModels { MedViewModelFactory(application) }
    private val adapter = MedListAdapter { util.openActivity(this, MedCrudActivity::class.java, EXTRA_ID, it.recordId) }

    private var allItems = emptyList<MedModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_med_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvList = findViewById(R.id.rvList)
        rvList.layoutManager = LinearLayoutManager(this)
        rvList.adapter = adapter
        txtSearch = findViewById(R.id.txtSearch)

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            util.openActivity(this, MedCrudActivity::class.java)
        }

        txtSearch.doOnTextChanged { text, _, _, _ -> filterList(text?.toString().orEmpty()) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.itemsFlow.collectLatest { list ->
                    allItems = list
                    filterList(txtSearch.text.toString())
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            viewModel.fetchCatalog()
            viewModel.syncList()
            viewModel.lastErrorMessage?.let {
                Toast.makeText(this@MedListActivity, it, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun filterList(query: String) {
        val filtered = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter { item ->
                item.fullName.contains(query, ignoreCase = true) ||
                        item.id.contains(query) ||
                        item.bloodPressure.contains(query) ||
                        item.medications.any { it.contains(query, ignoreCase = true) }
            }
        }
        adapter.submitList(filtered)
    }
}