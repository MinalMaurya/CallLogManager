package com.example.calllogapp

data class CallLogModel(
    val contactName: String,   // Contact Name
    val phoneNumber: String,   // Phone Number
    val callType: String,      // Call Type (Incoming/Outgoing/Missed)
    val callDate: String       // Date & Time of Call
)