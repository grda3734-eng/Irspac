package com.reza.irspace.ui.auth
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.reza.irspace.ui.theme.SpaceMuted
@Composable fun AuthScreen(register:Boolean,onSubmit:(String,String)->Unit,onSwitch:()->Unit,busy:Boolean,error:String?){
 var email by remember{mutableStateOf("")};var password by remember{mutableStateOf("")}
 Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Column(Modifier.fillMaxWidth().padding(horizontal=25.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Surface(shape=RoundedCornerShape(22.dp),color=MaterialTheme.colorScheme.primaryContainer,modifier=Modifier.size(68.dp)){Box(contentAlignment=Alignment.Center){Icon(Icons.Outlined.AutoAwesome,null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(32.dp))}}
  Spacer(Modifier.height(18.dp));Text("IR SPACE",style=MaterialTheme.typography.headlineLarge);Text(if(register)"ساخت حساب کاربری" else "به فضای هوشمند خود خوش آمدید",color=SpaceMuted)
  Spacer(Modifier.height(27.dp))
  OutlinedTextField(email,{email=it.trimStart()},Modifier.fillMaxWidth(),label={Text("ایمیل")},leadingIcon={Icon(Icons.Outlined.Email,null)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Email),shape=RoundedCornerShape(17.dp))
  Spacer(Modifier.height(11.dp))
  OutlinedTextField(password,{password=it},Modifier.fillMaxWidth(),label={Text("گذرواژه")},leadingIcon={Icon(Icons.Outlined.Lock,null)},singleLine=true,visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Password),shape=RoundedCornerShape(17.dp))
  if(!error.isNullOrBlank()){Spacer(Modifier.height(10.dp));Surface(color=MaterialTheme.colorScheme.errorContainer,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth()){Text(error,color=MaterialTheme.colorScheme.onErrorContainer,modifier=Modifier.padding(12.dp),style=MaterialTheme.typography.bodySmall)}}
  Spacer(Modifier.height(18.dp));Button(onClick={onSubmit(email.trim(),password)},enabled=!busy&&email.isNotBlank()&&password.length>=8,modifier=Modifier.fillMaxWidth().height(52.dp),shape=RoundedCornerShape(16.dp)){if(busy)CircularProgressIndicator(Modifier.size(19.dp),strokeWidth=2.dp) else Text(if(register)"ایجاد حساب" else "ورود به حساب")}
  TextButton(onClick=onSwitch){Text(if(register)"حساب دارید؟ وارد شوید" else "ساخت حساب جدید")}
 }}
}
