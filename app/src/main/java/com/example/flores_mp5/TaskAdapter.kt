package com.example.flores_mp5

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class TaskAdapter(
    context: Context,
    private val tasks: List<TaskViewModel>,
    private val sharedPreferences: SharedPreferences,
    private val dbHandler: DatabaseHandler
) : ArrayAdapter<TaskViewModel>(context, 0, tasks) {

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

        // Set OnClickListener for the item view
        itemView?.setOnClickListener {
            showTaskDoneConfirmationDialog(currentTask)
        }

        return itemView!!
    }

    private fun showTaskDoneConfirmationDialog(task: TaskViewModel) {
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Task Done?")
        builder.setMessage("Mark '${task.title}' as done?")

        builder.setPositiveButton("Yes") { _, _ ->
            // Perform action when 'Yes' is clicked, e.g., mark task as done
            val userEmail = sharedPreferences.getString("user_email", "") ?: ""

            // Add the task to the DoneTaskTable
            val success = dbHandler.addDoneTaskForUser(task, userEmail)

            if (success != -1L) {
                // Task marked as done and added to TABLE_DONE_TASK successfully
                // Fetch the task ID from the original table (TABLE_TASK) based on its details
                val taskId = dbHandler.getTaskIdForUser(task, userEmail)

                if (taskId != -1) {
                    // Task ID retrieved from TABLE_TASK successfully
                    // Delete the task from TABLE_TASK
                    val deleted = dbHandler.deleteTaskForUser(taskId)

                    if (deleted) {
                        notifyDataSetChanged()
                        // Task deleted from TABLE_TASK successfully
                        // You can add your logic here after deleting the task
                    } else {
                        // Failed to delete task from TABLE_TASK
                        // Handle failure scenario
                    }
                } else {
                    // Failed to retrieve task ID from TABLE_TASK
                    // Handle failure scenario
                }
            } else {
                // Failed to add task to TABLE_DONE_TASK
                // Handle failure scenario
            }
        }

        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.show()
    }


    private class ViewHolder {
        var titleTextView: TextView? = null
        var descriptionTextView: TextView? = null
        var timeTextView: TextView? = null
    }
}
