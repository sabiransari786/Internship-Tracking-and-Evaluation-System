# MERN application

The web application is now the primary system. It uses React/Vite, an
Express/Mongoose API, and MongoDB. The legacy Java/Swing source remains in
`src/` for reference but is not required to run the web system.

## Run locally

Start MongoDB, then run:

```bash
npm run seed
npm run dev
```

Open http://localhost:5173. The API runs on http://localhost:5050 because
macOS commonly reserves port 5000 for AirPlay.

Demo accounts all use the password `student123`:

| Role | Username |
| --- | --- |
| Student | `student1` |
| Additional students | `student2`, `student3`, `student4`, `student5`, `student6` |
| Faculty | `faculty1` |
| Industry supervisors | `supervisor1`, `supervisor2`, `supervisor3` |
| Administrator | `admin1` |

## Implemented modules

### Student

- Login and JWT session
- Profile editing
- Internship registration with date validation
- Internship status and faculty feedback
- Document metadata submission and verification status
- Weekly progress reports
- Notifications for decisions, verification, and reviews

### Faculty/coordinator

- Internship review queue
- Approve/reject decisions with feedback
- Lifecycle status updates: approved, in progress, completed
- Document verification with review comments
- Progress-report review and comments
- Final evaluation using attendance, performance, report quality, and viva
- Dashboard summary metrics

### Industry supervisor

- Assigned intern list
- Structured 1-to-5 feedback for technical skills, communication,
  professionalism, and overall rating
- Written supervisor comments
- Feedback notifications to students

### Administrator

- User creation and activation/deactivation
- Role assignment
- Company directory management
- System summary reports for users, internships, documents, reports, and
  completed placements
- Profile and notification management

All modules use the Express API, MongoDB persistence, role-based JWT
authorization, and the same React dashboard shell.

## Sample database

Run `npm run seed` whenever you want a clean, realistic demo dataset. The
seed clears the demo collections first and creates eleven linked accounts,
eight companies, ten internships, documents, weekly reports, supervisor
feedback, final evaluations, and notifications.

- `student1` — submitted and completed internships with activity records
- `student2` — active internship with reviewed and pending reports
- `student3` — approved frontend product internship with supervisor feedback
- `student4` — submitted IoT research internship awaiting document verification
- `student5` — completed robotics internship and a new learning-platform submission
- `student6` — active AI risk internship and an approved predictive-maintenance placement
- `faculty1` — approval, document review, and final evaluation workspace
- `supervisor1`, `supervisor2`, `supervisor3` — assigned internships and feedback workspaces
- `admin1` — users, companies, and system reports
