import { initializeApp } from "firebase/app";
import { getAuth, createUserWithEmailAndPassword, signInWithEmailAndPassword } from "firebase/auth";
import { getDatabase, ref, set } from "firebase/database";

const firebaseConfig = {
  apiKey: "AIzaSyA_SePUcxI_8pVeFdke7mO7-AQF_bdjl9M",
  authDomain: "collegeallertapp.firebaseapp.com",
  databaseURL: "https://collegeallertapp-default-rtdb.firebaseio.com",
  projectId: "collegeallertapp",
  storageBucket: "collegeallertapp.firebasestorage.app",
  messagingSenderId: "782534985447",
  appId: "1:782534985447:web:475936bb6ed4a360d78442"
};

const app = initializeApp(firebaseConfig);
const auth = getAuth(app);
const database = getDatabase(app);

const STUDENT_EMAIL = "student@college.edu";
const STUDENT_PASS = "StudentPassword123!";

async function setupStudent() {
  console.log(`Setting up Student account (${STUDENT_EMAIL})...`);
  let user;

  try {
    const cred = await createUserWithEmailAndPassword(auth, STUDENT_EMAIL, STUDENT_PASS);
    user = cred.user;
    console.log("✅ Student user created in Firebase Auth!");
  } catch (err) {
    if (err.code === "auth/email-already-in-use") {
      console.log("Student email already exists in Auth. Signing in to update role in database...");
      const cred = await signInWithEmailAndPassword(auth, STUDENT_EMAIL, STUDENT_PASS);
      user = cred.user;
    } else {
      console.error("❌ Auth Error:", err.message);
      process.exit(1);
    }
  }

  if (user) {
    const userRef = ref(database, `users/${user.uid}`);
    await set(userRef, {
      uid: user.uid,
      email: STUDENT_EMAIL,
      name: "Abebe Bikila",
      role: "student",
      department: "Software Engineering"
    });
    console.log(`✅ Student profile set up in Realtime Database at /users/${user.uid}!`);
    console.log("-----------------------------------------");
    console.log("📱 STUDENT CREDENTIALS FOR MOBILE APP:");
    console.log(`   Email:    ${STUDENT_EMAIL}`);
    console.log(`   Password: ${STUDENT_PASS}`);
    console.log("-----------------------------------------");
  }

  process.exit(0);
}

setupStudent();
