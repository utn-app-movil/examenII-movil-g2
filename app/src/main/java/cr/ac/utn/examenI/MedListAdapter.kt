package cr.ac.utn.examenI

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.domain.model.MedModel
import androidx.recyclerview.widget.ListAdapter as DiffListAdapter

class MedListAdapter(
    private val onItemClick: (MedModel) -> Unit
) : DiffListAdapter<MedModel, MedListAdapter.MedViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_list, parent, false)
        return MedViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick)
    }

    class MedViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val txtTitle = view.findViewById<TextView>(R.id.txtText1_Item)
        private val txtVitals = view.findViewById<TextView>(R.id.txtText2_Item)
        private val txtDate = view.findViewById<TextView>(R.id.txtText3_Item)
        private val txtMedications = view.findViewById<TextView>(R.id.txtText4_Item)
        private val imgPicture = view.findViewById<ImageView>(R.id.imgPicture_Item)

        fun bind(item: MedModel, onItemClick: (MedModel) -> Unit) {
            txtTitle.text = "${item.id} - ${item.fullName}"
            txtVitals.text = "PA: ${item.bloodPressure} | Peso: ${item.weight}kg | Estatura: ${item.height}m | SpO2: ${item.oxygen}%"
            txtDate.text = item.dateTime
            txtMedications.text = if (item.medications.isEmpty()) {
                "Sin farmacos"
            } else {
                "Farmacos: ${item.medications.joinToString()}"
            }
            imgPicture.setImageResource(R.drawable.ic_launcher_foreground)
            itemView.setOnClickListener { onItemClick(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<MedModel>() {
        override fun areItemsTheSame(oldItem: MedModel, newItem: MedModel) =
            oldItem.recordId == newItem.recordId

        override fun areContentsTheSame(oldItem: MedModel, newItem: MedModel) =
            oldItem == newItem
    }
}