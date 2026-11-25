import "dotenv/config";
import mongoose from "mongoose";
import bcrypt from "bcryptjs";
import {
  User, Company, Internship, ActivityDocument, ProgressReport,
  SupervisorFeedback, Evaluation, Notification
} from "./models.js";

const uri = process.env.MONGO_URI || "mongodb://127.0.0.1:27017/internship_tracking";
const passwordHash = await bcrypt.hash("student123", 12);

await mongoose.connect(uri);

await Promise.all([
  User.deleteMany({}),
  Company.deleteMany({}),
  Internship.deleteMany({}),
  ActivityDocument.deleteMany({}),
  ProgressReport.deleteMany({}),
  SupervisorFeedback.deleteMany({}),
  Evaluation.deleteMany({}),
  Notification.deleteMany({})
]);

await User.insertMany([
  { userId: "S001", fullName: "Mohd Sabir", email: "student@example.com", username: "student1", passwordHash, role: "STUDENT", enrollmentNumber: "ENR001", department: "Computer Engineering" },
  { userId: "S002", fullName: "Aisha Khan", email: "aisha@example.com", username: "student2", passwordHash, role: "STUDENT", enrollmentNumber: "ENR002", department: "Computer Engineering" },
  { userId: "S003", fullName: "Rahul Verma", email: "rahul@example.com", username: "student3", passwordHash, role: "STUDENT", enrollmentNumber: "ENR003", department: "Information Technology" },
  { userId: "S004", fullName: "Priya Nair", email: "priya@example.com", username: "student4", passwordHash, role: "STUDENT", enrollmentNumber: "ENR004", department: "Electronics and Communication" },
  { userId: "S005", fullName: "Vikram Singh", email: "vikram@example.com", username: "student5", passwordHash, role: "STUDENT", enrollmentNumber: "ENR005", department: "Mechanical Engineering" },
  { userId: "S006", fullName: "Sneha Patel", email: "sneha@example.com", username: "student6", passwordHash, role: "STUDENT", enrollmentNumber: "ENR006", department: "Artificial Intelligence" },
  { userId: "F001", fullName: "Dr. Faculty Coordinator", email: "faculty@example.com", username: "faculty1", passwordHash, role: "FACULTY", department: "Computer Engineering" },
  { userId: "I001", fullName: "Arjun Sharma", email: "mentor@example.com", username: "supervisor1", passwordHash, role: "INDUSTRY_SUPERVISOR", organization: "Example Technologies" },
  { userId: "I002", fullName: "Meera Iyer", email: "meera@example.com", username: "supervisor2", passwordHash, role: "INDUSTRY_SUPERVISOR", organization: "HealthTech Innovations" },
  { userId: "I003", fullName: "Karan Malhotra", email: "karan@example.com", username: "supervisor3", passwordHash, role: "INDUSTRY_SUPERVISOR", organization: "AeroVision Robotics" },
  { userId: "A001", fullName: "System Administrator", email: "admin@example.com", username: "admin1", passwordHash, role: "ADMINISTRATOR" }
]);

await Company.insertMany([
  { companyId: "C001", name: "Example Technologies", address: "Bengaluru, Karnataka", contactName: "Arjun Sharma", contactEmail: "mentor@example.com", contactPhone: "+91 98765 43210" },
  { companyId: "C002", name: "Innovate Labs", address: "Pune, Maharashtra", contactName: "Neha Desai", contactEmail: "neha@innovatelabs.example", contactPhone: "+91 98765 40001" },
  { companyId: "C003", name: "CloudCraft Systems", address: "Hyderabad, Telangana", contactName: "Rohan Mehta", contactEmail: "rohan@cloudcraft.example", contactPhone: "+91 98765 40002" }
  ,{ companyId: "C004", name: "HealthTech Innovations", address: "Mumbai, Maharashtra", contactName: "Meera Iyer", contactEmail: "meera@healthtech.example", contactPhone: "+91 98765 40003" }
  ,{ companyId: "C005", name: "GreenGrid Energy", address: "Chennai, Tamil Nadu", contactName: "Karthik Rao", contactEmail: "karthik@greengrid.example", contactPhone: "+91 98765 40004" }
  ,{ companyId: "C006", name: "AeroVision Robotics", address: "Ahmedabad, Gujarat", contactName: "Karan Malhotra", contactEmail: "karan@aerovision.example", contactPhone: "+91 98765 40005" }
  ,{ companyId: "C007", name: "FinBridge Solutions", address: "Noida, Uttar Pradesh", contactName: "Nidhi Kapoor", contactEmail: "nidhi@finbridge.example", contactPhone: "+91 98765 40006" }
  ,{ companyId: "C008", name: "EduSpark Digital", address: "Kochi, Kerala", contactName: "Anil Thomas", contactEmail: "anil@eduspark.example", contactPhone: "+91 98765 40007" }
]);

await Internship.insertMany([
  {
    internshipId: "IN001", studentId: "S001", studentName: "Mohd Sabir", companyId: "C001",
    company: "Example Technologies", title: "Software Engineering Intern",
    description: "Build internal web tools and automated tests.", startDate: new Date("2026-06-01"),
    endDate: new Date("2026-08-31"), facultyId: "F001", supervisorId: "I001",
    status: "SUBMITTED"
  },
  {
    internshipId: "IN002", studentId: "S002", studentName: "Aisha Khan", companyId: "C002",
    company: "Innovate Labs", title: "Data Analytics Intern",
    description: "Create dashboards and data quality reports.", startDate: new Date("2026-05-15"),
    endDate: new Date("2026-08-15"), facultyId: "F001", supervisorId: "I001",
    status: "IN_PROGRESS", facultyFeedback: "Approved. Continue weekly reporting."
  },
  {
    internshipId: "IN003", studentId: "S001", studentName: "Mohd Sabir", companyId: "C003",
    company: "CloudCraft Systems", title: "Cloud Operations Intern",
    description: "Support deployment monitoring and documentation.", startDate: new Date("2026-09-01"),
    endDate: new Date("2026-12-15"), facultyId: "F001",
    status: "COMPLETED", facultyFeedback: "Successfully completed."
  },
  {
    internshipId: "IN004", studentId: "S003", studentName: "Rahul Verma", companyId: "C004",
    company: "HealthTech Innovations", title: "Frontend Product Intern",
    description: "Design accessible patient-facing dashboards and usability tests.", startDate: new Date("2026-07-01"),
    endDate: new Date("2026-10-15"), facultyId: "F001", supervisorId: "I002",
    status: "FACULTY_APPROVED", facultyFeedback: "Approved. Please submit fortnightly progress updates."
  },
  {
    internshipId: "IN005", studentId: "S004", studentName: "Priya Nair", companyId: "C005",
    company: "GreenGrid Energy", title: "IoT Research Intern",
    description: "Analyze sensor data and build a prototype for energy monitoring.", startDate: new Date("2026-08-01"),
    endDate: new Date("2026-11-30"), facultyId: "F001", supervisorId: "I002",
    status: "SUBMITTED"
  },
  {
    internshipId: "IN006", studentId: "S002", studentName: "Aisha Khan", companyId: "C004",
    company: "HealthTech Innovations", title: "Data Visualization Intern",
    description: "Create visual reports for operational and clinical datasets.", startDate: new Date("2026-09-01"),
    endDate: new Date("2026-12-20"), facultyId: "F001", supervisorId: "I002",
    status: "FACULTY_REJECTED", facultyFeedback: "Please attach the company confirmation letter and resubmit."
  },
  {
    internshipId: "IN007", studentId: "S005", studentName: "Vikram Singh", companyId: "C006",
    company: "AeroVision Robotics", title: "Robotics Automation Intern",
    description: "Prototype computer-vision checks for warehouse robots.", startDate: new Date("2026-06-15"),
    endDate: new Date("2026-09-30"), facultyId: "F001", supervisorId: "I003",
    status: "COMPLETED", facultyFeedback: "Excellent final demonstration."
  },
  {
    internshipId: "IN008", studentId: "S006", studentName: "Sneha Patel", companyId: "C007",
    company: "FinBridge Solutions", title: "AI Risk Analyst Intern",
    description: "Build explainable risk indicators for financial transactions.", startDate: new Date("2026-08-15"),
    endDate: new Date("2026-12-10"), facultyId: "F001", supervisorId: "I003",
    status: "IN_PROGRESS", facultyFeedback: "Approved. Maintain weekly experiment notes."
  },
  {
    internshipId: "IN009", studentId: "S005", studentName: "Vikram Singh", companyId: "C008",
    company: "EduSpark Digital", title: "Learning Platform Intern",
    description: "Improve course discovery and learner engagement analytics.", startDate: new Date("2026-10-01"),
    endDate: new Date("2027-01-15"), facultyId: "F001", supervisorId: "I003",
    status: "SUBMITTED"
  },
  {
    internshipId: "IN010", studentId: "S006", studentName: "Sneha Patel", companyId: "C006",
    company: "AeroVision Robotics", title: "Predictive Maintenance Intern",
    description: "Explore maintenance signals and create an alerting prototype.", startDate: new Date("2026-09-10"),
    endDate: new Date("2026-12-20"), facultyId: "F001", supervisorId: "I003",
    status: "FACULTY_APPROVED", facultyFeedback: "Approved for the current semester."
  }
]);

await ActivityDocument.insertMany([
  { documentId: "D001", internshipId: "IN001", studentId: "S001", name: "Offer Letter", path: "/demo/offer-letter.pdf", type: "Offer letter", verified: false },
  { documentId: "D002", internshipId: "IN002", studentId: "S002", name: "Joining Report", path: "/demo/joining-report.pdf", type: "Joining report", verified: true, reviewComment: "Verified by faculty." },
  { documentId: "D003", internshipId: "IN003", studentId: "S001", name: "Completion Certificate", path: "/demo/completion-certificate.pdf", type: "Certificate", verified: true }
  ,{ documentId: "D004", internshipId: "IN004", studentId: "S003", name: "Offer Letter", path: "/demo/rahul-offer-letter.pdf", type: "Offer letter", verified: true, reviewComment: "Verified by faculty." }
  ,{ documentId: "D005", internshipId: "IN004", studentId: "S003", name: "First Progress Presentation", path: "/demo/rahul-presentation.pdf", type: "Presentation", verified: false }
  ,{ documentId: "D006", internshipId: "IN005", studentId: "S004", name: "Company Confirmation", path: "/demo/priya-confirmation.pdf", type: "Confirmation", verified: false }
  ,{ documentId: "D007", internshipId: "IN006", studentId: "S002", name: "Old Offer Letter", path: "/demo/aisha-old-offer.pdf", type: "Offer letter", verified: false, reviewComment: "Replacement document requested." }
  ,{ documentId: "D008", internshipId: "IN007", studentId: "S005", name: "Completion Certificate", path: "/demo/vikram-certificate.pdf", type: "Certificate", verified: true }
  ,{ documentId: "D009", internshipId: "IN008", studentId: "S006", name: "Joining Report", path: "/demo/sneha-joining.pdf", type: "Joining report", verified: true, reviewComment: "Verified by faculty." }
  ,{ documentId: "D010", internshipId: "IN009", studentId: "S005", name: "Offer Letter", path: "/demo/vikram-eduspark-offer.pdf", type: "Offer letter", verified: false }
  ,{ documentId: "D011", internshipId: "IN010", studentId: "S006", name: "Project Proposal", path: "/demo/sneha-proposal.pdf", type: "Project proposal", verified: false }
]);

await ProgressReport.insertMany([
  { reportId: "R000", internshipId: "IN001", studentId: "S001", title: "Project orientation", content: "Completed onboarding, repository setup, and initial task planning.", week: 1, reviewed: false },
  { reportId: "R001", internshipId: "IN002", studentId: "S002", title: "Orientation and data audit", content: "Completed onboarding and audited the first dataset.", week: 1, reviewed: true, facultyComment: "Good start." },
  { reportId: "R002", internshipId: "IN002", studentId: "S002", title: "Dashboard prototype", content: "Created the first dashboard and documented data issues.", week: 2, reviewed: false },
  { reportId: "R003", internshipId: "IN003", studentId: "S001", title: "Final deployment report", content: "Completed deployment monitoring documentation and handover.", week: 12, reviewed: true, facultyComment: "Accepted." }
  ,{ reportId: "R004", internshipId: "IN004", studentId: "S003", title: "Product discovery sprint", content: "Mapped user journeys, reviewed accessibility requirements, and prepared the first dashboard wireframes.", week: 2, reviewed: true, facultyComment: "Strong product thinking and clear documentation." }
  ,{ reportId: "R005", internshipId: "IN004", studentId: "S003", title: "Dashboard usability testing", content: "Conducted usability sessions with five users and documented the improvement backlog.", week: 4, reviewed: false }
  ,{ reportId: "R006", internshipId: "IN005", studentId: "S004", title: "Sensor data exploration", content: "Profiled the incoming sensor data and identified missing-value patterns.", week: 1, reviewed: false }
  ,{ reportId: "R007", internshipId: "IN006", studentId: "S002", title: "Initial data plan", content: "Outlined the visualization plan and data sources before the document correction request.", week: 1, reviewed: true, facultyComment: "Please update after resubmission." }
  ,{ reportId: "R008", internshipId: "IN007", studentId: "S005", title: "Vision model prototype", content: "Trained the first object-detection model and compared precision across sample datasets.", week: 6, reviewed: true, facultyComment: "Good experimental approach." }
  ,{ reportId: "R009", internshipId: "IN007", studentId: "S005", title: "Final handover", content: "Documented the automation workflow and handed over the monitoring checklist.", week: 12, reviewed: true, facultyComment: "Accepted." }
  ,{ reportId: "R010", internshipId: "IN008", studentId: "S006", title: "Risk feature analysis", content: "Compared transaction features and documented the first explainability findings.", week: 3, reviewed: true, facultyComment: "Clear analysis." }
  ,{ reportId: "R011", internshipId: "IN008", studentId: "S006", title: "Alert prototype", content: "Implemented a first alerting workflow and listed false-positive cases for review.", week: 6, reviewed: false }
  ,{ reportId: "R012", internshipId: "IN010", studentId: "S006", title: "Maintenance data study", content: "Reviewed equipment telemetry fields and prepared a baseline anomaly report.", week: 2, reviewed: false }
]);

await SupervisorFeedback.create({
  feedbackId: "FB001", internshipId: "IN001", supervisorId: "I001",
  rating: 4, technicalSkills: 4, communication: 4, professionalism: 5,
  comments: "Mohd communicates clearly and is progressing well on the internal tools project."
});

await SupervisorFeedback.create({
  feedbackId: "FB002", internshipId: "IN002", supervisorId: "I001",
  rating: 5, technicalSkills: 4, communication: 5, professionalism: 5,
  comments: "Aisha was dependable, collaborative, and delivered the dashboard on time."
});

await SupervisorFeedback.create({
  feedbackId: "FB003", internshipId: "IN004", supervisorId: "I002",
  rating: 4, technicalSkills: 4, communication: 5, professionalism: 4,
  comments: "Rahul collaborates well with the product team and responds thoughtfully to usability feedback."
});

await SupervisorFeedback.create({
  feedbackId: "FB004", internshipId: "IN007", supervisorId: "I003",
  rating: 5, technicalSkills: 5, communication: 4, professionalism: 5,
  comments: "Vikram delivered a reliable prototype and completed an excellent handover."
});

await SupervisorFeedback.create({
  feedbackId: "FB005", internshipId: "IN008", supervisorId: "I003",
  rating: 4, technicalSkills: 4, communication: 4, professionalism: 5,
  comments: "Sneha is methodical and documents model assumptions clearly."
});

await Evaluation.create({
  evaluationId: "EV001", internshipId: "IN001", evaluatorId: "F001",
  attendance: 9, performance: 8, reportQuality: 8, viva: 8,
  comments: "Good progress with a clear project plan.", submitted: true
});

await Evaluation.create({
  evaluationId: "EV002", internshipId: "IN003", evaluatorId: "F001",
  attendance: 9, performance: 9, reportQuality: 8, viva: 9,
  comments: "Strong completion with clear technical documentation.", submitted: true
});

await Evaluation.create({
  evaluationId: "EV003", internshipId: "IN007", evaluatorId: "F001",
  attendance: 10, performance: 9, reportQuality: 9, viva: 9,
  comments: "Excellent applied robotics project and final presentation.", submitted: true
});

await Notification.insertMany([
  { notificationId: "N001", recipientId: "S001", title: "Document review pending", message: "Your Offer Letter is waiting for faculty verification." },
  { notificationId: "N002", recipientId: "S002", title: "Progress report reviewed", message: "Your Week 1 report was reviewed: Good start.", read: true },
  { notificationId: "N003", recipientId: "F001", title: "New internship submitted", message: "Mohd Sabir submitted Software Engineering Intern for review." },
  { notificationId: "N004", recipientId: "I001", title: "Assigned interns updated", message: "You have two active internship assignments." }
  ,{ notificationId: "N005", recipientId: "S003", title: "Internship approved", message: "Your Frontend Product Intern placement was approved by faculty." }
  ,{ notificationId: "N006", recipientId: "S004", title: "Document required", message: "Please submit the company confirmation document for your IoT Research internship." }
  ,{ notificationId: "N007", recipientId: "F001", title: "New internship submitted", message: "Priya Nair submitted IoT Research Intern for review." }
  ,{ notificationId: "N008", recipientId: "I002", title: "New supervisor assignments", message: "You now have three internship assignments to review." }
  ,{ notificationId: "N009", recipientId: "A001", title: "Monthly data snapshot", message: "The demo workspace now contains six internships across five companies." }
  ,{ notificationId: "N010", recipientId: "S005", title: "Completion recorded", message: "Your Robotics Automation internship has been marked completed." }
  ,{ notificationId: "N011", recipientId: "S006", title: "Progress report reviewed", message: "Your Risk feature analysis report was reviewed by faculty." }
  ,{ notificationId: "N012", recipientId: "F001", title: "Review queue updated", message: "New Learning Platform and Predictive Maintenance placements are ready for review." }
  ,{ notificationId: "N013", recipientId: "I003", title: "New supervisor assignments", message: "You have four internship assignments in your workspace." }
  ,{ notificationId: "N014", recipientId: "A001", title: "Expanded data snapshot", message: "The demo workspace now contains ten internships across eight companies." }
]);

console.log("Sample database loaded: 11 users, 8 companies, 10 internships, documents, reports, feedback, evaluations, and notifications.");
await mongoose.disconnect();
