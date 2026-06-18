package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddCouponDialog(

    onDismiss: () -> Unit,

    onAdd: (
        String,
        Int,
        Long
    ) -> Unit
) {

    var title by remember {

        mutableStateOf("")
    }

    var percent by remember {

        mutableStateOf("")
    }

    var days by remember {

        mutableStateOf("")
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        confirmButton = {

            Button(
                onClick = {

                    val currentTime =
                        System.currentTimeMillis()

                    val expiredAt =
                        currentTime +
                                (
                                        (days.toLongOrNull()
                                            ?: 0L)
                                                * 24
                                                * 60
                                                * 60
                                                * 1000
                                        )

                    onAdd(

                        title,

                        percent.toIntOrNull() ?: 0,

                        expiredAt
                    )
                }
            ) {

                Text("Thêm")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Huỷ")
            }
        },

        title = {

            Text("Thêm khuyến mãi")
        },

        text = {

            Column {

                OutlinedTextField(

                    value = title,

                    onValueChange = {

                        title = it
                    },

                    label = {

                        Text("Tên mã")
                    }
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = percent,

                    onValueChange = {

                        percent = it
                    },

                    label = {

                        Text("% giảm")
                    }
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = days,

                    onValueChange = {

                        days = it
                    },

                    label = {

                        Text("Số ngày hiệu lực")
                    }
                )
            }
        }
    )
}