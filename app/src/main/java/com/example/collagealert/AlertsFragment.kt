package com.example.collagealert

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.collagealert.databinding.FragmentAlertsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class AlertsFragment : Fragment() {

    private var _binding: FragmentAlertsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: MainViewModel
    private lateinit var alertAdapter: AlertAdapter
    private lateinit var reminderAdapter: ReminderAdapter
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var userDepartment: String = "ALL"

    private var searchQuery: String = ""
    private var selectedCategory: AlertType? = null
    private var selectedPriority: Priority? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlertsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        setupDatabase()
        setupRecyclerViews()
        setupSearchAndFilterListeners()
        setupClickListeners()
        setupObservers()
        fetchUserDepartment()
        updateUIInfo()
        listenForCloudAlerts()
    }

    private fun setupSearchAndFilterListeners() {
        // Search bar listener
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Category chips filter
        binding.categoryChipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            selectedCategory = when (checkedId) {
                R.id.chipExam -> AlertType.EXAM
                R.id.chipSeminar -> AlertType.SEMINAR
                R.id.chipHoliday -> AlertType.HOLIDAY
                R.id.chipNotice -> AlertType.NOTICE
                R.id.chipUrgent -> AlertType.URGENT
                else -> null
            }
            applyFilters()
        }

        // Priority chips filter
        binding.priorityChipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            selectedPriority = when (checkedId) {
                R.id.chipHigh -> Priority.HIGH
                R.id.chipMedium -> Priority.MEDIUM
                R.id.chipLow -> Priority.LOW
                else -> null
            }
            applyFilters()
        }
    }

    private fun applyFilters() {
        val allAlerts = viewModel.alerts.value ?: emptyList()
        val filtered = allAlerts.filter { alert ->
            val matchesQuery = searchQuery.isBlank() ||
                    alert.title.contains(searchQuery, ignoreCase = true) ||
                    alert.message.contains(searchQuery, ignoreCase = true)

            val matchesCategory = selectedCategory == null || alert.type == selectedCategory
            val matchesPriority = selectedPriority == null || alert.priority == selectedPriority

            matchesQuery && matchesCategory && matchesPriority
        }
        alertAdapter.updateData(filtered)
    }

    private fun fetchUserDepartment() {
        val uid = auth.currentUser?.uid ?: return
        database.child("users").child(uid).child("department").get()
            .addOnSuccessListener { snapshot ->
                val dept = snapshot.getValue(String::class.java)
                if (!dept.isNullOrEmpty()) {
                    userDepartment = dept
                }
            }
    }

    private fun setupDatabase() {
        val application = requireActivity().application
        val db = AppDatabase.getDatabase(requireContext())
        val alertRepository = AlertRepository(db.alertDao())
        val reminderRepository = ReminderRepository(db.reminderDao())
        val factory = MainViewModelFactory(application, alertRepository, reminderRepository)
        viewModel = ViewModelProvider(requireActivity(), factory)[MainViewModel::class.java]
    }

    private fun setupRecyclerViews() {
        // Alerts RecyclerView
        alertAdapter = AlertAdapter(emptyList(), { showAlertDetails(it) }, { showAlertOptions(it) })
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = alertAdapter

        // Reminders RecyclerView
        reminderAdapter = ReminderAdapter(
            onCheckedChange = { reminder, isChecked ->
                viewModel.updateReminderCompletion(reminder.id, isChecked)
            },
            onLongClick = { reminder ->
                showReminderOptionsDialog(reminder)
            }
        )
        binding.remindersRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.remindersRecyclerView.adapter = reminderAdapter
    }

    private fun setupClickListeners() {
        binding.addReminderButton.setOnClickListener { showReminderDialog(null) }

        binding.examCard.setOnClickListener {
            binding.categoryChipGroup.check(R.id.chipExam)
        }

        binding.seminarCard.setOnClickListener {
            binding.categoryChipGroup.check(R.id.chipSeminar)
        }

        binding.holidayCard.setOnClickListener {
            binding.categoryChipGroup.check(R.id.chipHoliday)
        }

        binding.noticeCard.setOnClickListener {
            binding.categoryChipGroup.check(R.id.chipNotice)
        }

        binding.urgentCard.setOnClickListener {
            binding.categoryChipGroup.check(R.id.chipUrgent)
        }

        binding.markReadCard.setOnClickListener {
            viewModel.markLatestAsRead(auth.currentUser?.uid)
            Toast.makeText(requireContext(), "Latest alert marked as read", Toast.LENGTH_SHORT).show()
        }

        binding.clearButton.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Clear All")
                .setMessage("Delete all alerts?")
                .setPositiveButton("Yes") { _, _ -> viewModel.clearAllAlerts() }
                .setNegativeButton("No", null)
                .show()
        }

        binding.showStatsButton.setOnClickListener { showStatistics() }
    }

    private fun setupObservers() {
        viewModel.alerts.observe(viewLifecycleOwner) { _ ->
            applyFilters()
        }
        
        viewModel.unreadCount.observe(viewLifecycleOwner) { count -> 
            binding.statsNumber.text = count.toString() 
        }

        viewModel.upcomingReminders.observe(viewLifecycleOwner) { reminders ->
            reminderAdapter.submitList(reminders)
            binding.noRemindersText.visibility = if (reminders.isEmpty()) View.VISIBLE else View.GONE
            binding.remindersScroll.visibility = if (reminders.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun showReminderOptionsDialog(reminder: ReminderEntity) {
        val options = arrayOf("Edit", "Delete")
        AlertDialog.Builder(requireContext())
            .setTitle("Reminder Options")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showReminderDialog(reminder)
                    1 -> viewModel.deleteReminder(reminder)
                }
            }
            .show()
    }

    private fun showReminderDialog(reminder: ReminderEntity?) {
        val context = requireContext()
        val builder = AlertDialog.Builder(context)
        builder.setTitle(if (reminder == null) "Add Personal Reminder" else "Edit Reminder")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 20, 50, 10)

        val titleInput = EditText(context)
        titleInput.hint = "Title (e.g., Submit Assignment)"
        if (reminder != null) titleInput.setText(reminder.title)
        layout.addView(titleInput)

        val descInput = EditText(context)
        descInput.hint = "Description (Optional)"
        if (reminder != null) descInput.setText(reminder.description)
        layout.addView(descInput)

        builder.setView(layout)

        builder.setPositiveButton("Next") { _, _ ->
            val title = titleInput.text.toString()
            if (title.isBlank()) {
                Toast.makeText(context, "Title is required", Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }
            showDateTimePicker(reminder, title, descInput.text.toString())
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun showDateTimePicker(reminder: ReminderEntity?, title: String, description: String) {
        val currentCalendar = Calendar.getInstance()
        if (reminder != null) currentCalendar.timeInMillis = reminder.dateTime

        DatePickerDialog(requireContext(), { _, year, month, day ->
            TimePickerDialog(requireContext(), { _, hour, minute ->
                val calendar = Calendar.getInstance()
                calendar.set(year, month, day, hour, minute)
                
                if (reminder == null) {
                    viewModel.addReminder(title, description, calendar.timeInMillis)
                    Toast.makeText(requireContext(), "Reminder added!", Toast.LENGTH_SHORT).show()
                } else {
                    val updatedReminder = reminder.copy(
                        title = title,
                        description = description,
                        dateTime = calendar.timeInMillis
                    )
                    viewModel.updateReminder(updatedReminder)
                    Toast.makeText(requireContext(), "Reminder updated!", Toast.LENGTH_SHORT).show()
                }
            }, currentCalendar.get(Calendar.HOUR_OF_DAY), currentCalendar.get(Calendar.MINUTE), false).show()
        }, currentCalendar.get(Calendar.YEAR), currentCalendar.get(Calendar.MONTH), currentCalendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private val userReadMap = mutableMapOf<String, Boolean>()
    private var readAlertsListener: ValueEventListener? = null
    private var announcementsListener: ChildEventListener? = null

    private fun listenForCloudAlerts() {
        val uid = auth.currentUser?.uid ?: return

        // 1. Listen for user's private read nodes (/users/{uid}/read_alerts)
        val readAlertsRef = database.child("users").child(uid).child("read_alerts")
        readAlertsListener = readAlertsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                userReadMap.clear()
                for (child in snapshot.children) {
                    val key = child.key ?: continue
                    val isRead = child.getValue(Boolean::class.java) ?: true
                    userReadMap[key] = isRead
                }
                viewModel.syncReadStatuses(userReadMap)
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // 2. Listen for announcements (/announcements) and cache into Room
        announcementsListener = database.child("announcements").addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                snapshot.getValue(RealtimeAlert::class.java)?.let { notice ->
                    val isRead = userReadMap[notice.id] == true
                    viewModel.saveCloudAnnouncement(notice, isRead, userDepartment)
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, p1: String?) {
                snapshot.getValue(RealtimeAlert::class.java)?.let { notice ->
                    val isRead = userReadMap[notice.id] == true
                    viewModel.saveCloudAnnouncement(notice, isRead, userDepartment)
                }
            }
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, p1: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updateUIInfo() {
        val sdf = SimpleDateFormat("EEEE, dd MMM", Locale.getDefault())
        binding.dateText.text = sdf.format(Date())
        val email = auth.currentUser?.email ?: "Student"
        binding.userNameText.text = email.substringBefore("@").replaceFirstChar { it.uppercase() }
    }

    private fun showAlertDetails(alert: AlertData) {
        val uid = auth.currentUser?.uid
        if (!alert.isRead) {
            viewModel.markAlertAsRead(alert, uid)
        }
        AnnouncementDetailActivity.start(requireContext(), alert)
    }

    private fun showAlertOptions(alert: AlertData) {
        val toggleReadText = if (alert.isRead) "Mark as Unread" else "Mark as Read"
        val options = arrayOf("View Details", toggleReadText, "Delete")
        
        AlertDialog.Builder(requireContext())
            .setTitle("Options")
            .setItems(options) { _, which ->
                val uid = auth.currentUser?.uid
                when (which) {
                    0 -> showAlertDetails(alert)
                    1 -> {
                        if (alert.isRead) {
                            viewModel.markAlertAsUnread(alert, uid)
                            Toast.makeText(requireContext(), "Alert marked as unread", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.markAlertAsRead(alert, uid)
                            Toast.makeText(requireContext(), "Alert marked as read", Toast.LENGTH_SHORT).show()
                        }
                    }
                    2 -> viewModel.deleteAlert(alert)
                }
            }.show()
    }

    private fun showStatistics() {
        val total = viewModel.totalCount.value ?: 0
        val unread = viewModel.unreadCount.value ?: 0
        AlertDialog.Builder(requireContext())
            .setTitle("Statistics")
            .setMessage("Total Alerts: $total\nUnread Alerts: $unread")
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        readAlertsListener?.let {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                database.child("users").child(uid).child("read_alerts").removeEventListener(it)
            }
        }
        announcementsListener?.let {
            database.child("announcements").removeEventListener(it)
        }
        _binding = null
    }
}
