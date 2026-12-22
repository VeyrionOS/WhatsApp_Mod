package com.example.whatsapp.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.whatsapp.R
import com.example.whatsapp.adapter.ChatScreenAdapter
import com.example.whatsapp.data.Chats
import com.example.whatsapp.data.Users
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.*
import com.google.firebase.ktx.Firebase
import kotlinx.android.synthetic.main.activity_chat.*

class ChatActivity : AppCompatActivity() {
    private var chatList = mutableListOf<Chats>()
    private lateinit var chatAdapter: ChatScreenAdapter
    private var receiverId: String? = null
    private lateinit var databaseReference: DatabaseReference
    private lateinit var messagesReference: DatabaseReference
    private var usersListener: ValueEventListener? = null
    private var messagesListener: ValueEventListener? = null
    private var userList = mutableListOf<Users>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)
        profile_backarrow.setOnClickListener(View.OnClickListener {
            val intent_home = Intent(this, HomeActivity::class.java)
            startActivity(intent_home)
        })
        setRecyclerAdapter()
        receiverId = intent.getStringExtra("chats")
        databaseReference = FirebaseDatabase.getInstance().getReference("Users")
        messagesReference = FirebaseDatabase.getInstance().getReference("messages")

        /**
         * Get the node where the users are stored in database and fetch all the users and display it
         * in a recycler view where a user can click a particular participant and start chatting
         */
        usersListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // userList.clear()
                for (i in snapshot.children) {
                    val user = i.getValue(Users::class.java) ?: continue
                    /*
                    Do not show yourself into the participant list
                     */
                    if (user.profileId == receiverId) {
                        toolBarName.text = user.profileName
                    }
                }

            }

            override fun onCancelled(error: DatabaseError) {
            }

        }
        usersListener?.let { databaseReference.addValueEventListener(it) }

        btnSendMsg.setOnClickListener {
            val messageText = typeMsg.text.toString().trim()
            if (messageText.isEmpty()) {
                typeMsg.error = "Can't Send Blank Text"
                return@setOnClickListener
            }
            val senderUid = Firebase.auth.uid ?: return@setOnClickListener
            val targetReceiverId = receiverId ?: return@setOnClickListener
            val chatsMessage = Chats(
                messageText,
                System.currentTimeMillis().toString(),
                senderUid,
                targetReceiverId
            )
            messagesReference.push().setValue(chatsMessage)
            typeMsg.setText("")
        }
        readMessages()
    }

    private fun readMessages() {
        messagesListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val currentUid = Firebase.auth.currentUser?.uid ?: return
                chatList.clear()
                for (i in snapshot.children) {
                    val chat = i.getValue(Chats::class.java) ?: continue

                    /*
                    The below condition will show the messages that are related to a sender and participant
                     */
                    if ((chat.receiver == currentUid && chat.sender == receiverId)
                        || (chat.receiver == receiverId && chat.sender == currentUid)
                    ) {
                        chatList.add(chat)
                    }
                }

                chatAdapter.updateList(chatList)
                /*
                This will scroll the recycler view to the bottom position when every new message
                comes
                 */
                if (chatList.isNotEmpty()) {
                    recyclerChatCon.scrollToPosition(chatList.size - 1)
                }
            }

            override fun onCancelled(error: DatabaseError) {

            }

        }
        messagesListener?.let { messagesReference.addValueEventListener(it) }
    }

    override fun onDestroy() {
        super.onDestroy()
        usersListener?.let { databaseReference.removeEventListener(it) }
        messagesListener?.let { messagesReference.removeEventListener(it) }
    }

    private fun setRecyclerAdapter() {
        val linearLayoutManager = LinearLayoutManager(this)
        chatAdapter = ChatScreenAdapter(chatList)
        recyclerChatCon.apply {
            layoutManager = linearLayoutManager
            adapter = chatAdapter
        }
    }
}