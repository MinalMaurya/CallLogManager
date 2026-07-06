package com.example.calllogapp

data class CallLogModel(
    val contactName: String,
    val phoneNumber: String,
    val callType: String,
    val callDate: String,
    val duration: String
)