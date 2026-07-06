package com.example.calllogapp

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Bundle
import android.provider.CallLog
import android.widget.SearchView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val REQUEST_CODE_CALLLOG = 100

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CallLogAdapter

    private var callLogsList = mutableListOf<CallLogModel>()
    private var originalList = mutableListOf<CallLogModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = CallLogAdapter(this, callLogsList)
        recyclerView.adapter = adapter

        // Search View
        val searchView = findViewById<SearchView>(R.id.searchView)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {

                val filteredList = originalList.filter {

                    it.contactName.contains(
                        newText ?: "",
                        ignoreCase = true
                    ) ||

                            it.phoneNumber.contains(
                                newText ?: "",
                                ignoreCase = true
                            )
                }

                callLogsList.clear()
                callLogsList.addAll(filteredList)
                adapter.notifyDataSetChanged()

                return true
            }
        })

        // Permission Check
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_CALL_LOG
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_CALL_LOG),
                REQUEST_CODE_CALLLOG
            )

        } else {

            fetchCallLogs()

        }
    }

    private fun fetchCallLogs() {

        callLogsList.clear()
        originalList.clear()

        val cursor: Cursor? = contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            null,
            null,
            null,
            "${CallLog.Calls.DATE} DESC"
        )

        cursor?.use {

            val nameIndex = it.getColumnIndex(CallLog.Calls.CACHED_NAME)
            val numberIndex = it.getColumnIndex(CallLog.Calls.NUMBER)
            val typeIndex = it.getColumnIndex(CallLog.Calls.TYPE)
            val dateIndex = it.getColumnIndex(CallLog.Calls.DATE)
            val durationIndex = it.getColumnIndex(CallLog.Calls.DURATION)

            while (it.moveToNext()) {

                val name =
                    if (nameIndex != -1)
                        it.getString(nameIndex) ?: "Unknown"
                    else
                        "Unknown"

                val number =
                    if (numberIndex != -1)
                        it.getString(numberIndex) ?: "Unknown"
                    else
                        "Unknown"

                val type =
                    if (typeIndex != -1)
                        it.getInt(typeIndex)
                    else
                        0

                val callType = when (type) {

                    CallLog.Calls.INCOMING_TYPE ->
                        "📥 Incoming"

                    CallLog.Calls.OUTGOING_TYPE ->
                        "📤 Outgoing"

                    CallLog.Calls.MISSED_TYPE ->
                        "❌ Missed"

                    else ->
                        "Unknown"
                }

                // Date Formatting
                val dateMillis =
                    if (dateIndex != -1)
                        it.getLong(dateIndex)
                    else
                        0L

                val formatter = SimpleDateFormat(
                    "dd MMM yyyy • hh:mm a",
                    Locale.getDefault()
                )

                val date = formatter.format(Date(dateMillis))

                // Duration
                val durationSeconds =
                    if (durationIndex != -1)
                        it.getLong(durationIndex)
                    else
                        0L

                val duration = when {

                    durationSeconds <= 0 ->
                        "Not Available"

                    durationSeconds < 60 ->
                        "$durationSeconds sec"

                    durationSeconds < 3600 ->
                        "${durationSeconds / 60} min ${durationSeconds % 60} sec"

                    else ->
                        "${durationSeconds / 3600} hr ${(durationSeconds % 3600) / 60} min"
                }

                android.util.Log.d(
                    "CALL_LOG",
                    "Name=$name Number=$number Duration=$durationSeconds"
                )

                val log = CallLogModel(
                    contactName = name,
                    phoneNumber = number,
                    callType = callType,
                    callDate = date,
                    duration = duration
                )

                originalList.add(log)
            }
        }

        callLogsList.clear()
        callLogsList.addAll(originalList)

        adapter.notifyDataSetChanged()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == REQUEST_CODE_CALLLOG) {

            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {

                fetchCallLogs()

            } else {

                Toast.makeText(
                    this,
                    "Permission Denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}