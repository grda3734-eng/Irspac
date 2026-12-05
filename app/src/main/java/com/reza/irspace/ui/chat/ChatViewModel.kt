package com.reza.irspace.ui.chat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reza.irspace.data.dto.ChatDto
import com.reza.irspace.data.dto.MessageDto
import com.reza.irspace.data.repository.IrSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
class ChatViewModel(private val repo:IrSpaceRepository):ViewModel(){
 data class State(val loading:Boolean=false,val chats:List<ChatDto> = emptyList(),val active:ChatDto?=null,val sending:Boolean=false,val error:String?=null)
 private val _state=MutableStateFlow(State());val state:StateFlow<State> = _state
 fun load(){_state.value=_state.value.copy(loading=true,error=null);viewModelScope.launch{repo.chats().fold({_state.value=_state.value.copy(loading=false,chats=it)},{_state.value=_state.value.copy(loading=false,error=it.message?:"Couldn't load chats")})}}
 fun newChat(){viewModelScope.launch{repo.createChat().fold({_state.value=_state.value.copy(active=it,chats=listOf(it)+_state.value.chats)},{_state.value=_state.value.copy(error=it.message)})}}
 fun open(id:String){viewModelScope.launch{repo.getChat(id).fold({_state.value=_state.value.copy(active=it)},{_state.value=_state.value.copy(error=it.message)})}}
 fun send(text:String){val chat=_state.value.active?:return;if(text.isBlank()||_state.value.sending)return;_state.value=_state.value.copy(sending=true,error=null);viewModelScope.launch{repo.send(chat.id?:chat.chat_id?:return@launch,text).fold({_state.value=_state.value.copy(sending=false,active=chat.copy(messages=(chat.messages.orEmpty()+MessageDto(role="user",content=text)+MessageDto(role="assistant",content=it.reply?:it.response?:it.content?:it.message?.content?:"No response text returned"))))},{_state.value=_state.value.copy(sending=false,error=it.message?:"Message failed")})}}
 fun delete(id:String){viewModelScope.launch{repo.deleteChat(id).fold({_state.value=_state.value.copy(chats=_state.value.chats.filterNot{c->c.id==id||c.chat_id==id},active=if(_state.value.active?.id==id) null else _state.value.active)},{_state.value=_state.value.copy(error=it.message)})}}
}