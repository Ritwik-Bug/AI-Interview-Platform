const scoreNumber =
    document.getElementById("scoreNumber");

const scoreRing =
    document.getElementById("scoreRing");

const scoreHeadline =
    document.getElementById("scoreHeadline");

const scoreSummary =
    document.getElementById("scoreSummary");

const breakdownList =
    document.getElementById("breakdownList");

const homeBtn =
    document.getElementById("homeBtn");

const retryBtn =
    document.getElementById("retryBtn");


// Real AI-graded feedback, set by interview.js after calling
// /api/interview/generate-feedback. This is the normal path.
const aiFeedback = JSON.parse(
    sessionStorage.getItem("interviewFeedback") || "null"
);

// Fallback data only used if the AI call failed (see the catch
// block in interview.js) - lets the user still see SOMETHING
// instead of a dead end.
const fallbackQuestions = JSON.parse(
    sessionStorage.getItem("interviewQuestions") || "[]"
);

const fallbackAnswers = JSON.parse(
    sessionStorage.getItem("interviewAnswers") || "[]"
);


function createBreakdownItem(question, answer, score, note) {

    const item = document.createElement("div");
    item.className = "breakdown-item";

    const top = document.createElement("div");
    top.className = "breakdown-item-top";

    const questionEl = document.createElement("span");
    questionEl.className = "breakdown-question";
    questionEl.textContent = question;

    const scoreEl = document.createElement("span");
    scoreEl.className = "breakdown-score";
    scoreEl.textContent = score + "/100";

    top.appendChild(questionEl);
    top.appendChild(scoreEl);

    const answerEl = document.createElement("p");
    answerEl.className = "breakdown-answer";
    answerEl.textContent =
        answer && answer.trim().length > 0
            ? "\u201c" + answer.trim() + "\u201d"
            : "(no answer given)";

    const noteEl = document.createElement("p");
    noteEl.className = "breakdown-note";
    noteEl.textContent = note;

    item.appendChild(top);
    item.appendChild(answerEl);
    item.appendChild(noteEl);

    breakdownList.appendChild(item);

}


function renderFromAiFeedback(feedback) {

    feedback.breakdown.forEach(function (item, index) {

        createBreakdownItem(
            "Q" + (index + 1) + ". " + item.question,
            item.answer,
            item.score,
            item.note
        );

    });

    scoreNumber.textContent = feedback.overallScore;
    scoreRing.style.setProperty("--score", feedback.overallScore);
    scoreHeadline.textContent = feedback.headline;
    scoreSummary.textContent = feedback.summary;

}


// Fallback-only: the same word-count approximation as before,
// used ONLY if the real AI grading call failed.

function fallbackScoreAnswer(answer) {

    const wordCount = answer.trim().split(/\s+/).filter(Boolean).length;

    if (wordCount === 0) return 0;
    if (wordCount < 10) return 55;
    if (wordCount < 30) return 75;
    return 90;

}


function fallbackNote(score) {

    if (score === 0) return "No answer given - try to attempt every question.";
    if (score < 60) return "A bit brief. Try adding a specific example next time.";
    if (score < 80) return "Solid answer. More detail would make it stronger.";
    return "Great answer - clear and well explained.";

}


function renderFallback() {

    let total = 0;

    fallbackQuestions.forEach(function (question, index) {

        const answer = fallbackAnswers[index] || "";
        const score = fallbackScoreAnswer(answer);

        total += score;

        createBreakdownItem(
            "Q" + (index + 1) + ". " + question,
            answer,
            score,
            fallbackNote(score)
        );

    });

    const overall =
        fallbackQuestions.length > 0
            ? Math.round(total / fallbackQuestions.length)
            : 0;

    scoreNumber.textContent = overall;
    scoreRing.style.setProperty("--score", overall);

    if (overall >= 80) {
        scoreHeadline.textContent = "Excellent work!";
    } else if (overall >= 60) {
        scoreHeadline.textContent = "Good effort!";
    } else {
        scoreHeadline.textContent = "Keep practicing!";
    }

    scoreSummary.textContent =
        "You answered " + fallbackQuestions.length +
        " questions. (AI grading was unavailable for this session.)";

}


if (aiFeedback && aiFeedback.breakdown && aiFeedback.breakdown.length > 0) {

    renderFromAiFeedback(aiFeedback);

} else if (fallbackQuestions.length > 0) {

    renderFallback();

} else {

    scoreSummary.textContent =
        "No interview data found - try starting a new interview.";

}


homeBtn.addEventListener("click", function () {
    window.location.href = "index.html";
});


retryBtn.addEventListener("click", function () {
    window.location.href = "setup.html";
});