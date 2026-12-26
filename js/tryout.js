(() => {
  const questions = Array.isArray(window.latihanQuestions) ? window.latihanQuestions : [];
  const intro = document.querySelector("#tryout-intro");
  const shell = document.querySelector("#tryout-shell");
  const result = document.querySelector("#tryout-result");
  if (!intro || !shell || !result || !questions.length) return;

  const durationSeconds = 105 * 60;
  const state = {
    current: 0,
    answers: [],
    remaining: durationSeconds,
    timerId: null,
    finished: false,
    secureMode: false,
    clientId: ""
  };
  const answerList = document.querySelector("#answer-list");
  const questionTitle = document.querySelector("#question-title");
  const questionTopic = document.querySelector("#question-topic");
  const questionDifficulty = document.querySelector("#question-difficulty");
  const questionCounter = document.querySelector("#question-counter");
  const timer = document.querySelector("#timer-value");
  const timerBox = document.querySelector(".timer");
  const navList = document.querySelector("#question-nav-list");
  const answeredSummary = document.querySelector("#answered-summary");
  const previous = document.querySelector("#previous-question");
  const next = document.querySelector("#next-question");
  const finish = document.querySelector("#finish-tryout");
  const startButton = document.querySelector("#start-tryout");
  const subtestNames = {
    PU: "Penalaran Umum",
    PPU: "Pengetahuan dan Pemahaman Umum",
    PBM: "Pemahaman Bacaan dan Menulis",
    PK: "Pengetahuan Kuantitatif",
    PM: "Penalaran Matematika",
    LI: "Literasi Bahasa Indonesia",
    LE: "Literasi Bahasa Inggris"
  };

  async function loadSecureQuestions() {
    const client = window.snbtSupabase;
    if (!client) return;
    const sessionResult = await client.auth.getSession();
    if (sessionResult.error) throw sessionResult.error;
    const user = sessionResult.data && sessionResult.data.session && sessionResult.data.session.user;
    if (!user || user.is_anonymous) return;

    const response = await client.rpc("get_published_questions", { p_subject: null });
    if (response.error) throw response.error;
    const rows = (response.data || []).slice();
    for (let i = rows.length - 1; i > 0; i -= 1) {
      const j = Math.floor(Math.random() * (i + 1));
      [rows[i], rows[j]] = [rows[j], rows[i]];
    }

    const selected = [];
    const counts = {};
    Object.keys(subtestNames).forEach((code) => { counts[code] = 0; });
    rows.forEach((row) => {
      const code = String(row.subject || "").toUpperCase();
      if (!Object.prototype.hasOwnProperty.call(counts, code) || counts[code] >= 10) return;
      const options = (row.options || []).map((option, index) => ({
        id: String.fromCharCode(65 + index),
        text: String(option).replace(/^[A-E]\.\s*/i, "")
      }));
      selected.push({
        id: row.id,
        subtest: subtestNames[code],
        topic: row.difficulty || "Latihan",
        difficulty: row.difficulty || "Sedang",
        question: row.prompt,
        options,
        answer: null,
        explanation: { summary: "", correct: "" }
      });
      counts[code] += 1;
    });
    const missing = Object.keys(counts).filter((code) => counts[code] !== 10);
    if (missing.length) throw new Error("Bank soal online belum lengkap: " + missing.join(", "));
    questions.splice(0, questions.length, ...selected);
    state.secureMode = true;
  }

  function shuffleQuestions() {
    for (let index = questions.length - 1; index > 0; index -= 1) {
      const randomIndex = Math.floor(Math.random() * (index + 1));
      [questions[index], questions[randomIndex]] = [questions[randomIndex], questions[index]];
    }
  }

  function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, (char) =>
      ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[char]));
  }

  function formatTime(seconds) {
    const minutes = Math.floor(seconds / 60).toString().padStart(2, "0");
    const remainder = (seconds % 60).toString().padStart(2, "0");
    return minutes + ":" + remainder;
  }

  function renderNavigation() {
    navList.innerHTML = questions.map((question, index) =>
      '<button class="question-nav__button' + (index === state.current ? " is-current" : "") +
      (state.answers[index] ? " is-answered" : "") + '" type="button" data-question-index="' + index +
      '" aria-label="Buka soal ' + (index + 1) + '" aria-current="' + (index === state.current ? "step" : "false") +
      '">' + (index + 1) + "</button>"
    ).join("");
    answeredSummary.textContent = state.answers.filter(Boolean).length + " dari " + questions.length + " dijawab";
  }

  function renderQuestion() {
    const question = questions[state.current];
    questionTitle.textContent = question.question;
    questionTopic.textContent = question.subtest + " · " + question.topic;
    questionDifficulty.textContent = question.difficulty;
    questionCounter.textContent = "Soal " + (state.current + 1) + " dari " + questions.length;
    answerList.innerHTML = question.options.map((option) =>
      '<label class="answer-option" for="tryout-answer-' + option.id + '">' +
      '<input id="tryout-answer-' + option.id + '" name="tryout-answer" type="radio" value="' + option.id + '"' +
      (state.answers[state.current] === option.id ? " checked" : "") + ">" +
      "<span><strong>" + option.id + ".</strong> " + escapeHtml(option.text) + "</span></label>"
    ).join("");
    previous.disabled = state.current === 0;
    next.textContent = state.current === questions.length - 1 ? "Soal Terakhir" : "Soal Berikutnya";
    renderNavigation();
    questionTitle.focus({ preventScroll: true });
  }

  function tick() {
    state.remaining -= 1;
    timer.textContent = formatTime(Math.max(0, state.remaining));
    if (state.remaining <= 60) timerBox.classList.add("timer--urgent");
    if (state.remaining <= 0) finishTryout("Waktu habis");
  }

  function startTimer() {
    clearInterval(state.timerId);
    state.timerId = window.setInterval(tick, 1000);
  }

  async function renderReview() {
    let correct = 0;
    let wrong = 0;
    let blank = 0;
    let score = 0;
    let subtestScores = {};
    let review = "";

    if (state.secureMode) {
      const answerPayload = {};
      questions.forEach((question, index) => {
        const answer = state.answers[index];
        if (answer) answerPayload[question.id] = answer;
      });
      const response = await window.snbtSupabase.rpc("submit_attempt", {
        p_client_id: state.clientId,
        p_activity_type: "tryout",
        p_question_ids: questions.map((question) => question.id),
        p_answers: answerPayload,
        p_label: "Simulasi Komprehensif 7 Subtes"
      });
      if (response.error) throw response.error;
      correct = Number(response.data.correct) || 0;
      wrong = Number(response.data.wrong) || 0;
      blank = Number(response.data.blank) || 0;
      score = Number(response.data.score) || 0;
      subtestScores = response.data.subtestScores || {};
      review = '<article class="review-item"><strong>Penilaian server</strong><p>Jawaban telah dinilai oleh Supabase. Kunci jawaban dan pembahasan tidak dikirim ke browser.</p></article>';
    } else {
      review = questions.map((question, index) => {
        const answer = state.answers[index];
        if (!answer) blank += 1;
        else if (answer === question.answer) correct += 1;
        else wrong += 1;
        const chosen = question.options.find((option) => option.id === answer);
        const correctOption = question.options.find((option) => option.id === question.answer);
        const label = answer
          ? "Jawabanmu: " + answer + " (" + (chosen ? chosen.text : "") + "). Kunci: " + question.answer + " (" + (correctOption ? correctOption.text : "") + ")."
          : "Belum dijawab. Kunci: " + question.answer + " (" + (correctOption ? correctOption.text : "") + ").";
        const status = !answer ? "Kosong" : answer === question.answer ? "Benar" : "Salah";
        const className = !answer ? "" : answer === question.answer ? " review-item--correct" : " review-item--wrong";
        return '<article class="review-item' + className + '"><strong>Soal ' + (index + 1) + " · " +
          question.subtest + " · " + status + "</strong><p>" + label + " " +
          question.explanation.summary + "</p><p><strong>Penjelasan:</strong> " +
          question.explanation.correct + "</p></article>";
      }).join("");
      score = Math.round((correct / questions.length) * 100);
      const localTotals = new Map();
      questions.forEach((question, index) => {
        const code = question.id.split("-")[0].toUpperCase();
        if (!localTotals.has(code)) localTotals.set(code, { correct: 0, total: 0 });
        const item = localTotals.get(code);
        item.total += 1;
        if (state.answers[index] === question.answer) item.correct += 1;
      });
      localTotals.forEach((item, code) => {
        subtestScores[code.toLowerCase()] = Math.round(item.correct / item.total * 100);
      });
    }

    document.querySelector("#score-value").textContent = score;
    document.querySelector("#correct-count").textContent = correct;
    document.querySelector("#wrong-count").textContent = wrong;
    document.querySelector("#blank-count").textContent = blank;
    document.querySelector("#result-summary").textContent =
      "Kamu menjawab " + correct + " dari " + questions.length + " soal dengan benar.";
    document.querySelector("#review-list").innerHTML = review;

    const subtestGrid = document.querySelector("#subtest-result-grid");
    if (subtestGrid) {
      subtestGrid.innerHTML = Object.entries(subtestScores).map(([code, value]) =>
        '<article class="subtest-result-item"><strong>' +
        (subtestNames[code.toUpperCase()] || code.toUpperCase()) +
        "</strong><span>" + value + "/100</span></article>"
      ).join("");
    }

    if (state.secureMode) {
      document.querySelector("#saved-note").textContent = "Hasil dihitung server dan tersimpan ke akun.";
    } else {
      document.querySelector("#saved-note").textContent = "Hasil tersimpan di perangkat. Jika kamu masuk, progres akan disinkronkan ke akun.";
      try {
        const completedAt = new Date().toISOString();
        const entry = {
          type: "tryout", subtest: "ALL", label: "Simulasi Komprehensif 7 Subtes",
          score, correct, wrong, blank, total: questions.length, completedAt,
          subtestScores: subtestScores
        };
        const history = JSON.parse(localStorage.getItem("snbt-progress-history") || "[]");
        history.unshift(entry);
        localStorage.setItem("snbt-progress-history", JSON.stringify(history.slice(0, 50)));
        if (window.SNBTProgressSync) window.SNBTProgressSync.save(entry);
        localStorage.setItem("snbt-tryout-last-result", JSON.stringify(entry));
      } catch (error) {
        document.querySelector("#saved-note").textContent = "Hasil tetap tampil selama halaman ini terbuka, tetapi penyimpanan perangkat tidak tersedia.";
      }
    }
  }

  function finishTryout(reason) {
    if (state.finished) return;
    state.finished = true;
    clearInterval(state.timerId);
    const complete = () => {
      shell.hidden = true;
      result.hidden = false;
      result.querySelector("#result-title").textContent = reason === "Waktu habis" ? "Waktu tryout habis" : "Hasil tryoutmu";
      result.focus({ preventScroll: true });
    };
    if (!state.secureMode) {
      renderReview();
      complete();
      return;
    }
    renderReview().then(complete).catch((error) => {
      state.finished = false;
      questionCounter.textContent =
        "Hasil belum terkirim: " + (error.message || "kesalahan jaringan") + ". Tekan Selesaikan Tryout untuk mencoba lagi.";
    });
  }

  startButton.addEventListener("click", () => {
    shuffleQuestions();
    state.current = 0;
    state.answers = Array(questions.length).fill(null);
    state.remaining = durationSeconds;
    state.clientId = window.crypto && window.crypto.randomUUID
      ? window.crypto.randomUUID()
      : "tryout-" + Date.now() + "-" + Math.random().toString(16).slice(2);
    state.finished = false;
    intro.hidden = true;
    shell.hidden = false;
    renderQuestion();
    startTimer();
  });

  answerList.addEventListener("change", (event) => {
    if (event.target.matches("input")) {
      state.answers[state.current] = event.target.value;
      renderNavigation();
    }
  });

  navList.addEventListener("click", (event) => {
    const button = event.target.closest("button[data-question-index]");
    if (!button || state.finished) return;
    state.current = Number(button.dataset.questionIndex);
    renderQuestion();
  });

  previous.addEventListener("click", () => {
    if (state.current > 0) { state.current -= 1; renderQuestion(); }
  });
  next.addEventListener("click", () => {
    if (state.current < questions.length - 1) { state.current += 1; renderQuestion(); }
  });
  finish.addEventListener("click", () => finishTryout("Selesai"));
  document.querySelector("#restart-tryout").addEventListener("click", () => window.location.reload());

  async function initialize() {
    startButton.disabled = true;
    try {
      await loadSecureQuestions();
      startButton.disabled = false;
    } catch (error) {
      startButton.disabled = true;
      intro.insertAdjacentHTML("beforeend",
        '<p class="notice" role="alert">Bank soal aman tidak dapat dimuat: ' +
        String(error.message || "kesalahan jaringan").replace(/[&<>"']/g, (char) =>
          ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[char])) +
        "</p>");
    }
  }

  initialize();
})();
