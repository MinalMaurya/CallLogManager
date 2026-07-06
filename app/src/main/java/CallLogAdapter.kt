package com.example.calllogapp

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class CallLogAdapter(
    private val context: Context,
    private val callLogs: MutableList<CallLogModel>
) : RecyclerView.Adapter<CallLogAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.call_log_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val log = callLogs[position]

        holder.contactName.text = log.contactName
        holder.phoneNumber.text = log.phoneNumber
        holder.callType.text = log.callType
        holder.callDate.text = log.callDate

        // Save Button
        holder.saveButton.setOnClickListener {
            Toast.makeText(
                context,
                "Saved ${log.contactName} to contacts!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Edit Button
        holder.editButton.setOnClickListener {
            showEditDialog(log, position)
        }

        // Delete Button
        holder.deleteButton.setOnClickListener {

            AlertDialog.Builder(context)
                .setTitle("Delete Call Log")
                .setMessage("Are you sure you want to delete this call log?")
                .setPositiveButton("Delete") { _, _ ->

                    callLogs.removeAt(position)

                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, callLogs.size)

                    Toast.makeText(
                        context,
                        "Call log deleted",
                        Toast.LENGTH_SHORT
                    ).show()

                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun getItemCount(): Int = callLogs.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val contactName: TextView = view.findViewById(R.id.contactName)
        val phoneNumber: TextView = view.findViewById(R.id.phoneNumber)
        val callType: TextView = view.findViewById(R.id.callType)
        val callDate: TextView = view.findViewById(R.id.callDate)

        val saveButton: Button = view.findViewById(R.id.btnSave)
        val editButton: Button = view.findViewById(R.id.btnEdit)
        val deleteButton: Button = view.findViewById(R.id.btnDelete)
    }

    private fun showEditDialog(log: CallLogModel, position: Int) {

        val builder = AlertDialog.Builder(context)
        val inflater = LayoutInflater.from(context)
        val dialogView = inflater.inflate(R.layout.dialog_edit_contact, null)

        builder.setView(dialogView)

        val editName = dialogView.findViewById<EditText>(R.id.editContactName)
        val editPhone = dialogView.findViewById<EditText>(R.id.editPhoneNumber)

        editName.setText(log.contactName)
        editPhone.setText(log.phoneNumber)

        builder.setPositiveButton("Save") { _, _ ->

            val newName = editName.text.toString()
            val newPhone = editPhone.text.toString()

            if (newName.isNotEmpty() && newPhone.isNotEmpty()) {

                callLogs[position] = CallLogModel(
                    newName,
                    newPhone,
                    log.callType,
                    log.callDate,
                    log.duration
                )

                notifyItemChanged(position)

                Toast.makeText(
                    context,
                    "Updated Contact: $newName",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                Toast.makeText(
                    context,
                    "Both fields are required!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        builder.setNegativeButton("Cancel", null)
        builder.show()
    }
}