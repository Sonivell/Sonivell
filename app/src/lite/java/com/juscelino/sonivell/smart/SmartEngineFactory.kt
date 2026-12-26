package com.juscelino.sonivell.smart

import android.content.Context

/** Edição lite: sem motor SMART. */
@Suppress("UNUSED_PARAMETER")
fun createSmartEngine(context: Context): SmartEngine = NoSmartEngine

/** Edição lite: nada do SMART aparece no app. */
const val SMART_EDITION = false
