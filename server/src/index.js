import "dotenv/config";
import express from "express";
import cors from "cors";
import bcrypt from "bcryptjs";
import jwt from "jsonwebtoken";
import mongoose from "mongoose";
import crypto from "node:crypto";
import {
  User, Company, Internship, ActivityDocument, ProgressReport,
  SupervisorFeedback, Evaluation, Notification
} from "./models.js";

const app = express();
app.use(cors({ origin: process.env.CLIENT_URL || "http://localhost:5173" }));
app.use(express.json({ limit: "1mb" }));
const id = () => crypto.randomUUID();
const secret = () => process.env.JWT_SECRET || "development-secret";
const publicUser = user => ({
  id: user.userId, fullName: user.fullName, role: user.role,
  username: user.username, email: user.email
});
const tokenFor = user => jwt.sign(
  { id: user.userId, username: user.username, role: user.role, fullName: user.fullName },
  secret(), { expiresIn: "8h" }
);
const auth = (roles = []) => (req, res, next) => {
  try {
    const token = (req.headers.authorization || "").replace("Bearer ", "");
    const payload = jwt.verify(token, secret());
    if (roles.length && !roles.includes(payload.role)) return res.status(403).json({ message: "Access denied." });
    req.user = payload; next();
  } catch { res.status(401).json({ message: "Authentication required." }); }
};
const fail = (res, error) => res.status(error.name === "ValidationError" ? 400 : 500).json({ message: error.message });
const notify = async (recipientId, title, message) => Notification.create({ notificationId: id(), recipientId, title, message });

app.get("/api/health", (_req, res) => res.json({ status: "ok" }));
app.post("/api/auth/register", async (req, res) => {
  try {
    const { fullName, email, username, password, department, enrollmentNumber } = req.body || {};
    if (
      typeof fullName !== "string" || !fullName.trim() ||
      typeof email !== "string" || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim()) ||
      typeof username !== "string" || !username.trim() ||
      typeof password !== "string" || password.length < 8
    ) {
      return res.status(400).json({ message: "Enter your name, a valid email, a username, and a password of at least 8 characters." });
    }
    const user = await User.create({
      userId: id(),
      fullName: fullName.trim(),
      email: email.trim(),
      username: username.trim(),
      passwordHash: await bcrypt.hash(password, 12),
      role: "STUDENT",
      department: typeof department === "string" ? department.trim() : undefined,
      enrollmentNumber: typeof enrollmentNumber === "string" ? enrollmentNumber.trim() : undefined
    });
    res.status(201).json({ token: tokenFor(user), user: publicUser(user) });
  } catch (e) {
    if (e.code === 11000) return res.status(409).json({ message: "That username is already in use." });
    fail(res, e);
  }
});
app.post("/api/auth/login", async (req, res) => {
  try {
    const user = await User.findOne({ username: req.body.username });
    if (!user || !user.active || !(await bcrypt.compare(req.body.password || "", user.passwordHash))) {
      return res.status(401).json({ message: "Invalid username or password." });
    }
    res.json({ token: tokenFor(user), user: publicUser(user) });
  } catch (e) { fail(res, e); }
});
app.get("/api/me", auth(), async (req, res) => res.json(await User.findOne({ userId: req.user.id }).select("-passwordHash")));
app.patch("/api/me", auth(), async (req, res) => {
  try {
    const allowed = (({ fullName, email, department, enrollmentNumber, organization }) =>
      ({ fullName, email, department, enrollmentNumber, organization }))(req.body);
    res.json(await User.findOneAndUpdate({ userId: req.user.id }, allowed, { new: true }).select("-passwordHash"));
  } catch (e) { fail(res, e); }
});
app.get("/api/notifications", auth(), async (req, res) => res.json(await Notification.find({ recipientId: req.user.id }).sort({ createdAt: -1 }).limit(50)));
app.patch("/api/notifications/:id/read", auth(), async (req, res) => res.json(await Notification.findOneAndUpdate({ notificationId: req.params.id, recipientId: req.user.id }, { read: true }, { new: true })));

app.get("/api/internships", auth(), async (req, res) => {
  const filter = req.user.role === "STUDENT" ? { studentId: req.user.id } :
    req.user.role === "INDUSTRY_SUPERVISOR" ? { supervisorId: req.user.id } : {};
  res.json(await Internship.find(filter).sort({ createdAt: -1 }));
});
app.post("/api/internships", auth(["STUDENT"]), async (req, res) => {
  try {
    const { company, companyId, title, description, startDate, endDate } = req.body;
    if (!company || !title || !startDate || !endDate || new Date(endDate) < new Date(startDate)) {
      return res.status(400).json({ message: "Valid company, title, and dates are required." });
    }
    const internship = await Internship.create({ internshipId: id(), studentId: req.user.id, studentName: req.user.fullName, company, companyId, title, description, startDate, endDate });
    const faculty = await User.findOne({ role: "FACULTY", active: true });
    if (faculty) await notify(faculty.userId, "New internship submitted", `${req.user.fullName} submitted ${title}.`);
    res.status(201).json(internship);
  } catch (e) { fail(res, e); }
});
app.patch("/api/internships/:id/decision", auth(["FACULTY"]), async (req, res) => {
  try {
    const { status, facultyFeedback = "", facultyId } = req.body;
    if (!["FACULTY_APPROVED", "FACULTY_REJECTED"].includes(status)) return res.status(400).json({ message: "Invalid decision." });
    const internship = await Internship.findOneAndUpdate({ internshipId: req.params.id, status: "SUBMITTED" }, { status, facultyFeedback, facultyId: facultyId || req.user.id }, { new: true });
    if (!internship) return res.status(404).json({ message: "Submitted internship not found." });
    await notify(internship.studentId, `Internship ${status === "FACULTY_APPROVED" ? "approved" : "rejected"}`, facultyFeedback || "Faculty updated your internship.");
    res.json(internship);
  } catch (e) { fail(res, e); }
});
app.patch("/api/internships/:id/status", auth(["FACULTY", "ADMINISTRATOR"]), async (req, res) => {
  if (!["IN_PROGRESS", "COMPLETED", "FACULTY_APPROVED"].includes(req.body.status)) return res.status(400).json({ message: "Invalid status." });
  const internship = await Internship.findOneAndUpdate({ internshipId: req.params.id }, { status: req.body.status }, { new: true });
  if (!internship) return res.status(404).json({ message: "Internship not found." });
  await notify(internship.studentId, "Internship status updated", `Your status is now ${req.body.status}.`);
  res.json(internship);
});
app.get("/api/internships/:id/activity", auth(), async (req, res) => {
  const [documents, reports, feedback, evaluation] = await Promise.all([
    ActivityDocument.find({ internshipId: req.params.id }).sort({ createdAt: -1 }),
    ProgressReport.find({ internshipId: req.params.id }).sort({ createdAt: -1 }),
    SupervisorFeedback.find({ internshipId: req.params.id }).sort({ createdAt: -1 }),
    Evaluation.findOne({ internshipId: req.params.id })
  ]);
  res.json({ documents, reports, feedback, evaluation });
});
app.post("/api/internships/:id/documents", auth(["STUDENT"]), async (req, res) => {
  const internship = await Internship.findOne({ internshipId: req.params.id, studentId: req.user.id });
  if (!internship) return res.status(404).json({ message: "Internship not found." });
  if (!req.body.name || !req.body.path) return res.status(400).json({ message: "Document name and path are required." });
  res.status(201).json(await ActivityDocument.create({ documentId: id(), internshipId: req.params.id, studentId: req.user.id, name: req.body.name, path: req.body.path, type: req.body.type }));
});
app.patch("/api/documents/:id/verify", auth(["FACULTY"]), async (req, res) => {
  const document = await ActivityDocument.findOneAndUpdate({ documentId: req.params.id }, { verified: true, reviewComment: req.body.reviewComment || "" }, { new: true });
  if (!document) return res.status(404).json({ message: "Document not found." });
  await notify(document.studentId, "Document verified", `${document.name} was verified by faculty.`);
  res.json(document);
});
app.post("/api/internships/:id/reports", auth(["STUDENT"]), async (req, res) => {
  const internship = await Internship.findOne({ internshipId: req.params.id, studentId: req.user.id });
  if (!internship) return res.status(404).json({ message: "Internship not found." });
  if (!req.body.title || !req.body.content) return res.status(400).json({ message: "Report title and content are required." });
  const report = await ProgressReport.create({ reportId: id(), internshipId: req.params.id, studentId: req.user.id, title: req.body.title, content: req.body.content, week: req.body.week });
  const faculty = await User.findOne({ role: "FACULTY", active: true });
  if (faculty) await notify(faculty.userId, "New progress report", `${req.user.fullName} submitted ${req.body.title}.`);
  res.status(201).json(report);
});
app.patch("/api/reports/:id/review", auth(["FACULTY"]), async (req, res) => {
  const report = await ProgressReport.findOneAndUpdate({ reportId: req.params.id }, { reviewed: true, facultyComment: req.body.facultyComment || "" }, { new: true });
  if (!report) return res.status(404).json({ message: "Report not found." });
  await notify(report.studentId, "Progress report reviewed", req.body.facultyComment || "Faculty reviewed your progress report.");
  res.json(report);
});

app.get("/api/companies", auth(["STUDENT", "FACULTY", "ADMINISTRATOR"]), async (_req, res) => res.json(await Company.find({ active: true }).sort({ name: 1 })));
app.post("/api/companies", auth(["ADMINISTRATOR"]), async (req, res) => res.status(201).json(await Company.create({ companyId: id(), ...req.body })));
app.patch("/api/companies/:id", auth(["ADMINISTRATOR"]), async (req, res) => res.json(await Company.findOneAndUpdate({ companyId: req.params.id }, req.body, { new: true })));

app.get("/api/users", auth(["ADMINISTRATOR"]), async (_req, res) => res.json(await User.find().select("-passwordHash").sort({ createdAt: -1 })));
app.post("/api/users", auth(["ADMINISTRATOR"]), async (req, res) => {
  try {
    const { password, ...data } = req.body;
    if (!password || !data.username || !data.role) return res.status(400).json({ message: "Username, role, and password are required." });
    res.status(201).json(await User.create({ ...data, userId: id(), passwordHash: await bcrypt.hash(password, 12) }));
  } catch (e) { fail(res, e); }
});
app.patch("/api/users/:id", auth(["ADMINISTRATOR"]), async (req, res) => res.json(await User.findOneAndUpdate({ userId: req.params.id }, req.body, { new: true }).select("-passwordHash")));
app.get("/api/reports/summary", auth(["FACULTY", "ADMINISTRATOR"]), async (_req, res) => {
  const [users, internships, documents, verifiedDocuments, reports, reviewedReports, completed, pendingApprovals, statusBreakdown] = await Promise.all([
    User.countDocuments({ active: true }),
    Internship.countDocuments(),
    ActivityDocument.countDocuments(),
    ActivityDocument.countDocuments({ verified: true }),
    ProgressReport.countDocuments(),
    ProgressReport.countDocuments({ reviewed: true }),
    Internship.countDocuments({ status: "COMPLETED" }),
    Internship.countDocuments({ status: "SUBMITTED" }),
    Internship.aggregate([{ $group: { _id: "$status", count: { $sum: 1 } } }, { $sort: { count: -1 } }])
  ]);
  res.json({
    users, internships, documents, verifiedDocuments, reports, reviewedReports,
    completed, pendingApprovals,
    statusBreakdown: statusBreakdown.map(item => ({ status: item._id, count: item.count }))
  });
});
app.post("/api/internships/:id/feedback", auth(["INDUSTRY_SUPERVISOR"]), async (req, res) => {
  const internship = await Internship.findOne({ internshipId: req.params.id, supervisorId: req.user.id });
  if (!internship) return res.status(404).json({ message: "Assigned internship not found." });
  const feedback = await SupervisorFeedback.findOneAndUpdate({ internshipId: req.params.id }, { feedbackId: id(), internshipId: req.params.id, supervisorId: req.user.id, ...req.body }, { upsert: true, new: true, runValidators: true });
  await notify(internship.studentId, "Supervisor feedback submitted", "Your industry supervisor submitted feedback.");
  res.status(201).json(feedback);
});
app.post("/api/internships/:id/evaluation", auth(["FACULTY"]), async (req, res) => {
  const evaluation = await Evaluation.findOneAndUpdate({ internshipId: req.params.id }, { evaluationId: id(), internshipId: req.params.id, evaluatorId: req.user.id, ...req.body }, { upsert: true, new: true, runValidators: true });
  const internship = await Internship.findOne({ internshipId: req.params.id });
  if (internship) await notify(internship.studentId, "Final evaluation submitted", "Your faculty evaluation is available.");
  res.status(201).json(evaluation);
});

const port = process.env.PORT || 5050;
mongoose.connect(process.env.MONGO_URI || "mongodb://127.0.0.1:27017/internship_tracking")
  .then(() => app.listen(port, () => console.log(`API running on http://localhost:${port}`)))
  .catch(error => { console.error("MongoDB connection failed:", error.message); process.exit(1); });
