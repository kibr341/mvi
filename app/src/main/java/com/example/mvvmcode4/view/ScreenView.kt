package com.example.mvvmcode4.view
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.mvvmcode4.model.Student
import com.example.mvvmcode4.viewmodel.StudentViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentApp(viewModel: StudentViewModel) {
    val students by viewModel.students.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var studentToEdit by remember { mutableStateOf<Student?>(null) }
    var studentToView by remember { mutableStateOf<Student?>(null) }
    var studentToDelete by remember { mutableStateOf<Student?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Student Management System", fontWeight = FontWeight.ExtraBold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("Enroll Student") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {

            if (students.isNotEmpty() && searchQuery.isEmpty()) {
                StatsDashboard(students)
            }


            SearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.onSearchQueryChange(it) }
            )

            if (students.isEmpty()) {
               EmptyStateView(isSearching = searchQuery.isNotEmpty())
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(students, key = { it.id }) { student ->
                        StudentCard(
                            student = student,
                            onClick = { studentToView = student },
                            onEdit = { studentToEdit = student },
                            onDelete = { studentToDelete = student }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }



        if (showAddDialog) {
            StudentEntryDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { student ->
                    viewModel.addStudent(student)
                    showAddDialog = false
                }
            )
        }

        if (studentToEdit != null) {
            StudentEntryDialog(
                student = studentToEdit,
                onDismiss = { studentToEdit = null },
                onConfirm = { student ->
                    viewModel.updateStudent(student)
                    studentToEdit = null
                }
            )
        }

        if (studentToView != null) {
            StudentDetailsDialog(
                student = studentToView!!,
                onDismiss = { studentToView = null }
            )
        }

        if (studentToDelete != null) {
            DeleteConfirmDialog(
                studentName = studentToDelete!!.fullName,
                onDismiss = { studentToDelete = null },
                onConfirm = {
                    viewModel.deleteStudent(studentToDelete!!)
                    studentToDelete = null
                }
            )
        }
    }
}

@Composable
fun StatsDashboard(students: List<Student>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatItem(label = "Total Students", value = students.size.toString(), icon = Icons.Default.Groups)
            StatItem(
                label = "Avg. Attendance",
                value = "${(students.map { it.attendancePercentage }.average()).toInt()}%",
                icon = Icons.Default.EventAvailable
            )
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Search by name, ID, class, or department") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
        singleLine = true,
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun StudentCard(
    student: Student,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Profile Circle
                Box(
                    modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = student.fullName.split(" ").mapNotNull { it.firstOrNull() }.joinToString("").take(2).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Grade ${student.classGrade} • ${student.department}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PerformanceBadge(student.academicPerformance)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Attendance Indicator
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Attendance:",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.width(80.dp)
                )
                LinearProgressIndicator(
                    progress = { (student.attendancePercentage / 100).toFloat() },
                    modifier = Modifier.weight(1f).height(8.dp),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                    color = getAttendanceColor(student.attendancePercentage),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${student.attendancePercentage.toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
fun PerformanceBadge(performance: String) {
    val containerColor = when (performance.lowercase()) {
        "excellent", "outstanding", "a" -> Color(0xFFE8F5E9)
        "good", "b" -> Color(0xFFE3F2FD)
        "fair", "c" -> Color(0xFFFFF3E0)
        else -> Color(0xFFFFEBEE)
    }
    val contentColor = when (performance.lowercase()) {
        "excellent", "outstanding", "a" -> Color(0xFF2E7D32)
        "good", "b" -> Color(0xFF1565C0)
        "fair", "c" -> Color(0xFFEF6C00)
        else -> Color(0xFFC62828)
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = performance.uppercase(),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

fun getAttendanceColor(percentage: Double): Color {
    return when {
        percentage >= 90 -> Color(0xFF4CAF50)
        percentage >= 75 -> Color(0xFF2196F3)
        percentage >= 50 -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentEntryDialog(
    student: Student? = null,
    onDismiss: () -> Unit,
    onConfirm: (Student) -> Unit
) {
    var fullName by remember { mutableStateOf(student?.fullName ?: "") }
    var dob by remember { mutableStateOf(student?.dob ?: "") }
    var gender by remember { mutableStateOf(student?.gender ?: "") }
    var contactNumber by remember { mutableStateOf(student?.contactNumber ?: "") }
    var email by remember { mutableStateOf(student?.email ?: "") }
    var parentInfo by remember { mutableStateOf(student?.parentInfo ?: "") }
    var address by remember { mutableStateOf(student?.address ?: "") }
    var classGrade by remember { mutableStateOf(student?.classGrade ?: "") }
    var department by remember { mutableStateOf(student?.department ?: "") }
    var admissionDate by remember { mutableStateOf(student?.admissionDate ?: "") }
    var attendancePercentage by remember { mutableStateOf(student?.attendancePercentage?.toString() ?: "") }
    var academicPerformance by remember { mutableStateOf(student?.academicPerformance ?: "") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Dialog Header
                TopAppBar(
                    title = { Text(if (student == null) "New Student Enrollment" else "Update Student Data") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = null) }
                    },
                    actions = {
                        Button(
                            onClick = {
                                if (fullName.isNotBlank()) {
                                    onConfirm(
                                        Student(
                                            id = student?.id ?: 0,
                                            fullName = fullName,
                                            dob = dob,
                                            gender = gender,
                                            contactNumber = contactNumber,
                                            email = email,
                                            parentInfo = parentInfo,
                                            address = address,
                                            classGrade = classGrade,
                                            department = department,
                                            admissionDate = admissionDate,
                                            attendancePercentage = attendancePercentage.toDoubleOrNull() ?: 0.0,
                                            academicPerformance = academicPerformance
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Save")
                        }
                    }
                )

                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    SectionHeader(icon = Icons.Default.Person, title = "Personal Information")
                    EntryField(label = "Full Name*", value = fullName, onValueChange = { fullName = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(modifier = Modifier.weight(1f)) { EntryField(label = "DOB", value = dob, onValueChange = { dob = it }, placeholder = "DD/MM/YYYY") }
                        Box(modifier = Modifier.weight(1f)) { EntryField(label = "Gender", value = gender, onValueChange = { gender = it }) }
                    }

                    SectionHeader(icon = Icons.Default.School, title = "Academic Profile")
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(modifier = Modifier.weight(1f)) { EntryField(label = "Grade/Class", value = classGrade, onValueChange = { classGrade = it }) }
                        Box(modifier = Modifier.weight(1f)) { EntryField(label = "Department", value = department, onValueChange = { department = it }) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(modifier = Modifier.weight(1f)) { EntryField(label = "Admission Date", value = admissionDate, onValueChange = { admissionDate = it }) }
                        Box(modifier = Modifier.weight(1f)) {
                            EntryField(
                                label = "Attendance %",
                                value = attendancePercentage,
                                onValueChange = { attendancePercentage = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                    }
                    EntryField(label = "Academic Performance", value = academicPerformance, onValueChange = { academicPerformance = it }, placeholder = "e.g. Excellent, Good, Fair")

                    SectionHeader(icon = Icons.AutoMirrored.Filled.ContactSupport, title = "Contact & Guardians")
                    EntryField(label = "Parent/Guardian Info", value = parentInfo, onValueChange = { parentInfo = it })
                    EntryField(label = "Contact Number", value = contactNumber, onValueChange = { contactNumber = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    EntryField(label = "Email Address", value = email, onValueChange = { email = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    EntryField(label = "Home Address", value = address, onValueChange = { address = it })

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun SectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun EntryField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(12.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailsDialog(student: Student, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column {
                TopAppBar(
                    title = { Text("Student Profile") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                    }
                )

                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Header
                    Box(
                        modifier = Modifier.size(100.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = student.fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = student.fullName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Student ID: ${student.id}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(32.dp))

                    // Detail Categories
                    DetailCard(title = "Academic History", icon = Icons.Default.History) {
                        DetailRow(label = "Class/Grade", value = student.classGrade)
                        DetailRow(label = "Department", value = student.department)
                        DetailRow(label = "Admission Date", value = student.admissionDate)
                        DetailRow(label = "Performance", value = student.academicPerformance)
                        AttendanceDetailRow(student.attendancePercentage)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DetailCard(title = "Personal Information", icon = Icons.Default.Info) {
                        DetailRow(label = "Date of Birth", value = student.dob)
                        DetailRow(label = "Gender", value = student.gender)
                        DetailRow(label = "Parent/Guardian", value = student.parentInfo)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DetailCard(title = "Contact Details", icon = Icons.Default.ContactPhone) {
                        DetailRow(label = "Phone", value = student.contactNumber)
                        DetailRow(label = "Email", value = student.email)
                        DetailRow(label = "Address", value = student.address)
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
fun DetailCard(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            content()
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value.ifBlank { "N/A" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AttendanceDetailRow(percentage: Double) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "Attendance", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "${percentage.toInt()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = getAttendanceColor(percentage))
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (percentage / 100).toFloat() },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
            color = getAttendanceColor(percentage)
        )
    }
}

@Composable
fun DeleteConfirmDialog(studentName: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        title = { Text("Delete Student Record?") },
        text = { Text("Are you sure you want to delete the record for $studentName? This action cannot be undone.") },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EmptyStateView(isSearching: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(120.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSearching) Icons.Default.SearchOff else Icons.Default.School,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = if (isSearching) "No Matches Found" else "Your Student Registry is Empty",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (isSearching) "Try a different search term or ID" else "Start by enrolling your first student into the system.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}
