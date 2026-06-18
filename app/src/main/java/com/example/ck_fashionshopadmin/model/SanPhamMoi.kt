package com.example.ck_fashionshopadmin.model

import java.io.Serializable // BẮT BUỘC CÓ DÒNG NÀY

data class SanPhamMoi(
    val tensanpham: String = "",
    val giasp: Long = 0,
    val hinhanh: String = "",
    val mota: String = "",
    val loai: Int = 0
) : Serializable