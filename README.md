# Student Information System (SIS)

A complete Maven-based Student Information Management System with Spring Boot backend and modern frontend.

## Features

- **Authentication**: Login and Registration with JWT tokens
- **Student Management**: Add, view, and manage student records
- **Teacher Management**: Add, view, and manage teacher details
- **Course Management**: Create and manage courses with teacher assignments
- **Marks Management**: Record and track student marks and grades
- **Dashboard**: Overview with statistics and quick access to all modules
- **Responsive Design**: Works on desktop and mobile devices

## Project Structure

```
student-info-system/
├── backend/                 # Spring Boot REST API
│   ├── src/main/java/com/sis/
│   │   ├── entity/         # JPA entities
│   │   ├── repository/     # Data access layer
│   │   ├── controller/     # REST endpoints
│   │   ├── dto/            # Data transfer objects
│   │   └── security/       # JWT security
│   └── src/main/resources/
│       └── application.yml # Configuration
├── frontend/               # Static HTML/CSS/JS
│   └── src/main/resources/static/
│       ├── index.html      # Main page
│       ├── css/style.css   # Styling
│       └── js/app.js       # Frontend logic
└── pom.xml                # Parent POM
```

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- MySQL 5.7+
- Node.js (optional, for development)

## Setup Instructions

### 1. Database Setup

Create MySQL database:

```sql
CREATE DATABASE student_db;
USE student_db;
```

### 2. Backend Setup

Navigate to backend directory and build:

```bash
cd backend
mvn clean install
```

Update `application.yml` with your MySQL credentials:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_db
    username: root
    password: your_password
```

### 3. Run Backend

```bash
mvn spring-boot:run
```

Backend will start on `http://localhost:8081/api`

### 4. Frontend Setup

The frontend is served as static files. You can:

**Option A: Use with Backend**
- Frontend files are in `frontend/src/main/resources/static/`
- Access via `http://localhost:8081` after building

**Option B: Serve Separately**
- Copy frontend files to a web server
- Update `API_URL` in `js/app.js` to point to backend

### 5. Build Complete Project

From root directory:

```bash
mvn clean install
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user

### Students
- `GET /api/students` - Get all students
- `POST /api/students` - Create student
- `PUT /api/students/{id}` - Update student
- `DELETE /api/students/{id}` - Delete student

### Teachers
- `GET /api/teachers` - Get all teachers
- `POST /api/teachers` - Create teacher
- `PUT /api/teachers/{id}` - Update teacher
- `DELETE /api/teachers/{id}` - Delete teacher

### Courses
- `GET /api/courses` - Get all courses
- `POST /api/courses` - Create course
- `PUT /api/courses/{id}` - Update course
- `DELETE /api/courses/{id}` - Delete course

### Marks
- `GET /api/marks` - Get all marks
- `GET /api/marks/student/{studentId}` - Get marks by student
- `GET /api/marks/course/{courseId}` - Get marks by course
- `POST /api/marks` - Create marks
- `PUT /api/marks/{id}` - Update marks
- `DELETE /api/marks/{id}` - Delete marks

## Default Credentials

After registration, use your credentials to login.

## Color Scheme

- **Primary**: Indigo (#6366f1)
- **Secondary**: Purple (#8b5cf6)
- **Success**: Green (#10b981)
- **Danger**: Red (#ef4444)
- **Background**: Gradient (Indigo to Purple)

## Technologies Used

### Backend
- Spring Boot 2.7.14
- Spring Data JPA
- Spring Security
- JWT (JSON Web Tokens)
- MySQL
- Maven

### Frontend
- HTML5
- CSS3 (Responsive Design)
- Vanilla JavaScript
- Fetch API

## Security Notes

- Change JWT secret in `application.yml` for production
- Use HTTPS in production
- Implement proper authentication checks
- Add input validation and sanitization

## Troubleshooting

**Port already in use**: Change port in `application.yml`

**Database connection error**: Verify MySQL is running and credentials are correct

**CORS errors**: Check CORS configuration in `application.yml`

**Frontend not loading**: Ensure backend is running and serving static files

## Future Enhancements

- Email notifications
- Advanced reporting
- File uploads
- Role-based access control
- Attendance tracking
- Fee management

## License

MIT License

## Support

For issues or questions, please create an issue in the repository.
