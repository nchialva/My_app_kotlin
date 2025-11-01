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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent

class ProductDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val productId = intent.getIntExtra("PRODUCT_ID", -1)
        val product = sampleProducts.find { it.id == productId }

        setContent {
            product?.let { ProductDetailScreen(it) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(product: Product) {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFF9800), Color(0xFFE65100))
    )
    val context = LocalContext.current
    var showCartDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F2))
    ) {
        // NAVBAR CON FLECHA Y CARRITO
        TopAppBar(
            title = { Text("") },
            navigationIcon = {
                IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.Black
                    )
                }
            },
            actions = {
                BadgedBox(
                    badge = {
                        if (Cart.items.isNotEmpty()) {
                            Badge { Text(Cart.items.size.toString()) }
                        }
                    }
                ) {
                    IconButton(onClick = { showCartDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = "Carrito",
                            tint = Color.Black
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // IMAGEN CENTRAL
        Image(
            painter = painterResource(id = product.imageRes),
            contentDescription = product.name,
            modifier = Modifier
                .height(300.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // DETALLES DEL PRODUCTO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(24.dp)
        ) {
            Text(
                text = product.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF212121)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$${product.price}",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE65100)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Descripción:",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF212121)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Figura coleccionable de ${product.name}. Ideal para fanáticos y coleccionistas. Material de alta calidad y detalles realistas.",
                fontSize = 16.sp,
                color = Color(0xFF424242),
                lineHeight = 22.sp,
                textAlign = TextAlign.Justify
            )

            Spacer(modifier = Modifier.height(24.dp))

            // BOTÓN AGREGAR AL CARRITO
            Button(
                onClick = { Cart.add(product) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Agregar al carrito", color = Color.White, fontSize = 18.sp)
            }
        }

        // DIALOG DEL CARRITO
        if (showCartDialog) {
            AlertDialog(
                onDismissRequest = { showCartDialog = false },
                title = { Text("Carrito") },
                text = {
                    if (Cart.items.isEmpty()) {
                        Text("No agregaste productos aún")
                    } else {
                        Column {
                            Cart.items.forEach { product ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(product.name)
                                    Text("$${product.price}")
                                    IconButton(onClick = { Cart.remove(product) }) {
                                        Text("❌")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Total: $${Cart.total()}", fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        Cart.items.clear()
                        showCartDialog = false
                    }) { Text("Pagar") }
                },
                dismissButton = {
                    Button(onClick = { showCartDialog = false }) { Text("Cerrar") }
                }
            )
        }
    }
}