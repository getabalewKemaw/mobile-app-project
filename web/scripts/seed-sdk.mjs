import { initializeApp } from "firebase/app";
import { getDatabase, get, ref, update } from "firebase/database";

const firebaseConfig = {
  apiKey: "AIzaSyA_SePUcxI_8pVeFdke7mO7-AQF_bdjl9M",
  authDomain: "collegeallertapp.firebaseapp.com",
  databaseURL: "https://collegeallertapp-default-rtdb.firebaseio.com",
  projectId: "collegeallertapp",
  storageBucket: "collegeallertapp.firebasestorage.app",
  messagingSenderId: "782534985447",
  appId: "1:782534985447:web:475936bb6ed4a360d78442"
};

const now = Date.now();

const announcements = {
  "announcement_seed_1": {
    id: "announcement_seed_1",
    title: "Final Software Engineering Exam Timetable",
    message: "Final exams for 4th year Software Engineering students start next Monday in Block 5, Room 102. Please review the attached PDF timetable.",
    category: "EXAM",
    type: "EXAM",
    priority: "HIGH",
    timestamp: now - 3600000 * 2,
    author: "Admin",
    createdBy: "admin_seed_uid",
    createdByName: "SE Department Head",
    targetDepartment: "ALL",
    targetAudience: "ALL",
    attachmentUrl: "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf"
  },
  "announcement_seed_2": {
    id: "announcement_seed_2",
    title: "AI & Machine Learning Guest Seminar",
    message: "Dr. Abebe Demissie from AAU will deliver a guest lecture on Generative AI and ML on Wednesday at 10 AM in Main Auditorium.",
    category: "SEMINAR",
    type: "SEMINAR",
    priority: "MEDIUM",
    timestamp: now - 3600000 * 5,
    author: "Admin",
    createdBy: "admin_seed_uid",
    createdByName: "University Research Office",
    targetDepartment: "ALL",
    targetAudience: "ALL"
  },
  "announcement_seed_3": {
    id: "announcement_seed_3",
    title: "Urgent: Campus Power Substation Maintenance",
    message: "Scheduled power maintenance in Blocks 3, 4, and 5 from 2 PM to 5 PM today. Backup generators will supply IT labs.",
    category: "URGENT",
    type: "URGENT",
    priority: "HIGH",
    timestamp: now - 3600000 * 1,
    author: "Admin",
    createdBy: "admin_seed_uid",
    createdByName: "Campus Facilities Management",
    targetDepartment: "ALL",
    targetAudience: "ALL"
  },
  "announcement_seed_4": {
    id: "announcement_seed_4",
    title: "Library Extended Operating Hours During Exams",
    message: "The main university library will remain open 24/7 during the upcoming examination period. Study rooms are available upon reservation.",
    category: "NOTICE",
    type: "NOTICE",
    priority: "NORMAL",
    timestamp: now - 3600000 * 12,
    author: "Admin",
    createdBy: "admin_seed_uid",
    createdByName: "Main Library Administration",
    targetDepartment: "ALL",
    targetAudience: "ALL"
  },
  "announcement_seed_5": {
    id: "announcement_seed_5",
    title: "Easter Holiday Campus Recess",
    message: "University offices and academic activities will be suspended for Ethiopian Easter break from April 18 to April 22.",
    category: "HOLIDAY",
    type: "HOLIDAY",
    priority: "LOW",
    timestamp: now - 3600000 * 24,
    author: "Admin",
    createdBy: "admin_seed_uid",
    createdByName: "University Registrar",
    targetDepartment: "ALL",
    targetAudience: "ALL"
  }
};

const news = {
  "news_seed_1": {
    id: "news_seed_1",
    title: "Debre Berhan University Hackathon 2026 Announced!",
    message: "Registration for the annual DBU Student Innovation Hackathon is now open. Teams of up to 4 students can register project proposals in AI, HealthTech, and AgriTech.",
    category: "NEWS",
    type: "NEWS",
    priority: "NORMAL",
    timestamp: now - 3600000 * 4,
    author: "Admin",
    createdBy: "admin_seed_uid",
    createdByName: "Innovation Center",
    targetDepartment: "ALL",
    targetAudience: "ALL",
    likes: {
      "student_se_1": true,
      "student_cs_2": true,
      "student_it_3": true
    },
    comments: {
      "comment_1": {
        id: "comment_1",
        userId: "student_se_1",
        userName: "Abebe Bikila",
        text: "Can Software Engineering 3rd year students participate?",
        timestamp: now - 3600000 * 3
      },
      "comment_2": {
        id: "comment_2",
        userId: "admin_seed_uid",
        userName: "Innovation Center",
        text: "Yes, students from all departments and year levels are welcome!",
        timestamp: now - 3600000 * 2
      }
    }
  },
  "news_seed_2": {
    id: "news_seed_2",
    title: "New High-Speed Wi-Fi 6 Upgrade Across Engineering Blocks",
    message: "Campus IT Services completed the Wi-Fi 6 access point rollout across Blocks 3, 4, and the Main Library. Connect using your student portal credentials.",
    category: "NEWS",
    type: "NEWS",
    priority: "NORMAL",
    timestamp: now - 3600000 * 8,
    author: "Admin",
    createdBy: "admin_seed_uid",
    createdByName: "Campus IT Services",
    targetDepartment: "ALL",
    targetAudience: "ALL",
    likes: {
      "student_se_1": true,
      "student_cs_2": true
    },
    comments: {
      "comment_3": {
        id: "comment_3",
        userId: "student_cs_2",
        userName: "Sara Tesfaye",
        text: "Tested in Block 4 today — download speeds are way faster!",
        timestamp: now - 3600000 * 6
      }
    }
  },
  "news_seed_3": {
    id: "news_seed_3",
    title: "Spring Inter-Department Football Tournament Kickoff",
    message: "Come cheer on your department this Saturday at 3:00 PM at the Main Stadium as Software Engineering faces Electrical Engineering in the opening match.",
    category: "NEWS",
    type: "NEWS",
    priority: "NORMAL",
    timestamp: now - 3600000 * 18,
    author: "Admin",
    createdBy: "admin_seed_uid",
    createdByName: "Student Sports Union",
    targetDepartment: "ALL",
    targetAudience: "ALL",
    likes: {
      "student_it_3": true
    }
  }
};

const globalNotifications = {
  "global_notif_seed_1": {
    id: "global_notif_seed_1",
    type: "EXAM",
    title: "Final Software Engineering Exam Timetable",
    message: "Final exams for 4th year Software Engineering students start next Monday.",
    timestamp: now - 3600000 * 2,
    isRead: false,
    relatedId: "announcement_seed_1"
  },
  "global_notif_seed_2": {
    id: "global_notif_seed_2",
    type: "URGENT",
    title: "Urgent: Campus Power Substation Maintenance",
    message: "Scheduled power maintenance in Blocks 3, 4, and 5 today.",
    timestamp: now - 3600000 * 1,
    isRead: false,
    relatedId: "announcement_seed_3"
  }
};

const userNotifications = {
  "notif_seed_1": {
    id: "notif_seed_1",
    type: "URGENT",
    title: "Urgent: Campus Power Maintenance",
    message: "Scheduled power maintenance in Blocks 3, 4, and 5 from 2 PM to 5 PM today.",
    timestamp: now - 3600000 * 1,
    isRead: false,
    relatedId: "announcement_seed_3"
  },
  "notif_seed_2": {
    id: "notif_seed_2",
    type: "EXAM",
    title: "Exam Timetable Published",
    message: "Final Software Engineering exam schedule is now available. Tap to view details.",
    timestamp: now - 3600000 * 2,
    isRead: false,
    relatedId: "announcement_seed_1"
  },
  "notif_seed_3": {
    id: "notif_seed_3",
    type: "SEMINAR",
    title: "AI & ML Guest Seminar Reminder",
    message: "Dr. Abebe Demissie's Generative AI lecture is on Wednesday at 10 AM in Main Auditorium.",
    timestamp: now - 3600000 * 5,
    isRead: true,
    relatedId: "announcement_seed_2"
  },
  "notif_seed_4": {
    id: "notif_seed_4",
    type: "NOTICE",
    title: "Library 24/7 Exam Hours Active",
    message: "Main university library study rooms are now open around the clock for exam prep.",
    timestamp: now - 3600000 * 12,
    isRead: true,
    relatedId: "announcement_seed_4"
  }
};

async function runSeed() {
  console.log("Initializing Firebase app & database...");
  const app = initializeApp(firebaseConfig);
  const database = getDatabase(app);

  try {
    await update(ref(database, "announcements"), announcements);
    await update(ref(database, "news"), news);
    await update(ref(database, "global_notifications"), globalNotifications);

    const usersSnap = await get(ref(database, "users"));
    let seededUserCount = 0;
    if (usersSnap.exists()) {
      const usersObj = usersSnap.val();
      for (const uid of Object.keys(usersObj)) {
        if (uid === "admin_seed_uid") continue;
        await update(ref(database, `users/${uid}/notifications`), userNotifications);
        seededUserCount++;
      }
    }

    console.log(`Seeded announcements (5), news (3), global_notifications (2), and Activity notifications for ${seededUserCount} user(s).`);
  } catch (err) {
    console.error("Error seeding via SDK:", err.message);
    process.exit(1);
  }
  process.exit(0);
}

runSeed();
