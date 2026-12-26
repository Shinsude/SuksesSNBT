(() => {
  const params = new URLSearchParams(window.location.search);
  const packageId = params.get("paket");
  const databaseBankId = params.get("bank");
  const runner = document.querySelector("#runner");
  const invalid = document.querySelector("#invalid-package");
  const breadcrumb = document.querySelector("#breadcrumb-package");
  if (!runner || !invalid) return;

  const config = window.SNBT_SUPABASE_CONFIG || {};
  const apiBase = config.url ? (config.url.endsWith("/") ? config.url.slice(0, -1) : config.url) : "";
  const apiUrl = apiBase ? apiBase + "/functions/v1/student-practice-preview" : "";
  const request = async (payload) => {
    if (!apiUrl || !config.publishableKey) throw new Error("Layanan latihan belum tersedia. Silakan coba lagi nanti.");
    const response = await fetch(apiUrl, {
      method: "POST",
      headers: { "Content-Type": "application/json", apikey: config.publishableKey },
      body: JSON.stringify(payload)
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(result.error || "Permintaan latihan gagal.");
    return result;
  };
  const showUnavailable = (message, loginRequired = false) => {
    invalid.hidden = false;
    invalid.replaceChildren();
    const title = document.createElement("strong");
    title.textContent = loginRequired ? "Masuk diperlukan." : "Latihan belum tersedia.";
    const detail = document.createElement("p");
    detail.textContent = message;
    const link = document.createElement("a");
    link.className = "btn btn--primary";
    link.href = loginRequired ? "akun.html" : "paket-latihan.html";
    link.textContent = loginRequired ? "Masuk ke Akun" : "Kembali ke Paket";
    invalid.append(title, detail, link);
  };

  if (databaseBankId) {
    runPublishedBank().catch((error) => showUnavailable(error.message));
    return;
  }

  const packages = Array.isArray(window.latihanPackages) ? window.latihanPackages : [];
  const questions = Array.isArray(window.latihanQuestions) ? window.latihanQuestions : [];
  const selectedPackage = packages.find((item) => item.id === packageId);
  const isValid = selectedPackage?.status === "available" && selectedPackage.isAvailable;
  const packageQuestions = isValid ? selectedPackage.questionIds.map((id) => questions.find((item) => item.id === id)).filter(Boolean) : [];

  if (!isValid || packageQuestions.length !== selectedPackage?.questionIds.length) {
    showUnavailable("Paket yang kamu pilih belum siap atau tidak ditemukan. Silakan kembali ke daftar paket dan pilih paket yang tersedia.");
    return;
  }

  runner.hidden = false;
  breadcrumb.textContent = selectedPackage.name;
  document.title = `${selectedPackage.name} — Sukses SNBT`;
  document.querySelector("#package-subtest").textContent = selectedPackage.subject || selectedPackage.subtest;
  const state = { current: 0, score: 0, answered: false };
  const questionTitle = document.querySelector("#question-title");
  const questionTopic = document.querySelector("#question-topic");
  const questionDifficulty = document.querySelector("#question-difficulty");
  const questionCounter = document.querySelector("#question-counter");
  const progressLabel = document.querySelector("#progress-label");
  const progressBar = document.querySelector("#progress-bar");
  const answerList = document.querySelector("#answer-list");
  const checkButton = document.querySelector("#check-answer");
  const nextButton = document.querySelector("#next-question");
  const feedback = document.querySelector("#feedback");
  const resultPanel = document.querySelector("#result-panel");
  const resultSummary = document.querySelector("#result-summary");
  const scoreValue = document.querySelector("#score-value");
  const correctCount = document.querySelector("#correct-count");
  const wrongCount = document.querySelector("#wrong-count");
  const blankCount = document.querySelector("#blank-count");
  const restartButton = document.querySelector("#restart-button");

  function renderQuestion() {
    const question = packageQuestions[state.current];
    const progress = Math.round((state.current / packageQuestions.length) * 100);
    questionTitle.textContent = question.question;
    questionTopic.textContent = question.topic;
    questionDifficulty.textContent = question.difficulty;
    questionCounter.textContent = `Soal ${state.current + 1} dari ${packageQuestions.length}`;
    progressLabel.textContent = `${progress}% selesai`;
    progressBar.style.width = `${progress}%`;
    answerList.innerHTML = question.options.map((option) => `<label class="answer-option" for="answer-${option.id}"><input id="answer-${option.id}" name="answer" type="radio" value="${option.id}"><span><strong>${option.id}.</strong> ${option.text}</span></label>`).join("");
    feedback.hidden = true;
    feedback.innerHTML = "";
    checkButton.hidden = false;
    checkButton.disabled = true;
    nextButton.hidden = true;
    state.answered = false;
    questionTitle.focus({ preventScroll: true });
  }
  function selectedAnswer() { return answerList.querySelector("input:checked")?.value; }
  function renderExplanation(question, isCorrect) {
    feedback.innerHTML = `<strong>${isCorrect ? "Jawaban benar." : "Jawaban belum tepat."}</strong><p>${question.explanation.summary}</p><p><strong>Mengapa kunci ini benar:</strong> ${question.explanation.correct}</p><ul>${Object.entries(question.explanation.incorrect).map(([key, reason]) => `<li><strong>${key}:</strong> ${reason}</li>`).join("")}</ul>`;
    feedback.hidden = false;
  }
  function showResult() {
    const score = Math.round((state.score / packageQuestions.length) * 100);
    resultPanel.hidden = false;
    document.querySelector(".question-card").hidden = true;
    scoreValue.textContent = score;
    correctCount.textContent = state.score;
    wrongCount.textContent = packageQuestions.length - state.score;
    blankCount.textContent = "0";
    resultSummary.textContent = `Kamu menjawab ${state.score} dari ${packageQuestions.length} soal dengan benar.`;
    try {
      const completedAt = new Date().toISOString();
      const entry = { type: "latihan", subtest: selectedPackage.subtest, label: selectedPackage.name, score, correct: state.score, wrong: packageQuestions.length - state.score, blank: 0, total: packageQuestions.length, completedAt };
      const history = JSON.parse(localStorage.getItem("snbt-progress-history") || "[]");
      history.unshift(entry);
      localStorage.setItem("snbt-progress-history", JSON.stringify(history.slice(0, 50)));
      if (window.SNBTProgressSync) window.SNBTProgressSync.save(entry);
    } catch (_) {}
    resultPanel.focus({ preventScroll: true });
  }
  function checkAnswer() {
    const value = selectedAnswer();
    if (!value || state.answered) return;
    const question = packageQuestions[state.current];
    const isCorrect = value === question.answer;
    state.answered = true;
    if (isCorrect) state.score += 1;
    answerList.querySelectorAll("input").forEach((input) => { input.disabled = true; });
    renderExplanation(question, isCorrect);
    checkButton.hidden = true;
    nextButton.hidden = false;
    nextButton.textContent = state.current === packageQuestions.length - 1 ? "Lihat Hasil" : "Soal Berikutnya";
    nextButton.focus({ preventScroll: true });
  }
  function nextQuestion() {
    if (!state.answered) return;
    if (state.current === packageQuestions.length - 1) { showResult(); return; }
    state.current += 1;
    renderQuestion();
  }
  answerList.addEventListener("change", () => { checkButton.disabled = !selectedAnswer() || state.answered; });
  checkButton.addEventListener("click", checkAnswer);
  nextButton.addEventListener("click", nextQuestion);
  restartButton.addEventListener("click", () => { state.current = 0; state.score = 0; resultPanel.hidden = true; document.querySelector(".question-card").hidden = false; renderQuestion(); });
  renderQuestion();

  async function runPublishedBank() {
    const client = window.snbtSupabase;
    if (!client) throw new Error("Layanan akun belum siap. Muat ulang halaman dan coba kembali.");
    const { data: sessionData, error: sessionError } = await client.auth.getSession();
    if (sessionError) throw sessionError;
    const user = sessionData.session?.user;
    if (!user || user.is_anonymous) {
      showUnavailable("Masuk ke akun peserta terlebih dahulu untuk mengirim jawaban bank soal dan memperoleh penilaian server.", true);
      return;
    }

    const data = await request({ action: "question", bank_id: databaseBankId });
    const bank = data.bank;
    const items = Array.isArray(data.questions) ? data.questions : [];
    if (!items.length) throw new Error("Bank soal ini belum memiliki soal yang siap dikerjakan.");
    runner.hidden = false;
    breadcrumb.textContent = bank.title;
    document.title = `${bank.title} — Sukses SNBT`;
    document.querySelector("#package-subtest").textContent = bank.subject || "Bank Soal";
    document.querySelector("#package-title").textContent = bank.title;
    document.querySelector("#package-description").textContent = bank.description || "Kerjakan seluruh soal. Penilaian dilakukan dengan aman oleh server.";
    const state = { current: 0, answers: {}, answered: false, busy: false, clientId: window.crypto.randomUUID() };
    const refs = {
      title: document.querySelector("#question-title"), topic: document.querySelector("#question-topic"),
      difficulty: document.querySelector("#question-difficulty"), counter: document.querySelector("#question-counter"),
      progress: document.querySelector("#progress-label"), bar: document.querySelector("#progress-bar"),
      answers: document.querySelector("#answer-list"), check: document.querySelector("#check-answer"),
      next: document.querySelector("#next-question"), feedback: document.querySelector("#feedback"),
      result: document.querySelector("#result-panel")
    };
    const appendText = (parent, tag, value) => {
      const node = document.createElement(tag);
      node.textContent = value;
      parent.append(node);
      return node;
    };
    const selected = () => refs.answers.querySelector("input:checked")?.value || "";
    function draw() {
      const q = items[state.current];
      refs.title.textContent = q.prompt;
      refs.topic.textContent = bank.subject || "Bank Soal";
      refs.difficulty.textContent = q.difficulty || "Latihan";
      refs.counter.textContent = `Soal ${state.current + 1} dari ${items.length}`;
      const pct = Math.round(state.current / items.length * 100);
      refs.progress.textContent = `${pct}% selesai`;
      refs.bar.style.width = pct + "%";
      refs.answers.replaceChildren();
      q.options.forEach((option) => {
        const label = document.createElement("label");
        label.className = "answer-option";
        const input = document.createElement("input");
        input.type = "radio"; input.name = "answer"; input.value = option.id;
        input.checked = state.answers[q.id] === option.id;
        const span = document.createElement("span");
        const strong = document.createElement("strong"); strong.textContent = option.id + ". ";
        span.append(strong, document.createTextNode(option.text));
        label.append(input, span); refs.answers.append(label);
      });
      refs.feedback.replaceChildren(); refs.feedback.hidden = true;
      refs.check.hidden = false; refs.check.disabled = !selected(); refs.check.textContent = "Simpan jawaban";
      refs.next.hidden = false; refs.next.disabled = false;
      refs.next.textContent = state.current === items.length - 1 ? "Kirim & Lihat Hasil" : "Lewati Soal";
      state.answered = false; state.busy = false;
      refs.title.focus({ preventScroll: true });
    }
    function recordAnswer() {
      const answer = selected();
      if (!answer || state.answered || state.busy) return;
      state.answers[items[state.current].id] = answer;
      state.answered = true;
      refs.answers.querySelectorAll("input").forEach((input) => { input.disabled = true; });
      refs.feedback.replaceChildren();
      appendText(refs.feedback, "strong", "Jawaban tercatat.");
      appendText(refs.feedback, "p", "Penilaian dilakukan oleh server setelah seluruh soal selesai.");
      refs.feedback.hidden = false;
      refs.check.hidden = true;
      refs.next.hidden = false;
      refs.next.textContent = state.current === items.length - 1 ? "Kirim & Lihat Hasil" : "Soal Berikutnya";
      refs.next.focus({ preventScroll: true });
    }
    async function finish() {
      state.busy = true;
      refs.next.disabled = true;
      refs.feedback.replaceChildren();
      appendText(refs.feedback, "p", "Mengirim jawaban untuk dinilai secara aman…");
      refs.feedback.hidden = false;
      try {
        const { data: result, error } = await client.rpc("submit_attempt", {
          p_client_id: state.clientId,
          p_activity_type: "latihan",
          p_question_ids: items.map((item) => item.id),
          p_answers: state.answers,
          p_label: "Latihan " + bank.title
        });
        if (error) throw error;
        const summary = Array.isArray(result) ? result[0] : result;
        if (!summary || !Number.isFinite(Number(summary.score))) throw new Error("Server tidak mengembalikan hasil penilaian yang valid.");
        const correct = Number(summary.correct) || 0;
        const wrong = Number(summary.wrong) || 0;
        const blank = Number(summary.blank) || 0;
        const score = Number(summary.score) || 0;
        document.querySelector(".question-card").hidden = true;
        refs.result.hidden = false;
        document.querySelector("#score-value").textContent = score;
        document.querySelector("#correct-count").textContent = correct;
        document.querySelector("#wrong-count").textContent = wrong;
        document.querySelector("#blank-count").textContent = blank;
        document.querySelector("#result-summary").textContent = `Nilai dihitung server: ${correct} benar, ${wrong} salah, ${blank} kosong dari ${items.length} soal. Kunci jawaban tidak dikirim ke browser.`;
        try {
          const entry = { clientId: state.clientId, type: "latihan", subtest: bank.subject || "Bank Soal", label: bank.title, score, correct, wrong, blank, total: items.length, completedAt: new Date().toISOString() };
          const history = JSON.parse(localStorage.getItem("snbt-progress-history") || "[]");
          history.unshift(entry);
          localStorage.setItem("snbt-progress-history", JSON.stringify(history.slice(0, 50)));
          if (window.SNBTProgressSync) window.SNBTProgressSync.save(entry);
        } catch (_) {}
        refs.result.focus({ preventScroll: true });
      } catch (error) {
        refs.feedback.replaceChildren();
        appendText(refs.feedback, "p", "Hasil belum tersimpan: " + (error.message || "Terjadi kesalahan.") + " Tekan tombol kirim ulang untuk mencoba lagi.");
        refs.feedback.hidden = false;
        refs.next.disabled = false;
        refs.next.textContent = "Kirim Ulang Hasil";
      } finally {
        state.busy = false;
      }
    }
    refs.answers.addEventListener("change", () => { refs.check.disabled = !selected() || state.busy; });
    refs.check.addEventListener("click", recordAnswer);
    refs.next.addEventListener("click", async () => {
      if (state.busy) return;
      if (state.current === items.length - 1) { await finish(); return; }
      state.current += 1;
      draw();
    });
    document.querySelector("#restart-button").addEventListener("click", () => {
      state.current = 0; state.answers = {}; state.answered = false; state.busy = false;
      state.clientId = window.crypto.randomUUID();
      refs.result.hidden = true;
      document.querySelector(".question-card").hidden = false;
      draw();
    });
    draw();
  }
})();
