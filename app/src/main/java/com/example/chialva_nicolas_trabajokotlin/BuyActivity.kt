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

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class BuyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BuyScreen(products = sampleProducts)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyScreen(products: List<Product>) {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFB74D), Color(0xFFFF9800))
    )

    val context = LocalContext.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var drawerContent by remember { mutableStateOf<DrawerContent>(DrawerContent.None) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                when (drawerContent) {
                    DrawerContent.Menu -> MenuDrawerContent { action ->
                        when (action) {
                            "Cerrar sesión" -> context.startActivity(Intent(context, LoginActivity::class.java))
                            else -> {}
                        }
                        scope.launch { drawerState.close() }
                    }
                    DrawerContent.Cart -> CartDrawerContent()
                    else -> {}
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
        ) {
            // NAVBAR CENTRADO
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Compra sin culpa!", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        drawerContent = DrawerContent.Menu
                        scope.launch { drawerState.open() }
                    }) {
                        Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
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
                        IconButton(onClick = {
                            drawerContent = DrawerContent.Cart
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = "Carrito", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFE65100))
            )

            // LISTA DE PRODUCTOS
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                items(products) { product ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, shape = RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = product.imageRes),
                            contentDescription = product.name,
                            modifier = Modifier
                                .height(180.dp)
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(context, ProductDetailActivity::class.java)
                                    intent.putExtra("PRODUCT_ID", product.id)
                                    context.startActivity(intent)
                                }
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(product.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("$${product.price}", fontSize = 16.sp, color = Color(0xFFE65100))
                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = { Cart.add(product) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Agregar al carrito", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

enum class DrawerContent { None, Menu, Cart }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDrawerContent(onItemClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text(
            "Mi perfil",
            fontSize = 18.sp,
            modifier = Modifier.clickable { onItemClick("Mi perfil") }.padding(8.dp)
        )
        Text(
            "Mis compras",
            fontSize = 18.sp,
            modifier = Modifier.clickable { onItemClick("Mis compras") }.padding(8.dp)
        )
        Text(
            "Mis ventas",
            fontSize = 18.sp,
            modifier = Modifier.clickable { onItemClick("Mis ventas") }.padding(8.dp)
        )
        Text(
            "Cerrar sesión",
            fontSize = 18.sp,
            modifier = Modifier.clickable { onItemClick("Cerrar sesión") }.padding(8.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartDrawerContent() {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text("Carrito", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(12.dp))
        if (Cart.items.isEmpty()) {
            Text("No agregaste productos aún")
        } else {
            Cart.items.forEach { product ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(product.name)
                    Text("$${product.price}")
                    IconButton(onClick = { Cart.remove(product) }) { Text("❌") }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Total: $${Cart.total()}", fontWeight = FontWeight.Bold)
        }
    }
}