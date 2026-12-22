const candidateUrls = [
  "https://collegeallertapp-default-rtdb.firebaseio.com",
  "https://collegeallertapp-default-rtdb.asia-southeast1.firebasedatabase.app",
  "https://collegeallertapp-default-rtdb.europe-west1.firebasedatabase.app",
  "https://collegeallertapp.firebaseio.com"
];

const seedData = {
  announcements: {
    "announcement_seed_1": {
      id: "announcement_seed_1",
      title: "Final Software Engineering Exam Timetable",
      message: "Final exams for 4th year Software Engineering students start next Monday in Block 5, Room 102. Please review the attached PDF timetable.",
      category: "EXAM",
      type: "EXAM",
      priority: "HIGH",
      timestamp: Date.now() - 3600000 * 2,
      author: "Admin",
      createdBy: "admin_seed_uid",
      createdByName: "SE Department Head",
      targetDepartment: "Software Engineering",
      targetAudience: "Software Engineering",
      attachmentUrl: "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf"
    },
    "announcement_seed_2": {
      id: "announcement_seed_2",
      title: "AI & Machine Learning Guest Seminar",
      message: "Dr. Abebe Demissie from AAU will deliver a guest lecture on Generative AI and ML on Wednesday at 10 AM in Main Auditorium.",
      category: "SEMINAR",
      type: "SEMINAR",
      priority: "MEDIUM",
      timestamp: Date.now() - 3600000 * 5,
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
      timestamp: Date.now() - 3600000 * 1,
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
      timestamp: Date.now() - 3600000 * 12,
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
      timestamp: Date.now() - 3600000 * 24,
      author: "Admin",
      createdBy: "admin_seed_uid",
      createdByName: "University Registrar",
      targetDepartment: "ALL",
      targetAudience: "ALL"
    }
  },
  news: {
    "news_seed_1": {
      id: "news_seed_1",
      title: "Debre Berhan University Hackathon 2025 Announced!",
      message: "Registration for the annual DBU Student Innovation Hackathon is now open. Teams of up to 4 students can register project proposals in AI, HealthTech, and AgriTech.",
      category: "NEWS",
      type: "NEWS",
      priority: "NORMAL",
      timestamp: Date.now() - 3600000 * 4,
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
          timestamp: Date.now() - 3600000 * 3
        },
        "comment_2": {
          id: "comment_2",
          userId: "admin_seed_uid",
          userName: "Innovation Center",
          text: "Yes, students from all departments and year levels are welcome!",
          timestamp: Date.now() - 3600000 * 2
        }
      }
    }
  },
  global_notifications: {
    "global_notif_seed_1": {
      id: "global_notif_seed_1",
      type: "EXAM",
      title: "Final Software Engineering Exam Timetable",
      message: "Final exams for 4th year Software Engineering students start next Monday.",
      timestamp: Date.now() - 3600000 * 2,
      isRead: false,
      relatedId: "announcement_seed_1"
    },
    "global_notif_seed_2": {
      id: "global_notif_seed_2",
      type: "URGENT",
      title: "Urgent: Campus Power Substation Maintenance",
      message: "Scheduled power maintenance in Blocks 3, 4, and 5 today.",
      timestamp: Date.now() - 3600000 * 1,
      isRead: false,
      relatedId: "announcement_seed_3"
    }
  }
};

async function seedDatabase() {
  for (const url of candidateUrls) {
    console.log(`Attempting seed on: ${url}...`);
    try {
      const response = await fetch(`${url}/.json`, {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify(seedData)
      });

      if (response.ok) {
        console.log(`✅ Database successfully seeded at: ${url}`);
        const data = await response.json();
        console.log("Seeded keys:", Object.keys(data));
        return;
      } else {
        console.log(`  Response: ${response.status} ${response.statusText}`);
      }
    } catch (err) {
      console.log(`  Error: ${err.message}`);
    }
  }
  console.log("Could not seed via direct REST without auth or valid database URL.");
}

seedDatabase();
