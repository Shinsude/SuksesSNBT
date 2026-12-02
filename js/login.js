import { supabase } from "./supabase-client.js";

const $ = (selector) => document.querySelector(selector);
const form = $("#emailForm");
const status = $("#loginStatus");
const emailSubmit = $("#emailSubmit");
let mode = "signin";
let recoveryMode = false;

function showStatus(message, state = "info") {
  status.textContent = message;
  status.dataset.state = state;
}

function setBusy(busy) {
  emailSubmit.disabled = busy;
  $("#googleLogin").disabled = busy;
  form.querySelectorAll("input").forEach((input) => { input.disabled = busy; });
}

function setMode(nextMode) {
  mode = nextMode;
  recoveryMode = false;
  $("#authTabs").hidden = false;
  $("#emailForm").hidden = false;
  $("#resetForm").hidden = true;
  $("#recoveryForm").hidden = true;
  $("#authLinks").hidden = nextMode !== "signin";
  $("#socialLogin").hidden = false;
  $("#nameField").hidden = nextMode !== "signup";
  $("#confirmField").hidden = nextMode !== "signup";
  $("#password").autocomplete = nextMode === "signup" ? "new-password" : "current-password";
  $("#password").required = true;
  $("#confirmPassword").required = nextMode === "signup";
  $("#authTitle").textContent = nextMode === "signup" ? "Buat akun siswa" : "Selamat datang!";
  $("#authIntro").textContent = nextMode === "signup"
    ? "Daftar untuk menyimpan aktivitas belajar dan memantau perkembangan SNBT kamu."
    : "Masuk untuk melanjutkan belajar dan melihat progres persiapan SNBT kamu.";
  emailSubmit.textContent = nextMode === "signup" ? "Buat akun" : "Masuk ke akun";
  $("#signInTab").setAttribute("aria-selected", String(nextMode === "signin"));
  $("#signUpTab").setAttribute("aria-selected", String(nextMode === "signup"));
  showStatus("");
}

function showResetForm() {
  $("#authTabs").hidden = true;
  $("#emailForm").hidden = true;
  $("#authLinks").hidden = true;
  $("#socialLogin").hidden = true;
  $("#resetForm").hidden = false;
  $("#recoveryForm").hidden = true;
  $("#authTitle").textContent = "Reset kata sandi";
  $("#authIntro").textContent = "Masukkan email akunmu. Kami akan mengirim tautan untuk membuat kata sandi baru.";
  $("#resetEmail").value = $("#email").value.trim();
  $("#resetEmail").focus();
  showStatus("");
}

function showRecoveryForm() {
  recoveryMode = true;
  $("#authTabs").hidden = true;
  $("#emailForm").hidden = true;
  $("#authLinks").hidden = true;
  $("#socialLogin").hidden = true;
  $("#resetForm").hidden = true;
  $("#recoveryForm").hidden = false;
  $("#authTitle").textContent = "Buat kata sandi baru";
  $("#authIntro").textContent = "Gunakan kata sandi minimal 8 karakter.";
  showStatus("Tautan pemulihan berhasil diverifikasi. Silakan buat kata sandi baru.", "success");
}

$("#signInTab").addEventListener("click", () => setMode("signin"));
$("#signUpTab").addEventListener("click", () => setMode("signup"));
$("#forgotPassword").addEventListener("click", showResetForm);
$("#backToSignIn").addEventListener("click", () => setMode("signin"));

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const email = $("#email").value.trim();
  const password = $("#password").value;
  setBusy(true);
  showStatus(mode === "signup" ? "Membuat akun…" : "Memeriksa akun…");
  try {
    if (mode === "signup") {
      const fullName = $("#fullName").value.trim();
      if (!fullName) throw new Error("Nama lengkap wajib diisi.");
      if (password !== $("#confirmPassword").value) throw new Error("Konfirmasi kata sandi belum cocok.");
      const { data, error } = await supabase.auth.signUp({
        email,
        password,
        options: {
          data: { full_name: fullName },
          emailRedirectTo: window.location.origin + "/dashboard.html"
        }
      });
      if (error) throw error;
      if (data.session) {
        showStatus("Akun berhasil dibuat. Mengalihkan ke dashboard…", "success");
        window.location.replace("dashboard.html");
      } else {
        showStatus("Pendaftaran diterima. Periksa email untuk verifikasi akun sebelum masuk.", "success");
        setMode("signin");
      }
      return;
    }

    const { error } = await supabase.auth.signInWithPassword({ email, password });
    if (error) throw error;
    showStatus("Login berhasil. Mengalihkan…", "success");
    window.location.replace("dashboard.html");
  } catch (error) {
    showStatus(error.message || "Proses autentikasi belum berhasil. Coba lagi.", "error");
  } finally {
    setBusy(false);
  }
});

$("#resetForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const email = $("#resetEmail").value.trim();
  const button = $("#resetForm button[type='submit']");
  button.disabled = true;
  showStatus("Mengirim tautan pemulihan…");
  try {
    const { error } = await supabase.auth.resetPasswordForEmail(email, {
      redirectTo: window.location.origin + "/login.html"
    });
    if (error) throw error;
    showStatus("Jika email terdaftar, tautan reset akan dikirim. Periksa kotak masuk dan folder spam.", "success");
  } catch (error) {
    showStatus(error.message || "Tautan reset belum dapat dikirim.", "error");
  } finally {
    button.disabled = false;
  }
});

$("#recoveryForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const password = $("#newPassword").value;
  const confirmation = $("#newPasswordConfirm").value;
  if (password.length < 8) {
    showStatus("Kata sandi minimal 8 karakter.", "error");
    return;
  }
  if (password !== confirmation) {
    showStatus("Konfirmasi kata sandi belum cocok.", "error");
    return;
  }
  const button = $("#recoveryForm button[type='submit']");
  button.disabled = true;
  showStatus("Menyimpan kata sandi baru…");
  try {
    const { error } = await supabase.auth.updateUser({ password });
    if (error) throw error;
    showStatus("Kata sandi berhasil diperbarui. Silakan masuk kembali.", "success");
    await supabase.auth.signOut();
    setMode("signin");
  } catch (error) {
    showStatus(error.message || "Kata sandi belum dapat diperbarui.", "error");
  } finally {
    button.disabled = false;
  }
});

$("#googleLogin").addEventListener("click", async () => {
  const button = $("#googleLogin");
  button.disabled = true;
  showStatus("Menghubungkan ke Google…");
  const { error } = await supabase.auth.signInWithOAuth({
    provider: "google",
    options: { redirectTo: window.location.origin + "/dashboard.html" }
  });
  if (error) {
    showStatus(error.message || "Login Google belum berhasil.", "error");
    button.disabled = false;
  }
});

supabase.auth.onAuthStateChange((event) => {
  if (event === "PASSWORD_RECOVERY") showRecoveryForm();
  if (event === "SIGNED_IN" && !recoveryMode) {
    window.location.replace("dashboard.html");
  }
});

async function checkExistingSession() {
  const { data, error } = await supabase.auth.getSession();
  if (error) {
    showStatus("Tidak dapat memeriksa sesi: " + error.message, "error");
    return;
  }
  if (data.session && !recoveryMode) window.location.replace("dashboard.html");
}

setMode("signin");
checkExistingSession();
