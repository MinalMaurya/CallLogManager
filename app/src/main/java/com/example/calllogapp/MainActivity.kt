package com.example.calllogapp

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Bundle
import android.provider.CallLog
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val REQUEST_CODE_CALLLOG = 100
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CallLogAdapter
    private var callLogsList = mutableListOf<CallLogModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = CallLogAdapter(this, callLogsList)
        recyclerView.adapter = adapter

        // Request permissions if not granted
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_CALL_LOG), REQUEST_CODE_CALLLOG)
        } else {
            fetchCallLogs()
        }
    }

    private fun fetchCallLogs() {
        callLogsList.clear()

        val cursor: Cursor? = contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            null,
            null,
            null,
            "${CallLog.Calls.DATE} DESC"
        )

        cursor?.use {
            val nameIndex = it.getColumnIndex(CallLog.Calls.CACHED_NAME)  // Contact Name
            val numberIndex = it.getColumnIndex(CallLog.Calls.NUMBER)      // Phone Number
            val typeIndex = it.getColumnIndex(CallLog.Calls.TYPE)          // Call Type
            val dateIndex = it.getColumnIndex(CallLog.Calls.DATE)          // Call Date

            while (it.moveToNext()) {
                val name = if (nameIndex != -1) it.getString(nameIndex) ?: "Unknown" else "Unknown"
                val number = it.getString(numberIndex) ?: "Unknown"
                val type = it.getInt(typeIndex)
                val date = it.getString(dateIndex) ?: "N/A"

                val callTypeStr = when (type) {
                    CallLog.Calls.INCOMING_TYPE -> "Incoming"
                    CallLog.Calls.OUTGOING_TYPE -> "Outgoing"
                    CallLog.Calls.MISSED_TYPE -> "Missed"
                    else -> "Unknown"
                }

                callLogsList.add(CallLogModel(name, number, callTypeStr, date))
            }
        }
        adapter.notifyDataSetChanged()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_CALLLOG) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchCallLogs()
            } else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}