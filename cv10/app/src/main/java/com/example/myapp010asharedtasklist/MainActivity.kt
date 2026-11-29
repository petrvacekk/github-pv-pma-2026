package com.example.myapp010asharedtasklist

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp010asharedtasklist.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TaskAdapter

    private val collectionName = "tasks_2026"
    private val notificationChannelId = "tasks_channel"
    private var previousTasks = emptyMap<String, Task>()
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = Firebase.firestore
        createNotificationChannel()
        if (savedInstanceState == null &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // Nastavení adapteru
        adapter = TaskAdapter(
            tasks = emptyList(),
            onChecked = { task -> toggleCompleted(task) },
            onDelete = { task -> deleteTask(task) }
        )

        binding.recyclerViewTasks.adapter = adapter
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)

        // Přidání úkolu
        binding.buttonAdd.setOnClickListener {
            val title = binding.inputTask.text.toString().trim()
            if (title.isNotEmpty()) {
                addTask(title, binding.checkHighPriority.isChecked)
                binding.inputTask.text.clear()
                binding.checkHighPriority.isChecked = false
            }
        }
    }

    override fun onStart() {
        super.onStart()
        listenForTasks()
    }

    private fun addTask(title: String, highPriority: Boolean) {
        val task = Task(title = title, highPriority = highPriority)
        db.collection(collectionName).add(task)
    }

    private fun toggleCompleted(task: Task) {
        db.collection(collectionName)
            .document(task.id)
            .update("completed", !task.completed)
    }

    private fun deleteTask(task: Task) {
        db.collection(collectionName)
            .document(task.id)
            .delete()
    }

    private fun listenForTasks() {
        db.collection(collectionName)
            // Sleduje kolekci v reálném čase
            .addSnapshotListener(this) { snapshots, _ ->
                val taskList = snapshots?.toObjects(Task::class.java)
                    ?: return@addSnapshotListener
                for (task in taskList) {
                    if (task.completed && previousTasks[task.id]?.completed == false) {
                        showCompletionNotification(task)
                    }
                }
                previousTasks = taskList.associateBy { it.id }
                adapter.submitList(taskList)
            }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(
                    notificationChannelId,
                    getString(R.string.task_notifications_channel),
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
    }

    private fun showCompletionNotification(task: Task) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        ) return

        val notification = NotificationCompat.Builder(this, notificationChannelId)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle(getString(R.string.task_completed_title))
            .setContentText(getString(R.string.task_completed_message, task.title))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(this).notify(task.id, 1, notification)
    }
}
