package com.example.restrauntfinder.utils

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.*


/**
 * Extension functions for common operations
 */

fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.GONE
}


fun View.hideKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(windowToken, 0)
}


fun Fragment.showSnackbar(view: View, message: String, duration: Int = Snackbar.LENGTH_SHORT) {
    Snackbar.make(view, message, duration).show()
}


fun Long.toFormattedDateTime(): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Int.toDistanceString(): String {
    return when {
        this < 1000 -> "$this m"
        else -> String.format(Locale.getDefault(),"%.1f km", this / 1000.0)
    }
}

fun Int?.toPriceString(): String {
    return when (this) {
        1 -> "$"
        2 -> "$"
        3 -> "$$"
        4 -> "$$"
        else -> "N/A"
    }
}