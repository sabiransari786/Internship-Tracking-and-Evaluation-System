import mongoose from "mongoose";

const timestamps = { timestamps: true };

const userSchema = new mongoose.Schema({
  userId: { type: String, unique: true, required: true },
  fullName: { type: String, required: true, trim: true },
  email: { type: String, required: true, trim: true, lowercase: true },
  username: { type: String, unique: true, required: true, trim: true },
  passwordHash: { type: String, required: true },
  role: { type: String, enum: ["STUDENT", "FACULTY", "INDUSTRY_SUPERVISOR", "ADMINISTRATOR"], required: true },
  active: { type: Boolean, default: true },
  department: String,
  enrollmentNumber: String,
  organization: String
}, timestamps);

const companySchema = new mongoose.Schema({
  companyId: { type: String, unique: true, required: true },
  name: { type: String, required: true, trim: true },
  address: String,
  contactName: String,
  contactEmail: String,
  contactPhone: String,
  active: { type: Boolean, default: true }
}, timestamps);

const internshipSchema = new mongoose.Schema({
  internshipId: { type: String, unique: true, required: true },
  studentId: { type: String, required: true, index: true },
  studentName: { type: String, required: true },
  companyId: String,
  company: { type: String, required: true, trim: true },
  title: { type: String, required: true, trim: true },
  description: String,
  startDate: { type: Date, required: true },
  endDate: { type: Date, required: true },
  facultyId: String,
  supervisorId: String,
  status: { type: String, enum: ["SUBMITTED", "FACULTY_APPROVED", "FACULTY_REJECTED", "IN_PROGRESS", "COMPLETED"], default: "SUBMITTED" },
  facultyFeedback: { type: String, default: "" }
}, timestamps);

const documentSchema = new mongoose.Schema({
  documentId: { type: String, unique: true, required: true },
  internshipId: { type: String, required: true, index: true },
  studentId: { type: String, required: true },
  name: { type: String, required: true },
  path: { type: String, required: true },
  type: String,
  verified: { type: Boolean, default: false },
  reviewComment: { type: String, default: "" }
}, timestamps);

const reportSchema = new mongoose.Schema({
  reportId: { type: String, unique: true, required: true },
  internshipId: { type: String, required: true, index: true },
  studentId: { type: String, required: true },
  title: { type: String, required: true },
  content: { type: String, required: true },
  week: Number,
  facultyComment: { type: String, default: "" },
  reviewed: { type: Boolean, default: false }
}, timestamps);

const feedbackSchema = new mongoose.Schema({
  feedbackId: { type: String, unique: true, required: true },
  internshipId: { type: String, required: true, index: true },
  supervisorId: { type: String, required: true },
  rating: { type: Number, min: 1, max: 5, required: true },
  technicalSkills: { type: Number, min: 1, max: 5, required: true },
  communication: { type: Number, min: 1, max: 5, required: true },
  professionalism: { type: Number, min: 1, max: 5, required: true },
  comments: { type: String, required: true }
}, timestamps);

const evaluationSchema = new mongoose.Schema({
  evaluationId: { type: String, unique: true, required: true },
  internshipId: { type: String, unique: true, required: true },
  evaluatorId: { type: String, required: true },
  attendance: { type: Number, min: 0, max: 10, required: true },
  performance: { type: Number, min: 0, max: 10, required: true },
  reportQuality: { type: Number, min: 0, max: 10, required: true },
  viva: { type: Number, min: 0, max: 10, required: true },
  comments: { type: String, default: "" },
  submitted: { type: Boolean, default: true }
}, timestamps);

const notificationSchema = new mongoose.Schema({
  notificationId: { type: String, unique: true, required: true },
  recipientId: { type: String, required: true, index: true },
  title: String,
  message: String,
  read: { type: Boolean, default: false }
}, timestamps);

export const User = mongoose.model("User", userSchema);
export const Company = mongoose.model("Company", companySchema);
export const Internship = mongoose.model("Internship", internshipSchema);
export const ActivityDocument = mongoose.model("ActivityDocument", documentSchema);
export const ProgressReport = mongoose.model("ProgressReport", reportSchema);
export const SupervisorFeedback = mongoose.model("SupervisorFeedback", feedbackSchema);
export const Evaluation = mongoose.model("Evaluation", evaluationSchema);
export const Notification = mongoose.model("Notification", notificationSchema);
