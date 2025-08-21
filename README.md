# Skill Swap Platform

## Overview
The Skill Swap Platform is a comprehensive backend application designed to foster a community-driven learning and teaching environment. It enables users to exchange skills using a credit-based economy, where individuals can offer skills they possess, learn from others by spending credits, and earn credits by teaching. The platform incorporates robust user management, skill approval workflows, peer-to-peer learning transactions, a review system, a credit purchase mechanism for monetization, and enhanced user profiles with optional photo uploads.

## Core Business Logic & Features

### 1. User Roles
*   **USER:** Regular user of the platform.
*   **ADMIN:** Administrator of the platform.
*   **PLATFORM:** System user that collects platform commissions.
*   **ESCROW:** System user that holds credits in escrow.

### 2. User Registration & Verification
Users can sign up for the platform. Upon registration, an email verification process is initiated. Users must verify their email address before they can log in and access the platform's full functionalities. This ensures a valid user base.

### 3. Initial Credits & Credit Economy
To kickstart their journey, new users receive 1000 free credits upon successful signup and email verification. These credits serve as the primary currency within the platform, enabling users to engage in learning and teaching activities.

### 4. Skill Submission & Admin Approval
Users who wish to teach a skill can submit it to the platform. Each submitted skill undergoes an administrative approval process. Only skills verified and approved by an admin will be publicly displayed on the user's profile and available for others to learn. This ensures quality control and relevance of the offered skills.

### 5. Credit Flow with Escrow System
*   On enrollment, the course fee is deducted from the learner's account.
*   The teacher's share is transferred to the escrow account.
*   The platform commission is transferred to the platform account.
*   On successful course completion, the teacher's share is released from the escrow account to the teacher's account.
*   On course failure or refund, the teacher's share and the platform commission are refunded to the learner's account.

### 6. Peer Learning & Credit Transactions
Users can browse verified skills offered by others. To learn a skill, a user initiates a learning request. Credits are *not* transferred immediately but are held until both the teacher and learner confirm the successful completion of the session. This dual confirmation ensures fairness and accountability.

### 7. Review & Feedback System
After a learning session is completed, learners have the opportunity to leave reviews and provide feedback for the teacher and the skill learned. This system builds community trust, helps maintain quality, and assists other users in making informed decisions about which skills to learn and from whom.

### 8. Course Pricing by Teacher
Teachers have the flexibility to set the price (in credits) for each course or learning session they offer. This empowers teachers to value their expertise appropriately. When a learning session is confirmed complete, the credits are transferred directly to the teacher's account.

### 9. Mutual Learning Economy
The platform encourages a reciprocal learning model. Users can teach a skill they are proficient in, earn credits, and then use those earned credits to learn other skills from different users. This fosters a dynamic and self-sustaining learning ecosystem.

### 10. Credit Purchase via Payment Gateway
For users who wish to acquire more credits beyond what they earn from teaching, the platform provides an option to purchase credits through integrated payment gateways (e.g., Stripe, PayPal - *integration details are placeholders in this backend*). This enables scaling and monetization of the platform.

### 11. Profile Photo Upload
Users can upload a profile photo, which is optional. This photo will be displayed on their profile, enhancing personalization and user identification. The application handles file storage on the local server and serves these images via a dedicated endpoint.

### 12. Course Request & Confirmation Email Workflow
The system implements an email-based workflow for course requests and confirmations:
*   **Student Initiates Request**: When a student requests to learn a course, an email is sent to the teacher with details of the request and links to accept/reject.
*   **Teacher Accepts Request**: Upon acceptance, a confirmation email is sent to the student, including teacher contact details and next steps.
*   **Technical Implementation**: Uses Spring Boot Mail Starter, SMTP protocol, and Thymeleaf HTML templates for sending styled emails.

### 13. Custom Exception Handling
The application implements custom exception classes (e.g., `ResourceNotFoundException`, `InsufficientCreditsException`, `InvalidOperationException`) and a global exception handler (`@ControllerAdvice`). This ensures consistent and meaningful error responses to API consumers, improving API usability and debugging.

### 14. JWT Authentication & Authorization
The application uses JSON Web Tokens (JWT) for secure authentication and authorization. It implements both access tokens (short-lived) and refresh tokens (long-lived) to manage user sessions. Access tokens are validated on every request, and refresh tokens can be used to obtain new access tokens without re-authenticating. A token blacklisting mechanism is in place to invalidate tokens upon logout.

### 15. Admin Initialization
Upon application startup, a default admin user (`admin@skillswap.com`) is automatically created if one does not already exist. This ensures that there is always an administrative account available to manage the platform.

## Technologies Used
*   **Spring Boot**: Framework for building robust, production-ready Spring applications.
*   **Maven**: Build automation tool.
*   **Spring Data JPA**: For easy data access and persistence with relational databases.
*   **Hibernate**: JPA implementation.
*   **Spring Security**: For authentication and authorization.
*   **Spring Boot Mail Starter**: For sending emails.
*   **Thymeleaf**: Template engine for generating HTML emails.
*   **H2 Database**: An in-memory relational database used for development and testing.
*   **PostgreSQL**: A powerful, open-source relational database used for production (driver included).
*   **Lombok**: Library to reduce boilerplate code (e.g., getters, setters).
*   **Java 21**: Programming language version.
*   **JJWT**: Java JWT library for token handling.

## How to Run the Application

### Prerequisites
*   Java Development Kit (JDK) 21 or higher
*   Maven (usually bundled with `mvnw.cmd`)
*   **PostgreSQL Database**: Ensure you have a PostgreSQL server running and a database named `skillswap` created. Update `src/main/resources/application.properties` with your PostgreSQL credentials.
*   **SMTP Server Credentials**: Update `src/main/resources/application.properties` with your SMTP server details (host, port, username, password) for email sending.
*   **JWT Secret Key**: Set the environment variable `APPLICATION_SECURITY_JWT_SECRET_KEY` to a strong, base64-encoded string of at least 32 bytes (256 bits). Example: `export APPLICATION_SECURITY_JWT_SECRET_KEY=YOUR_STRONG_SECRET_KEY_HERE_AT_LEAST_256_BITS`

### Steps
1.  **Navigate to the project directory**:
    ```bash
    cd C:\Users\shibashis\Desktop\gemini\demo
    ```
2.  **Build the project**:
    This command compiles the code, runs tests, and packages the application.
    ```bash
    ./mvnw.cmd clean install
    ```
    (On Linux/macOS, use `./mvnw clean install`)

3.  **Run the application**:
    This will start the Spring Boot application. It will typically run on `http://localhost:8080`.
    ```bash
    ./mvnw.cmd spring-boot:run
    ```
    (On Linux/macOS, use `./mvnw spring-boot:run`)

## Application Flow

1.  **User Registration**: A new user signs up with their details.
2.  **Email Verification**: The user receives a verification email and clicks a link to activate their account. Upon verification, they receive 1000 credits.
3.  **Login**: Verified users can log in to the platform, receiving access and refresh tokens.
4.  **Profile Setup (Optional)**: Users can upload a profile photo to personalize their profile.
5.  **Skill Submission**: A user can submit a skill they want to teach, specifying its name and desired credit cost. This skill is initially unverified.
6.  **Admin Approval**: An administrator reviews submitted skills and approves them. Once approved, the skill becomes `verifiedByAdmin` and is visible to other users.
7.  **Initiate Learning Request**: A student browses verified skills and initiates a request to learn a skill from a teacher. An email notification is sent to the teacher.
8.  **Teacher Accepts Request**: The teacher receives the email notification and accepts the request (via the platform). A confirmation email is sent to the student with teacher contact details.
9.  **Dual Confirmation of Completion**: After the learning session, both the teacher and the student must confirm its completion on the platform.
10. **Credit Transfer**: Once both parties confirm completion, the `creditCost` is deducted from the learner's account and transferred to the teacher's account.
11. **Reviewing a Session**: After completion, the learner can submit a review for the teacher and the skill.
12. **Earning Credits**: Users earn credits by teaching skills to others.
13. **Purchasing Credits**: Users can purchase additional credits via a payment gateway if their balance is low.
14. **Logout**: Users can log out, which invalidates their access token and revokes their refresh token.

## API Endpoints

The application exposes RESTful APIs. Here's a comprehensive summary of the main endpoints:

### Authentication Endpoints (`/api/auth`)
*   `POST /api/auth/register`: Register a new user. (Public)
*   `POST /api/auth/login`: Authenticate a user and receive access and refresh tokens. (Public)
*   `POST /api/auth/refresh-token`: Obtain a new access token using a valid refresh token. (Public)
*   `POST /api/auth/logout`: Invalidate the current access token and revoke the refresh token. (Authenticated)
*   `GET /api/auth/verify?token={token}`: Verify user's email using the provided token. (Public)

### User Endpoints (`/api/users`)
*   `POST /api/users`: Create a new user (handled by `/api/auth/register`). (Public)
*   `GET /api/users`: Get all users. (Authenticated)
*   `GET /api/users/{id}`: Get user by ID. (Authenticated)
*   `PUT /api/users/{id}`: Update user profile (name, email, bio, `profilePhotoUrl`). (Authenticated)
*   `DELETE /api/users/{id}`: Delete a user. (Authenticated)
*   `POST /api/users/{userId}/skills/{type}`: Add a skill (offered/desired) to a user's profile. (Authenticated)
*   `DELETE /api/users/{userId}/skills/{type}/{skillName}`: Remove a skill from a user's profile. (Authenticated)
*   `POST /api/users/{userId}/skills/submit`: Submit a new skill for admin verification. (Authenticated)
*   `PUT /api/users/{userId}/skills/{skillId}/creditCost`: Set the credit cost for a user's own offered skill. (Authenticated)
*   `POST /api/users/{userId}/profilePhoto`: Upload a profile photo for the user. (Authenticated)

### Skill Endpoints (`/api/skills`)
*   `GET /api/skills/verified`: Get all skills that have been verified by an admin. (Public)

### Skill Swap Request Endpoints (`/api/skillswaprequests`)
*   `POST /api/skillswaprequests`: Create a new skill swap request. (Authenticated)
*   `GET /api/skillswaprequests`: Get all skill swap requests. (Authenticated)
*   `GET /api/skillswaprequests/{id}`: Get a skill swap request by ID. (Authenticated)
*   `PUT /api/skillswaprequests/{id}/status`: Update the status of a skill swap request (e.g., ACCEPTED, REJECTED). (Authenticated)
*   `DELETE /api/skillswaprequests/{id}`: Delete a skill swap request. (Authenticated)
*   `GET /api/skillswaprequests/byRequester/{requesterId}`: Get requests made by a specific user. (Authenticated)
*   `GET /api/skillswaprequests/byResponder/{responderId}`: Get requests where a user is the responder. (Authenticated)
*   `PUT /api/skillswaprequests/{id}/confirmCompletion/teacher/{teacherId}`: Teacher confirms completion of a learning session. (Authenticated)
*   `PUT /api/skillswaprequests/{id}/confirmCompletion/learner/{learnerId}`: Learner confirms completion of a learning session. (Authenticated)
*   `PUT /api/skillswaprequests/{id}/refund`: Refund a skill swap request. (Authenticated)

### Learning Endpoints (`/api/learn`)
*   `POST /api/learn/{learnerId}/skill/{skillId}`: Initiate a learning session request. (Authenticated)

### Review Endpoints (`/api/reviews`)
*   `POST /api/reviews`: Submit a new review for a user/skill. (Authenticated)
*   `GET /api/reviews/{id}`: Get a review by ID. (Authenticated)
*   `GET /api/reviews/user/{reviewedUserId}`: Get all reviews for a specific user. (Authenticated)
*   `GET /api/reviews/skill/{reviewedSkillId}`: Get all reviews for a specific skill. (Authenticated)
*   `GET /api/reviews/reviewer/{reviewerId}`: Get all reviews submitted by a specific user. (Authenticated)

### Payment Endpoints (`/api/payment`)
*   `POST /api/payment/initiatePurchase`: Simulate initiating a credit purchase. (Authenticated)
*   `POST /api/payment/webhook/paymentConfirmed`: Simulate a webhook call to confirm payment and add credits. (Public - for webhook integration)

### Admin Endpoints (`/api/admin`)
*   `GET /api/admin/users`: Get all users. (Role: ADMIN)
*   `PUT /api/admin/users/{id}/status`: Update a user's enabled status (suspend/enable). (Role: ADMIN)
*   `DELETE /api/admin/users/{id}`: Delete a user. (Role: ADMIN)
*   `GET /api/admin/skills`: Get all skills (including unverified). (Role: ADMIN)
*   `PUT /api/admin/skills/{id}/verify`: Verify or unverify a skill. (Role: ADMIN)
*   `PUT /api/admin/skills/{id}/creditCost`: Set the credit cost for any skill. (Role: ADMIN)

---