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

const ADMIN_EMAIL = "admin@college.edu";
const ADMIN_PASS = "AdminPassword123!";

async function setupAdmin() {
  console.log(`Setting up Admin account (${ADMIN_EMAIL})...`);
  let user;

  try {
    const cred = await createUserWithEmailAndPassword(auth, ADMIN_EMAIL, ADMIN_PASS);
    user = cred.user;
    console.log("✅ Admin user created in Firebase Auth!");
  } catch (err) {
    if (err.code === "auth/email-already-in-use") {
      console.log("Admin email already exists in Auth. Signing in to update role in database...");
      const cred = await signInWithEmailAndPassword(auth, ADMIN_EMAIL, ADMIN_PASS);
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
      email: ADMIN_EMAIL,
      name: "System Administrator",
      role: "admin",
      department: "ALL"
    });
    console.log(`✅ Admin profile set up in Realtime Database at /users/${user.uid}!`);
    console.log("-----------------------------------------");
    console.log("🔑 ADMIN CREDENTIALS FOR WEB PORTAL & MOBILE APP:");
    console.log(`   Email:    ${ADMIN_EMAIL}`);
    console.log(`   Password: ${ADMIN_PASS}`);
    console.log("-----------------------------------------");
  }

  process.exit(0);
}

setupAdmin();
