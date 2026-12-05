package com.reza.irspace.ui.theme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.reza.irspace.R
private val Vazir = FontFamily(Font(R.font.vazir_regular, FontWeight.Normal), Font(R.font.vazir_bold, FontWeight.Bold))
val IRSpaceTypography = Typography(
 displayLarge=TextStyle(fontFamily=Vazir,fontWeight=FontWeight.Bold,fontSize=32.sp,lineHeight=41.sp),
 headlineLarge=TextStyle(fontFamily=Vazir,fontWeight=FontWeight.Bold,fontSize=28.sp,lineHeight=36.sp),
 headlineMedium=TextStyle(fontFamily=Vazir,fontWeight=FontWeight.SemiBold,fontSize=24.sp,lineHeight=32.sp),
 headlineSmall=TextStyle(fontFamily=Vazir,fontWeight=FontWeight.SemiBold,fontSize=22.sp,lineHeight=30.sp),
 titleLarge=TextStyle(fontFamily=Vazir,fontWeight=FontWeight.SemiBold,fontSize=20.sp,lineHeight=28.sp),
 titleMedium=TextStyle(fontFamily=Vazir,fontWeight=FontWeight.SemiBold,fontSize=17.sp,lineHeight=25.sp),
 titleSmall=TextStyle(fontFamily=Vazir,fontWeight=FontWeight.Medium,fontSize=15.sp,lineHeight=23.sp),
 bodyLarge=TextStyle(fontFamily=Vazir,fontSize=15.sp,lineHeight=25.sp),
 bodyMedium=TextStyle(fontFamily=Vazir,fontSize=14.sp,lineHeight=22.sp),
 bodySmall=TextStyle(fontFamily=Vazir,fontSize=12.sp,lineHeight=19.sp),
 labelLarge=TextStyle(fontFamily=Vazir,fontWeight=FontWeight.SemiBold,fontSize=14.sp,lineHeight=21.sp),
 labelMedium=TextStyle(fontFamily=Vazir,fontSize=12.sp,lineHeight=18.sp),
 labelSmall=TextStyle(fontFamily=Vazir,fontSize=11.sp,lineHeight=16.sp))
