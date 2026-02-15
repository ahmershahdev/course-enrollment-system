# 🎓 Online Course Enrollment System

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java) 
![Maven](https://img.shields.io/badge/Maven-3.8+-blue?style=for-the-badge&logo=apache-maven)
[![License](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)
![Version](https://img.shields.io/badge/Version-1.0-purple?style=for-the-badge)

A robust and user-friendly course enrollment system built with Java, featuring student management, course administration, and comprehensive reporting.

<p align="center">
  <img src="docs/images/system-demo.gif" alt="System Demo" width="600">
</p>

[Features](#features) •
[Installation](#installation) •
[Usage](#usage) •
[Documentation](#documentation) •
[Contributing](#contributing) •
[License](#license)

</div>

## ✨ Features

### 🔐 User Authentication
- Secure login system
- Role-based access control (Student/Admin)
- Password encryption
- Session management

### 📚 Course Management
- Course creation and modification
- Enrollment limits
- Schedule management
- Prerequisites handling
- Course statistics

### 👨‍🎓 Student Portal
- Course enrollment/withdrawal
- Schedule viewing
- Grade tracking
- Progress reports
- Study schedule planning

### 📊 Reporting System
- Enrollment statistics
- Course popularity reports
- Student progress tracking
- Department-wise analytics
- Custom report generation

### 💾 Data Persistence
- Reliable data storage
- Automatic backups
- Data export capabilities
- CSV report generation

## 🚀 Installation

### Prerequisites
- Java JDK 17 or higher
- Maven 3.8+
- 2GB RAM minimum
- 500MB free disk space

### Quick Start
```bash
# Clone the repository
git clone https://github.com/ahmershahdev/course-enrollment-system.git

# Navigate to project directory
cd course-enrollment-system

# Build the project
mvn clean install

# Run the application
mvn exec:java
```

## 🎯 Usage

### Student Access
1. Launch the application
2. Choose "Register" for new users or "Login" for existing users
3. Enter your credentials
4. Access the student portal features:
   - View available courses
   - Enroll in courses
   - Check your schedule
   - Track your progress

### Admin Access
1. Login with admin credentials
2. Access administrative features:
   - Manage courses
   - View system statistics
   - Generate reports
   - Handle student enrollments

## 📖 Documentation

### System Architecture
The system follows a layered architecture:
- **Model Layer**: Contains all entity classes
- **Service Layer**: Business logic implementation
- **Data Layer**: Handles data persistence
- **UI Layer**: Command-line interface

### Key Components
```
src/
├── main/
│   └── java/
│       └── com/
│           └── courseenrollment/
│               ├── model/
│               │   ├── Student.java
│               │   ├── Course.java
│               │   └── ...
│               └── service/
│                   ├── AuthenticationService.java
│                   ├── CourseManagementService.java
│                   └── ...
```

### Data Flow
1. User Authentication
2. Service Layer Processing
3. Data Persistence
4. Response Generation

## 🤝 Contributing

We welcome contributions! Please follow these steps:

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to your branch
5. Create a Pull Request

Please read our [Contributing Guidelines](CONTRIBUTING.md) for details.

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🌟 Acknowledgments

- Thanks to all contributors
- Special thanks to the Java community
- Built with ❤️ by Syed Ahmer Shah

## 📧 Contact

Syed Ahmer Shah - [@ahmershahdev](https://github.com/ahmershahdev)

Project Link: [https://github.com/ahmershahdev/course-enrollment-system](https://github.com/ahmershahdev/course-enrollment-system)

---

<div align="center">
Made with ❤️ by <a href="https://github.com/ahmershahdev">Syed Ahmer Shah</a>

</div> 
