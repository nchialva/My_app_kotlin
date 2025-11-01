/*
 * Copyright 2025 Nicolás Chialva
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * This file contains the SellActivity for FrikiStore app,
 * allowing users to publish new products with a name, price,
 * and image selection (either from gallery or sample images).
 */

package com.example.chialva_nicolas_trabajokotlin

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter

/**
 * SellActivity: Pantalla que permite al usuario vender un producto.
 * Contiene campos para nombre, precio y selección de imagen.
 * Los productos publicados se agregan a la lista mutable `sampleProducts`.
 */
class SellActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SellScreen() // Carga la pantalla composable
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellScreen() {
    // Estado para campos de texto e imagen seleccionada
    var productName by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }
    var productImage by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current

    // Lanzador para seleccionar imagen desde la galería
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        productImage = uri
    }

    // Álbum de prueba con imágenes del drawable
    val sampleImages = listOf(R.drawable.goku, R.drawable.ironman, R.drawable.spiderman)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vender Producto", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFF9800))
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Campo de texto para el nombre del producto
                BasicTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    decorationBox = { innerTextField ->
                        Box {
                            if (productName.isEmpty()) {
                                Text("Nombre del producto", color = Color.Gray)
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Campo de texto para el precio
                BasicTextField(
                    value = productPrice,
                    onValueChange = { productPrice = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    decorationBox = { innerTextField ->
                        Box {
                            if (productPrice.isEmpty()) {
                                Text("Precio del producto", color = Color.Gray)
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Botón para seleccionar imagen desde galería
                Button(
                    onClick = { pickImageLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(0.6f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Seleccionar imagen", color = Color.White)
                }

                // Álbum de prueba: seleccionar imágenes de drawable
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(sampleImages) { imgRes ->
                        Image(
                            painter = painterResource(id = imgRes),
                            contentDescription = "Imagen de prueba",
                            modifier = Modifier
                                .size(100.dp)
                                .clickable {
                                    // Convertir drawable a URI para previsualizar
                                    productImage =
                                        Uri.parse("android.resource://${context.packageName}/$imgRes")
                                }
                                .background(Color.LightGray, RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                // Previsualización de la imagen seleccionada
                productImage?.let {
                    Spacer(modifier = Modifier.height(16.dp))
                    Image(
                        painter = rememberAsyncImagePainter(it),
                        contentDescription = "Producto",
                        modifier = Modifier
                            .size(200.dp)
                            .background(Color.LightGray, RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Botón publicar producto: agrega a sampleProducts
                Button(
                    onClick = {
                        if (productName.isNotEmpty() && productPrice.isNotEmpty() && productImage != null) {
                            val newId = if (sampleProducts.isEmpty()) 1 else (sampleProducts.maxOf { it.id } + 1)
                            sampleProducts.add(
                                Product(
                                    id = newId,
                                    name = productName,
                                    price = productPrice.toDoubleOrNull() ?: 0.0,
                                    imageRes = R.drawable.goku // imagen de prueba
                                )
                            )
                            // Resetear campos después de publicar
                            productName = ""
                            productPrice = ""
                            productImage = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(0.6f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Publicar Producto", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    )
}