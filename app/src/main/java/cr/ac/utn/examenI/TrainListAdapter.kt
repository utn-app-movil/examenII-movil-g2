
package cr.ac.utn.examenI

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.domain.model.TrainModel

class TrainListAdapter(
    private val items: List<TrainModel>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<TrainListAdapter.TrainViewHolder>() {

    class TrainViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val txtId = view.findViewById<TextView>(
            R.id.train_item_id
        )

        val txtName = view.findViewById<TextView>(
            R.id.train_item_name
        )

        val txtCourse = view.findViewById<TextView>(
            R.id.train_item_course
        )

        val txtDetails = view.findViewById<TextView>(
            R.id.train_item_details
        )

        val txtStatus = view.findViewById<TextView>(
            R.id.train_item_status
        )
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TrainViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.train_item_list, parent, false)

        return TrainViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TrainViewHolder,
        position: Int
    ) {
        val item = items[position]

        holder.txtId.text = item.id

        holder.txtName.text =
            "${item.name} ${item.firstName} ${item.lastName}"

        holder.txtCourse.text = item.courseName

        holder.txtDetails.text =
            "${item.instructor}\n${item.hours} h | ${item.grade}/100"

        holder.txtStatus.text = item.status

        val color = when (item.status) {
            "APROBADO" -> "#14532D"
            "REPROBADO" -> "#991B1B"
            else -> "#374151"
        }

        holder.txtStatus.setTextColor(
            Color.parseColor(color)
        )

        holder.itemView.setOnClickListener {
            listener.onItemClick(item)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }
}
