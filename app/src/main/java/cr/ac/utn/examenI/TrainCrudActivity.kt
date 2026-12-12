
package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.TrainModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.TrainViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

class TrainCrudActivity : AppCompatActivity() {

    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtDateTime: EditText
    private lateinit var txtInstructor: EditText
    private lateinit var txtGrade: EditText
    private lateinit var coursesContainer: LinearLayout

    private val courseCheckBoxes = mutableListOf<CheckBox>()
    private val viewModel: TrainViewModel by viewModels()

    private var currentId: String? = null
    private var existingItem: TrainModel? = null
    private var isSaving = false
    private var isLoading = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_train_crud)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtPhone = findViewById(R.id.txtPhone)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)
        txtDateTime = findViewById(R.id.txtDateTime)
        txtInstructor = findViewById(R.id.train_instructor)
        txtGrade = findViewById(R.id.train_grade)

        coursesContainer = findViewById(
            R.id.train_courses_container
        )

        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            try {
                loadCourses()

                val id = currentId

                if (!id.isNullOrEmpty()) {
                    loadExistingData(id)
                } else {
                    txtDateTime.setText(
                        util.formatDateTime(LocalDateTime.now())
                    )
                }

            } catch (e: Exception) {
                android.util.Log.e(
                    "TRAIN_ERROR",
                    "Error loading form",
                    e
                )

                Toast.makeText(
                    this@TrainCrudActivity,
                    "No se pudo cargar el formulario",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun loadCourses() {

        val courses = viewModel.fetchCatalog()

        coursesContainer.removeAllViews()
        courseCheckBoxes.clear()

        for (course in courses) {

            val checkBox = CheckBox(this)
            checkBox.text = course

            coursesContainer.addView(checkBox)
            courseCheckBoxes.add(checkBox)

            checkBox.setOnCheckedChangeListener { _, checked ->

                if (checked && !currentId.isNullOrEmpty()) {

                    for (other in courseCheckBoxes) {

                        if (other != checkBox) {
                            other.isChecked = false
                        }
                    }
                }
            }
        }

        if (courses.isEmpty()) {
            Toast.makeText(
                this,
                "No hay cursos disponibles.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private suspend fun loadExistingData(id: String) {

        val item = viewModel.getById(id)

        if (item == null) {
            Toast.makeText(
                this,
                "No se encontro la capacitacion",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        existingItem = item

        txtId.setText(item.id)
        txtId.isEnabled = false

        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)

        txtPhone.setText(
            if (item.phone > 0) item.phone.toString() else ""
        )

        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtInstructor.setText(item.instructor)
        txtGrade.setText(item.grade.toString())
        txtDateTime.setText(item.completionDate)

        for (checkBox in courseCheckBoxes) {

            checkBox.isChecked =
                checkBox.text.toString() == item.courseName
        }
    }

    private fun doSave() {

        if (isSaving || isLoading) return

        if (!currentId.isNullOrEmpty() && existingItem == null) {
            return
        }

        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phoneText = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val dateTimeStr = txtDateTime.text.toString().trim()
        val instructor = txtInstructor.text.toString().trim()
        val grade = txtGrade.text.toString().trim().toDoubleOrNull()

        if (id.isEmpty() ||
            name.isEmpty() ||
            firstName.isEmpty() ||
            lastName.isEmpty() ||
            email.isEmpty() ||
            address.isEmpty()
        ) {

            Toast.makeText(
                this,
                "Complete los campos requeridos.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val phone = phoneText.toIntOrNull()

        if (phoneText.length != 8 ||
            phoneText.any { !it.isDigit() } ||
            phone == null ||
            phone <= 0
        ) {

            txtPhone.error = "Ingrese un telefono valido"
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()
        ) {

            txtEmail.error = "Correo invalido"
            return
        }

        if (instructor.isEmpty()) {
            txtInstructor.error = "Ingrese el instructor"
            return
        }

        if (grade == null || grade !in 0.0..100.0) {
            txtGrade.error = "Ingrese una nota entre 0 y 100"
            return
        }

        val selectedCourses = courseCheckBoxes
            .filter { it.isChecked }
            .map { it.text.toString() }

        if (selectedCourses.isEmpty()) {

            Toast.makeText(
                this,
                "Seleccione al menos un curso.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {
            val formatter = DateTimeFormatter
                .ofPattern("uuuu-MM-dd HH:mm")
                .withResolverStyle(ResolverStyle.STRICT)

            val selectedDate = LocalDateTime.parse(
                dateTimeStr,
                formatter
            )

            if (selectedDate.toLocalDate()
                    .isBefore(LocalDate.now())
            ) {

                txtDateTime.error =
                    "La fecha no puede ser anterior a hoy"

                return
            }

        } catch (e: Exception) {

            txtDateTime.error =
                "Formato requerido: yyyy-MM-dd HH:mm"

            return
        }

        val model = TrainModel(
            recordId = existingItem?.recordId
                ?: currentId.orEmpty(),
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            courseName = selectedCourses.first(),
            instructor = instructor,
            hours = 0,
            grade = grade,
            status = "",
            completionDate = dateTimeStr
        )

        isSaving = true

        lifecycleScope.launch {
            try {

                val duplicateError =
                    viewModel.validateDuplicates(
                        id,
                        selectedCourses,
                        existingItem?.recordId.orEmpty()
                    )

                if (duplicateError != null) {

                    Toast.makeText(
                        this@TrainCrudActivity,
                        duplicateError,
                        Toast.LENGTH_LONG
                    ).show()

                    return@launch
                }

                val minimumGrade = viewModel.getMinimumGrade()

                if (minimumGrade == null) {

                    Toast.makeText(
                        this@TrainCrudActivity,
                        "No se encontro la nota minima",
                        Toast.LENGTH_LONG
                    ).show()

                    return@launch
                }

                val status = if (grade >= minimumGrade) {
                    "APROBADO"
                } else {
                    "REPROBADO"
                }

                val coursesToSave = mutableListOf<TrainModel>()

                for (course in selectedCourses) {

                    val hours = viewModel.getCourseHours(course)

                    if (hours <= 0) {

                        Toast.makeText(
                            this@TrainCrudActivity,
                            "No se encontraron las horas del curso",
                            Toast.LENGTH_LONG
                        ).show()

                        return@launch
                    }

                    val courseModel = model.copy(
                        courseName = course,
                        hours = hours,
                        status = status
                    )

                    coursesToSave.add(courseModel)
                }

                val isNew = currentId.isNullOrEmpty()
                var savedCount = 0

                for (courseModel in coursesToSave) {

                    val saved = viewModel.save(
                        courseModel,
                        isNew
                    )

                    if (!saved) {
                        break
                    }

                    savedCount++
                }

                if (savedCount == coursesToSave.size) {

                    Toast.makeText(
                        this@TrainCrudActivity,
                        getString(R.string.TextSaveSuccess),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else if (savedCount > 0) {

                    Toast.makeText(
                        this@TrainCrudActivity,
                        "Se guardaron $savedCount de ${coursesToSave.size} cursos",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this@TrainCrudActivity,
                        getString(R.string.TextSaveError),
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                android.util.Log.e(
                    "TRAIN_ERROR",
                    "Error saving training",
                    e
                )

                Toast.makeText(
                    this@TrainCrudActivity,
                    getString(R.string.TextSaveError),
                    Toast.LENGTH_SHORT
                ).show()

            } finally {

                isSaving = false
            }
        }
    }

    private fun doDelete() {

        if (isLoading || isSaving) return

        val id = existingItem?.recordId ?: return

        util.showDialogCondition(
            this,
            getString(R.string.TextDeleteQuestion)
        ) {

            lifecycleScope.launch {

                isSaving = true

                try {

                    val success = viewModel.delete(id)

                    if (success) {

                        Toast.makeText(
                            this@TrainCrudActivity,
                            getString(R.string.TextDeleteSuccess),
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } else {

                        Toast.makeText(
                            this@TrainCrudActivity,
                            getString(R.string.TextDeleteError),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } finally {
                    isSaving = false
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

            R.id.mnu_save -> {
                doSave()
                true
            }

            R.id.mnu_delete -> {
                doDelete()
                true
            }

            R.id.mnu_cancel -> {
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
