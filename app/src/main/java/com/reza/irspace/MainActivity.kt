package com.reza.irspace
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.reza.irspace.data.dto.*
import com.reza.irspace.data.network.ApiFactory
import com.reza.irspace.data.repository.IrSpaceRepository
import com.reza.irspace.data.session.SessionStore
import com.reza.irspace.ui.auth.AuthScreen
import com.reza.irspace.ui.chat.ChatScreen
import com.reza.irspace.ui.common.userMessage
import com.reza.irspace.ui.home.HomeScreen
import com.reza.irspace.ui.theme.IRSpaceTheme
import kotlinx.coroutines.launch
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();val session=SessionStore(this);val repo=IrSpaceRepository(ApiFactory.create(session),session,this);val settingsStore=com.reza.irspace.data.settings.SettingsStore(this);setContent{val appearance by settingsStore.appearance.collectAsState(initial=com.reza.irspace.data.settings.AppAppearance.SYSTEM);IRSpaceTheme(appearance){Surface(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),color=MaterialTheme.colorScheme.background){IRSpaceRoot(repo,session,settingsStore,appearance)}}}}}
private enum class Page{AUTH,HOME,CHAT,SETTINGS}
@Composable private fun IRSpaceRoot(repo:IrSpaceRepository,session:SessionStore,settingsStore:com.reza.irspace.data.settings.SettingsStore,appearance:com.reza.irspace.data.settings.AppAppearance){
 val scope= rememberCoroutineScope();var startup by remember{mutableStateOf(true)};var logged by remember{mutableStateOf(false)};var register by remember{mutableStateOf(false)};var authBusy by remember{mutableStateOf(false)};var authError by remember{mutableStateOf<String?>(null)};var chats by remember{mutableStateOf(repo.cachedChats())};var active by remember{mutableStateOf<ChatDto?>(null)};var account by remember{mutableStateOf<AccountDto?>(null)};var usage by remember{mutableStateOf<UsageDto?>(null)};var showSettings by remember{mutableStateOf(false)};var loading by remember{mutableStateOf(false)};var sending by remember{mutableStateOf(false)};var error by remember{mutableStateOf<String?>(null)}
 LaunchedEffect(Unit) {
  if (session.hasSession()) {
   logged = true
   chats = repo.cachedChats()
   repo.cachedAccount()?.let { snapshot ->
    account = snapshot.account
    usage = snapshot.usage
   }
   // گفتگوها در پس‌زمینه بارگذاری می‌شوند؛ ورود منتظر شبکه نمی‌ماند.
   scope.launch {
    loading = true
    repo.chats().fold(
     { chats = it },
     { if (chats.isEmpty()) error = it.userMessage() }
    )
    loading = false
   }
  }
  startup = false
 }
 val send:(String)->Unit=remember(active,sending,logged){ {raw->val message=raw.trim();if(message.isNotEmpty()&&!sending&&logged){sending=true;error=null;scope.launch{val created=if(active==null)repo.createChat(message.take(80)) else Result.success(active!!);created.fold({createdChat->val chat=createdChat.copy(title=message.take(80));val id=chat.id?:chat.chat_id;if(id.isNullOrBlank()){error="شناسه گفتگو از سرور دریافت نشد.";sending=false}else{val user=MessageDto(id="local-user-${System.nanoTime()}",role="user",content=message);val optimistic=chat.copy(messages=chat.messages.orEmpty()+user);active=optimistic;chats=listOf(optimistic)+chats.filterNot{(it.id?:it.chat_id)==id};repo.cacheChat(optimistic);repo.send(id,message).fold({response->val answer=response.reply?:response.response?:response.content?:response.message?.content;if(answer.isNullOrBlank()){error="پاسخ خالی از سرویس دریافت شد. پیام شما حفظ شده است."}else{val current=active?.takeIf{(it.id?:it.chat_id)==id}?:optimistic;val reply=response.message?.copy(role="assistant",content=answer)?:MessageDto(id="assistant-${System.nanoTime()}",role="assistant",content=answer);val updated=current.copy(messages=current.messages.orEmpty()+reply);active=updated;repo.cacheChat(updated);chats=chats.map{if((it.id?:it.chat_id)==id)updated else it}}},{error=it.userMessage()});sending=false}}, {error=it.userMessage();sending=false})}}} }
 val page=when{!logged->Page.AUTH;showSettings->Page.SETTINGS;active!=null->Page.CHAT;else->Page.HOME}
 if(startup){Box(Modifier.fillMaxSize(),contentAlignment=androidx.compose.ui.Alignment.Center){CircularProgressIndicator()};return}
 AnimatedContent(targetState=page,label="IRSpaceNavigation",transitionSpec={(fadeIn(tween(260))+slideInHorizontally(tween(260)){it/18}).togetherWith(fadeOut(tween(190))+slideOutHorizontally(tween(190)){-it/24})}){target->when(target){
 Page.AUTH->AuthScreen(register,{email,password->authBusy=true;authError=null;scope.launch{val result=if(register)repo.register(email.trim(),password)else repo.login(email.trim(),password);result.fold({res->val token=res.accessToken;if(!token.isNullOrBlank()){logged=true;account=res.account;chats=repo.cachedChats();repo.chats().fold({chats=it},{error=it.userMessage()})}else authError="ثبت‌نام انجام شد؛ اکنون وارد حساب شوید."},{authError=it.userMessage()});authBusy=false}}, {register=!register;authError=null},authBusy,authError)
 Page.HOME->HomeScreen(chats,account,loading,error,{active=null;error=null},send,{id->val cached=repo.cachedChat(id);if(cached!=null)active=cached;scope.launch{repo.getChat(id).fold({active=it;repo.cacheChat(it);error=null},{if(cached==null)error=it.userMessage()})}},{id->scope.launch{repo.deleteChat(id).fold({chats=chats.filterNot{(it.id?:it.chat_id)==id}},{error=it.userMessage()})}},{scope.launch{loading=true;repo.chats().fold({chats=it;error=null},{error=it.userMessage()});loading=false}},{
    showSettings = true
    if (repo.shouldRefreshAccount()) {
     scope.launch {
      repo.account().fold(
       { account = it.account; usage = it.usage; error = null },
       { error = it.userMessage() }
      )
     }
    }
   },{scope.launch{repo.logout();logged=false;active=null;chats=emptyList();account=null}})
   Page.SETTINGS->com.reza.irspace.ui.settings.SettingsScreen(account,usage,appearance,{scope.launch{settingsStore.setAppearance(it)}},{scope.launch{repo.account().fold({account=it.account;usage=it.usage;error=null},{error=it.userMessage()})}},{scope.launch{repo.logout();logged=false;active=null;chats=emptyList();account=null;usage=null;showSettings=false}},{scope.launch{repo.deleteAccount().fold({logged=false;active=null;chats=emptyList();account=null;usage=null;showSettings=false;authError="حساب کاربری حذف شد."},{error=it.userMessage()})}},{showSettings=false;error=null})
  Page.CHAT->{val selected=active;if(selected!=null)ChatScreen(com.reza.irspace.ui.chat.ChatViewModel.State(active=selected,sending=sending,error=error),send,{active=null;error=null})}
}}}
