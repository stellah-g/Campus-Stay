package com.campusstay.newcampusstay.data

object PhoneRules {
    /** Kenyan mobile numbers: 9 digits after +254, starting with 7 or 1. */
    fun isValidKenyanMobile(digits: String) = digits.length == 9 && digits.all { it.isDigit() } && (digits.first() == '7' || digits.first() == '1')

    /** +254 712 345 678 -> "254712345678", the format M-Pesa expects. */
    fun toMsisdn(digits: String) = "254$digits"
}
