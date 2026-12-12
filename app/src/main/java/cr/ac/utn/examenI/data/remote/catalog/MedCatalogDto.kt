package cr.ac.utn.examenI.data.remote.catalog

import com.google.gson.annotations.SerializedName

data class DrugDto(val id: String = "", val name: String = "")

data class MedCatalogDto(
    @SerializedName(value = "drugs", alternate = ["medications", "farmacos"])
    val drugs: List<DrugDto>? = null
)