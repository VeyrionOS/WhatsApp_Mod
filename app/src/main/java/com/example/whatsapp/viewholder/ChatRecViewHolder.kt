package com.example.whatsapp.viewholder

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.whatsapp.data.Chats
import kotlinx.android.synthetic.main.reciver_chat_layout.view.*
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*

class ChatRecViewHolder(private val view: View):RecyclerView.ViewHolder(view) {

    fun setData(chats : Chats){
       view.apply {
           tvRecMsg.text = chats.message
           val timestampMillis = chats.timeStamp.toLongOrNull()
           if (timestampMillis != null) {
               val date = Date(timestampMillis)
               val formatter: DateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
               formatter.timeZone = TimeZone.getTimeZone("UTC")
               tvRecTime.text = formatter.format(date)
           } else {
               tvRecTime.text = ""
           }
       }
    }
}