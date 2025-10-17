package com.example.flores_mp5

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class DoneTaskAdapter(context: Context, private val tasks: List<TaskViewModel>) :
    ArrayAdapter<TaskViewModel>(context, 0, tasks) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var itemView = convertView
        val holder: ViewHolder

        if (itemView == null) {
            holder = ViewHolder()
            itemView = LayoutInflater.from(context).inflate(R.layout.tasklayout, parent, false)
            holder.titleTextView = itemView.findViewById(R.id.doneTitleTextView)
            holder.descriptionTextView = itemView.findViewById(R.id.doneDescriptionTextView)
            holder.timeTextView = itemView.findViewById(R.id.doneTimeTextView)
            itemView.tag = holder
        } else {
            holder = itemView.tag as ViewHolder
        }

        val currentTask = tasks[position]

        holder.titleTextView?.text = currentTask.title
        holder.descriptionTextView?.text = currentTask.description
        holder.timeTextView?.text = currentTask.time

        return itemView!!
    }

    private class ViewHolder {
        var titleTextView: TextView? = null
        var descriptionTextView: TextView? = null
        var timeTextView: TextView? = null
    }
}
