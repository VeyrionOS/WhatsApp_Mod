package com.example.whatsapp.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.whatsapp.R
import com.example.whatsapp.data.Users
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.ktx.Firebase
import kotlinx.android.synthetic.main.activity_user_data.*

class UserDataActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var databaseReference: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_data)
        auth = Firebase.auth
        profileNumber.text = auth.currentUser?.phoneNumber.orEmpty()
        nextHomeBtn.setOnClickListener {
            val aboutText = profileAbout.text.toString().trim()
            val nameText = profileNameUser.text.toString().trim()
            if (aboutText.isEmpty() || nameText.isEmpty()) {
                Toast.makeText(this@UserDataActivity, "Invalid Entry", Toast.LENGTH_LONG).show()
            } else {
                updateFirebaseDatabase(nameText, aboutText)
            }
        }

    }

    private fun updateFirebaseDatabase(nameText: String, aboutText: String) {
        val userId = auth.currentUser?.uid ?: run {
            Toast.makeText(this@UserDataActivity, "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }
        databaseReference =
            FirebaseDatabase.getInstance().getReference("Users").child(userId)
        val user = Users(
            nameText,
            this.auth.currentUser?.phoneNumber.orEmpty(),
            aboutText,
            userId
        )
        //Adds the user to the database
        databaseReference.setValue(user).addOnCompleteListener {
            if (it.isSuccessful) {
                val intent = Intent(this@UserDataActivity, HomeActivity::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this@UserDataActivity, "Failed to save user data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
