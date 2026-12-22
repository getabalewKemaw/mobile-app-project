import { initializeApp, getApps, getApp } from "firebase/app";
import { getAuth } from "firebase/auth";
import { getDatabase } from "firebase/database";

const firebaseConfig = {
  apiKey: "AIzaSyA_SePUcxI_8pVeFdke7mO7-AQF_bdjl9M",
  authDomain: "collegeallertapp.firebaseapp.com",
  databaseURL: "https://collegeallertapp-default-rtdb.firebaseio.com",
  projectId: "collegeallertapp",
  storageBucket: "collegeallertapp.firebasestorage.app",
  messagingSenderId: "782534985447",
  appId: "1:782534985447:web:475936bb6ed4a360d78442"
};

const app = getApps().length > 0 ? getApp() : initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const database = getDatabase(app);
export default app;
