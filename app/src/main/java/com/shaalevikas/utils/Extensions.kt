package com.shaalevikas.utils

import android.view.View
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.R

fun View.showSnack(message: String) {
    Snackbar.make(this, message, Snackbar.LENGTH_LONG).show()
}

fun ImageView.loadSchoolImage(url: String?) {
    if (url.isNullOrBlank()) {
        setImageResource(R.drawable.ic_school)
    } else {
        Glide.with(this)
            .load(url)
            .placeholder(R.drawable.bg_image_placeholder)
            .error(R.drawable.ic_school)
            .centerCrop()
            .into(this)
    }
}
