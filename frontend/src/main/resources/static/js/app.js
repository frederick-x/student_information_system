const API_URL = 'http://localhost:8081/api';
let currentUser = null;
let token = null;

// Simple login handler
document.getElementById('loginForm')?.addEventListener('submit', (e) => {
    e.preventDefault();
    const username = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    // Simple hardcoded login
    if (username === 'admin' && password === 'admin123') {
        currentUser = { fullName: 'Admin User', email: 'admin@system.com', role: 'ADMIN' };
        document.getElementById('userInfo').textContent = `Welcome, ${currentUser.fullName}`;
        showPage('dashboardPage');
        showDashboardSection('overview');
        loadOverview();
    } else {
        alert('Invalid username or password. Use admin/admin123');
    }
});

function showPage(pageName) {
    document.querySelectorAll('.page').forEach(page => page.classList.remove('active'));
    document.getElementById(pageName).classList.add('active');
}

function showDashboardSection(sectionName) {
    document.querySelectorAll('.section').forEach(section => section.classList.remove('active'));
    document.getElementById(sectionName).classList.add('active');
    
    if (sectionName === 'overview') loadOverview();
    else if (sectionName === 'students') loadStudents();
    else if (sectionName === 'teachers') loadTeachers();
    else if (sectionName === 'courses') loadCourses();
    else if (sectionName === 'marks') loadMarks();
}

function logout() {
    currentUser = null;
    showPage('loginPage');
    document.getElementById('loginForm').reset();
}

// Initialize on page load
window.addEventListener('load', () => {
    // Check if already logged in
    if (currentUser) {
        showPage('dashboardPage');
        showDashboardSection('overview');
    }
});

// Overview
async function loadOverview() {
    try {
        const [students, teachers, courses] = await Promise.all([
            fetch(`${API_URL}/students`, { headers: { 'Authorization': `Bearer ${token}` } }).then(r => r.json()),
            fetch(`${API_URL}/teachers`, { headers: { 'Authorization': `Bearer ${token}` } }).then(r => r.json()),
            fetch(`${API_URL}/courses`, { headers: { 'Authorization': `Bearer ${token}` } }).then(r => r.json())
        ]);

        document.getElementById('totalStudents').textContent = students.length || 0;
        document.getElementById('totalTeachers').textContent = teachers.length || 0;
        document.getElementById('totalCourses').textContent = courses.length || 0;
    } catch (error) {
        console.error('Error loading overview:', error);
    }
}

// Students
async function loadStudents() {
    try {
        const response = await fetch(`${API_URL}/students`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const students = await response.json();
        
        const tbody = document.getElementById('studentsList');
        tbody.innerHTML = students.map(s => `
            <tr>
                <td>${s.rollNumber}</td>
                <td>${s.name}</td>
                <td>${s.email}</td>
                <td>${s.phone}</td>
                <td>
                    <button class="btn btn-danger" onclick="deleteStudent(${s.id})">Delete</button>
                </td>
            </tr>
        `).join('');
    } catch (error) {
        console.error('Error loading students:', error);
    }
}

function showAddStudentForm() {
    document.getElementById('studentForm').style.display = 'block';
}

function hideAddStudentForm() {
    document.getElementById('studentForm').style.display = 'none';
    document.getElementById('addStudentForm').reset();
}

document.getElementById('addStudentForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const student = {
        rollNumber: document.getElementById('studentRoll').value,
        name: document.getElementById('studentName').value,
        email: document.getElementById('studentEmail').value,
        phone: document.getElementById('studentPhone').value,
        address: document.getElementById('studentAddress').value,
        dateOfBirth: document.getElementById('studentDOB').value
    };

    try {
        const response = await fetch(`${API_URL}/students`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(student)
        });

        if (response.ok) {
            hideAddStudentForm();
            loadStudents();
            alert('Student added successfully');
        }
    } catch (error) {
        console.error('Error adding student:', error);
        alert('Failed to add student');
    }
});

async function deleteStudent(id) {
    if (confirm('Are you sure?')) {
        try {
            await fetch(`${API_URL}/students/${id}`, {
                method: 'DELETE',
                headers: { 'Authorization': `Bearer ${token}` }
            });
            loadStudents();
        } catch (error) {
            console.error('Error deleting student:', error);
        }
    }
}

// Teachers
async function loadTeachers() {
    try {
        const response = await fetch(`${API_URL}/teachers`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const teachers = await response.json();
        
        const tbody = document.getElementById('teachersList');
        tbody.innerHTML = teachers.map(t => `
            <tr>
                <td>${t.employeeId}</td>
                <td>${t.name}</td>
                <td>${t.email}</td>
                <td>${t.department}</td>
                <td>
                    <button class="btn btn-danger" onclick="deleteTeacher(${t.id})">Delete</button>
                </td>
            </tr>
        `).join('');

        // Populate teacher dropdown for courses
        const select = document.getElementById('courseTeacher');
        select.innerHTML = '<option value="">Select Teacher</option>' + 
            teachers.map(t => `<option value="${t.id}">${t.name}</option>`).join('');
    } catch (error) {
        console.error('Error loading teachers:', error);
    }
}

function showAddTeacherForm() {
    document.getElementById('teacherForm').style.display = 'block';
}

function hideAddTeacherForm() {
    document.getElementById('teacherForm').style.display = 'none';
    document.getElementById('addTeacherForm').reset();
}

document.getElementById('addTeacherForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const teacher = {
        employeeId: document.getElementById('teacherEmpId').value,
        name: document.getElementById('teacherName').value,
        email: document.getElementById('teacherEmail').value,
        phone: document.getElementById('teacherPhone').value,
        department: document.getElementById('teacherDept').value,
        qualification: document.getElementById('teacherQual').value,
        dateOfJoining: document.getElementById('teacherDOJ').value
    };

    try {
        const response = await fetch(`${API_URL}/teachers`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(teacher)
        });

        if (response.ok) {
            hideAddTeacherForm();
            loadTeachers();
            alert('Teacher added successfully');
        }
    } catch (error) {
        console.error('Error adding teacher:', error);
        alert('Failed to add teacher');
    }
});

async function deleteTeacher(id) {
    if (confirm('Are you sure?')) {
        try {
            await fetch(`${API_URL}/teachers/${id}`, {
                method: 'DELETE',
                headers: { 'Authorization': `Bearer ${token}` }
            });
            loadTeachers();
        } catch (error) {
            console.error('Error deleting teacher:', error);
        }
    }
}

// Courses
async function loadCourses() {
    try {
        const response = await fetch(`${API_URL}/courses`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const courses = await response.json();
        
        const tbody = document.getElementById('coursesList');
        tbody.innerHTML = courses.map(c => `
            <tr>
                <td>${c.courseCode}</td>
                <td>${c.courseName}</td>
                <td>${c.credits}</td>
                <td>
                    <button class="btn btn-danger" onclick="deleteCourse(${c.id})">Delete</button>
                </td>
            </tr>
        `).join('');

        // Populate course dropdown for marks
        const select = document.getElementById('marksCourse');
        select.innerHTML = '<option value="">Select Course</option>' + 
            courses.map(c => `<option value="${c.id}">${c.courseName}</option>`).join('');
    } catch (error) {
        console.error('Error loading courses:', error);
    }
}

function showAddCourseForm() {
    document.getElementById('courseForm').style.display = 'block';
}

function hideAddCourseForm() {
    document.getElementById('courseForm').style.display = 'none';
    document.getElementById('addCourseForm').reset();
}

document.getElementById('addCourseForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const course = {
        courseCode: document.getElementById('courseCode').value,
        courseName: document.getElementById('courseName').value,
        description: document.getElementById('courseDesc').value,
        credits: parseInt(document.getElementById('courseCredits').value),
        teacherId: parseInt(document.getElementById('courseTeacher').value)
    };

    try {
        const response = await fetch(`${API_URL}/courses`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(course)
        });

        if (response.ok) {
            hideAddCourseForm();
            loadCourses();
            alert('Course added successfully');
        }
    } catch (error) {
        console.error('Error adding course:', error);
        alert('Failed to add course');
    }
});

async function deleteCourse(id) {
    if (confirm('Are you sure?')) {
        try {
            await fetch(`${API_URL}/courses/${id}`, {
                method: 'DELETE',
                headers: { 'Authorization': `Bearer ${token}` }
            });
            loadCourses();
        } catch (error) {
            console.error('Error deleting course:', error);
        }
    }
}

// Marks
async function loadMarks() {
    try {
        const [marks, students, courses] = await Promise.all([
            fetch(`${API_URL}/marks`, { headers: { 'Authorization': `Bearer ${token}` } }).then(r => r.json()),
            fetch(`${API_URL}/students`, { headers: { 'Authorization': `Bearer ${token}` } }).then(r => r.json()),
            fetch(`${API_URL}/courses`, { headers: { 'Authorization': `Bearer ${token}` } }).then(r => r.json())
        ]);

        const studentMap = Object.fromEntries(students.map(s => [s.id, s.name]));
        const courseMap = Object.fromEntries(courses.map(c => [c.id, c.courseName]));

        const tbody = document.getElementById('marksList');
        tbody.innerHTML = marks.map(m => `
            <tr>
                <td>${studentMap[m.studentId] || 'N/A'}</td>
                <td>${courseMap[m.courseId] || 'N/A'}</td>
                <td>${m.marks}</td>
                <td>${m.grade}</td>
                <td>
                    <button class="btn btn-danger" onclick="deleteMarks(${m.id})">Delete</button>
                </td>
            </tr>
        `).join('');

        // Populate student dropdown
        const studentSelect = document.getElementById('marksStudent');
        studentSelect.innerHTML = '<option value="">Select Student</option>' + 
            students.map(s => `<option value="${s.id}">${s.name}</option>`).join('');
    } catch (error) {
        console.error('Error loading marks:', error);
    }
}

function showAddMarksForm() {
    document.getElementById('marksForm').style.display = 'block';
}

function hideAddMarksForm() {
    document.getElementById('marksForm').style.display = 'none';
    document.getElementById('addMarksForm').reset();
}

document.getElementById('addMarksForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const marks = {
        studentId: parseInt(document.getElementById('marksStudent').value),
        courseId: parseInt(document.getElementById('marksCourse').value),
        marks: parseFloat(document.getElementById('marksValue').value),
        grade: document.getElementById('marksGrade').value
    };

    try {
        const response = await fetch(`${API_URL}/marks`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(marks)
        });

        if (response.ok) {
            hideAddMarksForm();
            loadMarks();
            alert('Marks added successfully');
        }
    } catch (error) {
        console.error('Error adding marks:', error);
        alert('Failed to add marks');
    }
});

async function deleteMarks(id) {
    if (confirm('Are you sure?')) {
        try {
            await fetch(`${API_URL}/marks/${id}`, {
                method: 'DELETE',
                headers: { 'Authorization': `Bearer ${token}` }
            });
            loadMarks();
        } catch (error) {
            console.error('Error deleting marks:', error);
        }
    }
}
