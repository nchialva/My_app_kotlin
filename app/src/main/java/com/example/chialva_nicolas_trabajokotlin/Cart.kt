/*
 * Copyright 2025 Nicolás Chialva
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * You may not use this file except in compliance with the License.
 *
 * Este archivo contiene BuyActivity para la aplicación FrikiStore.
 * Permite al usuario ver productos, agregarlos al carrito y acceder
 * al menú lateral con opciones como "Mi perfil", "Mis compras" y "Cerrar sesión".
 */

package com.example.chialva_nicolas_trabajokotlin

import androidx.compose.runtime.mutableStateListOf

object Cart {
    val items = mutableStateListOf<Product>()

    fun add(product: Product) {
        items.add(product)
    }

    fun remove(product: Product) {
        items.remove(product)
    }

    fun total(): Double = items.sumOf { it.price }
}